<template>
  <div class="lecture-calendar">
    <el-card shadow="never">
      <template #header>
        <div class="flex-between">
          <span class="card-header-title">讲座日历</span>
          <el-button type="primary" :icon="Plus" @click="$router.push('/lecture/create')">创建讲座</el-button>
        </div>
      </template>
      <el-calendar v-model="calendarDate">
        <template #date-cell="{ data }">
          <div class="calendar-cell">
            <span class="calendar-date">{{ data.day.split('-')[2] }}</span>
            <div v-if="getLecturesByDate(data.day).length" class="calendar-lectures">
              <div
                v-for="lecture in getLecturesByDate(data.day).slice(0, 3)"
                :key="lecture.id"
                class="calendar-lecture-item"
                @click="$router.push(`/lecture/detail/${lecture.id}`)"
              >
                <span class="lecture-dot" :style="{ backgroundColor: getStatusColor(lecture.status) }"></span>
                <span class="lecture-title">{{ lecture.title }}</span>
              </div>
              <div v-if="getLecturesByDate(data.day).length > 3" class="calendar-more">
                +{{ getLecturesByDate(data.day).length - 3 }} 更多
              </div>
            </div>
          </div>
        </template>
      </el-calendar>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import type { Lecture } from '@/types/lecture'

const calendarDate = ref(new Date())

// 模拟数据
const lectures = ref<Lecture[]>([
  { id: 1, title: '人工智能前沿', startTime: '2024-01-20 14:00', endTime: '2024-01-20 16:00', status: 3, category: '科技', type: 'offline', description: '', coverImage: '', speaker: '张教授', speakerId: 1, speakerTitle: '教授', speakerOrg: '清华大学', location: '图书馆', capacity: 200, enrolledCount: 150, signCount: 0, tags: [], enrollRule: 'free', enrollStartTime: '', enrollEndTime: '', replayUrl: '', materials: [], createTime: '', updateTime: '' },
  { id: 2, title: '大数据分析', startTime: '2024-01-22 09:00', endTime: '2024-01-22 11:00', status: 2, category: '计算机', type: 'offline', description: '', coverImage: '', speaker: '李教授', speakerId: 2, speakerTitle: '副教授', speakerOrg: '北京大学', location: '教学楼A201', capacity: 150, enrolledCount: 80, signCount: 0, tags: [], enrollRule: 'free', enrollStartTime: '', enrollEndTime: '', replayUrl: '', materials: [], createTime: '', updateTime: '' },
  { id: 3, title: '机器学习入门', startTime: '2024-01-25 14:00', endTime: '2024-01-25 16:30', status: 2, category: '计算机', type: 'online', description: '', coverImage: '', speaker: '王教授', speakerId: 3, speakerTitle: '教授', speakerOrg: '浙江大学', location: '线上', capacity: 500, enrolledCount: 300, signCount: 0, tags: [], enrollRule: 'free', enrollStartTime: '', enrollEndTime: '', replayUrl: '', materials: [], createTime: '', updateTime: '' },
])

function getLecturesByDate(dateStr: string): Lecture[] {
  return lectures.value.filter((l) => l.startTime.startsWith(dateStr))
}

function getStatusColor(status: number): string {
  const map: Record<number, string> = {
    0: '#909399', 1: '#E6A23C', 2: '#67C23A',
    3: '#409EFF', 4: '#409EFF', 5: '#909399', 6: '#F56C6C',
  }
  return map[status] || '#909399'
}
</script>

<style scoped lang="scss">
.lecture-calendar {
  .card-header-title {
    font-size: $font-size-md;
    font-weight: 600;
    color: $title-color;
  }

  .calendar-cell {
    height: 100%;
    min-height: 80px;
  }

  .calendar-date {
    font-weight: 600;
    color: $title-color;
  }

  .calendar-lectures {
    margin-top: 4px;
  }

  .calendar-lecture-item {
    display: flex;
    align-items: center;
    gap: 4px;
    padding: 1px 0;
    cursor: pointer;
    font-size: 12px;
  }

  .lecture-dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    flex-shrink: 0;
  }

  .lecture-title {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    color: $text-color;
  }

  .calendar-more {
    font-size: 12px;
    color: $secondary-text-color;
    padding-left: 10px;
  }
}
</style>
