<template>
  <div class="page-container">
    <PageHeader :title="orderId ? '编辑采购订单' : '创建采购订单'" />

    <el-card shadow="never">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="130px" style="max-width:900px">
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="供应商" prop="supplierId">
              <SupplierSelector v-model="form.supplierId" @change="handleSupplierChange" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="采购类型" prop="orderType">
              <el-select v-model="form.orderType" style="width:100%">
                <el-option label="标准采购" value="standard" />
                <el-option label="紧急采购" value="urgent" />
                <el-option label="框架协议" value="framework" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计交期" prop="expectedDeliveryDate">
              <el-date-picker v-model="form.expectedDeliveryDate" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="收货地址" prop="deliveryAddress">
              <el-input v-model="form.deliveryAddress" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="2" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <el-divider>订单行项</el-divider>

      <el-table :data="form.lines" border>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column label="物料编码" width="160">
          <template #default="{ row, $index }">
            <el-input v-model="row.materialCode" size="small" @blur="fetchMaterial($index, row.materialCode)" />
          </template>
        </el-table-column>
        <el-table-column label="物料名称" width="180">
          <template #default="{ row }"><span>{{ row.materialName || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="规格型号" width="140">
          <template #default="{ row }"><span>{{ row.specification || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="数量" width="130">
          <template #default="{ row }">
            <el-input-number v-model="row.quantity" :min="1" size="small" style="width:100%" @change="calcLine(row)" />
          </template>
        </el-table-column>
        <el-table-column label="单位" width="70">
          <template #default="{ row }"><span>{{ row.unit || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="含税单价" width="150">
          <template #default="{ row }">
            <el-input-number v-model="row.unitPrice" :min="0.01" :precision="2" size="small" style="width:100%" @change="calcLine(row)" />
          </template>
        </el-table-column>
        <el-table-column label="税率" width="110">
          <template #default="{ row }">
            <el-select v-model="row.taxRate" size="small" @change="calcLine(row)">
              <el-option label="0%" :value="0" />
              <el-option label="6%" :value="0.06" />
              <el-option label="9%" :value="0.09" />
              <el-option label="13%" :value="0.13" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="行金额" width="140">
          <template #default="{ row }">
            <span class="mono">{{ formatAmount(row.lineAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="交期" width="160">
          <template #default="{ row }">
            <el-date-picker v-model="row.deliveryDate" size="small" style="width:100%" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="70" fixed="right">
          <template #default="{ $index }">
            <el-button link type="danger" :icon="Delete" @click="form.lines.splice($index, 1)" />
          </template>
        </el-table-column>
      </el-table>

      <el-button class="add-line-btn" :icon="Plus" @click="addLine">添加行</el-button>

      <div class="total-row">
        合计金额: <span class="total-amount">{{ formatAmount(totalAmount) }}</span>
      </div>
    </el-card>

    <div class="form-footer">
      <el-button @click="$router.back()">取消</el-button>
      <el-button plain @click="handleSave('draft')">保存草稿</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSave('pending_approval')">提交审批</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import SupplierSelector from '@/components/SupplierSelector.vue'
import { createOrder, updateOrder, getOrder } from '@/api/order'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()
const orderId = route.params.id
const formRef = ref()
const submitting = ref(false)

const form = reactive({
  supplierId: null,
  supplierName: '',
  orderType: 'standard',
  expectedDeliveryDate: null,
  deliveryAddress: '',
  remark: '',
  lines: []
})

const formRules = {
  supplierId: [{ required: true, message: '请选择供应商' }],
  orderType: [{ required: true, message: '请选择采购类型' }],
  expectedDeliveryDate: [{ required: true, message: '请选择预计交期' }]
}

const totalAmount = computed(() => form.lines.reduce((sum, l) => sum + (l.lineAmount || 0), 0))

const formatAmount = (v) => v != null ? `¥${Number(v).toLocaleString('zh-CN', { minimumFractionDigits: 2 })}` : '-'

const addLine = () => {
  form.lines.push({ materialCode: '', materialName: '', specification: '', quantity: 1, unit: '', unitPrice: null, taxRate: 0.13, lineAmount: null, deliveryDate: null })
}

const calcLine = (row) => {
  if (row.quantity && row.unitPrice) {
    row.lineAmount = row.quantity * row.unitPrice
  }
}

const fetchMaterial = async (idx, code) => {
  if (!code) return
  try {
    const res = await request.get('/v1/materials', { params: { code } })
    const m = res.data?.records?.[0]
    if (m) {
      const line = form.lines[idx]
      line.materialName = m.name
      line.specification = m.specification
      line.unit = m.unit
    }
  } catch { /* ignore */ }
}

const handleSupplierChange = (supplier) => {
  if (supplier) form.supplierName = supplier.companyName
}

const handleSave = async (status) => {
  if (status !== 'draft') {
    const valid = await formRef.value?.validate().catch(() => false)
    if (!valid) return
    if (form.lines.length === 0) { ElMessage.warning('请添加订单行项'); return }
  }
  submitting.value = true
  try {
    if (orderId) {
      await updateOrder(orderId, { ...form, status })
    } else {
      await createOrder({ ...form, status })
    }
    ElMessage.success('保存成功')
    router.push('/purchase/orders')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  if (orderId) {
    const res = await getOrder(orderId)
    Object.assign(form, res.data)
  }
})
</script>

<style scoped>
.add-line-btn { margin-top: 12px; }
.total-row { text-align: right; margin-top: 12px; font-size: 15px; color: var(--color-text-regular); }
.total-amount { font-size: 18px; font-weight: 700; color: var(--color-primary); font-family: var(--font-mono); margin-left: 8px; }
.form-footer { position: sticky; bottom: 0; background: #fff; padding: 16px 24px; border-top: 1px solid var(--color-border); display: flex; justify-content: flex-end; gap: 8px; margin: 16px -24px -16px; }
</style>
