<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import draggable from 'vuedraggable'
import QuoteTag from './QuoteTag.vue'

export interface FundValuationItem {
  fundCode: string
  fundName: string
  latestPrice: string
  growthRate: string
}

interface Props {
  items: FundValuationItem[]
  height?: number
  itemHeight?: number
}

const props = defineProps<Props>()

const emits = defineEmits<{
  (e: 'update-order', codes: string[]): void
}>()

const allItems = ref<FundValuationItem[]>([])

watch(
  () => props.items,
  (val) => {
    allItems.value = Array.isArray(val) ? [...val] : []
  },
  { immediate: true, deep: true },
)

const containerHeight = computed(() => props.height ?? 520)
const rowHeight = computed(() => props.itemHeight ?? 56)

const scrollTop = ref(0)

const visibleCount = computed(() => Math.ceil(containerHeight.value / rowHeight.value) + 2)

const startIndex = computed(() => {
  const idx = Math.floor(scrollTop.value / rowHeight.value) - 1
  return idx < 0 ? 0 : idx
})

const endIndex = computed(() => {
  return Math.min(startIndex.value + visibleCount.value, allItems.value.length)
})

const visibleItems = computed<FundValuationItem[]>({
  get() {
    return allItems.value.slice(startIndex.value, endIndex.value)
  },
  set(newVisible) {
    const copy = [...allItems.value]
    copy.splice(startIndex.value, newVisible.length, ...newVisible)
    allItems.value = copy
  },
})

const totalHeight = computed(() => allItems.value.length * rowHeight.value)
const offsetY = computed(() => startIndex.value * rowHeight.value)

function handleScroll(e: Event) {
  const target = e.target as HTMLElement
  scrollTop.value = target.scrollTop
}

function handleDragEnd() {
  emits(
    'update-order',
    allItems.value.map((x) => x.fundCode),
  )
}
</script>

<template>
  <div class="fund-valuation-table">
    <div class="header-row">
      <div class="col drag" />
      <div class="col name">基金</div>
      <div class="col price">最新净值</div>
      <div class="col growth">估算涨跌幅</div>
    </div>
    <div class="virtual-list" :style="{ height: containerHeight + 'px' }" @scroll="handleScroll">
      <div class="virtual-list__phantom" :style="{ height: totalHeight + 'px' }">
        <div class="virtual-list__inner" :style="{ transform: `translateY(${offsetY}px)` }">
          <draggable
            v-model="visibleItems"
            item-key="fundCode"
            handle=".drag-handle"
            :ghost-class="'drag-ghost'"
            @end="handleDragEnd"
          >
            <template #item="{ element }">
              <div class="row">
                <div class="col drag">
                  <span class="drag-handle">⋮⋮</span>
                </div>
                <div class="col name">
                  <div class="title">{{ element.fundName }}</div>
                  <div class="sub">{{ element.fundCode }}</div>
                </div>
                <div class="col price">{{ element.latestPrice }}</div>
                <div class="col growth">
                  <QuoteTag :value="element.growthRate" />
                </div>
              </div>
            </template>
          </draggable>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.fund-valuation-table {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  overflow: hidden;
}

.header-row {
  display: flex;
  align-items: center;
  padding: 8px 4px;
  background-color: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
  font-size: 13px;
  color: #606266;
}

.virtual-list {
  overflow-y: auto;
}

.virtual-list__phantom {
  position: relative;
  width: 100%;
}

.virtual-list__inner {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
}

.row {
  display: flex;
  align-items: center;
  padding: 8px 4px;
  border-bottom: 1px solid #f2f2f2;
}

.row:hover {
  background-color: #f5f7fa;
}

.col.drag {
  width: 40px;
  text-align: center;
}

.drag-handle {
  cursor: grab;
  user-select: none;
}

.col.name {
  flex: 1;
}

.col.name .title {
  font-size: 14px;
  font-weight: 500;
}

.col.name .sub {
  font-size: 12px;
  color: #909399;
}

.col.price {
  width: 120px;
  text-align: right;
}

.col.growth {
  width: 120px;
  text-align: right;
}

.drag-ghost {
  opacity: 0.6;
}
</style>
