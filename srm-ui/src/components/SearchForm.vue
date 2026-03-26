<template>
  <el-card class="search-card" shadow="never">
    <el-form
      ref="formRef"
      :model="modelValue"
      inline
      label-position="right"
      label-width="80px"
    >
      <slot />
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="$emit('search')">搜索</el-button>
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        <el-button v-if="expandable" link @click="expanded = !expanded">
          {{ expanded ? '收起' : '展开' }}
          <el-icon><ArrowUp v-if="expanded" /><ArrowDown v-else /></el-icon>
        </el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: { type: Object, required: true },
  expandable: { type: Boolean, default: false }
})

const emit = defineEmits(['search', 'reset', 'update:modelValue'])
const formRef = ref()
const expanded = ref(false)

const handleReset = () => {
  formRef.value?.resetFields()
  emit('reset')
  emit('search')
}
</script>

<style scoped>
.search-card {
  margin-bottom: var(--spacing-md);
}
:deep(.el-form--inline .el-form-item) {
  margin-bottom: 8px;
}
</style>
