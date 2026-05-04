<template>
  <div class="publish-page page-container">
    <el-card>
      <template #header>
        <h2>发布书籍</h2>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="large">
        <el-form-item label="发布类型" prop="type">
          <el-radio-group v-model="form.type" @change="handleTypeChange">
            <el-radio label="SALE">售卖</el-radio>
            <el-radio label="DONATION">捐献</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="书名" prop="title">
          <el-input v-model="form.title" placeholder="请输入书名" />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="form.author" placeholder="请输入作者" />
        </el-form-item>
        <el-form-item label="出版社">
          <el-input v-model="form.publisher" placeholder="请输入出版社" />
        </el-form-item>
        <el-form-item label="ISBN">
          <el-input v-model="form.isbn" placeholder="请输入ISBN(可选)" />
        </el-form-item>
        <el-form-item label="原价">
          <el-input-number v-model="form.originalPrice" :min="0" :precision="2" controls-position="right" />
        </el-form-item>
        <el-form-item label="售价" prop="sellingPrice">
          <el-input-number v-model="form.sellingPrice" :min="0" :precision="2" controls-position="right" />
          <span style="margin-left: 8px; color: #999; font-size: 13px" v-if="form.type === 'DONATION'">
            捐献书籍售价默认为0，他人可免费领取
          </span>
        </el-form-item>
        <el-form-item label="新旧程度" prop="conditionLevel">
          <el-select v-model="form.conditionLevel" placeholder="请选择">
            <el-option label="全新" value="全新" />
            <el-option label="九成新" value="九成新" />
            <el-option label="八成新" value="八成新" />
            <el-option label="七成新" value="七成新" />
            <el-option label="五成新及以下" value="五成新及以下" />
          </el-select>
        </el-form-item>
        <el-form-item label="书籍照片">
          <el-upload :http-request="customUpload" list-type="picture-card"
            :on-remove="handleRemove" :before-upload="beforeUpload" multiple
            accept="image/*" :file-list="fileList">
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="详细描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请描述书籍详情" />
        </el-form-item>
        <el-form-item label="交易方式" prop="tradeMethod">
          <el-select v-model="form.tradeMethod" placeholder="请选择">
            <el-option label="校内自提" value="SELF_PICKUP" />
            <el-option label="快递" value="EXPRESS" />
            <el-option label="自提/快递" value="BOTH" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="form.contactInfo" placeholder="QQ/微信" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">发布</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, UploadRequestOptions } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { bookApi, uploadApi } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const submitting = ref(false)
const uploadedUrls = ref<string[]>([])
const fileList = ref<any[]>([])

const form = reactive({
  title: '',
  author: '',
  publisher: '',
  isbn: '',
  originalPrice: undefined as number | undefined,
  sellingPrice: 0,
  conditionLevel: '',
  images: '',
  description: '',
  tradeMethod: '',
  contactInfo: '',
  pickupMethod: '',
  type: 'SALE'
})

const rules = {
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  sellingPrice: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  conditionLevel: [{ required: true, message: '请选择新旧程度', trigger: 'change' }],
  tradeMethod: [{ required: true, message: '请选择交易方式', trigger: 'change' }]
}

const handleTypeChange = (val: string) => {
  if (val === 'DONATION') {
    form.sellingPrice = 0
  }
}

const beforeUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过10MB')
    return false
  }
  return true
}

const customUpload = async (options: UploadRequestOptions) => {
  try {
    const res = await uploadApi.uploadFiles([options.file])
    if (res.data && res.data.length > 0) {
      uploadedUrls.value.push(...res.data)
      form.images = uploadedUrls.value.join(',')
      options.onSuccess(res)
    }
  } catch (e: any) {
    options.onError(e)
    ElMessage.error('图片上传失败')
  }
}

const handleRemove = (file: any) => {
  const urls = file.response?.data
  if (urls && Array.isArray(urls)) {
    urls.forEach((url: string) => {
      uploadedUrls.value = uploadedUrls.value.filter(u => u !== url)
    })
    form.images = uploadedUrls.value.join(',')
  }
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  submitting.value = true
  try {
    await bookApi.createBook(form)
    ElMessage.success('发布成功')
    router.push('/profile')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped lang="scss">
.publish-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;

  h2 {
    font-size: 18px;
    color: #333;
  }
}
</style>
