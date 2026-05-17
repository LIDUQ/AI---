<script setup lang="ts">
import { computed, ref } from 'vue'

interface Props {
  items: any[]
  itemHeight: number
  height: number
}

const props = defineProps<Props>()

const scrollTop = ref(0)

const visibleCount = computed(() => Math.ceil(props.height / props.itemHeight) + 2)
const startIndex = computed(() => {
  const index = Math.floor(scrollTop.value / props.itemHeight) - 1
  return index < 0 ? 0 : index
})
const endIndex = computed(() => {
  return Math.min(startIndex.value + visibleCount.value, props.items.length)
})

const visibleItems = computed(() => props.items.slice(startIndex.value, endIndex.value))
const offsetY = computed(() => startIndex.value * props.itemHeight)
const totalHeight = computed(() => props.items.length * props.itemHeight)

function handleScroll(e: Event) {
  const target = e.target as HTMLElement
  scrollTop.value = target.scrollTop
}
</script>

<template>
  <div class="virtual-list" :style="{ height: height + 'px' }" @scroll="handleScroll">
    <div class="virtual-list__phantom" :style="{ height: totalHeight + 'px' }">
      <div class="virtual-list__inner" :style="{ transform: `translateY(${offsetY}px)` }">
        <div
          v-for="(item, index) in visibleItems"
          :key="startIndex + index"
          class="virtual-list__item"
        >
          <slot :item="item" :index="startIndex + index" />
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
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

.virtual-list__item {
  box-sizing: border-box;
}
</style>
