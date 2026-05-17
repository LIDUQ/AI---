<script setup lang="ts">
import QuoteTag from './QuoteTag.vue'

interface Props {
  fundCode: string
  fundName: string
  fundType?: string
  estimatedGrowthRate?: string | null
}

const props = defineProps<Props>()

const emits = defineEmits<{
  (e: 'click', code: string): void
}>()

function handleClick() {
  emits('click', props.fundCode)
}
</script>

<template>
  <el-card class="fund-card" shadow="hover" @click="handleClick">
    <div class="fund-card__main">
      <div class="fund-card__title">
        <span class="name">{{ fundName }}</span>
        <span class="code">{{ fundCode }}</span>
      </div>
      <div class="fund-card__meta">
        <span class="type">{{ fundType || '——' }}</span>
        <QuoteTag :value="estimatedGrowthRate" />
      </div>
    </div>
  </el-card>
</template>

<style scoped>
.fund-card {
  cursor: pointer;
  margin-bottom: 8px;
}

.fund-card__main {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.fund-card__title {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.fund-card__title .name {
  font-weight: 600;
}

.fund-card__title .code {
  font-size: 12px;
  color: #909399;
}

.fund-card__meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #909399;
}
</style>
