<template>
  <div class="dashboard">
    <h2>仪表盘</h2>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #409eff"><el-icon :size="28"><User /></el-icon></div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.userCount }}</span>
            <span class="stat-label">注册用户</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #67c23a"><el-icon :size="28"><Document /></el-icon></div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.bookCount }}</span>
            <span class="stat-label">上架书籍</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #e6a23c"><el-icon :size="28"><List /></el-icon></div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.orderCount }}</span>
            <span class="stat-label">总订单</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #f56c6c"><el-icon :size="28"><Wallet /></el-icon></div>
          <div class="stat-info">
            <span class="stat-value">¥{{ stats.platformBalance }}</span>
            <span class="stat-label">平台余额</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { userApi, bookApi, orderApi, transactionApi } from '@/api'

const stats = ref({
  userCount: 0,
  bookCount: 0,
  orderCount: 0,
  platformBalance: '0.00'
})

onMounted(async () => {
  try {
    const [users, books, orders, balance] = await Promise.all([
      userApi.getAllUsers(0, 1),
      bookApi.searchBooks({ page: 0, size: 1 }),
      orderApi.getAllOrders(0, 1),
      transactionApi.getPlatformBalance()
    ])
    stats.value.userCount = users.data.totalElements
    stats.value.bookCount = books.data.totalElements
    stats.value.orderCount = orders.data.totalElements
    stats.value.platformBalance = balance.data.toFixed(2)
  } catch (e) {
    // silently handle
  }
})
</script>

<style scoped lang="scss">
.dashboard {
  h2 { font-size: 20px; margin-bottom: 20px; color: #333; }
}

.stat-card {
  :deep(.el-card__body) {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 20px;
  }
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-info {
  display: flex;
  flex-direction: column;
  .stat-value { font-size: 24px; font-weight: bold; color: #333; }
  .stat-label { font-size: 13px; color: #999; margin-top: 4px; }
}
</style>
