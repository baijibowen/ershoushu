<template>
  <div class="my-balance">
    <h3>余额管理</h3>
    <el-card class="balance-card">
      <div class="balance-display">
        <span class="label">当前余额</span>
        <span class="amount">¥{{ userStore.user?.balance?.toFixed(2) || '0.00' }}</span>
      </div>
      <div class="recharge-section">
        <h4>快捷充值（模拟）</h4>
        <div class="recharge-buttons">
          <el-button type="warning" size="large" @click="handleRecharge(10)">充值 10 元</el-button>
          <el-button type="warning" size="large" @click="handleRecharge(20)">充值 20 元</el-button>
          <el-button type="warning" size="large" @click="handleRecharge(50)">充值 50 元</el-button>
        </div>
      </div>
    </el-card>

    <h4 style="margin-top: 20px">交易明细</h4>
    <el-table :data="transactions" v-loading="loading" stripe>
      <el-table-column prop="transactionType" label="类型" width="120">
        <template #default="{ row }">
          <el-tag :type="txTypeColor(row.transactionType)" size="small">{{ txTypeLabel(row.transactionType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="金额" width="100">
        <template #default="{ row }">
          <span :style="{ color: row.amount >= 0 ? '#67c23a' : '#f56c6c' }">
            {{ row.amount >= 0 ? '+' : '' }}{{ row.amount }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="200" />
      <el-table-column prop="createdAt" label="时间" width="170" />
    </el-table>
    <div class="pagination" v-if="total > pageSize">
      <el-pagination v-model:current-page="page" :page-size="pageSize" :total="total"
        layout="prev, pager, next" @current-change="loadTransactions" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { transactionApi, type TransactionInfo } from '@/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const transactions = ref<TransactionInfo[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const txTypeLabel = (type: string) => {
  const map: Record<string, string> = {
    RECHARGE: '充值', PURCHASE: '购买', SELL_INCOME: '卖书收入',
    DONATION_REWARD: '捐献奖励', REFUND: '退款', FORCE_REFUND: '强制退款'
  }
  return map[type] || type
}

const txTypeColor = (type: string) => {
  const map: Record<string, string> = {
    RECHARGE: 'success', PURCHASE: 'danger', SELL_INCOME: 'success',
    DONATION_REWARD: 'warning', REFUND: 'info', FORCE_REFUND: 'info'
  }
  return map[type] || 'info'
}

const loadTransactions = async () => {
  loading.value = true
  try {
    const res = await transactionApi.getMyTransactions(page.value - 1, pageSize.value)
    transactions.value = res.data.content
    total.value = res.data.totalElements
  } finally {
    loading.value = false
  }
}

const handleRecharge = async (amount: number) => {
  await ElMessageBox.confirm(`确认充值 ${amount} 元？（模拟充值）`, '充值确认')
  await transactionApi.recharge(amount)
  ElMessage.success(`充值 ${amount} 元成功`)
  await userStore.fetchUser()
  loadTransactions()
}

onMounted(() => loadTransactions())
</script>

<style scoped lang="scss">
.my-balance {
  h3 { font-size: 18px; margin-bottom: 16px; color: #333; }
}

.balance-card {
  .balance-display {
    text-align: center;
    padding: 20px 0;
    .label { display: block; color: #999; font-size: 14px; margin-bottom: 8px; }
    .amount { font-size: 36px; color: #e6a23c; font-weight: bold; }
  }
  .recharge-section {
    text-align: center;
    h4 { font-size: 14px; color: #666; margin-bottom: 12px; }
    .recharge-buttons { display: flex; justify-content: center; gap: 16px; }
  }
}

.pagination { display: flex; justify-content: center; margin-top: 16px; }
</style>
