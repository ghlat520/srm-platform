<template>
  <div class="page-container">
    <PageHeader title="首页仪表盘" />

    <!-- KPI Cards -->
    <el-row :gutter="16" class="kpi-row">
      <el-col v-for="kpi in kpiCards" :key="kpi.key" :span="6">
        <el-card shadow="hover" class="kpi-card" @click="$router.push(kpi.route)">
          <div class="kpi-content">
            <div class="kpi-icon" :style="{ background: kpi.bgColor }">
              <el-icon size="24" :style="{ color: kpi.color }">
                <component :is="kpi.icon" />
              </el-icon>
            </div>
            <div class="kpi-data">
              <div class="kpi-value">{{ kpi.value }}</div>
              <div class="kpi-label">{{ kpi.label }}</div>
            </div>
            <div class="kpi-trend" :class="kpi.trend > 0 ? 'up' : 'down'">
              <el-icon size="12"><component :is="kpi.trend > 0 ? 'ArrowUp' : 'ArrowDown'" /></el-icon>
              {{ Math.abs(kpi.trend) }}%
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Charts Row -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="14">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>采购趋势</span>
              <el-date-picker
                v-model="trendDateRange"
                type="daterange"
                range-separator="~"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                size="small"
                style="width: 240px"
              />
            </div>
          </template>
          <div ref="trendChartRef" class="chart-area" />
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="never">
          <template #header><span>TOP 10 供应商支出</span></template>
          <div ref="supplierChartRef" class="chart-area" />
        </el-card>
      </el-col>
    </el-row>

    <!-- Todo + Pie Row -->
    <el-row :gutter="16" class="bottom-row">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span>待办事项</span></template>
          <el-timeline>
            <el-timeline-item
              v-for="todo in todoList"
              :key="todo.key"
              :type="todo.type"
              :timestamp="todo.label"
              placement="top"
            >
              <el-link type="primary" @click="$router.push(todo.route)">
                {{ todo.text }} ({{ todo.count }})
              </el-link>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span>订单账龄分布</span></template>
          <div ref="ageingChartRef" class="chart-area" />
        </el-card>
      </el-col>
    </el-row>

    <!-- Quick Entries -->
    <el-card shadow="never" class="quick-entry">
      <template #header><span>快捷入口</span></template>
      <div class="quick-btns">
        <el-button type="primary" :icon="Plus" @click="$router.push('/purchase/orders/create')">新建采购订单</el-button>
        <el-button :icon="OfficeBuilding" @click="$router.push('/supplier/list')">供应商列表</el-button>
        <el-button :icon="Box" @click="$router.push('/receiving/confirm')">收货确认</el-button>
        <el-button :icon="Document" @click="$router.push('/receiving/inspections')">质检记录</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { Plus, OfficeBuilding, Box, Document, Money, Van, CircleCheck, ArrowUp, ArrowDown } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import request from '@/api/request'

const trendChartRef = ref()
const supplierChartRef = ref()
const ageingChartRef = ref()
const trendDateRange = ref([])
let charts = []

const kpiCards = ref([
  { key: 'orders', label: '采购订单数', value: '-', trend: 0, icon: 'Document', color: '#409EFF', bgColor: '#ECF5FF', route: '/purchase/orders' },
  { key: 'amount', label: '采购总金额', value: '-', trend: 0, icon: 'Money', color: '#67C23A', bgColor: '#f0f9eb', route: '/purchase/orders' },
  { key: 'suppliers', label: '供应商总数', value: '-', trend: 0, icon: 'Van', color: '#E6A23C', bgColor: '#fdf6ec', route: '/supplier/list' },
  { key: 'quality', label: '质检合格率', value: '-', trend: 0, icon: 'CircleCheck', color: '#67C23A', bgColor: '#f0f9eb', route: '/receiving/inspections' }
])

const todoList = ref([])

const formatAmount = (val) => {
  if (val >= 10000) return `¥${(val / 10000).toFixed(1)}万`
  return `¥${val.toFixed(0)}`
}

