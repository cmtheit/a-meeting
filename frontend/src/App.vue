<template>
  <div id="app">
    <a-layout v-if="showLayout">
      <a-layout-header class="header">
        <div class="header-content">
          <div class="header-left">
            <h1>会议预约系统</h1>
          </div>
          <div class="header-right" v-if="isLoggedIn">
            <a-space>
              <a-button type="link" @click="$router.push('/meeting')">会议列表</a-button>
              <a-button type="link" @click="$router.push('/rooms')">会议室</a-button>
              <span>欢迎，{{ currentUser?.username }}</span>
              <a-tag :color="currentUser?.role === 'admin' ? 'red' : 'blue'">
                {{ currentUser?.role === 'admin' ? '管理员' : '用户' }}
              </a-tag>
              <a-button type="link" @click="handleLogout">退出</a-button>
            </a-space>
          </div>
        </div>
      </a-layout-header>
      <a-layout-content class="content">
        <router-view />
      </a-layout-content>
    </a-layout>
    <router-view v-else />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch, watchEffect } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { isLoggedIn as checkLoggedIn, getUser, clearAuth, isAdmin as checkIsAdmin } from '@/utils/auth'
import { logout } from '@/api/user'
import type { User } from '@/types/user'

const router = useRouter()
const route = useRoute()

// 使用 ref 来存储用户信息，确保响应式更新
const currentUser = ref<User | null>(getUser())
const isLoggedIn = ref(checkLoggedIn())

// 更新用户信息的函数
const updateUserInfo = () => {
  currentUser.value = getUser()
  isLoggedIn.value = checkLoggedIn()
}

const isAdmin = () => {
  return currentUser.value?.role === 'admin'
}

// 判断是否显示布局（登录和注册页面不显示）
const showLayout = computed(() => {
  return route.path !== '/login' && route.path !== '/register'
})

// 使用 watchEffect 确保用户信息始终是最新的
watchEffect(() => {
  // 当路由变化时，更新用户信息
  route.path
  updateUserInfo()
})

// 监听自定义事件，当用户信息更新时触发
window.addEventListener('userInfoUpdated', () => {
  updateUserInfo()
})

const handleLogout = async () => {
  try {
    await logout()
  } catch (error) {
    console.error('退出失败:', error)
  } finally {
    clearAuth()
    currentUser.value = null
    isLoggedIn.value = false
    message.success('已退出登录')
    router.push('/login')
  }
}

onMounted(() => {
  // 初始化用户信息
  updateUserInfo()
  
  // 如果未登录且不在登录/注册页面，跳转到登录页
  if (!isLoggedIn.value && route.path !== '/login' && route.path !== '/register') {
    router.push('/login')
  }
})
</script>

<style>
#app {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.header {
  background-color: #1890ff;
  color: #fff;
  line-height: 64px;
  padding: 0 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left h1 {
  font-size: 24px;
  font-weight: 500;
  color: #fff;
  margin: 0;
}

.header-right {
  color: #fff;
}

.content {
  padding: 20px;
  min-height: calc(100vh - 64px);
  background-color: #f0f2f5;
}
</style>
