<template>
  <div class="my-messages">
    <h3>我的留言</h3>
    <el-table :data="messages" v-loading="loading" stripe>
      <el-table-column prop="content" label="留言内容" min-width="250" />
      <el-table-column prop="bookId" label="书籍" width="100">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/book/${row.bookId}`)">查看书籍</el-button>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="时间" width="170" />
    </el-table>
    <div class="pagination" v-if="total > pageSize">
      <el-pagination v-model:current-page="page" :page-size="pageSize" :total="total"
        layout="prev, pager, next" @current-change="loadMessages" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { messageApi, type MessageInfo } from '@/api'

const loading = ref(false)
const messages = ref<MessageInfo[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const loadMessages = async () => {
  loading.value = true
  try {
    const res = await messageApi.getMyMessages(page.value - 1, pageSize.value)
    messages.value = res.data.content
    total.value = res.data.totalElements
  } finally {
    loading.value = false
  }
}

onMounted(() => loadMessages())
</script>

<style scoped lang="scss">
.my-messages {
  h3 { font-size: 18px; margin-bottom: 16px; color: #333; }
}
.pagination { display: flex; justify-content: center; margin-top: 16px; }
</style>
