<template>
  <div class="statistics-user">
    <div class="page-card">
      <div class="flex-between">
        <h3 class="card-title">用户统计</h3>
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 240px" />
      </div>
      <el-row :gutter="16" class="stat-row">
        <el-col :span="6">
          <div class="mini-stat">
            <div class="mini-stat__value">2,580</div>
            <div class="mini-stat__label">注册用户</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="mini-stat">
            <div class="mini-stat__value">1,856</div>
            <div class="mini-stat__label">活跃用户</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="mini-stat">
            <div class="mini-stat__value">72%</div>
            <div class="mini-stat__label">活跃率</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="mini-stat">
            <div class="mini-stat__value">3.2</div>
            <div class="mini-stat__label">人均报名数</div>
          </div>
        </el-col>
      </el-row>
      <div ref="userChartRef" class="chart-container"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'

const dateRange = ref<string[]>([])
const userChartRef = ref<HTMLElement>()
let chart: echarts.ECharts | null = null

onMounted(() => {
  if (userChartRef.value) {
    chart = echarts.init(userChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['新增用户', '活跃用户', '报名用户'] },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'] },
      yAxis: { type: 'value' },
      series: [
        { name: '新增用户', type: 'bar', stack: 'total', data: [120, 150, 180, 160, 200, 250, 220, 280, 190, 230, 300, 350], itemStyle: { color: '#1890FF' } },
        { name: '活跃用户', type: 'bar', stack: 'total', data: [80, 110, 140, 120, 160, 200, 180, 220, 150, 180, 240, 280], itemStyle: { color: '#52C41A' } },
        { name: '报名用户', type: 'line', data: [60, 90, 120, 100, 140, 180, 160, 200, 130, 160, 210, 250], itemStyle: { color: '#FAAD14' } },
      ],
    })
    window.addEventListener('resize', () => chart?.resize())
  }
})

onUnmounted(() => {
  chart?.dispose()
})
</script>

<style scoped lang="scss">
.statistics-user {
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
    margin: 0;
  }

  .stat-row {
    margin: 16px 0;
  }

  .mini-stat {
    text-align: center;
    padding: 16px;
    background: $bg-color;
    border-radius: $border-radius-md;

    &__value {
      font-size: 28px;
      font-weight: 600;
      color: $primary-color;
    }

    &__label {
      font-size: $font-size-xs;
      color: $secondary-text-color;
      margin-top: 4px;
    }
  }

  .chart-container {
    width: 100%;
    height: 350px;
  }
}
</style>
