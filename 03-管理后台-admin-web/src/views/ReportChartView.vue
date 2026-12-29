<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span class="card-title">月度填报量趋势</span>
        <div class="toolbar">
          <el-radio-group v-model="chartType" size="small" @change="render">
            <el-radio-button label="line">折线图</el-radio-button>
            <el-radio-button label="bar">柱状图</el-radio-button>
          </el-radio-group>
          <el-button size="small" :icon="Refresh" @click="load">刷新</el-button>
          <el-button size="small" :icon="PieChart" @click="$router.push('/report/stats')">
            统计面板
          </el-button>
        </div>
      </div>
    </template>

    <p class="desc">
      数据来自统计接口 <code>GET /api/report/stats</code> 的月度数列表，按填报时间所属月份分组统计。
    </p>
    <div ref="chartRef" class="chart"></div>
    <el-empty v-if="!monthList.length" description="暂无可视化数据" />
  </el-card>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { Refresh, PieChart } from '@element-plus/icons-vue'
import { fetchReportStats } from '@/api/report'

const chartRef = ref()
const chartType = ref('line')
const monthList = ref([])
let chart = null

onMounted(async () => {
  chart = echarts.init(chartRef.value)
  await load()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chart && chart.dispose()
})

function handleResize() {
  chart && chart.resize()
}

async function load() {
  try {
    const data = await fetchReportStats()
    monthList.value = data.monthList || []
    await nextTick()
    render()
  } catch (e) {
    // 拦截器已提示
  }
}

function render() {
  if (!chart) return
  chart.setOption(
    {
      tooltip: { trigger: 'axis' },
      grid: { left: 60, right: 30, top: 50, bottom: 50 },
      xAxis: {
        type: 'category',
        data: monthList.value.map((item) => item.month),
        boundaryGap: chartType.value === 'bar',
        axisLabel: { color: '#606266' }
      },
      yAxis: {
        type: 'value',
        name: '填报量（条）',
        minInterval: 1,
        nameTextStyle: { color: '#909399' },
        splitLine: { lineStyle: { type: 'dashed', color: '#e6e8eb' } }
      },
      series: [
        {
          name: '月度填报量',
          type: chartType.value,
          smooth: true,
          data: monthList.value.map((item) => Number(item.cnt)),
          symbolSize: 7,
          itemStyle: { color: '#409eff' },
          areaStyle: chartType.value === 'line' ? { opacity: 0.12 } : undefined
        }
      ]
    },
    true
  )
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
.toolbar {
  display: flex;
  gap: 8px;
}
.desc {
  margin: 0 0 12px;
  font-size: 13px;
  color: #909399;
}
.chart {
  width: 100%;
  height: 380px;
}
</style>
