<template>
  <el-tag :type="tagType" :effect="effect" size="small">{{ label }}</el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  value: { type: String, required: true },
  map: { type: Object, default: () => ({}) }
})

// Built-in maps
const supplierStatusMap = {
  prospective:   { label: '潜在',   type: 'info' },
  under_review:  { label: '审核中', type: 'warning' },
  approved:      { label: '已审核', type: 'primary' },
  active:        { label: '活跃',   type: 'success' },
  suspended:     { label: '暂停',   type: 'danger' },
  blacklisted:   { label: '黑名单', type: 'danger' },
  deactivated:   { label: '停用',   type: 'info' }
}

const orderStatusMap = {
  draft:               { label: '草稿',   type: 'info' },
  pending_approval:    { label: '待审批', type: 'warning' },
  approved:            { label: '已审批', type: 'primary' },
  partially_received:  { label: '部分收货', type: '' },
  fully_received:      { label: '全部收货', type: 'success' },
  closed:              { label: '已关闭', type: 'info' },
  cancelled:           { label: '已取消', type: 'danger' }
}

const merged = computed(() => ({ ...supplierStatusMap, ...orderStatusMap, ...props.map }))

const tagType = computed(() => merged.value[props.value]?.type || 'info')
const label = computed(() => merged.value[props.value]?.label || props.value)
const effect = computed(() => {
  if (props.value === 'partially_received') return 'plain'
  return 'light'
})
</script>
