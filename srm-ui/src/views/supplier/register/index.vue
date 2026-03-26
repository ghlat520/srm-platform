<template>
  <div class="page-container">
    <PageHeader :title="isEdit ? '编辑供应商' : '新增供应商'" />

    <el-card shadow="never">
      <el-tabs v-model="activeTab" type="border-card">
        <!-- Tab 1: Basic Info -->
        <el-tab-pane label="基本信息" name="basic">
          <el-form ref="basicFormRef" :model="form" :rules="basicRules" label-width="140px" style="max-width:800px">
            <el-form-item label="公司名称" prop="companyName">
              <el-input v-model="form.companyName" placeholder="请输入公司全称" />
            </el-form-item>
            <el-form-item label="统一社会信用代码" prop="creditCode">
              <el-input v-model="form.creditCode" placeholder="18位统一社会信用代码" />
            </el-form-item>
            <el-form-item label="业务分类" prop="businessCategory">
              <el-select v-model="form.businessCategory" placeholder="请选择" style="width:100%">
                <el-option label="原材料供应商" value="raw_material" />
                <el-option label="设备供应商" value="equipment" />
                <el-option label="服务供应商" value="service" />
                <el-option label="IT 供应商" value="it" />
              </el-select>
            </el-form-item>
            <el-form-item label="注册地址" prop="province">
              <el-row :gutter="8">
                <el-col :span="8">
                  <el-select v-model="form.province" placeholder="省" style="width:100%">
                    <el-option label="广东省" value="广东省" />
                    <el-option label="上海市" value="上海市" />
                    <el-option label="北京市" value="北京市" />
                  </el-select>
                </el-col>
                <el-col :span="16">
                  <el-input v-model="form.address" placeholder="详细地址" />
                </el-col>
              </el-row>
            </el-form-item>
            <el-form-item label="公司简介">
              <el-input v-model="form.description" type="textarea" :rows="4" :maxlength="500" show-word-limit />
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- Tab 2: Qualifications -->
        <el-tab-pane label="资质文件" name="qualifications">
          <el-form label-width="140px" style="max-width:800px">
            <el-form-item label="营业执照">
              <FileUploader
                v-model="form.businessLicense"
                accept=".jpg,.png,.pdf"
                :limit="1"
                button-text="上传营业执照"
                tip="支持 jpg/png/pdf，不超过 10MB"
              />
            </el-form-item>
            <el-form-item label="质量认证证书">
              <FileUploader
                v-model="form.qualityCerts"
                :limit="5"
                :multiple="true"
                button-text="上传质量证书"
                tip="最多上传 5 个文件"
              />
            </el-form-item>
            <el-form-item label="财务报表">
              <FileUploader
                v-model="form.financialReports"
                accept=".pdf,.xlsx"
                :limit="3"
                :multiple="true"
                button-text="上传财务报表"
              />
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- Tab 3: Bank Account -->
        <el-tab-pane label="银行账户" name="bank">
          <el-form label-width="140px" style="max-width:800px">
            <el-form-item label="开户行名称">
              <el-input v-model="form.bankName" placeholder="如: 中国工商银行北京分行" />
            </el-form-item>
            <el-form-item label="银行账号">
              <el-input v-model="form.bankAccount" placeholder="银行账号" />
            </el-form-item>
            <el-form-item label="开户行行号">
              <el-input v-model="form.bankCode" placeholder="联行号" />
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- Tab 4: Contacts -->
        <el-tab-pane label="联系人" name="contacts">
          <el-table :data="form.contacts" border style="max-width:900px">
            <el-table-column prop="name" label="姓名" width="120">
              <template #default="{ row }">
                <el-input v-model="row.name" size="small" />
              </template>
            </el-table-column>
            <el-table-column prop="position" label="职务" width="120">
              <template #default="{ row }">
                <el-input v-model="row.position" size="small" />
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="手机号" width="160">
              <template #default="{ row }">
                <el-input v-model="row.phone" size="small" />
              </template>
            </el-table-column>
            <el-table-column prop="email" label="邮箱" width="200">
              <template #default="{ row }">
                <el-input v-model="row.email" size="small" />
              </template>
            </el-table-column>
            <el-table-column prop="isPrimary" label="主要联系人" width="110">
              <template #default="{ row, $index }">
                <el-switch v-model="row.isPrimary" @change="setOnlyPrimary($index)" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ $index }">
                <el-button link type="danger" :icon="Delete" @click="form.contacts.splice($index, 1)" />
              </template>
            </el-table-column>
          </el-table>
          <el-button class="add-contact-btn" :icon="Plus" @click="addContact">添加联系人</el-button>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- Footer actions -->
    <div class="form-footer">
      <el-button @click="$router.back()">取消</el-button>
      <el-button plain @click="handleSaveDraft">保存草稿</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">{{ isEdit ? '保存' : '提交审核' }}</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import FileUploader from '@/components/FileUploader.vue'
import { getSupplier, createSupplier, updateSupplier, submitSupplierReview } from '@/api/supplier'

const route = useRoute()
const router = useRouter()
const supplierId = route.params.id
const isEdit = computed(() => !!supplierId)
const activeTab = ref('basic')
const submitting = ref(false)
const basicFormRef = ref()

const form = reactive({
  companyName: '', creditCode: '', businessCategory: '', province: '', address: '',
  description: '', bankName: '', bankAccount: '', bankCode: '',
  businessLicense: [], qualityCerts: [], financialReports: [],
  contacts: [{ name: '', position: '', phone: '', email: '', isPrimary: true }]
})

const basicRules = {
  companyName: [{ required: true, min: 2, max: 100, message: '公司名称 2-100 字符' }],
  creditCode: [{ required: true, pattern: /^[0-9A-Z]{18}$/, message: '请输入18位统一社会信用代码' }],
  businessCategory: [{ required: true, message: '请选择业务分类' }],
  province: [{ required: true, message: '请选择省份' }]
}

const addContact = () => {
  form.contacts.push({ name: '', position: '', phone: '', email: '', isPrimary: false })
}

const setOnlyPrimary = (idx) => {
  form.contacts.forEach((c, i) => { c.isPrimary = i === idx })
}

const handleSaveDraft = async () => {
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateSupplier(supplierId, { ...form, status: 'draft' })
    } else {
      await createSupplier({ ...form, status: 'draft' })
    }
    ElMessage.success('草稿已保存')
  } finally {
    submitting.value = false
  }
}

const handleSubmit = async () => {
  const valid = await basicFormRef.value?.validate().catch(() => false)
  if (!valid) { activeTab.value = 'basic'; return }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateSupplier(supplierId, form)
      ElMessage.success('保存成功')
    } else {
      const res = await createSupplier(form)
      await submitSupplierReview(res.data.id)
      ElMessage.success('已提交审核')
    }
    router.push('/supplier/list')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  if (isEdit.value) {
    const res = await getSupplier(supplierId)
    Object.assign(form, res.data)
  }
})
</script>

<style scoped>
.form-footer {
  position: sticky;
  bottom: 0;
  background: #fff;
  padding: 16px 24px;
  border-top: 1px solid var(--color-border);
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin: 16px -24px -16px;
}

.add-contact-btn {
  margin-top: 12px;
}
</style>
