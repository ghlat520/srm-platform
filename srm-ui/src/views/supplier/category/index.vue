<template>
  <div class="page-container">
    <PageHeader title="供应商分类分级" />
    <el-row :gutter="16">
      <!-- Left: category tree -->
      <el-col :span="7">
        <el-card shadow="never">
          <template #header>
            <div style="display:flex;justify-content:space-between;align-items:center">
              <span>分类树</span>
              <el-button type="primary" size="small" :icon="Plus" @click="openCategoryDialog()">新增</el-button>
            </div>
          </template>
          <el-tree
            :data="categories"
            node-key="id"
            highlight-current
            draggable
            :props="{ label: 'categoryName', children: 'children' }"
            @current-change="handleCategorySelect"
          >
            <template #default="{ node, data }">
              <div class="tree-node">
                <span>{{ node.label }}</span>
                <div class="node-actions">
                  <el-icon class="node-action-btn" @click.stop="openCategoryDialog(data)"><Plus /></el-icon>
                  <el-icon class="node-action-btn" @click.stop="openCategoryDialog(null, data)"><Edit /></el-icon>
                  <el-icon class="node-action-btn danger" @click.stop="deleteCategory(data)"><Delete /></el-icon>
                </div>
              </div>
            </template>
          </el-tree>
        </el-card>
      </el-col>

      <!-- Right: supplier list in category -->
      <el-col :span="17">
        <el-card shadow="never">
          <template #header>
            <div style="display:flex;justify-content:space-between;align-items:center">
              <span>{{ selectedCategory?.categoryName || '请选择分类' }} - 供应商</span>
              <el-button v-if="selectedCategory" type="primary" size="small" :icon="Plus" @click="addSupplierDialogVisible = true">添加供应商</el-button>
            </div>
          </template>
          <el-table v-loading="tableLoading" :data="suppliers" border size="small">
            <el-table-column prop="supplierCode" label="供应商编码" width="130" />
            <el-table-column prop="companyName" label="公司名称" />
            <el-table-column prop="status" label="状态" width="110">
              <template #default="{ row }"><StatusTag :value="row.status" /></template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button link type="danger" @click="removeSupplier(row)">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- Category Dialog -->
    <el-dialog v-model="categoryDialogVisible" :title="categoryForm.id ? '编辑分类' : '新增分类'" width="420px">
      <el-form ref="categoryFormRef" :model="categoryForm" :rules="categoryRules" label-width="80px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="categoryForm.categoryName" />
        </el-form-item>
        <el-form-item label="分类级别" prop="level">
          <el-select v-model="categoryForm.level" style="width:100%">
            <el-option label="一级" :value="1" />
            <el-option label="二级" :value="2" />
            <el-option label="三级" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="categoryForm.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="saveCategoryForm">保存</el-button>
      </template>
    </el-dialog>

    <!-- Add Supplier Dialog (reuse SupplierSelector) -->
    <el-dialog v-model="addSupplierDialogVisible" title="选择供应商" width="480px">
      <el-input v-model="searchKeyword" placeholder="搜索供应商" clearable @input="searchSuppliers" style="margin-bottom:12px" />
      <el-table :data="searchList" border size="small" @selection-change="selectedSuppliers = $event">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="supplierCode" label="编码" width="120" />
        <el-table-column prop="companyName" label="公司名称" />
      </el-table>
      <template #footer>
        <el-button @click="addSupplierDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAddSuppliers">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'
import { getSupplierCategories, createCategory, updateCategory, deleteCategory as apiDeleteCategory, getSuppliers } from '@/api/supplier'
import request from '@/api/request'

const categories = ref([])
const selectedCategory = ref(null)
const suppliers = ref([])
const tableLoading = ref(false)
const categoryDialogVisible = ref(false)
const addSupplierDialogVisible = ref(false)
const submitting = ref(false)
const categoryFormRef = ref()
const searchKeyword = ref('')
const searchList = ref([])
const selectedSuppliers = ref([])

const categoryForm = reactive({ id: null, parentId: null, categoryName: '', level: 1, description: '' })
const categoryRules = { categoryName: [{ required: true, message: '请输入分类名称' }] }

const loadCategories = async () => {
  const res = await getSupplierCategories()
  categories.value = res.data || []
}

const handleCategorySelect = async (data) => {
  selectedCategory.value = data
  tableLoading.value = true
  try {
    const res = await request.get('/v1/suppliers', { params: { size: 100, businessCategory: data.categoryName } })
    suppliers.value = res.data?.records || []
  } finally {
    tableLoading.value = false
  }
}

const openCategoryDialog = (parentRow = null, editRow = null) => {
  if (editRow) {
    Object.assign(categoryForm, editRow)
  } else {
    Object.assign(categoryForm, { id: null, parentId: parentRow?.id || null, categoryName: '', level: 1, description: '' })
  }
  categoryDialogVisible.value = true
}

const saveCategoryForm = async () => {
  const valid = await categoryFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (categoryForm.id) {
      await updateCategory(categoryForm.id, categoryForm)
    } else {
      await createCategory(categoryForm)
    }
    ElMessage.success('保存成功')
    categoryDialogVisible.value = false
    loadCategories()
  } finally {
    submitting.value = false
  }
}

const deleteCategory = async (data) => {
  await ElMessageBox.confirm(`确认删除分类 "${data.categoryName}"？`, '警告', { type: 'warning' })
  await apiDeleteCategory(data.id)
  ElMessage.success('删除成功')
  loadCategories()
}

const removeSupplier = async (row) => {
  ElMessage.info('暂不支持移除操作')
}

const searchSuppliers = async () => {
  const res = await getSuppliers({ keyword: searchKeyword.value, size: 20 })
  searchList.value = res.data?.records || []
}

const confirmAddSuppliers = async () => {
  for (const s of selectedSuppliers.value) {
    await request.post('/v1/supplier-categories/assign', null, {
      params: { supplierId: s.id, categoryId: selectedCategory.value.id, level: 1 }
    })
  }
  ElMessage.success('添加成功')
  addSupplierDialogVisible.value = false
  handleCategorySelect(selectedCategory.value)
}

onMounted(loadCategories)
</script>

<style scoped>
.tree-node { display: flex; align-items: center; justify-content: space-between; width: 100%; padding-right: 8px; }
.node-actions { display: none; gap: 4px; }
.tree-node:hover .node-actions { display: flex; }
.node-action-btn { cursor: pointer; color: var(--color-text-secondary); }
.node-action-btn:hover { color: var(--color-primary); }
.node-action-btn.danger:hover { color: var(--color-danger); }
</style>
