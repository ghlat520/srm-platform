<template>
  <div class="page-container">
    <PageHeader title="供应商列表">
      <el-button v-permission="['supplier:create']" type="primary" :icon="Plus" @click="$router.push('/supplier/create')">新增供应商</el-button>
      <el-button v-permission="['supplier:export']" :icon="Download" @click="handleExport">导出 Excel</el-button>
    </PageHeader>

    <SearchForm v-model="query" @search="loadData" @reset="loadData">
      <el-form-item label="关键词">
        <el-input v-model="query.keyword" placeholder="公司名称/编码/信用代码" clearable style="width:220px" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="query.categoryId" placeholder="全部" clearable style="width:130px">
          <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="注册日期">
        <el-date-picker v-model="query.dateRange" type="daterange" range-separator="~" start-placeholder="开始" end-placeholder="结束" style="width:240px" />
      </el-form-item>
    </SearchForm>

    <!-- Status Tabs -->
    <el-card shadow="never">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="活跃" name="active" />
        <el-tab-pane label="审核中" name="under_review" />
        <el-tab-pane label="已暂停" name="suspended" />
        <el-tab-pane label="黑名单" name="blacklisted" />
      </el-tabs>

      <el-table
        v-loading="loading"
        :data="list"
        stripe
        border
        row-key="id"
        @selection-change="selectedRows = $event"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="supplierCode" label="供应商编码" width="130" sortable>
          <template #default="{ row }">
            <el-link type="primary" @click="$router.push(`/supplier/${row.id}/edit`)">{{ row.supplierCode }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="companyName" label="公司名称" width="200" sortable show-overflow-tooltip />
        <el-table-column prop="creditCode" label="统一信用代码" width="190">
          <template #default="{ row }"><span class="mono">{{ row.creditCode }}</span></template>
        </el-table-column>
        <el-table-column prop="businessCategory" label="业务分类" width="120">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.businessCategory }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <StatusTag :value="row.status" />
          </template>
        </el-table-column>
        <el-table-column prop="contactName" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="evaluationScore" label="评估得分" width="110" sortable>
          <template #default="{ row }">
            <span :class="scoreClass(row.evaluationScore)">{{ row.evaluationScore ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册日期" width="120" sortable>
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/supplier/${row.id}/edit`)">查看</el-button>
            <el-button v-permission="['supplier:edit']" link @click="$router.push(`/supplier/${row.id}/edit`)">编辑</el-button>
            <el-dropdown v-permission="['supplier:approve']">
              <el-button link>更多<el-icon><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="changeStatus(row, 'under_review')">提交审核</el-dropdown-item>
                  <el-dropdown-item @click="changeStatus(row, 'active')">审核通过</el-dropdown-item>
                  <el-dropdown-item @click="changeStatus(row, 'suspended')">暂停</el-dropdown-item>
                  <el-dropdown-item divided @click="handleBlacklist(row)">加入黑名单</el-dropdown-item>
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
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top:16px;justify-content:flex-end"
        @change="loadData"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Download } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import PageHeader from '@/components/PageHeader.vue'
import SearchForm from '@/components/SearchForm.vue'
import StatusTag from '@/components/StatusTag.vue'
import { getSuppliers, blacklistSupplier, exportSuppliers, getSupplierCategories } from '@/api/supplier'
import request from '@/api/request'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const selectedRows = ref([])
const activeTab = ref('')
const categories = ref([])

const query = reactive({ keyword: '', status: '', categoryId: null, dateRange: null, page: 1, size: 20 })

const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD') : '-'
const scoreClass = (s) => s >= 80 ? 'score-high' : s >= 60 ? 'score-mid' : s != null ? 'score-low' : ''

const loadData = async () => {
  loading.value = true
  try {
    const params = { ...query }
    if (query.dateRange?.length === 2) {
      params.startDate = dayjs(query.dateRange[0]).format('YYYY-MM-DD')
      params.endDate = dayjs(query.dateRange[1]).format('YYYY-MM-DD')
    }
    delete params.dateRange
    const res = await getSuppliers(params)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleTabChange = (tab) => {
  query.status = tab
  query.page = 1
  loadData()
}

const changeStatus = async (row, status) => {
  await ElMessageBox.confirm(`确认将供应商状态变更为 "${status}"？`, '确认操作', { type: 'warning' })
  await request.post(`/v1/suppliers/${row.id}/status`, null, { params: { targetStatus: status } })
  ElMessage.success('状态更新成功')
  loadData()
}

const handleBlacklist = async (row) => {
  const { value: reason } = await ElMessageBox.prompt('请输入拉黑原因', '加入黑名单', {
    inputType: 'textarea',
    inputPlaceholder: '请说明原因...'
  })
  await blacklistSupplier(row.id, { reason })
  ElMessage.success('已加入黑名单')
  loadData()
}

const handleExport = async () => {
  const blob = await exportSuppliers(query)
  const url = URL.createObjectURL(new Blob([blob], { type: 'text/csv' }))
  const a = document.createElement('a')
  a.href = url
  a.download = '供应商列表.csv'
  a.click()
  URL.revokeObjectURL(url)
}

onMounted(async () => {
  loadData()
  const res = await getSupplierCategories()
  categories.value = res.data || []
})
</script>
