<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span class="card-title">数据统计面板</span>
        <el-button size="small" :icon="Refresh" @click="loadStats">刷新</el-button>
      </div>
    </template>

    <!-- 统计卡片：总量 / 待审核 / 已通过 / 已驳回 -->
    <el-row :gutter="14" class="stat-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">填报总量</div>
          <div class="stat-value">{{ total }} <em>条</em></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">待审核</div>
          <div class="stat-value warning">{{ statusCount[0] }} <em>条</em></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">已通过</div>
          <div class="stat-value success">{{ statusCount[1] }} <em>条</em></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">已驳回</div>
          <div class="stat-value danger">{{ statusCount[2] }} <em>条</em></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 业务量柱状图 -->
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span class="sub-title">业务量统计（柱状图）</span></template>
          <div ref="barRef" class="chart"></div>
        </el-card>
      </el-col>
      <!-- 审核状态占比饼图 -->
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span class="sub-title">审核状态占比（饼图）</span></template>
          <div ref="pieRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>
  </el-card>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { Refresh } from '@element-plus/icons-vue'
import { fetchReportStats } from '@/api/report'

// 两个图表容器
const barRef = ref()
const pieRef = ref()
let barChart = null
let pieChart = null

// 统计数据
const monthList = ref([])   // 按月业务量 [{month, cnt}]
const statusList = ref([])  // 状态分布 [{status, cnt}]

// 审核状态映射
const STATUS_TEXT = { 0: '待审核', 1: '已通过', 2: '已驳回' }

// 总量 = 各状态数量之和
const total = computed(() =>
  statusList.value.reduce((sum, item) => sum + Number(item.cnt), 0)
)

// 按状态取数量，缺省补 0
const statusCount = computed(() => {
  const map = { 0: 0, 1: 0, 2: 0 }
  statusList.value.forEach((item) => {
    map[item.status] = Number(item.cnt)
  })
  return map
})

onMounted(async () => {
  await loadStats()
  barChart = echarts.init(barRef.value)
  pieChart = echarts.init(pieRef.value)
  renderBar()
  renderPie()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  barChart && barChart.dispose()
  pieChart && pieChart.dispose()
})

function handleResize() {
  barChart && barChart.resize()
  pieChart && pieChart.resize()
}

// 请求统计接口：GET /api/report/stats
async function loadStats() {
  const data = await fetchReportStats()
  monthList.value = data.monthList || []
  statusList.value = data.statusList || []
  renderBar()
  renderPie()
}

// 业务量柱状图：X 轴月份，Y 轴数量
function renderBar() {
  if (!barChart) return
  barChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 30, bottom: 40 },
    xAxis: {
      type: 'category',
      data: monthList.value.map((item) => item.month),
      axisLabel: { color: '#606266' }
    },
    yAxis: {
      type: 'value',
      name: '数量（条）',
      minInterval: 1
    },
    series: [{
      name: '业务量',
      type: 'bar',
      data: monthList.value.map((item) => item.cnt),
      itemStyle: { color: '#409eff', borderRadius: [4, 4, 0, 0] }
    }]
  })
}

// 状态占比饼图：把 0/1/2 映射为中文标签
function renderPie() {
  if (!pieChart) return
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}：{c} 条（{d}%）' },
    legend: { bottom: 0 },
    series: [{
      name: '审核状态',
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '45%'],
      label: { formatter: '{b}\n{c} 条' },
      data: statusList.value.map((item) => ({
        name: STATUS_TEXT[item.status] || '未知',
        value: Number(item.cnt)
      })),
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 }
    }]
  })
}
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
}
.sub-title {
  font-size: 14px;
  font-weight: 600;
  color: #1f2d3d;
}
.stat-row {
  margin-bottom: 14px;
}
.stat-card {
  border-radius: 8px;
}
.stat-label {
  font-size: 13px;
  color: #909399;
}
.stat-value {
  margin-top: 6px;
  font-size: 24px;
  font-weight: 600;
  color: #1f2d3d;
}
.stat-value em {
  font-size: 13px;
  font-style: normal;
  font-weight: 400;
  color: #909399;
}
.stat-value.warning { color: #e6a23c; }
.stat-value.success { color: #67c23a; }
.stat-value.danger { color: #f56c6c; }
.chart {
  width: 100%;
  height: 320px;
}
</style>
