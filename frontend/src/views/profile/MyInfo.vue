<template>
  <div class="my-info">
    <h3>个人资料</h3>
    <el-form :model="form" label-width="80px" size="large" style="max-width: 500px">
      <el-form-item label="学号">
        <el-input :value="userStore.user?.studentId" disabled />
      </el-form-item>
      <el-form-item label="姓名">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="邮箱">
        <el-input v-model="form.email" placeholder="请输入邮箱" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="form.phone" placeholder="请输入手机号" />
      </el-form-item>
      <el-form-item label="头像">
        <el-upload :http-request="customAvatarUpload" :show-file-list="false" accept="image/*">
          <el-avatar :size="64" :src="form.avatar" />
          <span style="margin-left: 12px; color: #409eff; cursor: pointer">点击更换头像</span>
        </el-upload>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSave" :loading="saving">保存修改</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { UploadRequestOptions } from 'element-plus'
import { userApi, uploadApi } from '@/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const saving = ref(false)

const form = reactive({
  name: '',
  email: '',
  phone: '',
  avatar: ''
})

const customAvatarUpload = async (options: UploadRequestOptions) => {
  try {
    const res = await uploadApi.uploadFiles([options.file])
    if (res.data && res.data.length > 0) {
      form.avatar = res.data[0]
    }
  } catch {
    ElMessage.error('头像上传失败')
  }
}

const handleSave = async () => {
  saving.value = true
  try {
    await userApi.updateProfile(form)
    await userStore.fetchUser()
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  if (userStore.user) {
    form.name = userStore.user.name
    form.email = userStore.user.email || ''
    form.phone = userStore.user.phone || ''
    form.avatar = userStore.user.avatar || ''
  }
})
</script>

<style scoped lang="scss">
.my-info {
  h3 { font-size: 18px; margin-bottom: 16px; color: #333; }
}
</style>
