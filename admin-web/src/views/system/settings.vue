<template>
  <div class="system-settings">
    <el-card shadow="never">
      <template #header>
        <span class="card-header-title">全局设置</span>
      </template>

      <el-form ref="formRef" :model="form" label-width="140px" class="settings-form" v-loading="loading">
        <el-divider content-position="left">基本设置</el-divider>

        <el-form-item label="站点名称">
          <el-input v-model="form.siteName" placeholder="请输入站点名称" style="width: 400px" />
        </el-form-item>

        <el-form-item label="站点Logo">
          <ImageUpload v-model="form.logoUrls" :limit="1" :max-size="2" list-type="picture-card" tip="建议尺寸 200x60px" />
        </el-form-item>

        <el-form-item label="默认分页大小">
          <el-select v-model="form.defaultPageSize" style="width: 200px">
            <el-option :label="10" :value="10" />
            <el-option :label="20" :value="20" />
            <el-option :label="50" :value="50" />
          </el-select>
        </el-form-item>

        <el-divider content-position="left">功能设置</el-divider>

        <el-form-item label="报名审核">
          <el-switch v-model="form.enableEnrollAudit" />
          <span class="form-tip">开启后，用户报名需要管理员审核</span>
        </el-form-item>

        <el-form-item label="签到功能">
          <el-switch v-model="form.enableSignIn" />
        </el-form-item>

        <el-form-item label="签到方式" v-if="form.enableSignIn">
          <el-checkbox-group v-model="form.signInMethods">
            <el-checkbox value="manual">手动签到</el-checkbox>
            <el-checkbox value="qrcode">扫码签到</el-checkbox>
            <el-checkbox value="face">人脸签到</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="回放功能">
          <el-switch v-model="form.enableReplay" />
        </el-form-item>

        <el-form-item label="评价功能">
          <el-switch v-model="form.enableReview" />
        </el-form-item>

        <el-form-item label="通知功能">
          <el-switch v-model="form.enableNotification" />
        </el-form-item>

        <el-divider content-position="left">限制设置</el-divider>

        <el-form-item label="每人最大报名数">
          <el-input-number v-model="form.maxEnrollPerUser" :min="1" :max="100" />
          <span class="form-tip">每个用户最多可同时报名的讲座数量</span>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">保存设置</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import type { SystemSettings } from '@/types/common'

const loading = ref(false)
const saving = ref(false)

const form = reactive<SystemSettings>({
  siteName: '讲座管理系统',
  logo: '',
  logoUrls: [],
  defaultPageSize: 10,
  enableEnrollAudit: true,
  enableSignIn: true,
  signInMethods: ['manual', 'qrcode'],
  enableReplay: true,
  enableReview: true,
  enableNotification: true,
  maxEnrollPerUser: 5,
})

async function handleSave() {
  saving.value = true
  try {
    // 模拟保存
    await new Promise((resolve) => setTimeout(resolve, 1000))
    ElMessage.success('设置已保存')
  } catch {} finally {
    saving.value = false
  }
}

function handleReset() {
  ElMessage.info('已重置为默认设置')
}

onMounted(() => {
  // 加载设置
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 500)
})
</script>

<style scoped lang="scss">
.system-settings {
  .card-header-title {
    font-size: $font-size-md;
    font-weight: 600;
    color: $title-color;
  }

  .settings-form {
    max-width: 700px;
  }

  .form-tip {
    margin-left: 12px;
    font-size: $font-size-xs;
    color: $secondary-text-color;
  }
}
</style>
