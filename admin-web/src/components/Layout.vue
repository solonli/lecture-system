<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="appStore.sidebarCollapsed ? '64px' : '220px'" class="layout-aside">
      <Sidebar />
    </el-aside>

    <el-container class="layout-main-container">
      <!-- 顶部栏 -->
      <el-header class="layout-header" height="56px">
        <Header />
      </el-header>

      <!-- 主内容区 -->
      <el-main class="layout-main">
        <Breadcrumb />
        <div class="layout-content">
          <router-view v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <keep-alive>
                <component :is="Component" />
              </keep-alive>
            </transition>
          </router-view>
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useAppStore } from '@/stores/app'
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'
import Breadcrumb from './Breadcrumb.vue'

const appStore = useAppStore()
</script>

<style scoped lang="scss">
.layout-container {
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

.layout-aside {
  background-color: $sidebar-bg;
  transition: width 0.3s ease;
  overflow: hidden;
}

.layout-main-container {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.layout-header {
  background-color: $header-bg;
  box-shadow: $header-shadow;
  padding: 0;
  display: flex;
  align-items: center;
  z-index: 10;
}

.layout-main {
  background-color: $bg-color;
  padding: $page-padding;
  overflow-y: auto;
  flex: 1;
}

.layout-content {
  margin-top: $module-gap;
}
</style>
