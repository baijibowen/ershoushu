<template>
  <div class="profile-page">
    <el-container>
      <el-aside width="200px">
        <el-menu :default-active="activeMenu" router>
          <el-menu-item index="/profile">
            <el-icon><Document /></el-icon>
            <span>我的发布</span>
          </el-menu-item>
          <el-menu-item index="/profile/orders">
            <el-icon><List /></el-icon>
            <span>我的订单</span>
          </el-menu-item>
          <el-menu-item index="/profile/donations">
            <el-icon><Present /></el-icon>
            <span>我的捐献</span>
          </el-menu-item>
          <el-menu-item index="/profile/balance">
            <el-icon><Wallet /></el-icon>
            <span>余额管理</span>
          </el-menu-item>
          <el-menu-item index="/profile/messages">
            <el-icon><ChatDotRound /></el-icon>
            <span>我的留言</span>
          </el-menu-item>
          <el-menu-item index="/profile/info">
            <el-icon><User /></el-icon>
            <span>个人资料</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style scoped lang="scss">
.profile-page {
  max-width: 1100px;
  margin: 0 auto;
  padding: 20px;

  .el-aside {
    background: #fff;
    border-radius: 8px;
    margin-right: 16px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  }

  .el-main {
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    min-height: 500px;
  }
}
</style>
