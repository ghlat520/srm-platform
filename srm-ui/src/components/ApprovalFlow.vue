<template>
  <div class="approval-flow">
    <h4 class="flow-title">审批流程</h4>
    <el-timeline>
      <el-timeline-item
        v-for="(step, index) in steps"
        :key="index"
        :type="stepType(step.status)"
        :hollow="step.status === 'pending'"
        :timestamp="step.operatedAt ? formatDate(step.operatedAt) : ''"
        placement="top"
      >
        <div class="step-content">
          <span class="step-name">{{ step.stepName }}</span>
          <span v-if="step.operatorName" class="step-operator">{{ step.operatorName }}</span>
          <el-tag
            v-if="step.status"
            :type="stepType(step.status)"
            size="small"
            style="margin-left: 8px"
          >
            {{ stepLabel(step.status) }}
          </el-tag>
          <p v-if="step.comment" class="step-comment">{{ step.comment }}</p>
        </div>
      </el-timeline-item>
    </el-timeline>
  </div>
</template>

<script setup>
import dayjs from 'dayjs'

defineProps({
  steps: {
    type: Array,
    default: () => []
  }
})

const stepType = (status) => {
  const map = { approved: 'success', rejected: 'danger', pending: 'info', current: 'warning' }
  return map[status] || 'info'
}

const stepLabel = (status) => {
  const map = { approved: '已通过', rejected: '已驳回', pending: '待处理', current: '处理中' }
  return map[status] || status
}

const formatDate = (date) => dayjs(date).format('YYYY-MM-DD HH:mm')
</script>

<style scoped>
.approval-flow {
  padding: 16px 0;
}

.flow-title {
  margin: 0 0 16px;
  font-size: 15px;
  font-weight: 600;
}

.step-content {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-wrap: wrap;
}

.step-name {
  font-weight: 500;
}

.step-operator {
  color: var(--color-text-secondary);
  font-size: 13px;
}

.step-comment {
  width: 100%;
  margin: 4px 0 0;
  color: var(--color-text-regular);
  font-size: 13px;
  font-style: italic;
}
</style>
