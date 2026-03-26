<template>
  <div class="page-container">
    <PageHeader title="数据字典" />

    <el-row :gutter="16">
      <!-- Left: category tree -->
      <el-col :span="7">
        <el-card shadow="never">
          <template #header>
            <div style="display:flex;justify-content:space-between;align-items:center">
              <span>字典分类</span>
              <el-button type="primary" size="small" :icon="Plus" @click="openCategoryDialog()">新增</el-button>
            </div>
          </template>
          <el-tree
            :data="categories"
            node-key="id"
            highlight-current
            :props="{ label: 'name' }"
            @current-change="handleCategoryClick"
          />
        </el-card>
      </el-col>

      <!-- Right: dict items -->
      <el-col :span="17">
        <el-card shadow="never">
          <template #header>
            <div style="display:flex;justify-content:space-between;align-items:center">
              <span>字典项 - {{ currentCategory?.name || '请选择分类' }}</span>
              <el-button v-if="currentCategory" type="primary" size="small" :icon="Plus" @click="openItemDialog()">新增</el-button>
            </div>
          </template>
          <el-table v-loading="itemLoading" :data="items" border size="small" row-key="id">
            <el-table-column prop="dictLabel" label="字典标签" width="160" />
            <el-table-column prop="dictValue" label="字典值" width="120">
              <template #default="{ row }">
                <span class="mono">{{ row.dictValue }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="sort" label="排序" width="80">
              <template #default="{ row }">
                <el-input-number v-model="row.sort" :min="0" size="small" controls-position="right" @change="updateSort(row)" />
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-switch v-model="row.status" :active-value="0" :inactive-value="1" @change="updateItemStatus(row)" />
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" />
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openItemDialog(row)">编辑</el-button>
                <el-button link type="danger" @click="deleteItem(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- Item Dialog -->
    <el-dialog v-model="itemDialogVisible" :title="itemForm.id ? '编辑字典项' : '新增字典项'" width="420px">
      <el-form ref="itemFormRef" :model="itemForm" :rules="itemRules" label-width="80px">
        <el-form-item label="字典标签" prop="dictLabel">
          <el-input v-model="itemForm.dictLabel" />
        </el-form-item>
        <el-form-item label="字典值" prop="dictValue">
          <el-input v-model="itemForm.dictValue" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="itemForm.sort" :min="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="itemForm.remark" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="itemDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveItem">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import request from '@/api/request'

const categories = ref([])
const items = ref([])
const itemLoading = ref(false)
const currentCategory = ref(null)
const itemDialogVisible = ref(false)
const itemFormRef = ref()

const itemForm = reactive({ id: null, dictType: '', dictLabel: '', dictValue: '', sort: 0, remark: '', status: 0 })
const itemRules = {
  dictLabel: [{ required: true, message: '请输入字典标签' }],
  dictValue: [{ required: true, message: '请输入字典值' }]
}

const loadCategories = async () => {
  const res = await request.get('/v1/sys/dicts', { params: { page: 1, size: 200 } })
  // Group dict entries by dictType to build category tree
  const typeMap = {}
  const records = res.data?.records || res.data || []
  records.forEach(d => {
    if (!typeMap[d.dictType]) {
      typeMap[d.dictType] = { id: d.dictType, name: d.dictType }
    }
  })
  categories.value = Object.values(typeMap)
}

const handleCategoryClick = async (data) => {
  currentCategory.value = data
  itemLoading.value = true
  try {
    const res = await request.get(`/v1/sys/dicts/type/${data.id}`)
    items.value = res.data || []
  } finally {
    itemLoading.value = false
  }
}

const openCategoryDialog = () => {
  // simple inline - could extend to a dialog
}

const openItemDialog = (row = null) => {
  Object.assign(itemForm, row || { id: null, dictType: currentCategory.value?.id || '', dictLabel: '', dictValue: '', sort: 0, remark: '', status: 0 })
  itemDialogVisible.value = true
}

const saveItem = async () => {
  const valid = await itemFormRef.value?.validate().catch(() => false)
  if (!valid) return
  if (itemForm.id) {
    await request.put(`/v1/sys/dicts/${itemForm.id}`, itemForm)
  } else {
    await request.post('/v1/sys/dicts', itemForm)
  }
  ElMessage.success('保存成功')
  itemDialogVisible.value = false
  handleCategoryClick(currentCategory.value)
}

const deleteItem = async (row) => {
  await ElMessageBox.confirm('确认删除？', '警告', { type: 'warning' })
  await request.delete(`/v1/sys/dicts/${row.id}`)
  ElMessage.success('删除成功')
  handleCategoryClick(currentCategory.value)
}

const updateSort = async (row) => {
  await request.put(`/v1/sys/dicts/${row.id}`, { sort: row.sort })
}

const updateItemStatus = async (row) => {
  await request.put(`/v1/sys/dicts/${row.id}`, { status: row.status })
}

onMounted(loadCategories)
</script>
