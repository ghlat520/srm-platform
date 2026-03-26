<template>
  <div class="page-container">
    <PageHeader title="供应商注册审核" />

    <SearchForm v-model="query" @search="loadData" @reset="loadData">
      <el-form-item label="审核状态">
        <el-select v-model="query.reviewStatus" placeholder="全部" clearable style="width:140px">
          <el-option label="待审核" value="under_review" />
          <el-option label="已通过" value="approved" />
          <el-option label="已驳回" value="rejected" />
        </el-select>
      </el-form-item>
      <el-form-item label="关键词">
        <el-input v-model="query.keyword" placeholder="公司名称" clearable style="width:200px" />
      </el-form-item>
    </SearchForm>

    <el-card shadow="never">
      <el-table
        v-loading="loading"
        :data="list"
        stripe
        border
        @row-click="openReviewDrawer"
        row-style="cursor:pointer"
      >
        <el-table-column prop="supplierCode" label="供应商编码" width="130" />
        <el-table-column prop="companyName" label="公司名称" />
        <el-table-column prop="creditCode" label="统一信用代码" width="200">
          <template #default="{ row }"><span class="mono">{{ row.creditCode }}</span></template>
        </el-table-column>
        <el-table-column prop="businessCategory" label="业务分类" width="120" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }"><StatusTag :value="row.status" /></template>
        </el-table-column>
        <el-table-column prop="createdAt" label="提交时间" width="140">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click.stop="openReviewDrawer(row)">审核</el-button>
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

    <!-- Review Drawer -->
    <el-drawer v-model="drawerVisible" title="审核详情" size="600px" direction="rtl">
      <template v-if="current">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="公司名称" :span="2">{{ current.companyName }}</el-descriptions-item>
          <el-descriptions-item label="统一信用代码">{{ current.creditCode }}</el-descriptions-item>
          <el-descriptions-item label="业务分类">{{ current.businessCategory }}</el-descriptions-item>
          <el-descriptions-item label="联系人">{{ current.contactName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ current.contactPhone }}</el-descriptions-item>
        </el-descriptions>

        <el-divider />
        <ApprovalFlow :steps="current.approvalSteps || []" />

        <el-divider />
        <h4>资质文件</h4>
        <div class="file-list">
          <el-link
            v-for="(f, i) in (current.attachments || [])"
            :key="i"
            type="primary"
            :href="f.url"
            target="_blank"
            style="margin-right:12px"
          >
            <el-icon><Document /></el-icon> {{ f.name }}
          </el-link>
        </div>

        <el-divider />
        <el-form label-width="80px">
          <el-form-item label="审核意见">
            <el-input v-model="reviewComment" type="textarea" :rows="4" placeholder="请输入审核意见..." />
          </el-form-item>
        </el-form>

        <div class="review-actions">
          <el-button
            v-permission="['supplier:approve']"
            type="success"
            :icon="Check"
            :loading="actionLoading"
            @click="handleApprove"
          >通过</el-button>
          <el-button
            v-permission="['supplier:approve']"
            type="danger"
            :icon="Close"
            :loading="actionLoading"
            @click="handleReject"
          >驳回</el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Check, Close } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import PageHeader from '@/components/PageHeader.vue'
import SearchForm from '@/components/SearchForm.vue'
import StatusTag from '@/components/StatusTag.vue'
import ApprovalFlow from '@/components/ApprovalFlow.vue'
import { getSuppliers, approveSupplier, rejectSupplier } from '@/api/supplier'

const loading = ref(false)
const actionLoading = ref(false)
const list = ref([])
const total = ref(0)
const drawerVisible = ref(false)
const current = ref(null)
const reviewComment = ref('')

const query = reactive({ reviewStatus: 'under_review', keyword: '', page: 1, size: 20 })

const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '-'

const loadData = async () => {
  loading.value = true
  try {
    const res = await getSuppliers({ ...query, status: query.reviewStatus })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const openReviewDrawer = (row) => {
  current.value = row
  reviewComment.value = ''
  drawerVisible.value = true
}

const handleApprove = async () => {
  actionLoading.value = true
  try {
    await approveSupplier(current.value.id, { comment: reviewComment.value })
    ElMessage.success('审核通过')
    drawerVisible.value = false
    loadData()
  } finally {
    actionLoading.value = false
  }
}

const handleReject = async () => {
  if (!reviewComment.value.trim()) {
    ElMessage.warning('驳回时请填写审核意见')
    return
  }
  actionLoading.value = true
  try {
    await rejectSupplier(current.value.id, { comment: reviewComment.value })
    ElMessage.success('已驳回')
    drawerVisible.value = false
    loadData()
  } finally {
    actionLoading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.file-list { display: flex; flex-wrap: wrap; gap: 8px; margin: 8px 0; }

.review-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border);
}
</style>
