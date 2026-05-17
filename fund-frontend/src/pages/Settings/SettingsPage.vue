<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { useFundStore } from '../../stores/fund'
import RefreshSettings from '../../components/RefreshSettings.vue'

const authStore = useAuthStore()
const fundStore = useFundStore()

const exporting = ref(false)
const previewJson = ref('')
const fileInput = ref<HTMLInputElement | null>(null)

function handleToggleDark(val: boolean) {
  authStore.setDarkMode(val)
}

function handleExport() {
  try {
    exporting.value = true
    const json = fundStore.exportConfig()
    previewJson.value = json
    const blob = new Blob([json], { type: 'application/json' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `fund-config-${new Date().toISOString().slice(0, 10)}.json`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
    ElMessage.success('配置已导出为 JSON 文件')
  } catch (e) {
    ElMessage.error('导出失败')
  } finally {
    exporting.value = false
  }
}

function triggerImport() {
  fileInput.value?.click()
}

async function handleFileChange(e: Event) {
  const input = e.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  try {
    const text = await file.text()
    fundStore.importConfig(text)
    previewJson.value = text
    ElMessage.success('导入成功')
  } catch (err) {
    ElMessage.error('导入失败，请检查 JSON 格式')
  } finally {
    input.value = ''
  }
}
</script>

<template>
  <div class="settings-page">
    <el-card shadow="never">
      <template #header>
        <span>显示与主题</span>
      </template>
      <div class="row">
        <span class="label">暗色模式：</span>
        <el-switch
          :model-value="authStore.isDarkMode"
          inline-prompt
          active-text="暗色"
          inactive-text="明亮"
          @change="handleToggleDark"
        />
      </div>
      <p class="tip">暗色模式状态会保存在本地浏览器（localStorage），在所有页面生效。</p>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <span>实时估值与配置同步</span>
      </template>
      <div class="row space-between">
        <div class="left">
          <RefreshSettings
            :refresh-rate="fundStore.refreshRate"
            :auto-refresh="fundStore.autoRefresh"
            @update:refresh-rate="fundStore.setRefreshRate"
            @update:auto-refresh="fundStore.setAutoRefresh"
          />
          <p class="tip">
            当前刷新频率会作用于「实时估值」页面的自动轮询。前端同时有 30–60 秒软缓存与后端 Redis 缓存，多次请求不会频繁冲击第三方数据源。
          </p>
        </div>
        <div class="right">
          <el-space :size="8">
            <el-button type="primary" :loading="exporting" @click="handleExport">导出配置(JSON)</el-button>
            <el-button @click="triggerImport">导入配置(JSON)</el-button>
          </el-space>
          <input ref="fileInput" type="file" accept="application/json" class="file-input" @change="handleFileChange" />
        </div>
      </div>
      <div v-if="previewJson" class="preview">
        <div class="preview-title">最近一次导入/导出的配置预览：</div>
        <pre>{{ previewJson }}</pre>
      </div>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <span>说明</span>
      </template>
      <ul class="tips-list">
        <li>所有分组、自选、排序和刷新频率配置都会保存在浏览器 localStorage 中，键名为 <code>fund_realtime_config_v1</code>。</li>
        <li>未来可以通过后端的用户配置接口（如 <code>/account/preferences</code>）将这些配置同步到云端，实现多端共享。</li>
        <li>导出得到的 JSON 文件可以在其它设备的设置页中导入，实现简单的手工同步。</li>
      </ul>
    </el-card>
  </div>
</template>

<style scoped>
.settings-page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.space-between {
  justify-content: space-between;
}

.label {
  font-size: 13px;
  color: #606266;
}

.tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.file-input {
  display: none;
}

.preview {
  margin-top: 12px;
  padding: 8px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.preview-title {
  font-size: 12px;
  color: #606266;
  margin-bottom: 4px;
}

.preview pre {
  max-height: 200px;
  overflow: auto;
  font-size: 12px;
}

.tips-list {
  padding-left: 18px;
  font-size: 13px;
  color: #606266;
}

.tips-list li + li {
  margin-top: 4px;
}
</style>
