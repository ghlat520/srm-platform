<template>
  <div>
    <el-input
      v-model="displayValue"
      readonly
      :placeholder="placeholder"
      :clearable="clearable"
      @clear="handleClear"
      @click="dialogVisible = true"
    >
      <template #suffix>
        <el-icon class="select-icon" @click.stop="dialogVisible = true"><Search /></el-icon>
      </template>
    </el-input>

    <el-dialog v-model="dialogVisible" title="选择供应商" width="800px" append-to-body>
      <el-form inline>
        <el-form-item>
          <el-input v-model="keyword" placeholder="公司名称/编码" clearable @keyup.enter="search" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
        </el-form-item>
      </el-form>

      <el-table
        v-loading="loading"
        :data="list"
        highlight-current-row
        @current-change="handleSelect"
        height="360"
      >
        <el-table-column prop="code" label="供应商编码" width="130" />
        <el-table-column prop="companyName" label="公司名称" />
        <el-table-column prop="businessCategory" label="业务分类" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <StatusTag :value="row.status" />
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        :total="total"
        :page-size="10"
        layout="total, prev, pager, next"
        @current-change="search"
        style="margin-top: 12px"
      />

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!selected" @click="confirm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { getSuppliers } from '@/api/supplier'
import StatusTag from './StatusTag.vue'

const props = defineProps({
  modelValue: { type: [String, Number], default: null },
  placeholder: { type: String, default: '请选择供应商' },
  clearable: { type: Boolean, default: true }
})

const emit = defineEmits(['update:modelValue', 'change'])

const dialogVisible = ref(false)
const keyword = ref('')
const list = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const selected = ref(null)
const displayValue = ref('')

const search = async () => {
  loading.value = true
  try {
    const res = await getSuppliers({ keyword: keyword.value, page: page.value, size: 10, status: 'active' })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSelect = (row) => {
  selected.value = row
}

const confirm = () => {
  if (!selected.value) return
  emit('update:modelValue', selected.value.id)
  emit('change', selected.value)
  displayValue.value = `${selected.value.code} - ${selected.value.companyName}`
  dialogVisible.value = false
}

const handleClear = () => {
  emit('update:modelValue', null)
  emit('change', null)
  displayValue.value = ''
  selected.value = null
}

watch(dialogVisible, (v) => {
  if (v) search()
})
</script>

<style scoped>
.select-icon { cursor: pointer; }
</style>
