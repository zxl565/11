<template>
  <el-container class="layout">
    <el-aside width="220px" class="layout-aside">
      <div class="logo">
        <el-icon :size="22"><Histogram /></el-icon>
        <span>填报数据统计</span>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#1f2d3d"
        text-color="#c0c4cc"
        active-text-color="#ffd04b"
      >
        <el-sub-menu index="report">
          <template #title>
            <el-icon><DataAnalysis /></el-icon>
            <span>填报管理</span>
          </template>
          <el-menu-item index="/report/list">
            <el-icon><Tickets /></el-icon>
            <span>填报数据</span>
          </el-menu-item>
          <el-menu-item index="/report/stats">
            <el-icon><TrendCharts /></el-icon>
            <span>统计面板</span>
          </el-menu-item>
          <el-menu-item index="/report/trend">
            <el-icon><DataLine /></el-icon>
            <span>月度趋势</span>
          </el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/about">
          <el-icon><InfoFilled /></el-icon>
          <span>关于系统</span>
        </el-menu-item>
        <el-menu-item v-if="userStore.isAdmin" index="/operlog">
          <el-icon><Document /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout-header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/report/list' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item v-for="item in breadcrumb" :key="item">{{ item }}</el-breadcrumb-item>
        </el-breadcrumb>

        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-avatar :size="28" :src="userStore.avatar || undefined" style="background: #409eff">
              {{ userStore.username.charAt(0).toUpperCase() }}
            </el-avatar>
            <span class="user-name">{{ userStore.username }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="layout-main">
        <!-- 一级路由出口：填报管理 / 关于系统 / 个人中心 / 操作日志 -->
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { fetchProfileApi } from '@/api/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 面包屑根据当前路由 meta.title 自动生成
const breadcrumb = computed(() => {
  return route.matched
    .filter((item) => item.meta && item.meta.title)
    .map((item) => item.meta.title)
})

// 进入主布局时同步一次个人资料，保证刷新后头像仍是最新（M1）
onMounted(async () => {
  if (!userStore.token) return
  try {
    const data = await fetchProfileApi()
    if (data && data.avatar) userStore.setAvatar(data.avatar)
  } catch (e) {
    // 接口异常已由 axios 拦截器统一提示，此处忽略
  }
})

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.replace({ path: '/login' })
  }
}
</script>

<style scoped>
.layout {
  height: 100vh;
}
.layout-aside {
  background: #1f2d3d;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 18px;
  color: #fff;
  font-size: 17px;
  font-weight: 600;
  letter-spacing: 1px;
  background: #18232f;
}
.layout-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #e6e8eb;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  outline: none;
}
.user-name {
  font-size: 14px;
  color: #303133;
}
.layout-main {
  background: #f3f5f8;
  padding: 18px;
}
</style>
