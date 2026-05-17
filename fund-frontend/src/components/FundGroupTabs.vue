<script setup lang="ts">
import { computed } from 'vue'

interface GroupTabItem {
  id: string
  name: string
  count?: number
}

interface Props {
  view: 'all' | 'favorites' | 'group'
  activeGroupId: string | null
  groups: GroupTabItem[]
  favoritesCount: number
}

const props = defineProps<Props>()

const emits = defineEmits<{
  (e: 'update:view', value: Props['view']): void
  (e: 'update:activeGroupId', value: string | null): void
  (e: 'create-group'): void
}>()

const activeKey = computed({
  get() {
    if (props.view === 'all') return 'all'
    if (props.view === 'favorites') return 'favorites'
    if (props.view === 'group' && props.activeGroupId) return `group:${props.activeGroupId}`
    return 'all'
  },
  set(val: string) {
    if (val === 'all') {
      emits('update:view', 'all')
      emits('update:activeGroupId', null)
      return
    }
    if (val === 'favorites') {
      emits('update:view', 'favorites')
      emits('update:activeGroupId', null)
      return
    }
    if (val.startsWith('group:')) {
      const id = val.slice('group:'.length)
      emits('update:view', 'group')
      emits('update:activeGroupId', id || null)
    }
  },
})

function handleCreateGroup() {
  emits('create-group')
}
</script>

<template>
  <div class="fund-group-tabs">
    <el-tabs v-model="activeKey" class="tabs" type="card">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane :label="`自选(${favoritesCount})`" name="favorites" />
      <el-tab-pane
        v-for="g in groups"
        :key="g.id"
        :label="g.count != null ? `${g.name}(${g.count})` : g.name"
        :name="`group:${g.id}`"
      />
    </el-tabs>
    <el-button type="primary" link class="add-btn" @click="handleCreateGroup">新建分组</el-button>
  </div>
</template>

<style scoped>
.fund-group-tabs {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.tabs {
  flex: 1;
}

.add-btn {
  white-space: nowrap;
}
</style>
