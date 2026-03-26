<template>
  <div class="page-container">
    <PageHeader title="质检记录">
      <el-button v-permission="['inspection:create']" type="primary" :icon="Plus" @click="openCreateDialog">新建质检</el-button>
    </PageHeader>

    <SearchForm v-model="query" @search="loadData" @reset="loadData">
      <el-form-item label="关键词">
        <el-input v-model="query.keyword" placeholder="质检单号/物料" clearable style="width:200px" />
      </el-form-item>
      <el-form-item label="结果">
        <el-select v-model="query.result" placeholder="全部" clearable style="width:120px">
          <el-option label="合格" value="pass" />
          <el-option label="不合格" value="fail" />
          <el-option label="有条件接收" value="conditional_accept" />
        </el-select>
      </el-form-item>
      <el-form-item label="检验日期">
        <el-date-picker v-model="query.dateRange" type="daterange" range-separator="~" start-placeholder="开始" end-placeholder="结束" style="width:240px" />
      </el-form-item>
    </SearchForm>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe border @row-click="openDetailDrawer">
        <el-table-column prop="id" label="质检ID" width="160">
          <template #default="{ row }"><span class="mono">{{ row.id }}</span></template>
        </el-table-column>
        <el-table-column prop="goodsReceivingId" label="收货ID" width="120" />
        <el-table-column prop="materialId" label="物料ID" width="120" />
        <el-table-column prop="supplierId" label="供应商ID" width="120" />
        <el-table-column prop="result" label="检验结果" width="110">
          <template #default="{ row }">
            <el-tag :type="resultType(row.result)" size="small">{{ resultLabel(row.result) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="defectLevel" label="缺陷等级" width="100" />
        <el-table-column prop="disposition" label="处置方式" width="120" />
        <el-table-column prop="inspectorId" label="检验人" width="100" />
        <el-table-column prop="inspectionDate" label="检验时间" width="140">
          <template #default="{ row }">{{ formatDate(row.inspectionDate) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click.stop="openDetailDrawer(row)">查看</el-button>
            <el-button v-if="!row.result" v-permission="['inspection:edit']" link @click.stop="openEditDialog(row)">录入</el-button>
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

    <!-- Inspection Record Dialog -->
    <el-dialog v-model="editDialogVisible" :title="current?.id ? '录入质检结果' : '新建质检'" width="640px">
      <el-form ref="formRef" :model="formData" label-width="110px">
        <el-form-item label="检验模板">
          <el-select v-model="formData.templateId" placeholder="选择检验模板" style="width:100%" @change="loadTemplate">
            <el-option v-for="t in templates" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>

        <!-- Inspection items from template -->
        <div v-if="inspectionItems.length" class="inspection-items">
          <el-table :data="inspectionItems" border size="small">
            <el-table-column prop="itemName" label="检验项目" width="160" />
            <el-table-column prop="standard" label="检验标准" />
            <el-table-column label="结果" width="120">
              <template #default="{ row }">
                <el-select v-model="row.result" size="small">
                  <el-option label="合格" value="pass" />
                  <el-option label="不合格" value="fail" />
                  <el-option label="不适用" value="na" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="实测值" width="120">
              <template #default="{ row }">
                <el-input v-model="row.measuredValue" size="small" />
              </template>
            </el-table-column>
          </el-table>
        </div>

        <el-form-item label="总体结论" style="margin-top:12px">
          <el-radio-group v-model="formData.result">
            <el-radio-button value="pass">合格</el-radio-button>
            <el-radio-button value="fail">不合格</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remarks" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
    <!-- Detail Drawer -->
    <el-drawer v-model="detailDrawerVisible" title="质检详情" size="520px" direction="rtl">
      <el-descriptions v-if="detailRow" :column="1" border>
        <el-descriptions-item label="质检ID">{{ detailRow.id }}</el-descriptions-item>
        <el-descriptions-item label="收货ID">{{ detailRow.goodsReceivingId }}</el-descriptions-item>
        <el-descriptions-item label="物料ID">{{ detailRow.materialId }}</el-descriptions-item>
        <el-descriptions-item label="供应商ID">{{ detailRow.supplierId }}</el-descriptions-item>
        <el-descriptions-item label="检验结果">
          <el-tag :type="resultType(detailRow.result)" size="small">{{ resultLabel(detailRow.result) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="缺陷等级">{{ detailRow.defectLevel || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处置方式">{{ detailRow.disposition || '-' }}</el-descriptions-item>
        <el-descriptions-item label="检验人">{{ detailRow.inspectorId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="检验时间">{{ formatDate(detailRow.inspectionDate) }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detailRow.remarks || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(detailRow.createdAt) }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import PageHeader from '@/components/PageHeader.vue'
import SearchForm from '@/components/SearchForm.vue'
import { getInspections, submitInspection, getTemplates, getTemplate } from '@/api/receiving'

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)
const editDialogVisible = ref(false)
const current = ref(null)
const templates = ref([])
const inspectionItems = ref([])
const formRef = ref()

const query = reactive({ keyword: '', result: '', dateRange: null, page: 1, size: 20 })
const formData = reactive({ templateId: null, result: 'pass', remarks: '', items: [] })

const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '-'
const resultType = (r) => ({ pass: 'success', fail: 'danger', conditional_accept: 'warning' }[r] || '')
const resultLabel = (r) => ({ pass: '合格', fail: '不合格', conditional_accept: '有条件接收' }[r] || r)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getInspections(query)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const loadTemplate = async (id) => {
  if (!id) { inspectionItems.value = []; return }
  const res = await getTemplate(id)
  inspectionItems.value = (res.data?.items || []).map(i => ({ ...i, result: 'pass', measuredValue: '' }))
}

const openCreateDialog = () => {
  current.value = null
  Object.assign(formData, { templateId: null, result: 'pass', remarks: '', items: [] })
  inspectionItems.value = []
  editDialogVisible.value = true
}

const openEditDialog = (row) => {
  current.value = row
  editDialogVisible.value = true
}

const detailDrawerVisible = ref(false)
const detailRow = ref(null)
const openDetailDrawer = (row) => {
  detailRow.value = row
  detailDrawerVisible.value = true
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    await submitInspection(current.value?.id || 'new', { ...formData, items: inspectionItems.value })
    ElMessage.success('质检结果已提交')
    editDialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  loadData()
  const res = await getTemplates({ size: 100 })
  templates.value = res.data?.records || []
})
</script>

<style scoped>
.inspection-items { margin-bottom: 16px; }
</style>
