<template>
  <div class="my-orders">
    <h3>我的订单</h3>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="我买的" name="buyer" />
      <el-tab-pane label="我卖的" name="seller" />
    </el-tabs>
    <el-table :data="orders" v-loading="loading" stripe>
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column prop="bookTitle" label="书籍" min-width="150" />
      <el-table-column prop="orderAmount" label="金额" width="80">
        <template #default="{ row }">¥{{ row.orderAmount }}</template>
      </el-table-column>
      <el-table-column prop="paymentMethod" label="支付方式" width="100" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="orderStatusType(row.status)" size="small">{{ orderStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="170" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/book/${row.bookId}`)">查看书籍</el-button>
          <el-button link type="success" v-if="row.status === 'PAID' && activeTab === 'buyer'"
            @click="handleComplete(row.id)">确认收货</el-button>
          <el-button link type="danger" v-if="row.status === 'PAID' && activeTab === 'buyer'"
            @click="handleCancel(row.id)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination" v-if="total > pageSize">
      <el-pagination v-model:current-page="page" :page-size="pageSize" :total="total"
        layout="prev, pager, next" @current-change="loadOrders" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi, type OrderInfo } from '@/api'

const loading = ref(false)
const orders = ref<OrderInfo[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const activeTab = ref('buyer')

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
    const apiFn = activeTab.value === 'buyer' ? orderApi.getBuyerOrders : orderApi.getSellerOrders
    const res = await apiFn(page.value - 1, pageSize.value)
    orders.value = res.data.content
    total.value = res.data.totalElements
  } finally {
    loading.value = false
  }
}

const handleComplete = async (id: number) => {
  await ElMessageBox.confirm('确认已收到书籍？', '确认收货')
  await orderApi.completeOrder(id)
  ElMessage.success('已确认收货')
  loadOrders()
}

const handleCancel = async (id: number) => {
  await ElMessageBox.confirm('确认取消订单？', '取消订单')
  await orderApi.cancelOrder(id)
  ElMessage.success('订单已取消')
  loadOrders()
}

watch(activeTab, () => { page.value = 1; loadOrders() })
onMounted(() => loadOrders())
</script>

<style scoped lang="scss">
.my-orders {
  h3 { font-size: 18px; margin-bottom: 16px; color: #333; }
}
.pagination { display: flex; justify-content: center; margin-top: 16px; }
</style>
