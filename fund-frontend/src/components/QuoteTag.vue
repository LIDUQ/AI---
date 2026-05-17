<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  value?: string | number | null
}

const props = defineProps<Props>()

const display = computed(() => {
  if (props.value === null || props.value === undefined || props.value === '') return '--'
  return String(props.value)
})

const isPositive = computed(() => {
  const v = Number(String(props.value).replace('%', ''))
  return !Number.isNaN(v) && v > 0
})

const isNegative = computed(() => {
  const v = Number(String(props.value).replace('%', ''))
  return !Number.isNaN(v) && v < 0
})
</script>

<template>
  <span
    class="quote-tag"
    :class="{
      'quote-tag--up': isPositive,
      'quote-tag--down': isNegative,
    }"
  >
    {{ display }}
  </span>
</template>

<style scoped>
.quote-tag {
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
  color: #606266;
  background-color: #f4f4f5;
}

.quote-tag--up {
  color: #f56c6c;
  background-color: #fde2e2;
}

.quote-tag--down {
  color: #67c23a;
  background-color: #e1f3d8;
}
</style>
