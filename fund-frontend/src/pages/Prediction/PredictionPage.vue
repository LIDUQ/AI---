<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { submitPrediction, fetchPredictionTask, type PredictionTask } from '../../api/modules/prediction'

const method = ref('LINEAR_REGRESSION')
const fundCode = ref('001186')
const horizonDays = ref(7)

const loading = ref(false)
const currentTask = ref<PredictionTask | null>(null)

async function handleSubmit() {
  if (!fundCode.value) {
    ElMessage.warning('请输入基金代码')
    return
  }
  loading.value = true
  try {
    const task = await submitPrediction({ fundCode: fundCode.value, method: method.value, horizonDays: horizonDays.value })
    currentTask.value = task
    ElMessage.success('已提交预测任务')
  } finally {
    loading.value = false
  }
}

async function refreshTask() {
  if (!currentTask.value) return
  currentTask.value = await fetchPredictionTask(currentTask.value.id)
}
</script>

<template>
  <div class="prediction-page">
    <el-card shadow="never" class="form-card" header="收益预测">
      <el-form label-width="100px">
        <el-form-item label="基金代码">
          <el-input v-model="fundCode" placeholder="如 001186" style="max-width: 260px" />
        </el-form-item>
        <el-form-item label="预测方法">
          <el-select v-model="method" style="max-width: 260px">
            <el-option label="线性回归" value="LINEAR_REGRESSION" />
            <el-option label="历史均值" value="MOVING_AVERAGE" />
          </el-select>
        </el-form-item>
        <el-form-item label="预测天数">
          <el-input-number v-model="horizonDays" :min="1" :max="365" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">提交预测任务</el-button>
          <el-button :disabled="!currentTask" @click="refreshTask">刷新结果</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-if="currentTask" shadow="never" class="result-card" header="预测结果">
      <el-descriptions :column="1" border size="small">
        <el-descriptions-item label="任务 ID">{{ currentTask.id }}</el-descriptions-item>
        <el-descriptions-item label="基金代码">{{ currentTask.fundCode }}</el-descriptions-item>
        <el-descriptions-item label="方法">{{ currentTask.method }}</el-descriptions-item>
        <el-descriptions-item label="预测天数">{{ currentTask.horizonDays }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ currentTask.status }}</el-descriptions-item>
        <el-descriptions-item label="结果摘要">
          {{ currentTask.resultSummary || '结果生成中，请稍后刷新。' }}
        </el-descriptions-item>
      </el-descriptions>
      <el-alert
        class="risk-alert"
        :title="currentTask.riskWarning"
        type="warning"
        :closable="false"
        show-icon
      />
    </el-card>
  </div>
</template>

<style scoped>
.prediction-page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.result-card {
  margin-top: 8px;
}

.risk-alert {
  margin-top: 12px;
}
</style>
