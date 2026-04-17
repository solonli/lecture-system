<template>
  <div class="statistics-lecture">
    <div class="page-card">
      <div class="flex-between">
        <h3 class="card-title">讲座统计</h3>
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 240px" />
      </div>
      <el-row :gutter="16" class="stat-row">
        <el-col :span="6">
          <div class="mini-stat">
            <div class="mini-stat__value">128</div>
            <div class="mini-stat__label">总讲座数</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="mini-stat">
            <div class="mini-stat__value">45</div>
            <div class="mini-stat__label">进行中</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="mini-stat">
            <div class="mini-stat__value">72</div>
            <div class="mini-stat__label">已结束</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="mini-stat">
            <div class="mini-stat__value">11</div>
            <div class="mini-stat__label">已取消</div>
          </div>
        </el-col>
      </el-row>
      <div ref="lectureChartRef" class="chart-container"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'

const dateRange = ref<string[]>([])
const lectureChartRef = ref<HTMLElement>()
let chart: echarts.ECharts | null = null

onMounted(() => {
  if (lectureChartRef.value) {
    chart = echarts.init(lectureChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['讲座数', '报名数', '签到数'] },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'] },
      yAxis: { type: 'value' },
      series: [
        { name: '讲座数', type: 'bar', data: [8, 12, 15, 10, 18, 22, 20, 25, 18, 22, 28, 32], itemStyle: { color: '#1890FF' } },
        { name: '报名数', type: 'line', data: [120, 280, 350, 200, 420, 580, 500, 650, 380, 520, 700, 800], itemStyle: { color: '#52C41A' } },
        { name: '签到数', type: 'line', data: [100, 240, 310, 170, 380, 520, 450, 590, 340, 460, 630, 720], itemStyle: { color: '#FAAD14' } },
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
.statistics-lecture {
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
