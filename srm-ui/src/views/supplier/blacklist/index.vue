<template>
  <div class="page-container">
    <PageHeader title="黑名单管理" />

    <SearchForm v-model="query" @search="loadData" @reset="loadData">
      <el-form-item label="关键词">
        <el-input v-model="query.keyword" placeholder="公司名称/编码" clearable style="width:220px" />
      </el-form-item>
      <el-form-item label="拉黑日期">
        <el-date-picker v-model="query.dateRange" type="daterange" range-separator="~" start-placeholder="开始" end-placeholder="结束" style="width:240px" />
      </el-form-item>
    </SearchForm>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe border>
        <el-table-column prop="supplierId" label="供应商ID" width="130" />
        <el-table-column prop="reason" label="拉黑原因">
          <template #default="{ row }">
            <el-tooltip :content="row.reason" placement="top">
              <span class="text-truncate">{{ row.reason }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="blacklistDate" label="拉黑日期" width="140">
          <template #default="{ row }">{{ formatDate(row.blacklistDate) }}</template>
        </el-table-column>
        <el-table-column prop="operator" label="操作人" width="100" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button
              v-permission="['supplier:approve']"
              type="warning"
              size="small"
              @click="handleUnblacklist(row)"
            >解除黑名单</el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import PageHeader from '@/components/PageHeader.vue'
import SearchForm from '@/components/SearchForm.vue'
import { getBlacklist, removeFromBlacklist } from '@/api/supplier'

const loading = ref(false)
const list = ref([])
const total = ref(0)

const query = reactive({ keyword: '', dateRange: null, page: 1, size: 20 })

const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD') : '-'

const loadData = async () => {
  loading.value = true
  try {
    const res = await getBlacklist(query)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleUnblacklist = async (row) => {
  await ElMessageBox.confirm(
    `确认解除供应商 ${row.supplierId} 的黑名单状态？`,
    '二次确认',
    { type: 'warning', confirmButtonText: '确认解除', confirmButtonClass: 'el-button--warning' }
  )
  await removeFromBlacklist(row.supplierId)
  ElMessage.success('已解除黑名单')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.text-truncate {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
