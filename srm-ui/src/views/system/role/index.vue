<template>
  <div class="page-container">
    <PageHeader title="角色管理">
      <el-button v-permission="['role:create']" type="primary" :icon="Plus" @click="openDialog()">新增角色</el-button>
    </PageHeader>

    <SearchForm v-model="query" @search="loadData">
      <el-form-item label="角色名称">
        <el-input v-model="query.keyword" placeholder="角色名称/编码" clearable style="width: 220px" />
      </el-form-item>
    </SearchForm>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe border>
        <el-table-column prop="roleName" label="角色名称" width="160" sortable />
        <el-table-column prop="roleKey" label="角色编码" width="160" sortable>
          <template #default="{ row }">
            <span class="mono">{{ row.roleKey }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="userCount" label="用户数" width="100" sortable />
        <el-table-column prop="createdAt" label="创建时间" width="140" sortable>
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="['role:edit']" link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button v-permission="['role:edit']" link type="success" @click="openPermDialog(row)">分配权限</el-button>
            <el-button v-permission="['role:delete']" link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @change="loadData"
      />
    </el-card>

    <!-- Role Dialog -->
    <el-dialog v-model="dialogVisible" :title="editMode ? '编辑角色' : '新增角色'" width="480px">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleKey">
          <el-input v-model="formData.roleKey" placeholder="如: procurement_manager" :disabled="editMode" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="formData.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- Permissions Tree Dialog -->
    <el-dialog v-model="permDialogVisible" title="分配权限" width="560px">
      <el-tree
        ref="treeRef"
        v-loading="treeLoading"
        :data="permTree"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedKeys"
        :props="{ label: 'name', children: 'children' }"
        default-expand-all
      />
      <template #footer>
        <el-button @click="permDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="savePermissions">保存权限</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import PageHeader from '@/components/PageHeader.vue'
import SearchForm from '@/components/SearchForm.vue'
import { getRoles, createRole, updateRole, deleteRole, getRolePermissions, updateRolePermissions, getMenuTree } from '@/api/role'

const loading = ref(false)
const submitting = ref(false)
const treeLoading = ref(false)
const list = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const permDialogVisible = ref(false)
const editMode = ref(false)
const formRef = ref()
const treeRef = ref()
const permTree = ref([])
const checkedKeys = ref([])
const currentRoleId = ref(null)

const query = reactive({ keyword: '', page: 1, size: 20 })
const formData = reactive({ id: null, roleName: '', roleKey: '', description: '' })

const formRules = {
  roleName: [{ required: true, message: '请输入角色名称' }],
  roleKey: [{ required: true, message: '请输入角色编码' }]
}

const formatDate = (d) => d ? dayjs(d).format('YYYY-MM-DD') : '-'

const loadData = async () => {
  loading.value = true
  try {
    const res = await getRoles(query)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const openDialog = (row = null) => {
  editMode.value = !!row
  Object.assign(formData, row || { id: null, roleName: '', roleKey: '', description: '' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editMode.value) {
      await updateRole(formData.id, formData)
    } else {
      await createRole(formData)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除角色 "${row.roleName}"？`, '警告', { type: 'warning' })
  await deleteRole(row.id)
  ElMessage.success('删除成功')
  loadData()
}

const openPermDialog = async (row) => {
  currentRoleId.value = row.id
  permDialogVisible.value = true
  treeLoading.value = true
  try {
    const [treeRes, permRes] = await Promise.all([getMenuTree(), getRolePermissions(row.id)])
    permTree.value = treeRes.data || []
    checkedKeys.value = permRes.data || []
  } finally {
    treeLoading.value = false
  }
}

const savePermissions = async () => {
  const keys = treeRef.value?.getCheckedKeys(true) || []
  submitting.value = true
  try {
    await updateRolePermissions(currentRoleId.value, keys)
    ElMessage.success('权限保存成功')
    permDialogVisible.value = false
  } finally {
    submitting.value = false
  }
}

onMounted(loadData)
</script>
