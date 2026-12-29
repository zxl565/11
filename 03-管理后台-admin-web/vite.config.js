import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5173,
    open: false,
    // 开发环境把 /api 与 /uploads 请求代理到 Spring Boot 后端（8080），避免跨域
    proxy: {
      '/api': {
        // 默认代理到 8080；如 8080 被占用，可用环境变量 VITE_API_TARGET 覆盖（如 http://localhost:8081）
        target: process.env.VITE_API_TARGET || 'http://localhost:8080',
        changeOrigin: true
      },
      // 头像等上传文件的静态访问（M1）
      '/uploads': {
        target: process.env.VITE_API_TARGET || 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
