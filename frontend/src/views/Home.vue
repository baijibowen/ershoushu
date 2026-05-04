<template>
  <div class="home-page">
    <div class="banner">
      <h1>📚 校园二手书交易平台</h1>
      <p>让知识传递，让书香延续 — 买卖二手书，捐献闲置书</p>
    </div>

    <div class="search-bar">
      <el-input v-model="searchKeyword" placeholder="搜索书名、作者、ISBN..." size="large" clearable
        @keyup.enter="handleSearch">
        <template #append>
          <el-button @click="handleSearch" :icon="Search">搜索</el-button>
        </template>
      </el-input>
    </div>

    <div class="filter-section">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="售卖书籍" name="SALE" />
        <el-tab-pane label="捐献书籍" name="DONATION" />
      </el-tabs>
      <div class="filters">
        <el-select v-model="filters.conditionLevel" placeholder="新旧程度" clearable size="default"
          @change="handleSearch">
          <el-option label="全新" value="全新" />
          <el-option label="九成新" value="九成新" />
          <el-option label="八成新" value="八成新" />
          <el-option label="七成新" value="七成新" />
          <el-option label="五成新及以下" value="五成新及以下" />
        </el-select>
        <el-input-number v-model="filters.minPrice" :min="0" placeholder="最低价" size="default"
          controls-position="right" @change="handleSearch" />
        <span class="price-sep">-</span>
        <el-input-number v-model="filters.maxPrice" :min="0" placeholder="最高价" size="default"
          controls-position="right" @change="handleSearch" />
      </div>
    </div>

    <div class="book-grid" v-loading="loading">
      <el-empty v-if="books.length === 0 && !loading" description="暂无书籍" />
      <el-row :gutter="16">
        <el-col :xs="12" :sm="8" :md="6" v-for="book in books" :key="book.id">
          <el-card class="book-card card-hover" shadow="hover" @click="goDetail(book.id)">
            <div class="book-image">
              <el-image :src="getFirstImage(book.images)" fit="cover" style="width: 100%; height: 200px">
                <template #error>
                  <div class="image-placeholder">
                    <el-icon :size="40"><Reading /></el-icon>
                  </div>
                </template>
              </el-image>
              <span :class="book.type === 'SALE' ? 'type-tag tag-sale' : 'type-tag tag-donation'">
                {{ book.type === 'SALE' ? '售卖' : '捐献' }}
              </span>
            </div>
            <div class="book-info">
              <h3 class="book-title">{{ book.title }}</h3>
              <p class="book-author" v-if="book.author">{{ book.author }}</p>
              <div class="book-price">
                <span class="price-text" v-if="book.sellingPrice > 0">¥{{ book.sellingPrice }}</span>
                <span class="price-text" v-else style="color: #67c23a">免费</span>
                <span class="original-price" v-if="book.originalPrice && book.sellingPrice > 0">¥{{ book.originalPrice }}</span>
              </div>
              <div class="book-meta">
                <el-tag size="small" type="info" v-if="book.conditionLevel">{{ book.conditionLevel }}</el-tag>
                <span class="seller">{{ book.userName }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="pagination" v-if="total > pageSize">
      <el-pagination v-model:current-page="currentPage" :page-size="pageSize" :total="total"
        layout="prev, pager, next" @current-change="loadBooks" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { bookApi, type BookInfo } from '@/api'

const router = useRouter()
const loading = ref(false)
const books = ref<BookInfo[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const activeTab = ref('SALE')
const searchKeyword = ref('')

const filters = reactive({
  conditionLevel: '',
  minPrice: undefined as number | undefined,
  maxPrice: undefined as number | undefined
})

const getFirstImage = (images: string) => {
  if (!images) return ''
  return images.split(',')[0]
}

const loadBooks = async () => {
  loading.value = true
  try {
    const res = await bookApi.searchBooks({
      type: activeTab.value,
      keyword: searchKeyword.value || undefined,
      conditionLevel: filters.conditionLevel || undefined,
      minPrice: filters.minPrice,
      maxPrice: filters.maxPrice,
      page: currentPage.value - 1,
      size: pageSize.value
    })
    books.value = res.data.content
    total.value = res.data.totalElements
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadBooks()
}

const handleTabChange = () => {
  currentPage.value = 1
  loadBooks()
}

const goDetail = (id: number) => {
  router.push(`/book/${id}`)
}

onMounted(() => {
  loadBooks()
})
</script>

<style scoped lang="scss">
.home-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.banner {
  text-align: center;
  padding: 40px 20px 20px;

  h1 {
    font-size: 28px;
    color: #333;
    margin-bottom: 8px;
  }

  p {
    color: #999;
    font-size: 15px;
  }
}

.search-bar {
  max-width: 600px;
  margin: 20px auto;
}

.filter-section {
  margin-bottom: 20px;

  .filters {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
  }

  .price-sep {
    color: #999;
  }
}

.book-grid {
  min-height: 300px;
}

.book-card {
  margin-bottom: 16px;
  cursor: pointer;
  border-radius: 8px;
  overflow: hidden;
}

.book-image {
  position: relative;

  .type-tag {
    position: absolute;
    top: 8px;
    right: 8px;
    padding: 2px 10px;
    border-radius: 4px;
    font-size: 12px;
    color: #fff;
  }
}

.image-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 200px;
  background: #f5f7fa;
  color: #c0c4cc;
}

.book-info {
  padding: 8px 0 0;

  .book-title {
    font-size: 15px;
    color: #333;
    margin-bottom: 4px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .book-author {
    font-size: 13px;
    color: #999;
    margin-bottom: 6px;
  }

  .book-price {
    margin-bottom: 6px;
  }

  .book-meta {
    display: flex;
    align-items: center;
    justify-content: space-between;

    .seller {
      font-size: 12px;
      color: #999;
    }
  }
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>
