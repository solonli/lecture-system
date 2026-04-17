<template>
  <div class="search-form-container">
    <el-form
      ref="formRef"
      :model="modelValue"
      :inline="true"
      label-width="auto"
      class="search-form"
    >
      <slot />
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="handleSearch">
          搜索
        </el-button>
        <el-button :icon="Refresh" @click="handleReset">
          重置
        </el-button>
        <slot name="extra-buttons" />
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { Search, Refresh } from '@element-plus/icons-vue'
import type { FormInstance } from 'element-plus'

const props = defineProps<{
  modelValue: Record<string, any>
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: Record<string, any>): void
  (e: 'search'): void
  (e: 'reset'): void
}>()

const formRef = ref<FormInstance>()

function handleSearch() {
  emit('search')
}

function handleReset() {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  emit('reset')
}
</script>

<style scoped lang="scss">
.search-form-container {
  background: $white;
  border-radius: $border-radius-lg;
  box-shadow: $card-shadow;
  padding: $page-padding;
  margin-bottom: $module-gap;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 0;

  :deep(.el-form-item) {
    margin-bottom: 0;
    margin-right: 16px;
  }
}
</style>
