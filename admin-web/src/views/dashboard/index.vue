<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard
          title="总讲座数"
          :value="overview.totalLectures"
          :icon="Reading"
          type="primary"
          :trend="12.5"
        />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard
          title="总报名数"
          :value="overview.totalEnrollments"
          :icon="UserFilled"
          type="success"
          :trend="8.2"
        />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard
          title="总签到率"
          :value="overview.totalSignInRate"
          :icon="CircleCheck"
          type="warning"
          suffix="%"
          :trend="3.1"
        />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard
          title="平均评分"
          :value="overview.averageRating"
          :icon="Star"
          type="danger"
          suffix="/5"
          :trend="-0.5"
        />
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="16">
        <div class="page-card">
          <h3 class="card-title">讲座趋势</h3>
          <div ref="trendChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :xs="24" :lg="8">
        <div class="page-card">
          <h3 class="card-title">分类分布</h3>
          <div ref="pieChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="12">
        <div class="page-card">
          <h3 class="card-title">热门讲座</h3>
          <div ref="barChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :xs="24" :lg="12">
        <div class="page-card">
          <div class="flex-between">
            <h3 class="card-title">待办事项</h3>
            <el-badge :value="pendingItems.length" type="danger" />
          </div>
          <div class="todo-list">
            <div
              v-for="item in pendingItems"
              :key="item.id"
              class="todo-item"
            >
              <div class="todo-info">
                <el-tag :type="getTodoType(item.type)" size="small">
                  {{ item.type }}
                </el-tag>
                <span class="todo-title">{{ item.title }}</span>
              </div>
              <span class="todo-time">{{ item.createTime }}</span>
            </div>
            <el-empty v-if="pendingItems.length === 0" description="暂无待办事项" :image-size="60" />
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 最近讲座 -->
    <div class="page-card">
      <div class="flex-between">
        <h3 class="card-title">最近讲座</h3>
        <el-button type="primary" link @click="$router.push('/lecture/list')">
          查看全部 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
      <el-table :data="recentLectures" stripe style="width: 100%">
        <el-table-column prop="title" label="讲座名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="speaker" label="主讲人" width="120" />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="location" label="地点" width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getLectureStatusType(row.status)" size="small">
              {{ formatLectureStatus(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="$router.push(`/lecture/detail/${row.id}`)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, markRaw } from 'vue'
import { Reading, UserFilled, CircleCheck, Star, ArrowRight } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import StatCard from '@/components/StatCard.vue'
import { formatLectureStatus, getLectureStatusType } from '@/utils/format'
import type { StatisticsOverview, PendingItem } from '@/types/common'

const trendChartRef = ref<HTMLElement>()
const pieChartRef = ref<HTMLElement>()
const barChartRef = ref<HTMLElement>()

let trendChart: echarts.ECharts | null = null
let pieChart: echarts.ECharts | null = null
let barChart: echarts.ECharts | null = null

// 模拟数据
const overview = ref({
  totalLectures: 128,
  totalEnrollments: 5620,
  totalSignInRate: 87.5,
  averageRating: 4.6,
})

const pendingItems = ref<PendingItem[]>([
  { id: 1, type: '报名审核', title: '张三 报名了"人工智能前沿"', description: '', createTime: '2024-01-15 10:30' },
  { id: 2, type: '报名审核', title: '李四 报名了"大数据技术"', description: '', createTime: '2024-01-15 10:25' },
  { id: 3, type: '评价回复', title: '王五 评论了"机器学习入门"', description: '', createTime: '2024-01-15 09:45' },
  { id: 4, type: '讲座审核', title: '新讲座"量子计算基础"待审核', description: '', createTime: '2024-01-15 09:00' },
])

const recentLectures = ref([
  { id: 1, title: '人工智能前沿技术讲座', category: '科技', speaker: '张教授', startTime: '2024-01-20 14:00', location: '图书馆报告厅', status: 3 },
  { id: 2, title: '大数据分析与应用', category: '计算机', speaker: '李教授', startTime: '2024-01-22 09:00', location: '教学楼A201', status: 2 },
  { id: 3, title: '机器学习入门与实践', category: '计算机', speaker: '王教授', startTime: '2024-01-18 14:00', location: '科技楼B301', status: 5 },
  { id: 4, title: '区块链技术与应用', category: '科技', speaker: '赵教授', startTime: '2024-01-25 10:00', location: '图书馆报告厅', status: 2 },
  { id: 5, title: '创新创业经验分享', category: '创业', speaker: '陈总', startTime: '2024-01-19 15:00', location: '创新创业中心', status: 4 },
])

function getTodoType(type: string) {
  const map: Record<string, string> = {
    '报名审核': 'warning',
    '评价回复': 'primary',
    '讲座审核': 'danger',
  }
  return map[type] || 'info'
}

function initTrendChart() {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '讲座数量',
        type: 'line',
        smooth: true,
        areaStyle: { opacity: 0.3 },
        data: [8, 12, 15, 10, 18, 22, 20, 25, 18, 22, 28, 30],
        itemStyle: { color: '#1890FF' },
      },
      {
        name: '报名人数',
        type: 'line',
        smooth: true,
        areaStyle: { opacity: 0.3 },
        data: [120, 280, 350, 200, 420, 580, 500, 650, 380, 520, 700, 800],
        itemStyle: { color: '#52C41A' },
      },
    ],
  }
  trendChart.setOption(option)
}

function initPieChart() {
  if (!pieChartRef.value) return
  pieChart = echarts.init(pieChartRef.value)
  const option = {
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false, position: 'center' },
        emphasis: {
          label: { show: true, fontSize: 16, fontWeight: 'bold' },
        },
        data: [
          { value: 35, name: '科技' },
          { value: 28, name: '计算机' },
          { value: 18, name: '人文' },
          { value: 12, name: '创业' },
          { value: 7, name: '其他' },
        ],
      },
    ],
  }
  pieChart.setOption(option)
}

function initBarChart() {
  if (!barChartRef.value) return
  barChart = echarts.init(barChartRef.value)
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: {
      type: 'category',
      data: ['量子计算基础', 'AI前沿技术', '大数据分析', '机器学习入门', '区块链应用'],
      axisLabel: { width: 100, overflow: 'truncate' },
    },
    series: [
      {
        type: 'bar',
        data: [320, 280, 250, 220, 180],
        itemStyle: {
          borderRadius: [0, 4, 4, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#1890FF' },
            { offset: 1, color: '#36CFC9' },
          ]),
        },
      },
    ],
  }
  barChart.setOption(option)
}

function handleResize() {
  trendChart?.resize()
  pieChart?.resize()
  barChart?.resize()
}

onMounted(() => {
  initTrendChart()
  initPieChart()
  initBarChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  pieChart?.dispose()
  barChart?.dispose()
})
</script>

<style scoped lang="scss">
.dashboard-container {
  .stat-row {
    margin-bottom: $module-gap;
  }

  .chart-row {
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

  .todo-list {
    max-height: 300px;
    overflow-y: auto;
  }

  .todo-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;

    &:last-child {
      border-bottom: none;
    }
  }

  .todo-info {
    display: flex;
    align-items: center;
    gap: 8px;
    flex: 1;
    min-width: 0;
  }

  .todo-title {
    font-size: $font-size-base;
    color: $text-color;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .todo-time {
    font-size: $font-size-xs;
    color: $secondary-text-color;
    flex-shrink: 0;
    margin-left: 16px;
  }
}
</style>
