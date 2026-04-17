<template>
  <el-breadcrumb separator="/" class="breadcrumb-container">
    <transition-group name="breadcrumb">
      <el-breadcrumb-item
        v-for="(item, index) in breadcrumbs"
        :key="item.path"
      >
        <span v-if="index === breadcrumbs.length - 1" class="no-link">
          {{ item.meta?.title }}
        </span>
        <router-link v-else :to="item.path">
          {{ item.meta?.title }}
        </router-link>
      </el-breadcrumb-item>
    </transition-group>
  </el-breadcrumb>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import type { RouteLocationMatched } from 'vue-router'

const route = useRoute()

const breadcrumbs = computed(() => {
  const matched = route.matched.filter(
    (item) => item.meta && item.meta.title
  )
  // 如果第一个不是首页，添加首页
  if (matched[0]?.path !== '/dashboard') {
    matched.unshift({
      path: '/dashboard',
      meta: { title: '首页' },
    } as RouteLocationMatched)
  }
  return matched
})
</script>

<style scoped lang="scss">
.breadcrumb-container {
  padding: 12px 0;
}

.no-link {
  color: $title-color;
  font-weight: 500;
}
</style>
