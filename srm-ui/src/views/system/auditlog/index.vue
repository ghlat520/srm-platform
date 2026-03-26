<template>
  <div class="page-container">
    <PageHeader title="操作日志">
      <el-button :icon="Download" @click="handleExport">导出</el-button>
    </PageHeader>

    <SearchForm v-model="query" @search="loadData" @reset="loadData">
      <el-form-item label="操作类型">
        <el-select v-model="query.actionType" placeholder="全部" clearable style="width:130px">
          <el-option label="创建" value="CREATE" />
          <el-option label="更新" value="UPDATE" />
          <el-option label="删除" value="DELETE" />
          <el-option label="查询" value="QUERY" />
        </el-select>
      </el-form-item>
      <el-form-item label="操作人">
        <el-input v-model="query.username" clearable style="width:140px" />
      </el-form-item>
      <el-form-item label="时间范围">
        <el-date-picker
          v-model="query.dateRange"
          type="daterange"
          range-separator="~"
          start-placeholder="开始"
          end-placeholder="结束"
          style="width:240px"
        />
      </el-form-item>
    </SearchForm>

    <el-card shadow="never">
      <el-table
        v-loading="loading"
        :data="list"
        stripe
        border
        @row-click="handleRowClick"
        row-style="cursor:pointer"
      >
        <el-table-column prop="operatedAt" label="操作时间" width="180" sortable>
          <template #default="{ row }">{{ formatDateTime(row.operatedAt) }}</template>
        </el-table-column>
        <el-table-column prop="operatorId" label="操作人ID" width="100" />
        <el-table-column prop="operatorIp" label="IP 地址" width="140">
          <template #default="{ row }"><span class="mono">{{ row.operatorIp }}</span></template>
        </el-table-column>
        <el-table-column prop="actionType" label="操作类型" width="100">
          <template #default="{ row }">
            <el-tag :type="actionTagType(row.actionType)" size="small">{{ row.actionType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="entityType" label="实体类型" width="130" />
        <el-table-column prop="entityId" label="实体 ID" width="90" />
        <el-table-column prop="description" label="操作描述" show-overflow-tooltip />
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top:16px;justify-content:flex-end"
        @change="loadData"
      />
    </el-card>

    <!-- Detail Drawer -->
    <el-drawer v-model="drawerVisible" title="操作详情" size="480px" direction="rtl">
      <template v-if="currentLog">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="操作时间">{{ formatDateTime(currentLog.operatedAt) }}</el-descriptions-item>
          <el-descriptions-item label="操作人ID">{{ currentLog.operatorId }}</el-descriptions-item>
          <el-descriptions-item label="IP 地址"><span class="mono">{{ currentLog.operatorIp }}</span></el-descriptions-item>
          <el-descriptions-item label="操作类型">
            <el-tag :type="actionTagType(currentLog.actionType)" size="small">{{ currentLog.actionType }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="实体类型">{{ currentLog.entityType }}</el-descriptions-item>
          <el-descriptions-item label="操作描述">{{ currentLog.description }}</el-descriptions-item>
        </el-descriptions>

        <el-divider>变更内容</el-divider>
        <div class="diff-view">
          <el-row :gutter="8">
            <el-col :span="12">
              <div class="diff-panel before">
                <div class="diff-panel-title">变更前</div>
                <pre>{{ formatJson(currentLog.beforeJson) }}</pre>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="diff-panel after">
                <div class="diff-panel-title">变更后</div>
                <pre>{{ formatJson(currentLog.afterJson) }}</pre>
              </div>
            </el-col>
          </el-row>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Download } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import PageHeader from '@/components/PageHeader.vue'
import SearchForm from '@/components/SearchForm.vue'
import request from '@/api/request'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const drawerVisible = ref(false)
const currentLog = ref(null)

const query = reactive({ actionType: '', username: '', dateRange: null, page: 1, size: 20 })

const formatDateTime = (d) => d ? dayjs(d).format('YYYY-MM-DD HH:mm:ss') : '-'

const actionTagType = (t) => ({ CREATE: 'success', UPDATE: 'warning', DELETE: 'danger', QUERY: 'info' }[t] || '')

const formatJson = (jsonStr) => {
  if (!jsonStr) return '-'
  try {
    return JSON.stringify(JSON.parse(jsonStr), null, 2)
  } catch {
    return jsonStr
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const params = { ...query }
    if (query.dateRange?.length === 2) {
      params.startDate = dayjs(query.dateRange[0]).format('YYYY-MM-DD')
      params.endDate = dayjs(query.dateRange[1]).format('YYYY-MM-DD')
    }
    delete params.dateRange
    const res = await request.get('/v1/sys/audit-log', { params })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleRowClick = (row) => {
  currentLog.value = row
  drawerVisible.value = true
}

const handleExport = async () => {
  const blob = await request.get('/v1/sys/audit-log/export', { params: query, responseType: 'blob' })
  const url = URL.createObjectURL(new Blob([blob], { type: 'text/csv' }))
  const a = document.createElement('a')
  a.href = url
  a.download = '操作日志.csv'
  a.click()
  URL.revokeObjectURL(url)
}

onMounted(loadData)
</script>

<style scoped>
.diff-view { margin-top: 8px; }

.diff-panel {
  border-radius: 4px;
  overflow: hidden;
}

.diff-panel-title {
  padding: 6px 12px;
  font-size: 12px;
  font-weight: 600;
}

.diff-panel.before .diff-panel-title { background: #fef0f0; color: #f56c6c; }
.diff-panel.after .diff-panel-title { background: #f0f9eb; color: #67c23a; }

.diff-panel pre {
  margin: 0;
  padding: 12px;
  font-size: 12px;
  font-family: var(--font-mono);
  background: #fafafa;
  overflow: auto;
  max-height: 400px;
}
</style>
