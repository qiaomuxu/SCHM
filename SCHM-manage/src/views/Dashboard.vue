<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6" v-for="item in statCards" :key="item.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-card-content">
            <div class="stat-info">
              <div class="stat-label">{{ item.label }}</div>
              <div class="stat-value">{{ item.value }}</div>
            </div>
            <el-icon :size="48" :color="item.color"><component :is="item.icon" /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 科室预约分布 -->
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>科室预约分布</template>
          <div ref="deptChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
      <!-- 预约趋势 -->
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>近7天预约趋势</template>
          <div ref="trendChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最近预约 -->
    <el-card shadow="hover" style="margin-top: 20px;">
      <template #header>最近预约</template>
      <el-table :data="recentAppointments" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column label="学生" width="120">
          <template #default="{ row }">{{ row.studentName || row.studentId }}</template>
        </el-table-column>
        <el-table-column label="科室" width="120">
          <template #default="{ row }">{{ row.departmentName || row.departmentId }}</template>
        </el-table-column>
        <el-table-column label="医生" width="120">
          <template #default="{ row }">{{ row.doctorName || row.doctorId }}</template>
        </el-table-column>
        <el-table-column prop="appointmentDate" label="预约日期" width="120" />
        <el-table-column label="时段" width="80">
          <template #default="{ row }">{{ TIME_SLOT_MAP[row.timeSlot] || row.timeSlot }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="APPOINTMENT_STATUS_MAP[row.status]?.type">{{ APPOINTMENT_STATUS_MAP[row.status]?.label || row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getAdminStatistics, getDepartmentStats, getAppointmentTrend } from '@/api/dashboard.js'
import { getRecentAppointments } from '@/api/appointment.js'
import { APPOINTMENT_STATUS_MAP, TIME_SLOT_MAP } from '@/utils/index.js'
import * as echarts from 'echarts'

const statCards = ref([
  { label: '今日预约', value: 0, icon: 'Calendar', color: '#409eff' },
  { label: '学生总数', value: 0, icon: 'User', color: '#67c23a' },
  { label: '医生总数', value: 0, icon: 'UserFilled', color: '#e6a23c' },
  { label: '待处理反馈', value: 0, icon: 'ChatDotSquare', color: '#f56c6c' }
])

const recentAppointments = ref([])
const loading = ref(false)
const deptChartRef = ref(null)
const trendChartRef = ref(null)
let deptChart = null
let trendChart = null

async function fetchDashboard() {
  try {
    const res = await getAdminStatistics()
    const data = res.data
    if (data) {
      statCards.value = [
        { label: '今日预约', value: data.todayAppointments ?? 0, icon: 'Calendar', color: '#409eff' },
        { label: '学生总数', value: data.totalPatients ?? 0, icon: 'User', color: '#67c23a' },
        { label: '医生总数', value: data.totalDoctors ?? 0, icon: 'UserFilled', color: '#e6a23c' },
        { label: '待处理反馈', value: data.pendingFeedback ?? 0, icon: 'ChatDotSquare', color: '#f56c6c' }
      ]
    }
  } catch (e) { console.error('获取仪表盘统计失败', e) }
}

async function fetchRecentAppointments() {
  try {
    loading.value = true
    const res = await getRecentAppointments()
    recentAppointments.value = res.data || []
  } catch (e) { console.error('获取最近预约失败', e) }
  finally { loading.value = false }
}

function initDeptChart(data) {
  if (!deptChartRef.value) return
  if (!deptChart) deptChart = echarts.init(deptChartRef.value)
  const keys = Object.keys(data)
  const values = Object.values(data)
  const chartData = keys.map((k, i) => ({ name: k, value: values[i] }))
  deptChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    color: ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#9b59b6', '#1abc9c', '#e74c3c', '#3498db'],
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      avoidLabelOverlap: false,
      label: { show: true, formatter: '{b}: {c}' },
      data: chartData.length > 0 ? chartData : [{ name: '暂无数据', value: 1 }]
    }]
  })
  deptChart.resize()
}

function initTrendChart(data) {
  if (!trendChartRef.value) return
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)
  const dates = data.map(d => {
    if (d.date) return d.date.substring(5)
    if (d.day) return d.day
    return ''
  })
  const counts = data.map(d => d.count ?? d.total ?? 0)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, bottom: 30 },
    xAxis: {
      type: 'category',
      data: dates.length > 0 ? dates : ['暂无数据'],
      axisLabel: { fontSize: 12 }
    },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      type: 'line',
      smooth: true,
      data: counts.length > 0 ? counts : [0],
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64,158,255,0.4)' },
          { offset: 1, color: 'rgba(64,158,255,0.05)' }
        ])
      },
      itemStyle: { color: '#409eff' },
      lineStyle: { width: 3 }
    }]
  })
  trendChart.resize()
}

function handleResize() {
  deptChart?.resize()
  trendChart?.resize()
}

async function loadCharts() {
  try {
    const [deptRes, trendRes] = await Promise.all([
      getDepartmentStats(),
      getAppointmentTrend(
        new Date(Date.now() - 6 * 86400000).toISOString().split('T')[0],
        new Date().toISOString().split('T')[0]
      )
    ])
    initDeptChart(deptRes.data || {})
    initTrendChart(trendRes.data || [])
  } catch (e) { console.error('加载图表数据失败', e) }
}

onMounted(async () => {
  await Promise.all([fetchDashboard(), fetchRecentAppointments()])
  setTimeout(() => loadCharts(), 100)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  deptChart?.dispose()
  trendChart?.dispose()
})
</script>

<style scoped>
.stat-cards { margin-bottom: 0; }
.stat-card-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.stat-label { font-size: 14px; color: #999; margin-bottom: 8px; }
.stat-value { font-size: 28px; font-weight: bold; color: #333; }
</style>
