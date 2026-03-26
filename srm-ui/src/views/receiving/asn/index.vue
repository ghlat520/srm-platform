<template>
  <div class="page-container">
    <PageHeader title="送货通知 (ASN)">
      <el-button v-permission="['receiving:create']" type="primary" :icon="Plus" @click="openDialog()">新建 ASN</el-button>
    </PageHeader>

    <SearchForm v-model="query" @search="loadData" @reset="loadData">
      <el-form-item label="关键词">
        <el-input v-model="query.keyword" placeholder="ASN 编号/供应商" clearable style="width:220px" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width:130px">
          <el-option label="待确认" value="pending" />
          <el-option label="已确认" value="confirmed" />
          <el-option label="已收货" value="received" />
        </el-select>
      </el-form-item>
      <el-form-item label="送货日期">
        <el-date-picker v-model="query.dateRange" type="daterange" range-separator="~" start-placeholder="开始" end-placeholder="结束" style="width:240px" />
      </el-form-item>
    </SearchForm>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe border>
        <el-table-column prop="asnNo" label="ASN 编号" width="150">
          <template #default="{ row }"><span class="mono">{{ row.asnNo }}</span></template>
        </el-table-column>
        <el-table-column prop="poNumber" label="关联 PO" width="150">
          <template #default="{ row }">
            <el-link type="primary" @click="$router.push(`/purchase/orders/${row.orderId}`)">{{ row.poNumber }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="supplierName" label="供应商" width="180" />
        <el-table-column prop="expectedDate" label="预计到货" width="130">
          <template #default="{ row }">{{ formatDate(row.expectedDate) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="asnStatusType(row.status)" size="small">{{ asnStatusLabel(row.status) }}</el-tag>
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
    <el-drawer v-model="detailVisible" title="ASN 详情" size="500px" direction="rtl">
      <el-descriptions v-if="detailRow" :column="1" border>
        <el-descriptions-item label="ASN 编号">{{ detailRow.asnNo }}</el-descriptions-item>
        <el-descriptions-item label="关联 PO">{{ detailRow.poNumber || detailRow.purchaseOrderId }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detailRow.supplierName || detailRow.supplierId }}</el-descriptions-item>
        <el-descriptions-item label="预计到货">{{ formatDate(detailRow.expectedDate) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="asnStatusType(detailRow.status)" size="small">{{ asnStatusLabel(detailRow.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="运单号">{{ detailRow.trackingNumber || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detailRow.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(detailRow.createdAt) }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>

    <!-- Create ASN Dialog -->
    <el-dialog v-model="dialogVisible" title="新建送货通知" width="560px">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="110px">
        <el-form-item label="关联采购订单" prop="orderId">
          <el-input v-model="formData.poNumber" placeholder="输入 PO 编号" @blur="fetchOrder" />
        </el-form-item>
        <el-form-item label="预计到货日期" prop="expectedDate">
          <el-date-picker v-model="formData.expectedDate" style="width:100%" />
        </el-form-item>
        <el-form-item label="运单号">
          <el-input v-model="formData.trackingNumber" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleCreate">创建</el-button>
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
import { getASNList, createASN, confirmASN } from '@/api/receiving'

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref()

const query = reactive({ keyword: '', status: '', dateRange: null, page: 1, size: 20 })
const formData = reactive({ orderId: null, poNumber: '', expectedDate: null, trackingNumber: '', remark: '' })

const formRules = {
  orderId: [{ required: true, message: '请输入有效的 PO 编号' }],
  expectedDate: [{ required: true, message: '请选择预计到货日期' }]
}

const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD') : '-'
const asnStatusType = (s) => ({ pending: 'warning', confirmed: 'primary', received: 'success' }[s] || '')
const asnStatusLabel = (s) => ({ pending: '待确认', confirmed: '已确认', received: '已收货' }[s] || s)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getASNList(query)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const openDialog = () => {
  Object.assign(formData, { orderId: null, poNumber: '', expectedDate: null, trackingNumber: '', remark: '' })
  dialogVisible.value = true
}

const fetchOrder = async () => {
  if (!formData.poNumber) return
  try {
    const res = await import('@/api/order').then(m => m.getOrders({ poNumber: formData.poNumber, size: 1 }))
    const o = res.data?.records?.[0]
    if (o) { formData.orderId = o.id }
    else { ElMessage.warning('未找到对应订单') }
  } catch { /* ignore */ }
}

const handleCreate = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await createASN(formData)
    ElMessage.success('ASN 创建成功')
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleConfirm = async (row) => {
  await ElMessageBox.confirm(`确认 ASN ${row.asnNo}？`, '确认操作', { type: 'info' })
  await confirmASN(row.id, {})
  ElMessage.success('已确认')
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
