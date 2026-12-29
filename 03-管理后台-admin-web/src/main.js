import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'

import App from './App.vue'
import router from './router'
import pinia from './store'
import './styles/global.css'

const app = createApp(App)

// 注册 Element Plus 全部图标，模板中可直接使用 <el-icon><User /></el-icon>
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(pinia)          // 全局状态管理 Pinia，必须早于 router 安装
app.use(router)         // Vue Router 4
app.use(ElementPlus, { locale: zhCn })
app.mount('#app')
