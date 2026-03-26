<template>
  <div class="page-container">
    <PageHeader title="收货确认" />

    <SearchForm v-model="query" @search="loadData" @reset="loadData">
      <el-form-item label="关键词">
        <el-input v-model="query.keyword" placeholder="收货单号/PO 编号" clearable style="width:220px" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width:130px">
          <el-option label="待检验" value="pending_inspection" />
          <el-option label="已接收" value="accepted" />
          <el-option label="已拒绝" value="rejected" />
        </el-select>
      </el-form-item>
      <el-form-item label="收货日期">
        <el-date-picker v-model="query.dateRange" type="daterange" range-separator="~" start-placeholder="开始" end-placeholder="结束" style="width:240px" />
      </el-form-item>
    </SearchForm>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe border @row-click="openDetail">
        <el-table-column prop="id" label="收货ID" width="150">
          <template #default="{ row }"><span class="mono">{{ row.id }}</span></template>
        </el-table-column>
        <el-table-column prop="purchaseOrderId" label="采购订单ID" width="150">
          <template #default="{ row }"><span class="mono">{{ row.purchaseOrderId }}</span></template>
        </el-table-column>
        <el-table-column prop="materialId" label="物料ID" width="120" />
        <el-table-column prop="receivedQuantity" label="收货数量" width="110" />
        <el-table-column prop="receivingDate" label="到货日期" width="130">
          <template #default="{ row }">{{ formatDate(row.receivingDate) }}</template>
        </el-table-column>
        <el-table-column prop="warehouseLocation" label="仓库位置" width="120" />
        <el-table-column prop="batchNumber" label="批次号" width="120" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click.stop="openDetail(row)">详情</el-button>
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
    <el-drawer v-model="detailVisible" title="收货详情" size="500px" direction="rtl">
      <el-descriptions v-if="detailRow" :column="1" border>
        <el-descriptions-item label="收货ID">{{ detailRow.id }}</el-descriptions-item>
        <el-descriptions-item label="采购订单ID">{{ detailRow.purchaseOrderId }}</el-descriptions-item>
        <el-descriptions-item label="物料ID">{{ detailRow.materialId }}</el-descriptions-item>
        <el-descriptions-item label="收货数量">{{ detailRow.receivedQuantity }}</el-descriptions-item>
        <el-descriptions-item label="到货日期">{{ formatDate(detailRow.receivingDate) }}</el-descriptions-item>
        <el-descriptions-item label="仓库位置">{{ detailRow.warehouseLocation || '-' }}</el-descriptions-item>
        <el-descriptions-item label="批次号">{{ detailRow.batchNumber || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(detailRow.status)" size="small">{{ statusLabel(detailRow.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="备注">{{ detailRow.remarks || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(detailRow.createdAt) }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import dayjs from 'dayjs'
import PageHeader from '@/components/PageHeader.vue'
import SearchForm from '@/components/SearchForm.vue'
import { getReceipts } from '@/api/receiving'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detailRow = ref(null)

const query = reactive({ keyword: '', status: '', dateRange: null, page: 1, size: 20 })

const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD') : '-'
const statusType = (s) => ({ pending_inspection: 'warning', accepted: 'success', rejected: 'danger' }[s] || '')
const statusLabel = (s) => ({ pending_inspection: '待检验', accepted: '已接收', rejected: '已拒绝' }[s] || s)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getReceipts(query)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const openDetail = (row) => {
  detailRow.value = row
  detailVisible.value = true
}

onMounted(loadData)
</script>
