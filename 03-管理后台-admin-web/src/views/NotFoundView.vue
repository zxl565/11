<template>
  <div class="not-found">
    <h1>404</h1>
    <p>页面不存在，可能是路由地址输入有误</p>
    <el-button type="primary" @click="$router.replace('/report/list')">返回首页</el-button>
  </div>
</template>

<style scoped>
.not-found {
  height: 70vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
}
.not-found h1 {
  margin: 0;
  font-size: 72px;
  color: #c0c4cc;
}
.not-found p {
  margin: 0 0 12px;
  color: #909399;
}
</style>
