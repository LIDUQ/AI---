<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  fetchProfitOverview,
  fetchStructure,
  fetchReports,
  generateReport,
  type ProfitOverview,
  type StructureItem,
  type ReportItem,
} from '../../api/modules/analytics'

const ACCOUNT_BOOK_ID = 1

const overview = ref<ProfitOverview | null>(null)
const overviewLoading = ref(false)

const dimension = ref('type')
const structure = ref<StructureItem[]>([])
const structureLoading = ref(false)

const reports = ref<ReportItem[]>([])
const reportsLoading = ref(false)

const reportType = ref('daily')

async function loadOverview() {
  overviewLoading.value = true
  try {
    overview.value = await fetchProfitOverview(ACCOUNT_BOOK_ID)
  } finally {
    overviewLoading.value = false
  }
}

async function loadStructure() {
  structureLoading.value = true
  try {
    structure.value = await fetchStructure(ACCOUNT_BOOK_ID, dimension.value)
  } finally {
    structureLoading.value = false
  }
}

async function loadReports() {
  reportsLoading.value = true
  try {
    const res = await fetchReports(ACCOUNT_BOOK_ID, undefined, 1, 50)
    reports.value = res.list
  } finally {
    reportsLoading.value = false
  }
}

async function handleGenerate() {
  const res = await generateReport(ACCOUNT_BOOK_ID, reportType.value)
  ElMessage.success(`已生成 ${res.type} 报告`)
  await loadReports()
}

onMounted(() => {
  loadOverview()
  loadStructure()
  loadReports()
})
</script>

<template>
  <div class="analytics-page">
    <el-row :gutter="12">
      <el-col :xs="24" :md="12">
        <el-card shadow="never" header="盈亏总览">
          <el-skeleton v-if="overviewLoading" animated :rows="4" />
          <template v-else-if="overview">
            <el-row :gutter="12">
              <el-col :span="12">
                <div class="metric-label">总资产</div>
                <div class="metric-value">{{ overview.totalAssets.toLocaleString() }} 元</div>
              </el-col>
              <el-col :span="12">
                <div class="metric-label">累计收益</div>
                <div class="metric-value">{{ overview.cumulativeProfit.toFixed(2) }} 元</div>
              </el-col>
            </el-row>
            <el-row :gutter="12" style="margin-top: 12px">
              <el-col :span="12">
                <div class="metric-label">当日收益</div>
                <div class="metric-value">{{ overview.dailyProfit.toFixed(2) }} 元</div>
              </el-col>
              <el-col :span="12">
                <div class="metric-label">当日收益率</div>
                <div class="metric-value">{{ overview.dailyReturnRate }}</div>
              </el-col>
            </el-row>
            <div class="trend">
              <div class="metric-label">近几日收益走势（示意）</div>
              <el-table :data="overview.profitTrend" size="small" height="160">
                <el-table-column prop="date" label="日期" width="140" />
                <el-table-column prop="value" label="收益" />
              </el-table>
            </div>
          </template>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="never">
          <template #header>
            <div class="header-row">
              <span>结构分析</span>
              <div>
                <el-radio-group v-model="dimension" size="small" @change="loadStructure">
                  <el-radio-button label="type">按分类</el-radio-button>
                  <el-radio-button label="platform">按平台</el-radio-button>
                </el-radio-group>
              </div>
            </div>
          </template>
          <el-skeleton v-if="structureLoading" animated :rows="4" />
          <el-table v-else :data="structure" size="small" height="260">
            <el-table-column prop="name" label="名称" />
            <el-table-column prop="ratio" label="占比">
              <template #default="{ row }">{{ (row.ratio * 100).toFixed(1) }}%</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="reports-card">
      <template #header>
        <div class="header-row">
          <span>分析报告</span>
          <div>
            <el-select v-model="reportType" size="small" style="width: 140px">
              <el-option label="日报" value="daily" />
              <el-option label="周报" value="weekly" />
              <el-option label="月报" value="monthly" />
            </el-select>
            <el-button type="primary" size="small" style="margin-left: 8px" @click="handleGenerate">
              生成报告
            </el-button>
          </div>
        </div>
      </template>
      <el-table :data="reports" size="small" :loading="reportsLoading" height="260">
        <el-table-column prop="type" label="类型" width="100" />
        <el-table-column prop="generatedAt" label="生成时间" width="160" />
        <el-table-column prop="summary" label="摘要" />
        <el-table-column label="链接" width="120">
          <template #default="{ row }">
            <el-link :href="row.fileUrl" target="_blank" type="primary">查看</el-link>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.analytics-page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.metric-label {
  font-size: 12px;
  color: #909399;
}

.metric-value {
  margin-top: 4px;
  font-size: 18px;
  font-weight: 600;
}

.trend {
  margin-top: 12px;
}

.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.reports-card {
  margin-top: 8px;
}
</style>
