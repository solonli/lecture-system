<template>
  <div class="statistics-ranking">
    <el-row :gutter="16">
      <el-col :xs="24" :lg="12">
        <div class="page-card">
          <h3 class="card-title">热门讲座排行</h3>
          <div class="ranking-list">
            <div v-for="(item, index) in hotLectures" :key="index" class="ranking-item">
              <span class="ranking-index" :class="{ top: index < 3 }">{{ index + 1 }}</span>
              <div class="ranking-info">
                <span class="ranking-name">{{ item.title }}</span>
                <span class="ranking-speaker">{{ item.speaker }}</span>
              </div>
              <span class="ranking-value">{{ item.count }} 人报名</span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :lg="12">
        <div class="page-card">
          <h3 class="card-title">活跃用户排行</h3>
          <div class="ranking-list">
            <div v-for="(item, index) in activeUsers" :key="index" class="ranking-item">
              <span class="ranking-index" :class="{ top: index < 3 }">{{ index + 1 }}</span>
              <div class="ranking-info">
                <span class="ranking-name">{{ item.name }}</span>
                <span class="ranking-speaker">{{ item.department }}</span>
              </div>
              <span class="ranking-value">参加 {{ item.count }} 场</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="mt-16">
      <el-col :span="24">
        <div class="page-card">
          <h3 class="card-title">专家评分排行</h3>
          <el-table :data="expertRanking" stripe>
            <el-table-column label="排名" width="80" align="center">
              <template #default="{ $index }">
                <span class="ranking-index" :class="{ top: $index < 3 }">{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="专家姓名" width="120" />
            <el-table-column prop="title" label="职称" width="120" />
            <el-table-column prop="organization" label="单位" width="180" />
            <el-table-column prop="lectureCount" label="讲座数" width="100" align="center" />
            <el-table-column prop="avgRating" label="平均评分" width="120" align="center">
              <template #default="{ row }">
                <el-rate v-model="row.avgRating" disabled show-score />
              </template>
            </el-table-column>
            <el-table-column prop="totalEnrollments" label="总报名数" width="120" align="center" />
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const hotLectures = ref([
  { title: '人工智能前沿技术讲座', speaker: '张教授', count: 320 },
  { title: '大数据分析与应用', speaker: '李教授', count: 280 },
  { title: '机器学习入门与实践', speaker: '王教授', count: 250 },
  { title: '区块链技术与应用', speaker: '赵教授', count: 220 },
  { title: '创新创业经验分享', speaker: '陈总', count: 180 },
  { title: '量子计算基础', speaker: '刘教授', count: 150 },
  { title: '物联网技术前沿', speaker: '孙教授', count: 130 },
  { title: '网络安全攻防实践', speaker: '周教授', count: 110 },
])

const activeUsers = ref([
  { name: '张三', department: '计算机学院', count: 18 },
  { name: '李四', department: '数学学院', count: 15 },
  { name: '王五', department: '物理学院', count: 14 },
  { name: '赵六', department: '电子学院', count: 12 },
  { name: '钱七', department: '经济学院', count: 11 },
  { name: '孙八', department: '文学院', count: 10 },
  { name: '周九', department: '化学学院', count: 9 },
  { name: '吴十', department: '生物学院', count: 8 },
])

const expertRanking = ref([
  { name: '张教授', title: '教授', organization: '清华大学', lectureCount: 25, avgRating: 4.9, totalEnrollments: 3200 },
  { name: '李教授', title: '副教授', organization: '北京大学', lectureCount: 18, avgRating: 4.8, totalEnrollments: 2800 },
  { name: '王教授', title: '教授', organization: '浙江大学', lectureCount: 22, avgRating: 4.7, totalEnrollments: 2500 },
  { name: '赵教授', title: '教授', organization: '复旦大学', lectureCount: 15, avgRating: 4.6, totalEnrollments: 2200 },
  { name: '刘教授', title: '副教授', organization: '上海交大', lectureCount: 12, avgRating: 4.5, totalEnrollments: 1800 },
])
</script>

<style scoped lang="scss">
.statistics-ranking {
  .mt-16 {
    margin-top: $module-gap;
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

  .ranking-list {
    display: flex;
    flex-direction: column;
  }

  .ranking-item {
    display: flex;
    align-items: center;
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;

    &:last-child {
      border-bottom: none;
    }
  }

  .ranking-index {
    width: 28px;
    height: 28px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: $font-size-xs;
    font-weight: 600;
    color: $secondary-text-color;
    background: $bg-color;
    flex-shrink: 0;

    &.top {
      background: linear-gradient(135deg, #FFD700, #FFA500);
      color: $white;
    }
  }

  .ranking-info {
    flex: 1;
    margin-left: 12px;
    min-width: 0;
  }

  .ranking-name {
    display: block;
    font-size: $font-size-base;
    color: $title-color;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .ranking-speaker {
    font-size: $font-size-xs;
    color: $secondary-text-color;
  }

  .ranking-value {
    font-size: $font-size-base;
    font-weight: 600;
    color: $primary-color;
    flex-shrink: 0;
    margin-left: 16px;
  }
}
</style>
