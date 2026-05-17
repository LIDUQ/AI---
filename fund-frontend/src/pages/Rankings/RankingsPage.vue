<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import VirtualList from '../../components/VirtualList.vue'
import QuoteTag from '../../components/QuoteTag.vue'
import { fetchRankings, type RankingItem } from '../../api/modules/fundData'

const router = useRouter()

const type = ref('all')
const sortBy = ref('daily')
const page = ref(1)
const size = ref(50)
const total = ref(0)
const loading = ref(false)
const list = ref<RankingItem[]>([])

const typeOptions = [
  { label: '全部', value: 'all' },
  { label: '股票型', value: 'stock' },
  { label: '混合型', value: 'mixed' },
  { label: '指数型', value: 'index' },
]

const sortOptions = [
  { label: '日涨幅', value: 'daily' },
  { label: '近一周', value: 'week' },
  { label: '近一月', value: 'month' },
  { label: '近一年', value: 'year' },
]

async function load() {
  loading.value = true
  try {
    const res = await fetchRankings(type.value, sortBy.value, page.value, size.value)
    list.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function handleFilterChange() {
  page.value = 1
  load()
}

function goDetail(code: string) {
  router.push(`/funds/${code}`)
}

onMounted(() => {
  load()
})
</script>

<template>
  <div class="rankings-page">
    <el-card shadow="never" class="toolbar-card">
      <div class="toolbar">
        <div>
          <span class="label">类型：</span>
          <el-select v-model="type" size="small" style="width: 140px" @change="handleFilterChange">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <span class="label" style="margin-left: 12px">排序：</span>
          <el-select v-model="sortBy" size="small" style="width: 140px" @change="handleFilterChange">
            <el-option v-for="item in sortOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </div>
        <div class="tip">排行数据缓存约 30 分钟，用于提升性能与稳定性。</div>
      </div>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <div class="header-row">
          <span>基金排行（前 {{ size }} 条）</span>
          <el-tag v-if="total" size="small" type="info">共 {{ total }} 条</el-tag>
        </div>
      </template>

      <el-skeleton v-if="loading" animated :rows="6" />

      <template v-else>
        <VirtualList :items="list" :item-height="56" :height="520">
          <template #default="{ item, index }">
            <div class="row" @click="goDetail(item.fundCode)">
              <div class="col rank">{{ index + 1 }}</div>
              <div class="col name">
                <div class="title">{{ item.fundName }}</div>
                <div class="sub">{{ item.fundCode }}</div>
              </div>
              <div class="col price">{{ item.latestPrice }}</div>
              <div class="col growth">
                <QuoteTag :value="item.growthRate" />
              </div>
            </div>
          </template>
        </VirtualList>
      </template>
    </el-card>
  </div>
</template>

<style scoped>
.rankings-page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.label {
  font-size: 13px;
  color: #606266;
  margin-right: 4px;
}

.tip {
  font-size: 12px;
  color: #909399;
}

.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.row {
  display: flex;
  align-items: center;
  padding: 8px 4px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
}

.row:hover {
  background-color: #f5f7fa;
}

.col.rank {
  width: 40px;
  text-align: center;
  color: #909399;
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
  width: 100px;
  text-align: right;
}

.col.growth {
  width: 100px;
  text-align: right;
}
</style>
