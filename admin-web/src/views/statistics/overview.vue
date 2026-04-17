<template>
  <div class="statistics-overview">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard title="本月讲座数" :value="32" :icon="Reading" type="primary" :trend="15" />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard title="本月报名数" :value="1856" :icon="UserFilled" type="success" :trend="22" />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard title="平均签到率" :value="89.2" :icon="CircleCheck" type="warning" suffix="%" :trend="5" />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard title="平均评分" :value="4.7" :icon="Star" type="danger" suffix="/5" :trend="0.3" />
      </el-col>
    </el-row>

    <!-- 图表 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="12">
        <div class="page-card">
          <h3 class="card-title">月度讲座趋势</h3>
          <div ref="monthlyChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :xs="24" :lg="12">
        <div class="page-card">
          <h3 class="card-title">分类分布</h3>
          <div ref="categoryChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="12">
        <div class="page-card">
          <h3 class="card-title">报名趋势</h3>
          <div ref="enrollChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :xs="24" :lg="12">
        <div class="page-card">
          <h3 class="card-title">评分分布</h3>
          <div ref="ratingChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { Reading, UserFilled, CircleCheck, Star } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import StatCard from '@/components/StatCard.vue'

const monthlyChartRef = ref<HTMLElement>()
const categoryChartRef = ref<HTMLElement>()
const enrollChartRef = ref<HTMLElement>()
const ratingChartRef = ref<HTMLElement>()

let charts: echarts.ECharts[] = []

function initCharts() {
  // 月度讲座趋势
  if (monthlyChartRef.value) {
    const chart = echarts.init(monthlyChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'] },
      yAxis: { type: 'value' },
      series: [{ type: 'bar', data: [8, 12, 15, 10, 18, 22, 20, 25, 18, 22, 28, 32], itemStyle: { color: '#1890FF', borderRadius: [4, 4, 0, 0] } }],
    })
    charts.push(chart)
  }

  // 分类分布
  if (categoryChartRef.value) {
    const chart = echarts.init(categoryChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie', radius: ['35%', '65%'],
        data: [
          { value: 35, name: '科技', itemStyle: { color: '#1890FF' } },
          { value: 28, name: '计算机', itemStyle: { color: '#52C41A' } },
          { value: 18, name: '人文', itemStyle: { color: '#FAAD14' } },
          { value: 12, name: '创业', itemStyle: { color: '#FF4D4F' } },
          { value: 7, name: '其他', itemStyle: { color: '#722ED1' } },
        ],
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      }],
    })
    charts.push(chart)
  }

  // 报名趋势
  if (enrollChartRef.value) {
    const chart = echarts.init(enrollChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'] },
      yAxis: { type: 'value' },
      series: [{ type: 'line', smooth: true, areaStyle: { opacity: 0.3 }, data: [320, 450, 580, 420, 680, 850, 720, 950, 620, 780, 1050, 1200], itemStyle: { color: '#52C41A' } }],
    })
    charts.push(chart)
  }

  // 评分分布
  if (ratingChartRef.value) {
    const chart = echarts.init(ratingChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: ['1星', '2星', '3星', '4星', '5星'] },
      yAxis: { type: 'value' },
      series: [{ type: 'bar', data: [12, 25, 68, 185, 320], itemStyle: { color: '#FAAD14', borderRadius: [4, 4, 0, 0] } }],
    })
    charts.push(chart)
  }
}

function handleResize() {
  charts.forEach((c) => c.resize())
}

onMounted(() => {
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach((c) => c.dispose())
  charts = []
})
</script>

<style scoped lang="scss">
.statistics-overview {
  .stat-row, .chart-row {
    margin-bottom: $module-gap;
  }

  .page-card {
    background: $white;
    border-radius: $border-radius-lg;
    box-shadow: $card-shadow;
    padding: $page-padding;
  }

  .card-title {
    font-size: $font-size-md;
    font-weight: 600;
    color: $title-color;
    margin: 0 0 16px 0;
  }

  .chart-container {
    width: 100%;
    height: 300px;
  }
}
</style>
