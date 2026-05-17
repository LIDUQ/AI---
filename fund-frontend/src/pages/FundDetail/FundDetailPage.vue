<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  fetchFundDetail,
  fetchHistoryPrices,
  fetchWatchlist,
  addToWatchlist,
  removeFromWatchlist,
  type FundDetail,
  type HistoryPriceItem,
} from '../../api/modules/fundData'
import QuoteTag from '../../components/QuoteTag.vue'

const route = useRoute()
const fundCode = computed(() => (route.params.code as string) || '')

const loading = ref(false)
const detail = ref<FundDetail | null>(null)
const history = ref<HistoryPriceItem[]>([])
const inWatchlist = ref(false)

async function loadDetail() {
  if (!fundCode.value) return
  loading.value = true
  try {
    detail.value = await fetchFundDetail(fundCode.value)
    history.value = await fetchHistoryPrices(fundCode.value, '3m')
    const list = await fetchWatchlist()
    inWatchlist.value = list.some((x) => x.fundCode === fundCode.value)
  } catch (e) {
    // handled globally
  } finally {
    loading.value = false
  }
}

async function toggleWatchlist() {
  if (!detail.value) return
  if (inWatchlist.value) {
    await removeFromWatchlist(detail.value.fundCode)
    inWatchlist.value = false
  } else {
    await addToWatchlist(detail.value.fundCode)
    inWatchlist.value = true
  }
}

function showRiskNote() {
  if (!detail.value?.complianceNote) return
  ElMessageBox.alert(detail.value.complianceNote, '合规提示', { type: 'warning' })
}

onMounted(() => {
  loadDetail()
})
</script>

<template>
  <div class="fund-detail-page">
    <el-skeleton v-if="loading || !detail" animated :rows="6" />

    <template v-else>
      <el-card class="top-card" shadow="never">
        <div class="top-main">
          <div class="left">
            <div class="title">
              <span class="name">{{ detail.fundName }}</span>
              <span class="code">{{ detail.fundCode }}</span>
            </div>
            <div class="meta">
              <span>类型：{{ detail.fundType }}</span>
              <span v-if="detail.fundCompany">公司：{{ detail.fundCompany }}</span>
              <span v-if="detail.fundManager">基金经理：{{ detail.fundManager }}</span>
            </div>
            <div class="meta">
              <span v-if="detail.establishmentDate">成立日期：{{ detail.establishmentDate }}</span>
              <span v-if="detail.size">规模：{{ detail.size }}</span>
            </div>
          </div>
          <div class="right">
            <div class="price-block">
              <div class="label">最新净值</div>
              <div class="value">
                {{ detail.latestPrice?.toFixed(4) ?? '--' }}
                <span v-if="detail.priceDate" class="sub">({{ detail.priceDate }})</span>
              </div>
            </div>
            <div class="price-block">
              <div class="label">估算净值 / 涨跌幅</div>
              <div class="value">
                <span>{{ detail.estimatedPrice ?? '--' }}</span>
                <QuoteTag :value="detail.estimatedGrowthRate" />
              </div>
            </div>
            <div class="actions">
              <el-button type="primary" @click="toggleWatchlist">
                {{ inWatchlist ? '取消自选' : '加入自选' }}
              </el-button>
              <el-button type="info" text @click="showRiskNote">合规提示</el-button>
            </div>
          </div>
        </div>
        <el-alert
          class="risk-alert"
          :title="detail.complianceNote || '估算值仅供参考，不构成投资建议，基金投资需谨慎。'"
          type="warning"
          :closable="false"
          show-icon
        />
      </el-card>

      <el-row :gutter="16" class="bottom-row">
        <el-col :xs="24" :md="12">
          <el-card shadow="never" header="近 3 个月净值走势（简表）">
            <el-table :data="history" size="small" height="260">
              <el-table-column prop="date" label="日期" width="120" />
              <el-table-column prop="price" label="单位净值" />
            </el-table>
          </el-card>
        </el-col>
        <el-col v-if="detail.top10Holdings && detail.top10Holdings.length" :xs="24" :md="12">
          <el-card shadow="never" header="前十大重仓">
            <el-table :data="detail.top10Holdings || []" size="small" height="260">
              <el-table-column prop="stockCode" label="代码" width="120" />
              <el-table-column prop="stockName" label="名称" />
              <el-table-column prop="percentage" label="占比" width="100" />
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<style scoped>
.top-card {
  margin-bottom: 16px;
}

.top-main {
  display: flex;
  justify-content: space-between;
  gap: 24px;
}

.left {
  flex: 1;
}

.right {
  width: 320px;
  max-width: 100%;
}

.title {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 4px;
}

.title .name {
  font-size: 20px;
  font-weight: 600;
}

.title .code {
  font-size: 13px;
  color: #909399;
}

.meta {
  font-size: 13px;
  color: #909399;
}

.meta span + span {
  margin-left: 12px;
}

.price-block {
  margin-bottom: 8px;
}

.price-block .label {
  font-size: 12px;
  color: #909399;
}

.price-block .value {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
}

.price-block .sub {
  font-size: 12px;
  color: #909399;
}

.actions {
  margin-top: 8px;
  display: flex;
  gap: 8px;
}

.risk-alert {
  margin-top: 12px;
}

.bottom-row {
  margin-top: 8px;
}
</style>
