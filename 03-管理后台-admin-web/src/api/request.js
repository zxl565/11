import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * 统一 axios 实例
 * baseURL 为 /api，由 vite 开发代理转发到 Spring Boot 后端 http://localhost:8080
 */
const request = axios.create({
  baseURL: '/api',
  timeout: 8000
})

// 请求拦截器：统一携带 JWT 令牌
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('rms_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：统一解包 Result{code,msg,data}，统一错误提示
request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && body.code && body.code !== 200) {
      ElMessage.error(body.msg || '接口返回异常')
      return Promise.reject(new Error(body.msg || '接口返回异常'))
    }
    return body
  },
  (error) => {
    const status = error.response && error.response.status
    // 未登录 / Token 过期：清理本地登录状态并回到登录页
    if (status === 401) {
      localStorage.removeItem('rms_token')
      localStorage.removeItem('rms_user')
      localStorage.removeItem('rms_role')
      ElMessage.error('登录状态已失效，请重新登录')
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
      return Promise.reject(error)
    }
    const body = error.response && error.response.data
    const msg = (body && body.msg) || '请求失败，请确认后端服务已启动（http://localhost:8080）'
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default request
