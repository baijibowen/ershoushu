<template>
  <div class="admin-users">
    <h3>用户管理</h3>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索学号/姓名" style="width: 250px" clearable @clear="loadUsers" @keyup.enter="loadUsers">
        <template #append><el-button @click="loadUsers" :icon="Search" /></template>
      </el-input>
    </div>
    <el-table :data="filteredUsers" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="studentId" label="学号" width="120" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="email" label="邮箱" width="180" />
      <el-table-column prop="phone" label="手机号" width="120" />
      <el-table-column prop="balance" label="余额" width="80">
        <template #default="{ row }">¥{{ row.balance?.toFixed(2) }}</template>
      </el-table-column>
      <el-table-column prop="role" label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ROLE_ADMIN' ? 'danger' : 'info'" size="small">
            {{ row.role === 'ROLE_ADMIN' ? '管理员' : '用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'" size="small">
            {{ row.status === 'ACTIVE' ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="注册时间" width="170" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button link :type="row.status === 'ACTIVE' ? 'danger' : 'success'"
            @click="handleToggle(row)" :disabled="row.role === 'ROLE_ADMIN'">
            {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination">
      <el-pagination v-model:current-page="page" :page-size="pageSize" :total="total"
        layout="total, prev, pager, next" @current-change="loadUsers" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { userApi, type UserInfo } from '@/api'

const loading = ref(false)
const users = ref<UserInfo[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')

const filteredUsers = computed(() => {
  if (!keyword.value) return users.value
  const kw = keyword.value.toLowerCase()
  return users.value.filter(u =>
    u.studentId.toLowerCase().includes(kw) || u.name.toLowerCase().includes(kw)
  )
})

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await userApi.getAllUsers(page.value - 1, pageSize.value)
    users.value = res.data.content
    total.value = res.data.totalElements
  } finally {
    loading.value = false
  }
}

const handleToggle = async (user: UserInfo) => {
  const action = user.status === 'ACTIVE' ? '禁用' : '启用'
  await ElMessageBox.confirm(`确认${action}用户 ${user.name}？`, '操作确认')
  await userApi.toggleUserStatus(user.id)
  ElMessage.success(`${action}成功`)
  loadUsers()
}

onMounted(() => loadUsers())
</script>

<style scoped lang="scss">
.admin-users {
  h3 { font-size: 18px; margin-bottom: 16px; }
}
.toolbar { margin-bottom: 16px; }
.pagination { display: flex; justify-content: center; margin-top: 16px; }
</style>
