<script setup lang="ts">
interface Props {
  refreshRate: number
  autoRefresh: boolean
}

const props = defineProps<Props>()

const emits = defineEmits<{
  (e: 'update:refreshRate', value: number): void
  (e: 'update:autoRefresh', value: boolean): void
}>()

const options = [5, 10, 30, 60, 120, 300]

function handleRateChange(val: number) {
  emits('update:refreshRate', val)
}

function handleAutoChange(val: boolean) {
  emits('update:autoRefresh', val)
}
</script>

<template>
  <div class="refresh-settings">
    <el-space alignment="center" :size="12">
      <span class="label">自动刷新：</span>
      <el-switch :model-value="props.autoRefresh" @change="handleAutoChange" />
      <span class="label">频率：</span>
      <el-select
        :model-value="props.refreshRate"
        size="small"
        style="width: 120px"
        @change="handleRateChange"
      >
        <el-option
          v-for="sec in options"
          :key="sec"
          :label="sec + ' 秒'"
          :value="sec"
        />
      </el-select>
      <span class="hint">支持 5–300 秒，频率越高越实时，但对后端压力越大。</span>
    </el-space>
  </div>
</template>

<style scoped>
.refresh-settings {
  display: flex;
  align-items: center;
}

.label {
  font-size: 13px;
  color: #606266;
}

.hint {
  font-size: 12px;
  color: #909399;
}
</style>
