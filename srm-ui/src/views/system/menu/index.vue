<template>
  <div class="page-container">
    <PageHeader title="菜单管理">
      <el-button v-permission="['menu:create']" type="primary" :icon="Plus" @click="openDialog(null)">新增顶级菜单</el-button>
      <el-button @click="expandAll = !expandAll">{{ expandAll ? '折叠全部' : '展开全部' }}</el-button>
    </PageHeader>

    <el-card shadow="never">
      <el-table
        v-loading="loading"
        :data="treeData"
        row-key="id"
        border
        :default-expand-all="expandAll"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
      >
        <el-table-column prop="menuName" label="菜单名称" width="200" />
        <el-table-column prop="icon" label="图标" width="70">
          <template #default="{ row }">
            <el-icon v-if="row.icon" size="16"><component :is="row.icon" /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" width="200">
          <template #default="{ row }">
            <span class="mono">{{ row.path }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="perms" label="权限标识" width="180">
          <template #default="{ row }">
            <el-tag v-if="row.perms" size="small" type="info">{{ row.perms }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="menuType" label="类型" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="typeTagType(row.menuType)">{{ typeLabel(row.menuType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'" size="small">
              {{ row.status === 0 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.menuType !== 'F'" v-permission="['menu:create']" link type="primary" @click="openDialog(row)">新增子菜单</el-button>
            <el-button v-permission="['menu:edit']" link @click="openDialog(null, row)">编辑</el-button>
            <el-button v-permission="['menu:delete']" link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="formData.id ? '编辑菜单' : '新增菜单'" width="520px">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <el-form-item label="菜单类型">
          <el-radio-group v-model="formData.menuType">
            <el-radio-button value="M">目录</el-radio-button>
            <el-radio-button value="C">菜单</el-radio-button>
            <el-radio-button value="F">按钮</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="formData.menuName" />
        </el-form-item>
        <el-form-item v-if="formData.menuType !== 'F'" label="图标">
          <el-input v-model="formData.icon" placeholder="Element Plus 图标名称" />
        </el-form-item>
        <el-form-item v-if="formData.menuType !== 'F'" label="路由路径">
          <el-input v-model="formData.path" />
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="formData.perms" placeholder="如: user:create" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sort" :min="0" :max="999" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import request from '@/api/request'

const loading = ref(false)
const submitting = ref(false)
const treeData = ref([])
const dialogVisible = ref(false)
const expandAll = ref(true)
const formRef = ref()

const formData = reactive({
  id: null, parentId: null, menuName: '', menuType: 'C',
  icon: '', path: '', perms: '', sort: 0, status: 0
})

const formRules = {
  menuName: [{ required: true, message: '请输入菜单名称' }]
}

const typeLabel = (t) => ({ M: '目录', C: '菜单', F: '按钮' }[t] || t)
const typeTagType = (t) => ({ M: 'primary', C: 'success', F: 'warning' }[t] || '')

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/v1/sys/menus/tree')
    treeData.value = res.data || []
  } finally {
    loading.value = false
  }
}

const openDialog = (parentRow = null, editRow = null) => {
  if (editRow) {
    Object.assign(formData, {
      id: editRow.id,
      parentId: editRow.parentId,
      menuName: editRow.menuName,
      menuType: editRow.menuType,
      icon: editRow.icon || '',
      path: editRow.path || '',
      perms: editRow.perms || '',
      sort: editRow.sort || 0,
      status: editRow.status ?? 0
    })
  } else {
    Object.assign(formData, {
      id: null, parentId: parentRow?.id || null,
      menuName: '', menuType: 'C', icon: '', path: '', perms: '', sort: 0, status: 0
    })
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (formData.id) {
      await request.put(`/v1/sys/menus/${formData.id}`, formData)
    } else {
      await request.post('/v1/sys/menus', formData)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除菜单 "${row.menuName}"？`, '警告', { type: 'warning' })
  await request.delete(`/v1/sys/menus/${row.id}`)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
