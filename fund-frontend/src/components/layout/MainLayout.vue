<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const dark = ref(authStore.isDarkMode)

watch(
  () => authStore.isDarkMode,
  (val) => {
    dark.value = val
  },
)

const isDarkMode = computed(() => authStore.isDarkMode)

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/realtime-fund')) return 'RealTimeFund'
  if (path.startsWith('/funds/')) return 'Funds'
  if (path.startsWith('/funds')) return 'Funds'
  if (path.startsWith('/rankings')) return 'Rankings'
  if (path.startsWith('/holdings')) return 'Holdings'
  if (path.startsWith('/analytics')) return 'Analytics'
  if (path.startsWith('/prediction')) return 'Prediction'
  if (path.startsWith('/notification')) return 'Notification'
  if (path.startsWith('/settings')) return 'Settings'
  return 'Home'
})

function handleMenuSelect(index: string) {
  switch (index) {
    case 'Home':
      router.push('/')
      break
    case 'RealTimeFund':
      router.push('/realtime-fund')
      break
    case 'Funds':
      router.push('/funds')
      break
    case 'Rankings':
      router.push('/rankings')
      break
    case 'Holdings':
      router.push('/holdings')
      break
    case 'Analytics':
      router.push('/analytics')
      break
    case 'Prediction':
      router.push('/prediction')
      break
    case 'Notification':
      router.push('/notification')
      break
    case 'Settings':
      router.push('/settings')
      break
  }
}

function toggleDark(val: boolean) {
  authStore.setDarkMode(val)
}

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<template>
  <div class="app-shell" :class="{ 'is-dark': isDarkMode }">
    <el-container class="app-container">
      <el-header class="app-header">
        <div class="logo">基金收益预测与管理</div>
        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          :ellipsis="false"
          class="app-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="Home">首页</el-menu-item>
          <el-menu-item index="RealTimeFund">实时估值</el-menu-item>
          <el-menu-item index="Funds">基金</el-menu-item>
          <el-menu-item index="Rankings">排行</el-menu-item>
          <el-menu-item index="Holdings">持仓</el-menu-item>
          <el-menu-item index="Analytics">分析</el-menu-item>
          <el-menu-item index="Prediction">预测</el-menu-item>
          <el-menu-item index="Notification">提醒</el-menu-item>
          <el-menu-item index="Settings">设置</el-menu-item>
        </el-menu>
        <div class="header-right">
          <el-switch
            v-model="dark"
            inline-prompt
            active-text="暗色"
            inactive-text="明亮"
            @change="toggleDark"
          />
          <el-button type="text" class="logout-btn" @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
  background-color: var(--bg-color, #f5f7fa);
}

.app-container {
  min-height: 100vh;
}

.app-header {
  display: flex;
  align-items: center;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  z-index: 10;
}

.logo {
  font-size: 18px;
  font-weight: 600;
  margin-right: 32px;
}

.app-menu {
  flex: 1;
  border-bottom: none;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.logout-btn {
  padding: 0 8px;
}

.app-main {
  padding: 16px 24px 24px;
  background-color: #f5f7fa;
}

.app-shell.is-dark .app-main {
  background-color: #141414;
}
</style>
