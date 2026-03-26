<template>
  <div class="page-container">
    <PageHeader title="质检模板配置">
      <el-button v-permission="['inspection:create']" type="primary" :icon="Plus" @click="openDialog()">新增模板</el-button>
    </PageHeader>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe border>
        <el-table-column prop="templateName" label="模板名称" />
        <el-table-column prop="materialCategoryId" label="适用分类" width="150" />
        <el-table-column prop="itemCount" label="检验项数" width="100" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-switch v-model="row.status" active-value="active" inactive-value="inactive" @change="updateStatus(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="140">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Template Editor Dialog -->
    <el-dialog v-model="dialogVisible" :title="formData.id ? '编辑质检模板' : '新增质检模板'" width="760px" top="5vh">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="模板名称" prop="templateName">
              <el-input v-model="formData.templateName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="适用分类" prop="materialCategoryId">
              <el-input-number v-model="formData.materialCategoryId" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="描述">
              <el-input v-model="formData.description" type="textarea" :rows="2" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <el-divider>检验项目</el-divider>
      <el-table :data="formData.items" border size="small">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column label="检验项目" width="180">
          <template #default="{ row }">
            <el-input v-model="row.itemName" size="small" placeholder="项目名称" />
          </template>
        </el-table-column>
        <el-table-column label="检验标准">
          <template #default="{ row }">
            <el-input v-model="row.standard" size="small" placeholder="如: 外观无破损、尺寸±0.1mm" />
          </template>
        </el-table-column>
        <el-table-column label="是否必检" width="100">
          <template #default="{ row }">
            <el-switch v-model="row.required" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="70">
          <template #default="{ $index }">
            <el-button link type="danger" @click="formData.items.splice($index, 1)"><el-icon><Delete /></el-icon></el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-button style="margin-top:8px" :icon="Plus" @click="addItem">添加检验项</el-button>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import PageHeader from '@/components/PageHeader.vue'
import { getTemplates, createTemplate, deleteTemplate } from '@/api/receiving'
import request from '@/api/request'

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const formRef = ref()

const formData = reactive({ id: null, templateName: '', materialCategoryId: null, description: '', status: 'active', items: [] })
const formRules = {
  templateName: [{ required: true, message: '请输入模板名称' }],
  materialCategoryId: [{ required: true, message: '请输入适用分类' }]
}

const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD') : '-'

const loadData = async () => {
  loading.value = true
  try {
    const res = await getTemplates({ size: 100 })
    list.value = res.data?.records || []
  } finally {
    loading.value = false
  }
}

const openDialog = (row = null) => {
  if (row) {
    Object.assign(formData, { ...row, items: [...(row.items || [])] })
  } else {
    Object.assign(formData, { id: null, templateName: '', materialCategoryId: null, description: '', status: 'active', items: [] })
  }
  dialogVisible.value = true
}

const addItem = () => {
  formData.items.push({ itemName: '', standard: '', required: true })
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = {
      template: {
        templateName: formData.templateName,
        materialCategoryId: formData.materialCategoryId,
        version: '1.0',
        status: formData.status
      },
      items: formData.items
    }
    await createTemplate(payload)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除模板 "${row.templateName}"？`, '警告', { type: 'warning' })
  await deleteTemplate(row.id)
  ElMessage.success('删除成功')
  loadData()
}

const updateStatus = async (row) => {
  if (row.status === 'active') {
    await request.post(`/v1/inspection-templates/${row.id}/activate`)
  } else {
    await request.post(`/v1/inspection-templates/${row.id}/deprecate`)
  }
}

onMounted(loadData)
</script>
