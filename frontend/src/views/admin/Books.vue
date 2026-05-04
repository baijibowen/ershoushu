<template>
  <div class="admin-books">
    <h3>书籍管理（售卖）</h3>
    <el-table :data="books" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="书名" min-width="150" />
      <el-table-column prop="author" label="作者" width="100" />
      <el-table-column prop="sellingPrice" label="售价" width="80">
        <template #default="{ row }">¥{{ row.sellingPrice }}</template>
      </el-table-column>
      <el-table-column prop="type" label="类型" width="80">
        <template #default="{ row }">
          <el-tag :type="row.type === 'SALE' ? 'primary' : 'success'" size="small">
            {{ row.type === 'SALE' ? '售卖' : '捐献' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag size="small">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="userName" label="发布者" width="100" />
      <el-table-column prop="createdAt" label="发布时间" width="170" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/book/${row.id}`)">查看</el-button>
          <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination">
      <el-pagination v-model:current-page="page" :page-size="pageSize" :total="total"
        layout="total, prev, pager, next" @current-change="loadBooks" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { bookApi, type BookInfo } from '@/api'

const loading = ref(false)
const books = ref<BookInfo[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const loadBooks = async () => {
  loading.value = true
  try {
    const res = await bookApi.searchBooks({ page: page.value - 1, size: pageSize.value })
    books.value = res.data.content
    total.value = res.data.totalElements
  } finally {
    loading.value = false
  }
}

const handleDelete = async (id: number) => {
  await ElMessageBox.confirm('确认删除该书籍？此操作不可恢复', '删除确认')
  await bookApi.deleteBook(id)
  ElMessage.success('删除成功')
  loadBooks()
}

onMounted(() => loadBooks())
</script>

<style scoped lang="scss">
.admin-books {
  h3 { font-size: 18px; margin-bottom: 16px; }
}
.pagination { display: flex; justify-content: center; margin-top: 16px; }
</style>
