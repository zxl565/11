<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-title">
        <h2>填报数据统计系统</h2>
        <p>Vue3 + Element Plus + ECharts + Spring Boot + MyBatis</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="handleLogin">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" clearable :prefix-icon="User" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            show-password
            :prefix-icon="Lock"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <p class="tips">管理员：admin / 123456　普通用户：zhangsan / 123456</p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({ username: 'admin', password: '123456' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' }
  ]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    // 编程式导航：优先回到被守卫拦截的原页面（query 传参）
    const redirect = route.query.redirect || '/report/list'
    router.replace(redirect)
  } catch (error) {
    console.warn('登录失败：', error && error.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f2d3d 0%, #2f4a6d 55%, #409eff 100%);
}
.login-card {
  width: 380px;
  padding: 32px 34px 18px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.25);
}
.login-title {
  text-align: center;
  margin-bottom: 12px;
}
.login-title h2 {
  margin: 0;
  font-size: 22px;
  color: #1f2d3d;
}
.login-title p {
  margin: 8px 0 0;
  font-size: 12px;
  color: #909399;
}
.login-btn {
  width: 100%;
}
.tips {
  text-align: center;
  font-size: 12px;
  color: #909399;
  margin: 4px 0 10px;
}
</style>
