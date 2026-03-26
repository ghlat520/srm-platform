<template>
  <div class="page-container">
    <PageHeader title="退货管理">
      <el-button v-permission="['receiving:create']" type="primary" :icon="Plus" @click="openDialog()">发起退货</el-button>
    </PageHeader>

    <SearchForm v-model="query" @search="loadData" @reset="loadData">
      <el-form-item label="关键词">
        <el-input v-model="query.keyword" placeholder="退货单号/供应商" clearable style="width:220px" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width:130px">
          <el-option label="待审批" value="pending" />
          <el-option label="已审批" value="approved" />
          <el-option label="已发货" value="shipped" />
          <el-option label="已完成" value="completed" />
          <el-option label="已拒绝" value="rejected" />
        </el-select>
      </el-form-item>
    </SearchForm>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe border>
        <el-table-column prop="id" label="退货ID" width="160">
          <template #default="{ row }"><span class="mono">{{ row.id }}</span></template>
        </el-table-column>
        <el-table-column prop="supplierId" label="供应商ID" width="120" />
        <el-table-column prop="inspectionId" label="质检ID" width="120" />
        <el-table-column prop="reason" label="退货原因" show-overflow-tooltip />
        <el-table-column prop="qty" label="退货数量" width="100" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="140">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'pending'" v-permission="['receiving:create']" link type="success" @click="handleConfirm(row)">确认</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top:16px;justify-content:flex-end"
        @current-change="loadData"
      />
    </el-card>

    <!-- Detail Drawer -->
    <el-drawer v-model="detailVisible" title="退货详情" size="500px" direction="rtl">
      <el-descriptions v-if="detailRow" :column="1" border>
        <el-descriptions-item label="退货ID">{{ detailRow.id }}</el-descriptions-item>
        <el-descriptions-item label="供应商ID">{{ detailRow.supplierId }}</el-descriptions-item>
        <el-descriptions-item label="质检ID">{{ detailRow.inspectionId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="退货原因">{{ detailRow.reason }}</el-descriptions-item>
        <el-descriptions-item label="退货数量">{{ detailRow.qty }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(detailRow.status)" size="small">{{ statusLabel(detailRow.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(detailRow.createdAt) }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>

    <!-- Create Return Dialog -->
    <el-dialog v-model="dialogVisible" title="发起退货" width="560px">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="供应商ID" prop="supplierId">
          <el-input-number v-model="formData.supplierId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="质检ID" prop="inspectionId">
          <el-input-number v-model="formData.inspectionId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="退货原因" prop="reason">
          <el-input v-model="formData.reason" type="textarea" :rows="2" placeholder="退货原因" />
        </el-form-item>
        <el-form-item label="退货数量" prop="qty">
          <el-input-number v-model="formData.qty" :min="1" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleCreate">提交</el-button>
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
import { getReturns, createReturn, confirmReturn } from '@/api/receiving'

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref()

const query = reactive({ keyword: '', status: '', page: 1, size: 20 })
const formData = reactive({ supplierId: null, inspectionId: null, reason: '', qty: 1 })

const formRules = {
  supplierId: [{ required: true, message: '请输入供应商ID' }],
  reason: [{ required: true, message: '请输入退货原因' }],
  qty: [{ required: true, message: '请输入退货数量' }]
}

const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '-'
const statusType = (s) => ({ pending: 'warning', approved: 'primary', shipped: '', completed: 'success', rejected: 'danger' }[s] || '')
const statusLabel = (s) => ({ pending: '待审批', approved: '已审批', shipped: '已发货', completed: '已完成', rejected: '已拒绝' }[s] || s)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getReturns(query)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const openDialog = () => {
  Object.assign(formData, { supplierId: null, inspectionId: null, reason: '', qty: 1 })
  dialogVisible.value = true
}

const handleCreate = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await createReturn(formData)
    ElMessage.success('退货申请已提交')
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleConfirm = async (row) => {
  await ElMessageBox.confirm(`确认审批退货单 ${row.id}？`, '确认操作', { type: 'warning' })
  await confirmReturn(row.id, {})
  ElMessage.success('退货已确认')
  loadData()
}

const detailVisible = ref(false)
const detailRow = ref(null)
const openDetail = (row) => {
  detailRow.value = row
  detailVisible.value = true
}

onMounted(loadData)
</script>
