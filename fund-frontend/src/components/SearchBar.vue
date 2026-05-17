<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { Search, Close } from '@element-plus/icons-vue'
import { debounce } from '../utils/debounce'

interface Props {
  modelValue: string
  placeholder?: string
}

const props = defineProps<Props>()
const emits = defineEmits<{
  (e: 'update:modelValue', value: string): void
  (e: 'search', value: string): void
}>()

const innerValue = ref(props.modelValue)

watch(
  () => props.modelValue,
  (val) => {
    innerValue.value = val
  },
)

const emitSearch = debounce((value: string) => {
  emits('search', value)
}, 300)

function handleInput(value: string) {
  innerValue.value = value
  emits('update:modelValue', value)
  emitSearch(value)
}

const isEmpty = computed(() => !innerValue.value)
</script>

<template>
  <el-input
    :model-value="innerValue"
    :placeholder="placeholder || '输入基金名称 / 代码'"
    clearable
    class="search-bar"
    @update:model-value="handleInput"
  >
    <template #prefix>
      <el-icon><Search /></el-icon>
    </template>
    <template v-if="!isEmpty" #suffix>
      <el-icon><Close /></el-icon>
    </template>
  </el-input>
</template>

<style scoped>
.search-bar {
  max-width: 480px;
}
</style>
