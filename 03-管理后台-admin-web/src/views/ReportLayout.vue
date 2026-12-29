<template>
  <div class="report-layout">
    <el-card shadow="never" class="sub-nav">
      <div class="sub-nav-inner">
        <el-tabs :model-value="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="填报数据" name="/report/list" />
          <el-tab-pane label="统计面板" name="/report/stats" />
          <el-tab-pane label="月度趋势" name="/report/trend" />
        </el-tabs>
        <span class="sub-tip">当前分类：{{ $route.meta.title }}</span>
      </div>
    </el-card>

    <!-- 二级路由出口：列表 / 统计 / 趋势 / 详情 -->
    <router-view v-slot="{ Component }">
      <transition name="fade" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

// 详情页不属于两个 tab 之一，这里回落到列表
const activeTab = computed(() => {
  if (route.path.startsWith('/report/stats')) return '/report/stats'
  if (route.path.startsWith('/report/trend')) return '/report/trend'
  return '/report/list'
})

function handleTabChange(name) {
  router.push(name)
}
</script>

<style scoped>
.sub-nav {
  margin-bottom: 14px;
  border-radius: 8px;
}
.sub-nav-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.sub-nav-inner :deep(.el-tabs__header) {
  margin-bottom: 0;
}
.sub-tip {
  font-size: 13px;
  color: #909399;
}
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.18s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
