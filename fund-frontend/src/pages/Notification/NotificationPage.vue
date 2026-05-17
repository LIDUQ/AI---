<script setup lang="ts">
import { onMounted, ref } from 'vue'
import {
  fetchNotificationSetting,
  updateNotificationSetting,
  fetchNotificationRecords,
  type NotificationSetting,
  type NotificationRecord,
} from '../../api/modules/notification'
import { ElMessage } from 'element-plus'

const setting = ref<NotificationSetting | null>(null)
const records = ref<NotificationRecord[]>([])
const loadingSetting = ref(false)
const loadingRecords = ref(false)

async function loadSetting() {
  loadingSetting.value = true
  try {
    setting.value = await fetchNotificationSetting()
  } finally {
    loadingSetting.value = false
  }
}

async function loadRecords() {
  loadingRecords.value = true
  try {
    records.value = await fetchNotificationRecords()
  } finally {
    loadingRecords.value = false
  }
}

async function handleSave() {
  if (!setting.value) return
  const res = await updateNotificationSetting(setting.value)
  setting.value = res
  ElMessage.success('提醒设置已保存')
}

onMounted(() => {
  loadSetting()
  loadRecords()
})
</script>

<template>
  <div class="notification-page">
    <el-row :gutter="12">
      <el-col :xs="24" :md="10">
        <el-card shadow="never" header="提醒设置">
          <el-skeleton v-if="loadingSetting || !setting" animated :rows="3" />
          <el-form v-else label-width="120px">
            <el-form-item label="净值更新提醒">
              <el-switch v-model="setting.netValueEnabled" />
            </el-form-item>
            <el-form-item label="涨跌阈值提醒">
              <el-switch v-model="setting.thresholdEnabled" />
            </el-form-item>
            <el-form-item label="报告推送提醒">
              <el-switch v-model="setting.reportEnabled" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSave">保存</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="14">
        <el-card shadow="never" header="提醒记录">
          <el-skeleton v-if="loadingRecords" animated :rows="4" />
          <el-empty v-else-if="!records.length" description="暂无提醒记录" />
          <el-timeline v-else>
            <el-timeline-item
              v-for="item in records"
              :key="item.id"
              :timestamp="item.createdAt"
              placement="top"
            >
              <el-card shadow="hover">
                <h4>{{ item.title }}</h4>
                <p class="type">类型：{{ item.type }}</p>
                <p>{{ item.content }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.notification-page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.type {
  font-size: 12px;
  color: #909399;
}
</style>
