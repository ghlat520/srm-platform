<template>
  <div class="page-container">
    <PageHeader title="采购订单列表">
      <el-radio-group v-model="viewMode" size="small">
        <el-radio-button value="table">表格视图</el-radio-button>
        <el-radio-button value="kanban">看板视图</el-radio-button>
      </el-radio-group>
      <el-button v-permission="['po:create']" type="primary" :icon="Plus" @click="$router.push('/purchase/orders/create')">新建订单</el-button>
      <el-button v-permission="['po:export']" :icon="Download" @click="handleExport">导出</el-button>
    </PageHeader>

    <SearchForm v-model="query" @search="loadData" @reset="loadData">
      <el-form-item label="关键词">
        <el-input v-model="query.keyword" placeholder="PO 编号/供应商" clearable style="width:200px" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width:140px">
          <el-option label="草稿" value="draft" />
          <el-option label="待审批" value="pending_approval" />
          <el-option label="已审批" value="approved" />
          <el-option label="部分收货" value="partially_received" />
          <el-option label="已完成" value="fully_received" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
      </el-form-item>
      <el-form-item label="创建日期">
        <el-date-picker v-model="query.dateRange" type="daterange" range-separator="~" start-placeholder="开始" end-placeholder="结束" style="width:240px" />
      </el-form-item>
    </SearchForm>

    <!-- Table View -->
    <el-card v-if="viewMode === 'table'" shadow="never">
      <el-table
        v-loading="loading"
        :data="list"
        stripe
        border
        row-key="id"
        @selection-change="selectedRows = $event"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="poNumber" label="PO 编号" width="150" sortable>
          <template #default="{ row }">
            <el-link type="primary" class="mono" @click="$router.push(`/purchase/orders/${row.id}`)">{{ row.poNumber }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="supplierName" label="供应商" width="180" sortable />
        <el-table-column prop="totalAmount" label="订单金额" width="140" sortable>
          <template #default="{ row }">
            <span class="mono">{{ formatAmount(row.totalAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }"><StatusTag :value="row.status" /></template>
        </el-table-column>
        <el-table-column prop="lineCount" label="行项数" width="80" />
        <el-table-column prop="createdBy" label="创建人" width="100" />
        <el-table-column prop="createdAt" label="创建日期" width="120" sortable>
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column prop="expectedDeliveryDate" label="预计交期" width="120" sortable>
          <template #default="{ row }">
            <span :class="isOverdue(row.expectedDeliveryDate) ? 'overdue-date' : ''">{{ formatDate(row.expectedDeliveryDate) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/purchase/orders/${row.id}`)">查看</el-button>
            <el-button v-if="row.status === 'draft'" v-permission="['po:edit']" link @click="$router.push(`/purchase/orders/${row.id}/edit`)">编辑</el-button>
            <el-button v-if="row.status === 'draft'" v-permission="['po:create']" link type="success" @click="handleSubmitOrder(row)">提交</el-button>
            <el-dropdown>
              <el-button link>更多<el-icon><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-if="row.status === 'pending_approval'" v-permission="['po:approve']" @click="handleApprove(row)">审批通过</el-dropdown-item>
                  <el-dropdown-item v-if="['draft','pending_approval'].includes(row.status)" @click="handleCancel(row)">取消订单</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top:16px;justify-content:flex-end"
        @change="loadData"
      />
    </el-card>

    <!-- Kanban View -->
    <div v-else class="kanban-board">
      <div v-for="col in kanbanColumns" :key="col.status" class="kanban-col">
        <div class="kanban-col-header">
          <StatusTag :value="col.status" />
          <span class="kanban-count">{{ kanbanData[col.status]?.length || 0 }}</span>
        </div>
        <div class="kanban-cards">
          <el-card
            v-for="order in kanbanData[col.status]"
            :key="order.id"
            shadow="hover"
            class="kanban-card"
            @click="$router.push(`/purchase/orders/${order.id}`)"
          >
            <div class="card-po">{{ order.poNumber }}</div>
            <div class="card-supplier">{{ order.supplierName }}</div>
            <div class="card-amount mono">{{ formatAmount(order.totalAmount) }}</div>
            <div class="card-date">{{ formatDate(order.expectedDeliveryDate) }}</div>
          </el-card>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Download } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import PageHeader from '@/components/PageHeader.vue'
import SearchForm from '@/components/SearchForm.vue'
import StatusTag from '@/components/StatusTag.vue'
import { getOrders, submitOrder, approveOrder, cancelOrder, exportOrders } from '@/api/order'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const viewMode = ref('table')
const selectedRows = ref([])

const query = reactive({ keyword: '', status: '', dateRange: null, page: 1, size: 20 })

const kanbanColumns = [
  { status: 'draft' }, { status: 'pending_approval' }, { status: 'approved' },
  { status: 'partially_received' }, { status: 'fully_received' }
]

const kanbanData = computed(() => {
  const map = {}
  kanbanColumns.forEach(c => { map[c.status] = [] })
  list.value.forEach(o => {
    if (map[o.status]) map[o.status].push(o)
  })
  return map
})

const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD') : '-'
const formatAmount = (v) => v != null ? `¥${Number(v).toLocaleString('zh-CN', { minimumFractionDigits: 2 })}` : '-'
const isOverdue = (d) => d && dayjs(d).isBefore(dayjs(), 'day')

const loadData = async () => {
  loading.value = true
  try {
    const params = { ...query }
    if (query.dateRange?.length === 2) {
      params.startDate = dayjs(query.dateRange[0]).format('YYYY-MM-DD')
      params.endDate = dayjs(query.dateRange[1]).format('YYYY-MM-DD')
    }
    delete params.dateRange
    const res = await getOrders(params)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSubmitOrder = async (row) => {
  await ElMessageBox.confirm('确认提交该订单？', '提示', { type: 'info' })
  await submitOrder(row.id)
  ElMessage.success('已提交审批')
  loadData()
}

const handleApprove = async (row) => {
  await ElMessageBox.confirm('确认审批通过？', '提示', { type: 'info' })
  await approveOrder(row.id, { comment: '审批通过' })
  ElMessage.success('审批通过')
  loadData()
}

const handleCancel = async (row) => {
  const { value: reason } = await ElMessageBox.prompt('请输入取消原因', '取消订单', { inputPlaceholder: '取消原因...' })
  await cancelOrder(row.id, { reason })
  ElMessage.success('订单已取消')
  loadData()
}

const handleExport = async () => {
  const blob = await exportOrders(query)
  const url = URL.createObjectURL(new Blob([blob], { type: 'text/csv' }))
  const a = document.createElement('a')
  a.href = url
  a.download = '采购订单.csv'
  a.click()
  URL.revokeObjectURL(url)
}

onMounted(loadData)
</script>

<style scoped>
.kanban-board {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 16px;
}

.kanban-col {
  flex: 0 0 220px;
  background: var(--color-bg-light);
  border-radius: 6px;
  padding: 12px;
}

.kanban-col-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.kanban-count {
  background: var(--color-border);
  color: var(--color-text-secondary);
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
}

.kanban-cards { display: flex; flex-direction: column; gap: 8px; }

.kanban-card {
  cursor: pointer;
  transition: transform 0.15s;
}
.kanban-card:hover { transform: translateY(-2px); }

.card-po { font-size: 12px; font-weight: 600; font-family: var(--font-mono); color: var(--color-primary); }
.card-supplier { font-size: 13px; color: var(--color-text-primary); margin-top: 4px; }
.card-amount { font-size: 13px; font-weight: 600; margin-top: 4px; }
.card-date { font-size: 12px; color: var(--color-text-secondary); margin-top: 4px; }
</style>
