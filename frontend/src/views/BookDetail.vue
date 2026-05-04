<template>
  <div class="book-detail page-container" v-loading="loading">
    <template v-if="book">
      <el-row :gutter="24">
        <el-col :span="10">
          <div class="image-section">
            <el-carousel height="400px" v-if="imageList.length > 0" indicator-position="outside">
              <el-carousel-item v-for="(img, index) in imageList" :key="index">
                <el-image :src="img" fit="contain" style="width: 100%; height: 100%" />
              </el-carousel-item>
            </el-carousel>
            <div v-else class="no-image">
              <el-icon :size="80"><Reading /></el-icon>
              <p>暂无图片</p>
            </div>
          </div>
        </el-col>
        <el-col :span="14">
          <div class="info-section">
            <div class="title-row">
              <h1>{{ book.title }}</h1>
              <el-tag :type="book.type === 'SALE' ? 'primary' : 'success'" size="large">
                {{ book.type === 'SALE' ? '售卖' : '捐献' }}
              </el-tag>
            </div>
            <div class="price-row">
              <span class="price-text" v-if="book.sellingPrice > 0">¥{{ book.sellingPrice }}</span>
              <span class="price-text" v-else style="color: #67c23a">免费领取</span>
              <span class="original-price" v-if="book.originalPrice">原价 ¥{{ book.originalPrice }}</span>
            </div>
            <div class="info-grid">
              <div class="info-item"><label>作者</label><span>{{ book.author || '未填写' }}</span></div>
              <div class="info-item"><label>出版社</label><span>{{ book.publisher || '未填写' }}</span></div>
              <div class="info-item"><label>ISBN</label><span>{{ book.isbn || '未填写' }}</span></div>
              <div class="info-item"><label>新旧程度</label><span>{{ book.conditionLevel || '未填写' }}</span></div>
              <div class="info-item" v-if="book.type === 'SALE'">
                <label>交易方式</label><span>{{ tradeMethodLabel }}</span>
              </div>
              <div class="info-item" v-if="book.type === 'SALE'">
                <label>联系方式</label><span>{{ book.contactInfo || '未填写' }}</span>
              </div>
              <div class="info-item" v-if="book.type === 'DONATION'">
                <label>取书方式</label><span>{{ book.pickupMethod || '未填写' }}</span>
              </div>
            </div>
            <div class="description">
              <h3>详细描述</h3>
              <p>{{ book.description || '暂无描述' }}</p>
            </div>
            <div class="seller-info">
              <el-avatar :size="40" :src="book.userAvatar" />
              <div class="seller-detail">
                <span class="seller-name">{{ book.userName }}</span>
                <span class="seller-id">学号: {{ book.userStudentId }}</span>
              </div>
            </div>
            <div class="action-row" v-if="userStore.token">
              <el-button type="primary" size="large" @click="handleBookAction"
                :disabled="book.status !== 'ON_SALE' || book.userId === userStore.user?.id">
                {{ book.status === 'ON_SALE' ? (book.sellingPrice === 0 ? '免费领取' : '立即购买') : '已售出' }}
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>

      <div class="message-section">
        <h3>留言区</h3>
        <div class="message-form" v-if="userStore.token">
          <el-input v-model="messageContent" placeholder="写下你的留言..." :rows="2" type="textarea" />
          <el-button type="primary" @click="sendMessage" :loading="sendingMsg"
            style="margin-top: 8px">发送留言</el-button>
        </div>
        <el-empty v-else description="登录后可留言" />
        <div class="message-list">
          <div v-for="msg in messages" :key="msg.id" class="message-item">
            <el-avatar :size="32" :src="msg.userAvatar" />
            <div class="message-content">
              <div class="message-header">
                <span class="msg-name">{{ msg.userName }}</span>
                <span class="msg-time">{{ msg.createdAt }}</span>
              </div>
              <p class="msg-text">{{ msg.content }}</p>
              <el-button link size="small" @click="handleReply(msg)" v-if="userStore.token">回复</el-button>
            </div>
          </div>
          <el-empty v-if="messages.length === 0" description="暂无留言" />
        </div>
        <div class="pagination" v-if="msgTotal > msgPageSize">
          <el-pagination v-model:current-page="msgPage" :page-size="msgPageSize" :total="msgTotal"
            layout="prev, pager, next" @current-change="loadMessages" />
        </div>
      </div>

      <el-dialog v-model="showPayDialog" title="确认购买" width="400px">
        <p>购买《{{ book.title }}》，需支付 <strong style="color: #e6a23c">¥{{ book.sellingPrice }}</strong></p>
        <el-select v-model="paymentMethod" placeholder="选择支付方式" style="width: 100%; margin-top: 12px">
          <el-option label="余额支付" value="BALANCE" />
          <el-option label="支付宝(模拟)" value="ALIPAY" />
          <el-option label="微信支付(模拟)" value="WECHAT" />
        </el-select>
        <template #footer>
          <el-button @click="showPayDialog = false">取消</el-button>
          <el-button type="primary" @click="handlePurchase" :loading="purchasing">确认支付</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="showReplyDialog" title="回复留言" width="400px">
        <p>回复 <strong>{{ replyTarget?.userName }}</strong> 的留言：</p>
        <p style="color: #999; font-size: 13px; margin: 8px 0">{{ replyTarget?.content }}</p>
        <el-input v-model="replyContent" placeholder="写下你的回复..." :rows="2" type="textarea" />
        <template #footer>
          <el-button @click="showReplyDialog = false">取消</el-button>
          <el-button type="primary" @click="sendReply" :loading="sendingMsg">发送回复</el-button>
        </template>
      </el-dialog>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { bookApi, orderApi, messageApi, type BookInfo, type MessageInfo } from '@/api'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(true)
