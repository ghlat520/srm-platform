<template>
  <div class="page-container">
    <PageHeader title="需求提报">
      <el-button type="primary" :icon="Plus" @click="openDialog()">新建需求</el-button>
    </PageHeader>

    <SearchForm v-model="query" @search="loadData" @reset="loadData">
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width:130px">
          <el-option label="草稿" value="draft" />
          <el-option label="已提交" value="submitted" />
          <el-option label="已审批" value="approved" />
          <el-option label="已转单" value="converted" />
        </el-select>
      </el-form-item>
      <el-form-item label="关键词">
        <el-input v-model="query.keyword" placeholder="申请人/物料" clearable style="width:180px" />
      </el-form-item>
    </SearchForm>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe border>
        <el-table-column prop="id" label="需求编号" width="180">
          <template #default="{ row }"><span class="mono">{{ row.id }}</span></template>
        </el-table-column>
        <el-table-column prop="requester" label="申请人" width="100" />
        <el-table-column prop="materialId" label="物料ID" width="120" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="expectedDeliveryDate" label="期望交期" width="130" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }"><StatusTag :value="row.status" /></template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="140">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'draft'" link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button v-if="row.status === 'draft'" link type="success" @click="handleSubmit(row)">提交</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @change="loadData"
      />
    </el-card>

    <!-- Create/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="editMode ? '编辑需求' : '新建需求'" width="600px">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="需求部门" prop="deptId">
          <el-select v-model="formData.deptId" placeholder="选择部门" style="width:100%">
            <el-option v-for="d in deptOptions" :key="d.id" :label="d.deptName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="物料ID" prop="materialId">
          <el-input-number v-model="formData.materialId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="formData.quantity" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="期望交期" prop="expectedDeliveryDate">
          <el-date-picker v-model="formData.expectedDeliveryDate" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="申请人" prop="requester">
          <el-input v-model="formData.requester" placeholder="申请人姓名" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button plain @click="handleSave('draft')">保存草稿</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSave('submitted')">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import PageHeader from '@/components/PageHeader.vue'
import SearchForm from '@/components/SearchForm.vue'
import StatusTag from '@/components/StatusTag.vue'
import { getRequisitions, createRequisition } from '@/api/order'
import request from '@/api/request'

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const editMode = ref(false)
const formRef = ref()
const deptOptions = ref([])

const query = reactive({ status: '', keyword: '', page: 1, size: 20 })
const formData = reactive({ deptId: null, materialId: null, quantity: 1, expectedDeliveryDate: null, requester: '' })

const formRules = {
  materialId: [{ required: true, message: '请输入物料ID' }],
  quantity: [{ required: true, message: '请输入数量' }],
  requester: [{ required: true, message: '请输入申请人' }]
}

const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD') : '-'

const loadData = async () => {
  loading.value = true
  try {
    const res = await getRequisitions(query)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const openDialog = (row = null) => {
  editMode.value = !!row
  if (row) {
    Object.assign(formData, { deptId: row.deptId, materialId: row.materialId, quantity: row.quantity, expectedDeliveryDate: row.expectedDeliveryDate, requester: row.requester })
  } else {
    Object.assign(formData, { deptId: null, materialId: null, quantity: 1, expectedDeliveryDate: null, requester: '' })
  }
  dialogVisible.value = true
}

const handleSave = async (status) => {
  if (status === 'submitted') {
    const valid = await formRef.value?.validate().catch(() => false)
    if (!valid) return
  }
  submitting.value = true
  try {
    await createRequisition({ ...formData, status })
    ElMessage.success(status === 'draft' ? '草稿已保存' : '提交成功')
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleSubmit = async (row) => {
  await ElMessageBox.confirm('确认提交此需求？', '提示')
  await request.post(`/v1/purchase-requisitions/${row.id}/submit`)
  ElMessage.success('提交成功')
  loadData()
}

onMounted(async () => {
  const res = await request.get('/v1/sys/depts/tree')
  deptOptions.value = res.data || []
  loadData()
})
</script>
