<template>
  <div class="admin-balance">
    <h3>平台余额</h3>
    <el-card class="balance-card">
      <div class="balance-display">
        <span class="label">平台总余额（手续费收入 - 捐献奖励支出）</span>
        <span class="amount">¥{{ platformBalance }}</span>
      </div>
    </el-card>

    <h4 style="margin-top: 20px">收支记录</h4>
    <el-table :data="records" v-loading="loading" stripe>
      <el-table-column prop="balanceType" label="类型" width="150">
        <template #default="{ row }">
          <el-tag :type="row.balanceType === 'PLATFORM_FEE' ? 'success' : 'danger'" size="small">
            {{ row.balanceType === 'PLATFORM_FEE' ? '手续费收入' : row.balanceType === 'DONATION_REWARD' ? '捐献奖励' : row.balanceType }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="金额" width="120">
        <template #default="{ row }">
          <span :style="{ color: row.amount >= 0 ? '#67c23a' : '#f56c6c' }">
            {{ row.amount >= 0 ? '+' : '' }}{{ row.amount }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="250" />
      <el-table-column prop="createdAt" label="时间" width="170" />
    </el-table>
    <div class="pagination">
      <el-pagination v-model:current-page="page" :page-size="pageSize" :total="total"
        layout="total, prev, pager, next" @current-change="loadRecords" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { transactionApi } from '@/api'

const loading = ref(false)
const platformBalance = ref('0.00')
const records = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const loadRecords = async () => {
  loading.value = true
  try {
    const res = await transactionApi.getPlatformRecords(page.value - 1, pageSize.value)
    records.value = res.data.content
    total.value = res.data.totalElements
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    const res = await transactionApi.getPlatformBalance()
    platformBalance.value = res.data.toFixed(2)
  } catch { /* ignore */ }
  loadRecords()
})
</script>

<style scoped lang="scss">
.admin-balance {
  h3 { font-size: 18px; margin-bottom: 16px; }
  h4 { font-size: 16px; margin-bottom: 12px; color: #333; }
}

.balance-card {
  .balance-display {
    text-align: center;
    padding: 20px 0;
    .label { display: block; color: #999; font-size: 14px; margin-bottom: 8px; }
    .amount { font-size: 36px; color: #e6a23c; font-weight: bold; }
  }
}

.pagination { display: flex; justify-content: center; margin-top: 16px; }
</style>
