<template>
  <div class="my-donations">
    <h3>我的捐献记录</h3>
    <el-table :data="books" v-loading="loading" stripe>
      <el-table-column prop="title" label="书名" min-width="150" />
      <el-table-column prop="author" label="作者" width="120" />
      <el-table-column prop="conditionLevel" label="新旧程度" width="100" />
      <el-table-column prop="sellingPrice" label="售价" width="80">
        <template #default="{ row }">
          <span v-if="row.sellingPrice > 0" style="color: #e6a23c">¥{{ row.sellingPrice }}</span>
          <span v-else style="color: #67c23a">免费</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="提交时间" width="170" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/book/${row.id}`)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination" v-if="total > pageSize">
      <el-pagination v-model:current-page="page" :page-size="pageSize" :total="total"
        layout="prev, pager, next" @current-change="loadBooks" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { bookApi, type BookInfo } from '@/api'

const loading = ref(false)
const books = ref<BookInfo[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const statusLabel = (status: string) => {
  const map: Record<string, string> = { ON_SALE: '上架中', SOLD: '已领取', OFF_SHELF: '已下架' }
  return map[status] || status
}

const statusType = (status: string) => {
  const map: Record<string, string> = { ON_SALE: 'success', SOLD: 'info', OFF_SHELF: 'warning' }
  return map[status] || 'info'
}

const loadBooks = async () => {
  loading.value = true
  try {
    const res = await bookApi.getMyBooks({ type: 'DONATION', page: page.value - 1, size: pageSize.value })
    books.value = res.data.content
    total.value = res.data.totalElements
  } finally {
    loading.value = false
  }
}

onMounted(() => loadBooks())
</script>

<style scoped lang="scss">
.my-donations {
  h3 { font-size: 18px; margin-bottom: 16px; color: #333; }
}
.pagination { display: flex; justify-content: center; margin-top: 16px; }
</style>
