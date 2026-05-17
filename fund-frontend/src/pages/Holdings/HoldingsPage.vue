<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import HoldingForm from '../../components/HoldingForm.vue'
import {
  fetchHoldings,
  fetchHistoryHoldings,
  fetchHoldingsByCategory,
  fetchHoldingsByPlatform,
  createHolding,
  updateHolding,
  deleteHolding,
  restoreHolding,
  batchImportHoldings,
  refreshHoldings,
  type Holding,
  type HoldingCreateRequest,
} from '../../api/modules/portfolio'

const ACCOUNT_BOOK_ID = 1

const loading = ref(false)
const list = ref<Holding[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(20)

const historyVisible = ref(false)
const historyList = ref<Holding[]>([])

const dialogVisible = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')
const editingId = ref<number | null>(null)
const formModel = ref<Partial<HoldingCreateRequest>>({
  accountBookId: ACCOUNT_BOOK_ID,
})

const importVisible = ref(false)
const importText = ref('')

const categoryStats = ref<any[]>([])
const platformStats = ref<any[]>([])

async function load() {
  loading.value = true
  try {
    const res = await fetchHoldings(ACCOUNT_BOOK_ID, page.value, size.value)
    list.value = res.list
    total.value = res.total
    categoryStats.value = await fetchHoldingsByCategory(ACCOUNT_BOOK_ID)
    platformStats.value = await fetchHoldingsByPlatform(ACCOUNT_BOOK_ID)
  } finally {
    loading.value = false
  }
}

function handlePageChange(p: number) {
  page.value = p
  load()
}

function openCreate() {
  dialogMode.value = 'create'
  editingId.value = null
  formModel.value = {
    accountBookId: ACCOUNT_BOOK_ID,
    purchaseDate: new Date().toISOString().slice(0, 10),
  }
  dialogVisible.value = true
}

function openEdit(row: Holding) {
  dialogMode.value = 'edit'
  editingId.value = row.id
  formModel.value = {
    accountBookId: ACCOUNT_BOOK_ID,
    fundCode: row.fundCode,
    fundName: row.fundName,
    purchaseAmount: row.holdingValue,
    purchasePrice: row.currentPrice,
    shares: row.shares,
    purchaseDate: new Date().toISOString().slice(0, 10),
  }
  dialogVisible.value = true
}

async function handleSubmit(payload: any) {
  if (dialogMode.value === 'create') {
    await createHolding(payload as HoldingCreateRequest)
    ElMessage.success('新增持仓成功')
  } else if (dialogMode.value === 'edit' && editingId.value != null) {
    await updateHolding(editingId.value, payload)
    ElMessage.success('修改持仓成功')
  }
  dialogVisible.value = false
  await load()
}

async function handleDelete(row: Holding) {
  await ElMessageBox.confirm(`确认删除持仓【${row.fundName}】吗？`, '提示', { type: 'warning' })
  await deleteHolding(row.id)
  ElMessage.success('已删除')
  await load()
}

async function openHistory() {
  historyVisible.value = true
  historyList.value = await fetchHistoryHoldings(ACCOUNT_BOOK_ID)
}

async function handleRestore(row: Holding) {
  await restoreHolding(row.id)
  ElMessage.success('已恢复到当前持仓')
  await load()
}

async function handleImport() {
  if (!importText.value.trim()) {
    ElMessage.warning('请粘贴 JSON 文本')
    return
  }
  try {
    const items = JSON.parse(importText.value)
    if (!Array.isArray(items)) {
      throw new Error('格式错误，应为数组')
    }
    const payload = {
      accountBookId: ACCOUNT_BOOK_ID,
      items,
    }
    const res = await batchImportHoldings(payload)
    ElMessage.success(`导入完成：成功 ${res.success} 条，失败 ${res.failed} 条`)
    importVisible.value = false
    importText.value = ''
    await load()
  } catch (e) {
    ElMessage.error('JSON 解析失败，请检查格式')
  }
}

async function handleRefreshHoldings() {
  await refreshHoldings(ACCOUNT_BOOK_ID)
  ElMessage.success('已触发持仓估值刷新')
  await load()
}

onMounted(() => {
  load()
})
</script>

<template>
  <div class="holdings-page">
    <el-card shadow="never" class="toolbar-card">
      <div class="toolbar">
        <div>
          <el-button type="primary" @click="openCreate">新增持仓</el-button>
          <el-button @click="openHistory">历史记录</el-button>
          <el-button @click="() => (importVisible = true)">批量导入 JSON</el-button>
          <el-button @click="handleRefreshHoldings">同步刷新</el-button>
        </div>
        <div class="tip">当前账本：默认账本（ID: {{ ACCOUNT_BOOK_ID }}）</div>
      </div>
    </el-card>

    <el-row :gutter="12" class="content-row">
      <el-col :xs="24" :md="16">
        <el-card shadow="never">
          <template #header>
            <div class="header-row">
              <span>持仓列表</span>
            </div>
          </template>

          <el-table :data="list" border :loading="loading" size="small" height="420">
            <el-table-column prop="fundName" label="基金名称" min-width="160" />
            <el-table-column prop="fundCode" label="代码" width="100" />
            <el-table-column prop="shares" label="份额" width="100" />
            <el-table-column prop="currentPrice" label="当前净值" width="120" />
            <el-table-column prop="holdingValue" label="持仓市值" width="120" />
            <el-table-column prop="dailyProfit" label="当日收益" width="120" />
            <el-table-column prop="cumulativeProfit" label="累计收益" width="120" />
            <el-table-column prop="cumulativeReturnRate" label="累计收益率" width="120" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="openEdit(row)">编辑</el-button>
                <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pager">
            <el-pagination
              v-model:current-page="page"
              v-model:page-size="size"
              :page-sizes="[10, 20, 50]"
              layout="prev, pager, next, sizes, total"
              :total="total"
              @current-change="handlePageChange"
              @size-change="handlePageChange"
            />
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card shadow="never" class="stat-card" header="按分类结构">
          <el-empty v-if="!categoryStats.length" description="暂无数据" />
          <el-table v-else :data="categoryStats" size="small" height="180">
            <el-table-column prop="name" label="分类" />
            <el-table-column prop="ratio" label="占比" width="100">
              <template #default="{ row }">{{ (row.ratio * 100).toFixed(1) }}%</template>
            </el-table-column>
          </el-table>
        </el-card>
        <el-card shadow="never" class="stat-card" header="按平台结构">
          <el-empty v-if="!platformStats.length" description="暂无数据" />
          <el-table v-else :data="platformStats" size="small" height="180">
            <el-table-column prop="name" label="平台" />
            <el-table-column prop="ratio" label="占比" width="100">
              <template #default="{ row }">{{ (row.ratio * 100).toFixed(1) }}%</template>
            </el-table-column>
          </el-table>
        </el-card>
        <el-card shadow="never" class="stat-card" header="交易记录与定投计划">
          <p class="placeholder-text">后续将接入交易记录与定投计划功能，目前为占位说明。</p>
          <el-descriptions size="small" column="1" border>
            <el-descriptions-item label="交易记录">
              将展示每笔买入/卖出明细，用于回溯操作与核对收益。
            </el-descriptions-item>
            <el-descriptions-item label="定投计划">
              支持设置周期性买入计划，并与持仓统计联动。
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="dialogVisible" :title="dialogMode === 'create' ? '新增持仓' : '编辑持仓'" width="480">
      <HoldingForm
        v-model="formModel"
        :mode="dialogMode"
        :account-book-id="ACCOUNT_BOOK_ID"
        @submit="handleSubmit"
      />
    </el-dialog>

    <el-dialog v-model="historyVisible" title="历史持仓" width="720">
      <el-table :data="historyList" size="small" height="380">
        <el-table-column prop="fundName" label="基金名称" min-width="160" />
        <el-table-column prop="fundCode" label="代码" width="100" />
        <el-table-column prop="shares" label="份额" width="100" />
        <el-table-column prop="holdingValue" label="市值" width="120" />
        <el-table-column prop="cumulativeProfit" label="累计收益" width="120" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleRestore(row)">恢复</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="importVisible" title="批量导入持仓（JSON）" width="520">
      <p class="import-tip">暂只支持粘贴 JSON 数组，格式与单条新增持仓请求一致。</p>
      <el-input v-model="importText" type="textarea" :rows="10" placeholder="粘贴 JSON 数组" />
      <template #footer>
        <el-button @click="() => (importVisible = false)">取消</el-button>
        <el-button type="primary" @click="handleImport">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.holdings-page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.tip {
  font-size: 12px;
  color: #909399;
}

.content-row {
  margin-top: 4px;
}

.pager {
  margin-top: 8px;
  display: flex;
  justify-content: flex-end;
}

.stat-card {
  margin-bottom: 8px;
}

.import-tip {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.placeholder-text {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
}
</style>
