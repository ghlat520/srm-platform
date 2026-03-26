<template>
  <div class="page-container">
    <PageHeader title="组织架构" />

    <el-row :gutter="16">
      <!-- Left: org tree -->
      <el-col :span="7">
        <el-card shadow="never">
          <template #header>
            <div style="display:flex;justify-content:space-between;align-items:center">
              <span>组织树</span>
              <el-button v-permission="['org:create']" type="primary" size="small" :icon="Plus" @click="openDialog(null)">新增</el-button>
            </div>
          </template>
          <el-input v-model="filterText" placeholder="搜索部门" clearable style="margin-bottom:12px" />
          <el-tree
            ref="treeRef"
            v-loading="loading"
            :data="treeData"
            :filter-node-method="filterNode"
            node-key="id"
            :props="{ label: 'deptName', children: 'children' }"
            highlight-current
            draggable
            @current-change="handleNodeClick"
          >
            <template #default="{ node, data }">
              <div class="tree-node">
                <span>{{ node.label }}</span>
                <div class="node-actions">
                  <el-icon class="node-action-btn" @click.stop="openDialog(data)"><Plus /></el-icon>
                  <el-icon class="node-action-btn" @click.stop="openDialog(null, data)"><Edit /></el-icon>
                  <el-icon class="node-action-btn danger" @click.stop="handleDelete(data)"><Delete /></el-icon>
                </div>
              </div>
            </template>
          </el-tree>
        </el-card>
      </el-col>

      <!-- Right: detail panel -->
      <el-col :span="17">
        <el-card v-if="selected" shadow="never">
          <template #header>
            <span>{{ selected.deptName }} - 详情</span>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="部门名称">{{ selected.deptName }}</el-descriptions-item>
            <el-descriptions-item label="负责人">{{ selected.leader }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ selected.phone }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="selected.status === 0 ? 'success' : 'info'" size="small">
                {{ selected.status === 0 ? '启用' : '禁用' }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>

          <el-divider>部门成员</el-divider>
          <el-table :data="members" border size="small">
            <el-table-column prop="realName" label="姓名" width="100" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="roles" label="角色">
              <template #default="{ row }">
                <el-tag v-for="r in row.roles" :key="r.id" size="small" style="margin:2px">{{ r.name }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 0 ? 'success' : 'info'" size="small">
                  {{ row.status === 0 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
        <el-empty v-else description="请选择一个部门" style="margin-top:80px" />
      </el-col>
    </el-row>

    <!-- Dialog -->
    <el-dialog v-model="dialogVisible" :title="formData.id ? '编辑部门' : '新增部门'" width="480px">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="formData.deptName" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="formData.leader" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="formData.phone" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sort" :min="0" />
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
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import request from '@/api/request'

const loading = ref(false)
const submitting = ref(false)
const treeData = ref([])
const filterText = ref('')
const selected = ref(null)
const members = ref([])
const dialogVisible = ref(false)
const treeRef = ref()
const formRef = ref()

const formData = reactive({ id: null, parentId: null, deptName: '', leader: '', phone: '', sort: 0 })
const formRules = {
  deptName: [{ required: true, message: '请输入部门名称' }]
}

watch(filterText, (v) => treeRef.value?.filter(v))

const filterNode = (value, data) => !value || data.deptName.includes(value)

const loadTree = async () => {
  loading.value = true
  try {
    const res = await request.get('/v1/sys/depts/tree')
    treeData.value = res.data || []
  } finally {
    loading.value = false
  }
}

const handleNodeClick = async (data) => {
  selected.value = data
  const res = await request.get(`/v1/sys/depts/${data.id}`)
  members.value = res.data || []
}

const openDialog = (parentRow, editRow = null) => {
  if (editRow) {
    Object.assign(formData, editRow)
  } else {
    Object.assign(formData, { id: null, parentId: parentRow?.id || null, deptName: '', leader: '', phone: '', sort: 0 })
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (formData.id) {
      await request.put(`/v1/sys/depts/${formData.id}`, formData)
    } else {
      await request.post('/v1/sys/depts', formData)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadTree()
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除部门 "${row.deptName}"？`, '警告', { type: 'warning' })
  await request.delete(`/v1/sys/depts/${row.id}`)
  ElMessage.success('删除成功')
  loadTree()
}

onMounted(loadTree)
</script>

<style scoped>
.tree-node {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  padding-right: 8px;
}

.node-actions {
  display: none;
  gap: 4px;
}

.tree-node:hover .node-actions {
  display: flex;
}

.node-action-btn {
  cursor: pointer;
  color: var(--color-text-secondary);
  font-size: 14px;
}

.node-action-btn:hover { color: var(--color-primary); }
.node-action-btn.danger:hover { color: var(--color-danger); }
</style>
