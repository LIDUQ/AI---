<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchHomeOverview, type HomeOverview } from '../../api/modules/account'
import FundCard from '../../components/FundCard.vue'
import QuoteTag from '../../components/QuoteTag.vue'

const loading = ref(false)
const overview = ref<HomeOverview | null>(null)
const lastUpdated = ref<string>('')

async function load() {
  loading.value = true
  try {
    overview.value = await fetchHomeOverview()
    lastUpdated.value = new Date().toLocaleString()
  } catch (e) {
    // 错误已统一处理
  } finally {
    loading.value = false
  }
}

function handleRefresh() {
  load()
  ElMessage.success('已刷新首页数据')
}

onMounted(() => {
  load()
})
</script>

<template>
  <div class="home-page">
    <el-row justify="space-between" align="middle" class="home-toolbar">
      <el-col>
        <h2>持仓总览</h2>
        <div class="sub">数据更新时间：{{ lastUpdated || '加载中...' }}</div>
      </el-col>
      <el-col>
        <el-button :loading="loading" type="primary" @click="handleRefresh">刷新</el-button>
      </el-col>
    </el-row>

    <el-skeleton v-if="!overview" animated :rows="4" />

    <template v-else>
      <el-row :gutter="16" class="home-summary">
        <el-col :xs="12" :sm="12" :md="6">
          <el-card shadow="hover">
            <div class="metric-label">总资产</div>
            <div class="metric-value">{{ overview.totalAssets.toLocaleString() }} 元</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6">
          <el-card shadow="hover">
            <div class="metric-label">当日收益</div>
            <div class="metric-value">
              <QuoteTag :value="overview.dailyProfit.toFixed(2)" />
            </div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6">
          <el-card shadow="hover">
            <div class="metric-label">累计收益</div>
            <div class="metric-value">{{ overview.cumulativeProfit.toFixed(2) }} 元</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6">
          <el-card shadow="hover">
            <div class="metric-label">持仓基金数</div>
            <div class="metric-value">{{ overview.holdingsCount }}</div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="home-bottom">
        <el-col :xs="24" :md="16">
          <el-card shadow="never" header="市场热点基金">
            <div v-if="!overview.hotFunds.length" class="empty">暂无数据</div>
            <div v-else>
              <el-row :gutter="12">
                <el-col v-for="item in overview.hotFunds" :key="item.fundCode" :xs="24" :sm="12">
                  <FundCard
                    :fund-code="item.fundCode"
                    :fund-name="item.fundName"
                    :estimated-growth-rate="item.growthRate"
                    @click="() => $router.push(`/funds/${item.fundCode}`)"
                  />
                </el-col>
              </el-row>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :md="8">
          <el-alert
            v-if="overview.riskNotice"
            :title="overview.riskNotice"
            type="warning"
            :closable="false"
          />
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<style scoped>
.home-toolbar {
  margin-bottom: 16px;
}

.home-toolbar .sub {
  font-size: 12px;
  color: #909399;
}

.home-summary {
  margin-bottom: 16px;
}

.metric-label {
  font-size: 12px;
  color: #909399;
}

.metric-value {
  margin-top: 8px;
  font-size: 18px;
  font-weight: 600;
}

.home-bottom .empty {
  color: #909399;
}
</style>