const initTrendChart = (trendData) => {
  const chart = echarts.init(trendChartRef.value)
  charts.push(chart)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: trendData.map(d => d.month) },
    yAxis: { type: 'value', axisLabel: { formatter: v => `¥${(v/10000).toFixed(0)}万` } },
    series: [{
      name: '采购金额',
      type: 'line',
      smooth: true,
      data: trendData.map(d => d.amount),
      itemStyle: { color: '#409EFF' },
      areaStyle: { color: 'rgba(64,158,255,0.1)' }
    }]
  })
}

const initSupplierChart = (topData) => {
  const chart = echarts.init(supplierChartRef.value)
  charts.push(chart)
  const names = topData.map(d => d.supplierName.length > 8 ? d.supplierName.substring(0, 8) + '…' : d.supplierName)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '30%' },
    xAxis: { type: 'value', axisLabel: { formatter: v => `¥${(v/10000).toFixed(0)}万` } },
    yAxis: { type: 'category', data: names.reverse() },
    series: [{
      type: 'bar',
      data: topData.map(d => d.totalAmount).reverse(),
      itemStyle: { color: '#2B5CE6' }
    }]
  })
}

const initAgeingChart = (ageingData) => {
  const chart = echarts.init(ageingChartRef.value)
  charts.push(chart)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: ageingData
    }]
  })
}

onMounted(async () => {
  try {
    const [statsRes, trendRes, topRes, ageingRes, todosRes] = await Promise.all([
      request.get('/v1/dashboard/stats'),
      request.get('/v1/dashboard/trend'),
      request.get('/v1/dashboard/top-suppliers'),
      request.get('/v1/dashboard/order-ageing'),
      request.get('/v1/dashboard/todos')
    ])

    // KPI cards
    const s = statsRes.data
    if (s) {
      const qualityRate = s.totalInspections > 0
        ? ((s.passedInspections / s.totalInspections) * 100).toFixed(1) + '%'
        : '暂无数据'
      kpiCards.value = [
        { key: 'orders', label: '采购订单数', value: String(s.totalOrders), trend: 0, icon: 'Document', color: '#409EFF', bgColor: '#ECF5FF', route: '/purchase/orders' },
        { key: 'amount', label: '采购总金额', value: formatAmount(s.totalOrderAmount || 0), trend: 0, icon: 'Money', color: '#67C23A', bgColor: '#f0f9eb', route: '/purchase/orders' },
        { key: 'suppliers', label: '供应商总数', value: `${s.totalSuppliers} (活跃${s.activeSuppliers})`, trend: 0, icon: 'Van', color: '#E6A23C', bgColor: '#fdf6ec', route: '/supplier/list' },
        { key: 'quality', label: '质检合格率', value: qualityRate, trend: 0, icon: 'CircleCheck', color: '#67C23A', bgColor: '#f0f9eb', route: '/receiving/inspections' }
      ]
    }

    // Charts
    initTrendChart(trendRes.data || [])
    initSupplierChart(topRes.data || [])
    initAgeingChart(ageingRes.data || [])

    // Todos
    if (todosRes.data) {
      todoList.value = todosRes.data
    }
  } catch (e) {
    console.error('Dashboard data load failed:', e)
    // Initialize empty charts as fallback
    initTrendChart([])
    initSupplierChart([])
    initAgeingChart([])
  }

  window.addEventListener('resize', () => charts.forEach(c => c.resize()))
})

onUnmounted(() => {
  charts.forEach(c => c.dispose())
  charts = []
})
</script>

<style scoped>
.kpi-row { margin-bottom: var(--spacing-lg); }
.chart-row { margin-bottom: var(--spacing-lg); }
.bottom-row { margin-bottom: var(--spacing-lg); }

.kpi-card { cursor: pointer; transition: transform 0.2s; }
.kpi-card:hover { transform: translateY(-2px); }

.kpi-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.kpi-icon {
  width: 52px;
  height: 52px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.kpi-data { flex: 1; }
.kpi-value { font-size: 22px; font-weight: 700; color: var(--color-text-primary); }
.kpi-label { font-size: 13px; color: var(--color-text-secondary); margin-top: 2px; }

.kpi-trend { font-size: 12px; display: flex; align-items: center; gap: 2px; }
.kpi-trend.up { color: var(--color-success); }
.kpi-trend.down { color: var(--color-danger); }

.chart-area { height: 240px; }

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.quick-btns { display: flex; gap: 12px; flex-wrap: wrap; }
</style>
