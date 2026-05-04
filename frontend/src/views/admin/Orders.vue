<template>
  <div class="admin-orders">
    <h3>订单管理</h3>
    <el-table :data="orders" v-loading="loading" stripe>
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column prop="bookTitle" label="书籍" min-width="150" />
      <el-table-column prop="buyerName" label="买家" width="80" />
      <el-table-column prop="sellerName" label="卖家" width="80" />
      <el-table-column prop="orderAmount" label="金额" width="80">
        <template #default="{ row }">¥{{ row.orderAmount }}</template>
      </el-table-column>
      <el-table-column prop="platformFee" label="手续费" width="80">
        <template #default="{ row }">¥{{ row.platformFee }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="orderStatusType(row.status)" size="small">{{ orderStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="170" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/book/${row.bookId}`)">查看书籍</el-button>
          <el-button link type="danger" v-if="row.status === 'PAID'" @click="handleForceRefund(row.id)">强制退款</el-button>
          <el-button link type="success" v-if="row.status === 'PAID'" @click="handleForceComplete(row.id)">强制完成</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination">
      <el-pagination v-model:current-page="page" :page-size="pageSize" :total="total"
        layout="total, prev, pager, next" @current-change="loadOrders" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi, type OrderInfo } from '@/api'

const loading = ref(false)
const orders = ref<OrderInfo[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const orderStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    PENDING_PAY: '待支付', PAID: '已支付', COMPLETED: '已完成', CANCELLED: '已取消'
  }
  return map[status] || status
}

const orderStatusType = (status: string) => {
  const map: Record<string, string> = {
    PENDING_PAY: 'warning', PAID: 'primary', COMPLETED: 'success', CANCELLED: 'info'
  }
  return map[status] || 'info'
}

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await orderApi.getAllOrders(page.value - 1, pageSize.value)
    orders.value = res.data.content
    total.value = res.data.totalElements
  } finally {
    loading.value = false
  }
}

const handleForceRefund = async (id: number) => {
  await ElMessageBox.confirm('确认强制退款？买家将收到全额退款，卖家收入扣除', '强制退款')
  await orderApi.forceRefund(id)
  ElMessage.success('强制退款成功')
  loadOrders()
}

const handleForceComplete = async (id: number) => {
  await ElMessageBox.confirm('确认强制完成该订单？', '强制完成')
  await orderApi.completeOrder(id)
  ElMessage.success('订单已完成')
  loadOrders()
}

onMounted(() => loadOrders())
</script>

<style scoped lang="scss">
.admin-orders {
  h3 { font-size: 18px; margin-bottom: 16px; }
}
.pagination { display: flex; justify-content: center; margin-top: 16px; }
</style>
