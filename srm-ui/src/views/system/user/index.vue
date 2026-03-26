<template>
  <div class="page-container">
    <PageHeader title="用户管理">
      <el-button v-permission="['user:create']" type="primary" :icon="Plus" @click="openDialog()">新增用户</el-button>
    </PageHeader>

    <SearchForm v-model="query" @search="loadData" @reset="loadData">
      <el-form-item label="关键词">
        <el-input v-model="query.keyword" placeholder="用户名/姓名" clearable style="width: 200px" />
      </el-form-item>
    </SearchForm>

    <el-card shadow="never">
      <el-table
        v-loading="loading"
        :data="list"
        stripe
        border
        row-key="id"
      >
        <el-table-column prop="username" label="用户名" width="120" sortable />
        <el-table-column prop="nickname" label="姓名" width="120" sortable />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="0"
              :inactive-value="1"
              :loading="row._switching"
              @change="toggleStatus(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160" sortable>
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="['user:edit']" link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button v-permission="['user:edit']" link type="warning" @click="handleResetPwd(row)">重置密码</el-button>
            <el-button v-permission="['user:delete']" link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 16px; justify-content: flex-end"
        @change="loadData"
      />
    </el-card>

    <!-- Add/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="editMode ? '编辑用户' : '新增用户'"
      width="560px"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="formData" :rules="currentRules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="formData.username" :disabled="editMode" placeholder="4-20字符" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="nickname">
              <el-input v-model="formData.nickname" placeholder="显示名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="formData.email" placeholder="email@example.com" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="formData.phone" placeholder="11位手机号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item v-if="!editMode" label="密码" prop="password">
          <el-input v-model="formData.password" type="password" show-password placeholder="至少8位" />
        </el-form-item>
        <el-form-item label="角色" prop="roleIds">
          <el-select v-model="formData.roleIds" multiple placeholder="选择角色" style="width: 100%">
            <el-option v-for="r in roleOptions" :key="r.id" :label="r.roleName" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="formData.status" :active-value="0" :inactive-value="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import PageHeader from '@/components/PageHeader.vue'
import SearchForm from '@/components/SearchForm.vue'
import { getUsers, createUser, updateUser, deleteUser, resetPassword, toggleUserStatus } from '@/api/user'
import { getRoles } from '@/api/role'
import request from '@/api/request'

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const editMode = ref(false)
const formRef = ref()
const roleOptions = ref([])

const query = reactive({ keyword: '', page: 1, size: 20 })

const formData = reactive({
  id: null, username: '', nickname: '', email: '',
  phone: '', password: '', roleIds: [], status: 0
})

const formRules = {
  username: [
    { required: true, message: '请输入用户名' },
    { pattern: /^[a-zA-Z0-9_]{4,20}$/, message: '4-20位字母数字下划线' }
  ],
  nickname: [{ required: true, message: '请输入姓名' }],
  email: [{ type: 'email', message: '邮箱格式不正确' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确' }],
  password: [{ required: true, min: 8, message: '密码至少8位' }],
  roleIds: [{ required: true, type: 'array', min: 1, message: '请选择角色' }]
}

const editRules = {
  nickname: [{ required: true, message: '请输入姓名' }],
  email: [{ type: 'email', message: '邮箱格式不正确' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确' }],
  roleIds: [{ required: true, type: 'array', min: 1, message: '请选择角色' }]
}

const currentRules = computed(() => editMode.value ? editRules : formRules)

const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '-'

const loadData = async () => {
  loading.value = true
  try {
    const res = await getUsers(query)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const openDialog = (row = null) => {
  editMode.value = !!row
  if (row) {
    Object.assign(formData, {
      id: row.id,
      username: row.username,
      nickname: row.nickname || '',
      email: row.email || '',
      phone: row.phone || '',
      password: '',
      roleIds: row._roleIds || [],
      status: row.status ?? 0
    })
  } else {
    Object.assign(formData, { id: null, username: '', nickname: '', email: '', phone: '', password: '', roleIds: [], status: 0 })
  }
  dialogVisible.value = true
}

const resetForm = () => formRef.value?.resetFields()

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const userData = {
      username: formData.username,
      nickname: formData.nickname,
      email: formData.email || null,
      phone: formData.phone || null,
      status: formData.status
    }
    if (editMode.value) {
      await updateUser(formData.id, userData)
      // Assign roles
      if (formData.roleIds.length > 0) {
        await request.post(`/v1/sys/users/${formData.id}/roles`, formData.roleIds)
      }
      ElMessage.success('更新成功')
    } else {
      userData.password = formData.password
      const res = await createUser(userData)
      // Assign roles to newly created user
      const newUserId = res.data?.id
      if (newUserId && formData.roleIds.length > 0) {
        await request.post(`/v1/sys/users/${newUserId}/roles`, formData.roleIds)
      }
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除用户 "${row.nickname || row.username}"？`, '警告', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  loadData()
}

const handleResetPwd = async (row) => {
  const { value } = await ElMessageBox.prompt('请输入新密码', '重置密码', {
    inputPattern: /.{8,}/,
    inputErrorMessage: '密码不少于8位'
  })
  await resetPassword(row.id, { password: value })
  ElMessage.success('密码重置成功')
}

const toggleStatus = async (row) => {
  row._switching = true
  try {
    await toggleUserStatus(row.id, row.status)
    ElMessage.success('状态更新成功')
  } catch {
    row.status = row.status === 0 ? 1 : 0
  } finally {
    row._switching = false
  }
}

onMounted(async () => {
  loadData()
  const res = await getRoles({ size: 100 })
  roleOptions.value = res.data?.records || []
})
</script>
