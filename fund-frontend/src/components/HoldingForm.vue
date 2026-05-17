<script setup lang="ts">
import type { FormInstance, FormRules } from 'element-plus'
import { reactive, ref, watch } from 'vue'
import type { HoldingCreateRequest, HoldingUpdateRequest } from '../api/modules/portfolio'

interface Props {
  mode: 'create' | 'edit'
  modelValue: Partial<HoldingCreateRequest & HoldingUpdateRequest>
  accountBookId: number
}

const props = defineProps<Props>()
const emits = defineEmits<{
  (e: 'update:modelValue', value: Partial<HoldingCreateRequest & HoldingUpdateRequest>): void
  (e: 'submit', value: HoldingCreateRequest | HoldingUpdateRequest): void
}>()

const formRef = ref<FormInstance>()

const form = reactive<Partial<HoldingCreateRequest & HoldingUpdateRequest>>({
  accountBookId: props.accountBookId,
  fundCode: '',
  fundName: '',
  purchaseAmount: undefined,
  purchasePrice: undefined,
  shares: undefined,
  purchaseDate: '',
  platform: '',
  category: '',
  ...props.modelValue,
})

watch(
  () => props.modelValue,
  (val) => {
    Object.assign(form, val || {})
  },
)

const rules: FormRules = {
  fundCode: [{ required: true, message: '请输入基金代码', trigger: 'blur' }],
  purchaseAmount: [{ required: true, message: '请输入买入金额', trigger: 'blur' }],
  purchasePrice: [{ required: true, message: '请输入买入净值', trigger: 'blur' }],
  shares: [{ required: true, message: '请输入份额', trigger: 'blur' }],
  purchaseDate: [{ required: true, message: '请选择买入日期', trigger: 'change' }],
}

function handleSubmit() {
  formRef.value?.validate((valid) => {
    if (!valid) return
    const payload: any = {
      ...form,
      accountBookId: props.accountBookId,
    }
    emits('submit', payload)
  })
}

watch(
  () => ({ ...form }),
  (val) => {
    emits('update:modelValue', val)
  },
  { deep: true },
)
</script>

<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
    <el-form-item label="基金代码" prop="fundCode">
      <el-input v-model="form.fundCode" placeholder="如 001186" />
    </el-form-item>
    <el-form-item label="基金名称" prop="fundName">
      <el-input v-model="form.fundName" placeholder="可选" />
    </el-form-item>
    <el-form-item label="买入金额" prop="purchaseAmount">
      <el-input-number v-model="form.purchaseAmount" :min="0" :step="100" />
    </el-form-item>
    <el-form-item label="买入净值" prop="purchasePrice">
      <el-input-number v-model="form.purchasePrice" :min="0" :step="0.001" :precision="4" />
    </el-form-item>
    <el-form-item label="份额" prop="shares">
      <el-input-number v-model="form.shares" :min="0" :step="0.01" />
    </el-form-item>
    <el-form-item label="买入日期" prop="purchaseDate">
      <el-date-picker
        v-model="form.purchaseDate"
        type="date"
        value-format="YYYY-MM-DD"
        placeholder="选择日期"
        style="width: 100%"
      />
    </el-form-item>
    <el-form-item label="平台" prop="platform">
      <el-input v-model="form.platform" placeholder="如 支付宝、蚂蚁财富" />
    </el-form-item>
    <el-form-item label="分类" prop="category">
      <el-input v-model="form.category" placeholder="如 指数、医药、科技" />
    </el-form-item>
    <el-form-item>
      <el-button type="primary" @click="handleSubmit">{{ mode === 'create' ? '新增' : '保存' }}</el-button>
    </el-form-item>
  </el-form>
</template>