const book = ref<BookInfo | null>(null)
const messages = ref<MessageInfo[]>([])
const msgPage = ref(1)
const msgPageSize = ref(10)
const msgTotal = ref(0)
const messageContent = ref('')
const sendingMsg = ref(false)
const showPayDialog = ref(false)
const showReplyDialog = ref(false)
const paymentMethod = ref('BALANCE')
const purchasing = ref(false)
const replyTarget = ref<MessageInfo | null>(null)
const replyContent = ref('')

const imageList = computed(() => {
  if (!book.value?.images) return []
  return book.value.images.split(',').filter(Boolean)
})

const tradeMethodLabel = computed(() => {
  const map: Record<string, string> = { SELF_PICKUP: '校内自提', EXPRESS: '快递', BOTH: '自提/快递' }
  return map[book.value?.tradeMethod || ''] || book.value?.tradeMethod || '未填写'
})

const loadBook = async () => {
  loading.value = true
  try {
    const id = Number(route.params.id)
    const res = await bookApi.getBook(id)
    book.value = res.data
  } finally {
    loading.value = false
  }
}

const loadMessages = async () => {
  if (!book.value) return
  const res = await messageApi.getBookMessages(book.value.id, msgPage.value - 1, msgPageSize.value)
  messages.value = res.data.content
  msgTotal.value = res.data.totalElements
}

const sendMessage = async () => {
  if (!messageContent.value.trim() || !book.value) return
  sendingMsg.value = true
  try {
    await messageApi.createMessage({
      bookId: book.value.id,
      content: messageContent.value.trim()
    })
    messageContent.value = ''
    ElMessage.success('留言成功')
    loadMessages()
  } finally {
    sendingMsg.value = false
  }
}

const handleReply = (msg: MessageInfo) => {
  replyTarget.value = msg
  replyContent.value = ''
  showReplyDialog.value = true
}

const sendReply = async () => {
  if (!replyContent.value.trim() || !book.value || !replyTarget.value) return
  sendingMsg.value = true
  try {
    await messageApi.createMessage({
      bookId: book.value.id,
      content: replyContent.value.trim(),
      parentId: replyTarget.value.parentId || replyTarget.value.id,
      replyToId: replyTarget.value.id
    })
    replyContent.value = ''
    showReplyDialog.value = false
    ElMessage.success('回复成功')
    loadMessages()
  } finally {
    sendingMsg.value = false
  }
}

const handleBookAction = () => {
  if (!book.value) return
  if (book.value.sellingPrice === 0) {
    handlePurchase()
  } else {
    showPayDialog.value = true
  }
}

const handlePurchase = async () => {
  if (!book.value) return
  purchasing.value = true
  try {
    await orderApi.createOrder({
      bookId: book.value.id,
      paymentMethod: paymentMethod.value
    })
    ElMessage.success(book.value.sellingPrice === 0 ? '领取成功！' : '购买成功！')
    showPayDialog.value = false
    userStore.fetchUser()
    loadBook()
  } finally {
    purchasing.value = false
  }
}

onMounted(async () => {
  await loadBook()
  loadMessages()
})
</script>

<style scoped lang="scss">
.book-detail {
  max-width: 1100px;
  margin: 0 auto;
  padding: 20px;
}

.image-section {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.no-image {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  background: #f5f7fa;
  color: #c0c4cc;
  border-radius: 8px;
}

.info-section {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.title-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;

  h1 {
    font-size: 22px;
    color: #333;
    flex: 1;
  }
}

.price-row {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 20px;
}

.info-item {
  label {
    color: #999;
    font-size: 13px;
    display: block;
    margin-bottom: 4px;
  }
  span {
    color: #333;
    font-size: 14px;
  }
}

.description {
  margin-bottom: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;

  h3 {
    font-size: 16px;
    margin-bottom: 8px;
    color: #333;
  }

  p {
    color: #666;
    line-height: 1.8;
    font-size: 14px;
  }
}

.seller-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 0;
  border-top: 1px solid #f0f0f0;

  .seller-detail {
    display: flex;
    flex-direction: column;

    .seller-name {
      font-size: 14px;
      color: #333;
      font-weight: 500;
    }

    .seller-id {
      font-size: 12px;
      color: #999;
    }
  }
}

.action-row {
  margin-top: 16px;
}

.donation-info {
  margin-top: 16px;
}

.message-section {
  margin-top: 30px;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  h3 {
    font-size: 18px;
    margin-bottom: 16px;
    color: #333;
  }
}

.message-form {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.message-list {
  .message-item {
    display: flex;
    gap: 12px;
    padding: 12px 0;
    border-bottom: 1px solid #f5f5f5;
  }
}

.message-content {
  flex: 1;

  .message-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 4px;

    .msg-name {
      font-size: 14px;
      font-weight: 500;
      color: #333;
    }

    .msg-time {
      font-size: 12px;
      color: #999;
    }
  }

  .msg-text {
    font-size: 14px;
    color: #666;
    line-height: 1.6;
  }
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
