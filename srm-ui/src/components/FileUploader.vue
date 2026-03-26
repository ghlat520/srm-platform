<template>
  <div class="file-uploader">
    <el-upload
      :action="uploadUrl"
      :headers="uploadHeaders"
      :accept="accept"
      :limit="limit"
      :multiple="multiple"
      :file-list="fileList"
      :on-success="handleSuccess"
      :on-error="handleError"
      :on-exceed="handleExceed"
      :on-remove="handleRemove"
      :before-upload="beforeUpload"
      list-type="text"
    >
      <el-button :icon="Upload" type="primary" plain>{{ buttonText }}</el-button>
      <template #tip>
        <div class="upload-tip">{{ tip }}</div>
      </template>
    </el-upload>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import { getToken } from '@/utils/auth'

const props = defineProps({
  modelValue: { type: Array, default: () => [] },
  accept: { type: String, default: '' },
  limit: { type: Number, default: 5 },
  multiple: { type: Boolean, default: false },
  maxSize: { type: Number, default: 10 }, // MB
  buttonText: { type: String, default: '点击上传' },
  tip: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue', 'change'])

const uploadUrl = '/api/v1/files/upload'
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${getToken()}` }))
const fileList = computed(() => props.modelValue)

const beforeUpload = (file) => {
  const overSize = file.size / 1024 / 1024 > props.maxSize
  if (overSize) {
    ElMessage.error(`文件大小不能超过 ${props.maxSize}MB`)
    return false
  }
  return true
}

const handleSuccess = (res, file, list) => {
  const newList = list.map(f => ({
    name: f.name,
    url: f.response?.data?.url || f.url,
    uid: f.uid
  }))
  emit('update:modelValue', newList)
  emit('change', newList)
}

const handleError = () => {
  ElMessage.error('文件上传失败')
}

const handleExceed = () => {
  ElMessage.warning(`最多只能上传 ${props.limit} 个文件`)
}

const handleRemove = (file, list) => {
  const newList = list.map(f => ({ name: f.name, url: f.url, uid: f.uid }))
  emit('update:modelValue', newList)
  emit('change', newList)
}
</script>

<style scoped>
.upload-tip {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-top: 4px;
}
</style>
