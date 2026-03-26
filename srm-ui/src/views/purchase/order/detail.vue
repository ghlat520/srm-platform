<template>
  <div class="page-container">
    <PageHeader :title="`采购订单 ${order?.poNumber || ''}`">
      <el-button @click="$router.back()">返回</el-button>
      <el-button v-if="order?.status === 'draft'" v-permission="['po:edit']" type="primary" @click="$router.push(`/purchase/orders/${orderId}/edit`)">编辑</el-button>
      <el-button v-if="order?.status === 'draft'" v-permission="['po:create']" type="success" :loading="actionLoading" @click="handleSubmit">提交审批</el-button>
      <el-button v-if="order?.status === 'pending_approval'" v-permission="['po:approve']" type="success" :loading="actionLoading" @click="handleApprove">审批通过</el-button>
    </PageHeader>

    <el-skeleton v-if="loading" :rows="8" animated />

    <template v-else-if="order">
      <!-- Header info -->
      <el-card shadow="never" class="order-header-card">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="PO 编号"><span class="mono">{{ order.poNumber }}</span></el-descriptions-item>
          <el-descriptions-item label="状态"><StatusTag :value="order.status" /></el-descriptions-item>
          <el-descriptions-item label="采购类型">{{ order.orderType }}</el-descriptions-item>
          <el-descriptions-item label="供应商">{{ order.supplierName }}</el-descriptions-item>
          <el-descriptions-item label="预计交期">{{ formatDate(order.expectedDeliveryDate) }}</el-descriptions-item>
          <el-descriptions-item label="收货地址">{{ order.deliveryAddress }}</el-descriptions-item>
          <el-descriptions-item label="创建人">{{ order.createdBy }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDate(order.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="合计金额">
            <span class="mono total-highlight">{{ formatAmount(order.totalAmount) }}</span>
          </el-descriptions-item>
        </el-descriptions>
        <div v-if="order.remark" style="margin-top:12px;color:var(--color-text-secondary);font-size:13px">备注: {{ order.remark }}</div>
      </el-card>

      <!-- Order lines -->
      <el-card shadow="never" class="lines-card">
        <template #header><span>订单行项</span></template>
        <el-table :data="order.lines || []" border size="small">
          <el-table-column type="index" label="序号" width="60" />
          <el-table-column prop="materialCode" label="物料编码" width="140">
            <template #default="{ row }"><span class="mono">{{ row.materialCode }}</span></template>
          </el-table-column>
          <el-table-column prop="materialName" label="物料名称" width="180" />
          <el-table-column prop="specification" label="规格型号" width="140" />
          <el-table-column prop="quantity" label="数量" width="90" />
          <el-table-column prop="unit" label="单位" width="70" />
          <el-table-column prop="unitPrice" label="含税单价" width="130">
            <template #default="{ row }"><span class="mono">{{ formatAmount(row.unitPrice) }}</span></template>
          </el-table-column>
          <el-table-column prop="taxRate" label="税率" width="80">
            <template #default="{ row }">{{ ((row.taxRate || 0) * 100).toFixed(0) }}%</template>
          </el-table-column>
          <el-table-column prop="lineAmount" label="行金额" width="130">
            <template #default="{ row }"><span class="mono">{{ formatAmount(row.lineAmount) }}</span></template>
          </el-table-column>
          <el-table-column prop="receivedQuantity" label="已收货数量" width="110">
            <template #default="{ row }">{{ row.receivedQuantity || 0 }} / {{ row.quantity }}</template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- Approval flow -->
      <el-card shadow="never" class="approval-card">
        <template #header><span>审批流程</span></template>
        <ApprovalFlow :steps="order.approvalSteps || []" />
      </el-card>

      <!-- Change history -->
      <el-card v-if="order.changeHistory?.length" shadow="never">
        <template #header><span>变更记录</span></template>
        <el-timeline>
          <el-timeline-item
            v-for="h in order.changeHistory"
            :key="h.id"
            :timestamp="formatDate(h.createdAt)"
            placement="top"
          >
            <strong>{{ h.changedBy }}</strong>: {{ h.description }}
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'
import ApprovalFlow from '@/components/ApprovalFlow.vue'
import { getOrder, submitOrder, approveOrder } from '@/api/order'

const route = useRoute()
const orderId = route.params.id
const loading = ref(true)
const actionLoading = ref(false)
const order = ref(null)

const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD') : '-'
const formatAmount = (v) => v != null ? `¥${Number(v).toLocaleString('zh-CN', { minimumFractionDigits: 2 })}` : '-'

const loadOrder = async () => {
  loading.value = true
  try {
    const res = await getOrder(orderId)
    order.value = res.data
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  await ElMessageBox.confirm('确认提交该订单？', '提示', { type: 'info' })
  actionLoading.value = true
  try {
    await submitOrder(orderId)
    ElMessage.success('已提交审批')
    loadOrder()
  } finally {
    actionLoading.value = false
  }
}

const handleApprove = async () => {
  await ElMessageBox.confirm('确认审批通过？', '提示', { type: 'info' })
  actionLoading.value = true
  try {
    await approveOrder(orderId, { comment: '审批通过' })
    ElMessage.success('审批通过')
    loadOrder()
  } finally {
    actionLoading.value = false
  }
}

onMounted(loadOrder)
</script>

<style scoped>
.order-header-card, .lines-card, .approval-card { margin-bottom: var(--spacing-md); }
.total-highlight { font-size: 16px; font-weight: 700; color: var(--color-primary); }
</style>
