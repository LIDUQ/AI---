<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import SearchBar from '../../components/SearchBar.vue'
import FundCard from '../../components/FundCard.vue'
import VirtualList from '../../components/VirtualList.vue'
import {
  searchFunds,
  fetchSearchHistory,
  clearSearchHistory,
  fetchHotSearch,
  type FundSearchItem,
} from '../../api/modules/fundData'

const router = useRouter()

const keyword = ref('')
const loading = ref(false)
const funds = ref<FundSearchItem[]>([])
const searchHistory = ref<string[]>([])
const hotKeywords = ref<string[]>([])

async function loadHistory() {
  try {
    searchHistory.value = await fetchSearchHistory()
    hotKeywords.value = await fetchHotSearch()
  } catch (e) {
    // ignore
  }
}

async function doSearch(value: string) {
  if (!value) {
    funds.value = []
    return
  }
  loading.value = true
  try {
    funds.value = await searchFunds(value, 50)
  } catch (e) {
    // handled globally
  } finally {
    loading.value = false
  }
}

function handleSearch(value: string) {
  keyword.value = value
  void doSearch(value)
}

function handleHistoryClick(value: string) {
  keyword.value = value
  void doSearch(value)
}

async function handleClearHistory() {
  await clearSearchHistory()
  searchHistory.value = []
}

function goDetail(code: string) {
  router.push(`/funds/${code}`)
}

onMounted(() => {
  loadHistory()
})
</script>

<template>
  <div class="funds-page">
    <el-card class="search-card" shadow="never">
      <div class="search-row">
        <SearchBar v-model="keyword" @search="handleSearch" />
      </div>
      <div class="tags-row">
        <div class="tags-group">
          <span class="tags-label">搜索历史：</span>
          <template v-if="searchHistory.length">
            <el-tag
              v-for="item in searchHistory"
              :key="item"
              size="small"
              class="tag"
              @click="handleHistoryClick(item)"
            >
              {{ item }}
            </el-tag>
            <el-link type="info" :underline="false" class="clear-link" @click="handleClearHistory">
              清空
            </el-link>
          </template>
          <span v-else class="empty">暂无</span>
        </div>
        <div class="tags-group">
          <span class="tags-label">热门搜索：</span>
          <template v-if="hotKeywords.length">
            <el-tag
              v-for="item in hotKeywords"
              :key="item"
              size="small"
              class="tag hot"
              @click="handleHistoryClick(item)"
            >
              {{ item }}
            </el-tag>
          </template>
          <span v-else class="empty">暂无</span>
        </div>
      </div>
    </el-card>

    <el-card class="list-card" shadow="never">
      <template #header>
        <div class="list-header">
          <span>基金列表</span>
          <el-tag v-if="funds.length" type="info" size="small">{{ funds.length }} 条结果</el-tag>
        </div>
      </template>

      <el-skeleton v-if="loading" animated :rows="4" />

      <template v-else>
        <div v-if="!funds.length" class="empty">请输入关键词开始搜索</div>
        <VirtualList v-else :items="funds" :item-height="82" :height="500">
          <template #default="{ item }">
            <FundCard
              :fund-code="item.fundCode"
              :fund-name="item.fundName"
              :fund-type="item.fundType"
              :estimated-growth-rate="item.estimatedGrowthRate"
              @click="goDetail"
            />
          </template>
        </VirtualList>
      </template>
    </el-card>
  </div>
</template>

<style scoped>
.funds-page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.search-card {
  margin-bottom: 8px;
}

.search-row {
  margin-bottom: 12px;
}

.tags-row {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.tags-group {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}

.tags-label {
  font-size: 13px;
  color: #909399;
  margin-right: 4px;
}

.tag {
  margin-right: 4px;
  margin-bottom: 4px;
  cursor: pointer;
}

.tag.hot {
  border-color: #f56c6c;
  color: #f56c6c;
}

.clear-link {
  margin-left: 4px;
}

.empty {
  font-size: 13px;
  color: #c0c4cc;
}

.list-card {
  min-height: 200px;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
