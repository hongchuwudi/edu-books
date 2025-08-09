import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import pinia from './stores'
import BaiduMap from 'vue-baidu-map-3x' // 使用 Vue 3 专用库
import '@/assets/main.scss'
import { useUserStore } from '@/stores/modules/user'
const app = createApp(App)

// 必须先 use pinia
app.use(pinia)
app.use(router)
app.use(BaiduMap, {
  ak: '0NXKJBQetvJWGeXBtX3aR3QWmf3ef5Nd'  // 必须替换成实际AK
})

// 现在可以安全使用 store
const setupTokenCheck = () => {
  const userStore = useUserStore()

  const checkToken = () => {
    if (userStore.token && userStore.isTokenExpired()) {
      userStore.removeToken()
      userStore.clearUserInfo()
      router.push('/login').then(() => {
        // 可选的提示
        console.log('Token已过期，请重新登录')
      })
    }
  }

  // 启动时立即检查
  checkToken()

  // 设置定时检查（每5分钟）
  const timer = setInterval(checkToken, 5 * 60 * 1000)

  // 提供清除定时器的方法（可选）
  return () => clearInterval(timer)
}

// 启动 token 检查
const cleanupTokenCheck = setupTokenCheck()

// 如果需要，可以在应用卸载时清理
// app.unmount = () => { cleanupTokenCheck(); originalUnmount() }

app.mount('#app')