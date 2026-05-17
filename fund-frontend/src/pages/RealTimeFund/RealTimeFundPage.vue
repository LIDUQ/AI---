<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import FundGroupTabs from '../../components/FundGroupTabs.vue'
import RefreshSettings from '../../components/RefreshSettings.vue'
import FundValuationTable, {
  type FundValuationItem,
} from '../../components/FundValuationTable.vue'
import { fetchRankings, type RankingItem } from '../../api/modules/fundData'
import { useFundStore } from '../../stores/fund'

const fundStore = useFundStore()

const loading = ref(false)
const allRankings = ref<RankingItem[]>([])
const lastUpdatedAt = ref<string | null>(null)

const view = ref<'all' | 'favorites' | 'group'>('all')
const activeGroupId = ref<string | null>(null)

const timerId = ref<number | null>(null)

const groupsForTabs = computed(() => {
  return fundStore.groups.map((g) => {
    const codesSet = new Set(g.fundCodes)
    const count = allRankings.value.filter((x) => codesSet.has(x.fundCode)).length
    return {
      id: g.id,
      name: g.name,
      count,
    }
  })
})

const displayItems = computed<FundValuationItem[]>(() => {
  let base = allRankings.value
  let filterCodes: string[] | null = null

  if (view.value === 'favorites') {
    filterCodes = fundStore.favorites
  } else if (view.value === 'group' && activeGroupId.value) {
    const g = fundStore.groups.find((x) => x.id === activeGroupId.value)
    if (g) {
      filterCodes = g.fundCodes
    }
  }

  if (filterCodes && filterCodes.length) {
    const set = new Set(filterCodes)
    base = base.filter((x) => set.has(x.fundCode))
  }

  const order = fundStore.order
  if (order.length) {
    const indexMap = new Map(order.map((code, idx) => [code, idx]))
    base = [...base].sort((a, b) => {
      const ia = indexMap.get(a.fundCode)
      const ib = indexMap.get(b.fundCode)
      if (ia == null && ib == null) return 0
      if (ia == null) return 1
      if (ib == null) return -1
      return ia - ib
    })
  }

  return base.map((item) => ({
    fundCode: item.fundCode,
    fundName: item.fundName,
    latestPrice: item.latestPrice,
    growthRate: item.growthRate,
  }))
})

async function loadRankings() {
  loading.value = true
  try {
    const res = await fetchRankings('all', 'daily', 1, 200)
    allRankings.value = res.list
    lastUpdatedAt.value = new Date().toLocaleTimeString()
  } catch (e) {
    ElMessage.error('实时估值数据加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

function setupTimer() {
  if (timerId.value != null) {
    window.clearInterval(timerId.value)
    timerId.value = null
  }
  if (!fundStore.autoRefresh) return

  const intervalMs = Math.min(Math.max(fundStore.refreshRate, 5), 300) * 1000
  timerId.value = window.setInterval(() => {
    void loadRankings()
  }, intervalMs)
}

function handleManualRefresh() {
  void loadRankings()
}

function handleOrderUpdate(codes: string[]) {
  fundStore.setOrder(codes)
}

function handleCreateGroup() {
  const name = window.prompt('请输入分组名称', '新分组') || '新分组'
  const id = fundStore.addGroup(name)
  view.value = 'group'
  activeGroupId.value = id
}

watch(
  () => [fundStore.refreshRate, fundStore.autoRefresh],
  () => {
    setupTimer()
  },
  { immediate: true },
)

onMounted(() => {
  if (fundStore.groups.length && !activeGroupId.value) {
    activeGroupId.value = fundStore.groups[0].id
  }
  void loadRankings()
})

onUnmounted(() => {
  if (timerId.value != null) {
    window.clearInterval(timerId.value)
  }
})
</script>

<template>
  <div class="realtime-page">
    <el-card shadow="never" class="toolbar-card">
      <div class="toolbar-top">
        <FundGroupTabs
          :view="view"
          :active-group-id="activeGroupId"
          :groups="groupsForTabs"
          :favorites-count="fundStore.favorites.length"
          @update:view="(v) => (view = v)"
          @update:active-group-id="(id: string | null) => (activeGroupId = id)"
          @create-group="handleCreateGroup"
        />
        <div class="toolbar-actions">
          <RefreshSettings
            :refresh-rate="fundStore.refreshRate"
            :auto-refresh="fundStore.autoRefresh"
            @update:refresh-rate="fundStore.setRefreshRate"
            @update:auto-refresh="fundStore.setAutoRefresh"
          />
          <el-button size="small" :loading="loading" @click="handleManualRefresh">手动刷新</el-button>
        </div>
      </div>
      <div class="toolbar-bottom">
        <el-alert
          title="估算净值与实时涨跌幅基于第三方行情，仅供参考，不构成任何投资建议。"
          type="warning"
          :closable="false"
          show-icon
        />
        <span v-if="lastUpdatedAt" class="update-time">上次更新：{{ lastUpdatedAt }}</span>
      </div>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <div class="header-row">
          <span>实时估值列表</span>
          <el-tag v-if="displayItems.length" size="small" type="info">共 {{ displayItems.length }} 条</el-tag>
        </div>
      </template>

      <el-skeleton v-if="loading && !displayItems.length" animated :rows="6" />
      <template v-else>
        <div v-if="!displayItems.length" class="empty">当前视图暂无基金，可通过搜索页添加自选或在设置中导入配置。</div>
        <FundValuationTable
          v-else
          :items="displayItems"
          :height="520"
          @update-order="handleOrderUpdate"
        />
      </template>
    </el-card>
  </div>
</template>

<style scoped>
.realtime-page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.toolbar-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.toolbar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.toolbar-bottom {
  margin-top: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
}

.update-time {
  font-size: 12px;
  color: #909399;
}

.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.empty {
  padding: 24px 8px;
  text-align: center;
  font-size: 13px;
  color: #909399;
}
</style>
