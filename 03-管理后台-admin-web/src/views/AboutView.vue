<template>
  <el-card shadow="never">
    <template #header><span class="card-title">关于系统</span></template>
    <el-descriptions :column="1" border>
      <el-descriptions-item label="系统名称">跨端数据填报与可视化统计系统（PC 管理后台）</el-descriptions-item>
      <el-descriptions-item label="前端框架">Vue 3.5（Composition API + setup 语法糖）</el-descriptions-item>
      <el-descriptions-item label="路由">Vue Router 4（嵌套路由、params/query 传参、全局前置守卫）</el-descriptions-item>
      <el-descriptions-item label="状态管理">Pinia 2（user 仓库 / report 仓库）</el-descriptions-item>
      <el-descriptions-item label="UI 组件库">Element Plus 2.8</el-descriptions-item>
      <el-descriptions-item label="数据可视化">ECharts 5（业务量柱状图 / 状态占比饼图 / 月度趋势折线图）</el-descriptions-item>
      <el-descriptions-item label="后端接口">Spring Boot 2.7 + MyBatis + MySQL + JWT，RESTful JSON 接口</el-descriptions-item>
      <el-descriptions-item label="接口前缀">/api（开发环境由 vite 代理到 http://localhost:8080）</el-descriptions-item>
    </el-descriptions>
  </el-card>
</template>

<script setup>
</script>

<style scoped>
.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
}
</style>
