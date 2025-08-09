import { useUserStore } from '@/stores/modules/user'
import axios from 'axios'
import router from '@/router'
import { ElMessage } from 'element-plus'

const baseURL = 'http://localhost:8081'

const instance = axios.create({
  baseURL,
  timeout: 10000, // 调整为10秒
  withCredentials: false // 明确禁用凭据（除非需要Cookies）
})

// 请求拦截器
instance.interceptors.request.use(
  (config) => {
    // 处理可能的OPTIONS预检请求
    if (config.method?.toUpperCase() === 'OPTIONS') return config

    // 添加Token
    const userStore = useUserStore()
    if (userStore.token) config.headers.token = `${userStore.token}` // 建议添加Bearer前缀

    // 确保Content-Type存在
    config.headers['Content-Type'] = config.headers['Content-Type'] || 'application/json'
    return config
  },
  (err) => {
    console.error('请求拦截器错误:', err)
    return Promise.reject(err)
  }
)

// 响应拦截器
instance.interceptors.response.use(
  (res) => {
    // 处理二进制流等非JSON响应
    if (res.config.responseType === 'blob' || res.config.responseType === 'arraybuffer') {
      return res
    }

    // 按业务码处理
    if (res.data?.code === undefined) {
      return res.data || res // 兼容无code字段的响应
    }

    if (res.data.code === 1) {
      return res.data.data ?? res.data // 返回核心数据
    } else {
      ElMessage({
        message: res.data.msg || `操作失败 (${res.data.code})`,
        type: 'error'
      })
      return Promise.reject(res.data) // 传递完整错误数据
    }
  },
  (err) => {
    // 网络错误（无响应）
    if (!err.response) {
      ElMessage({
        message: '网络连接异常，请检查服务是否可用',
        type: 'error'
      })
      return Promise.reject(err)
    }

    // HTTP状态码处理
    const status = err.response.status
    const serverMsg = err.response.data?.message || err.response.data?.msg

    switch (status) {
      case 401:
        ElMessage({
          message: serverMsg || '登录已过期，请重新登录',
          type: 'error'
        })
        router.push('/login')
        break
      case 403:
        ElMessage({
          message: serverMsg || '没有操作权限',
          type: 'warning'
        })
        break
      case 404:
        ElMessage({
          message: serverMsg || '资源不存在',
          type: 'error'
        })
        break
      case 500:
        ElMessage({
          message: serverMsg || '服务器内部错误',
          type: 'error'
        })
        break
      default:
        ElMessage({
          message: `请求失败 (${status})`,
          type: 'error'
        })
    }

    return Promise.reject(err.response?.data || err)
  }
)

export default instance
export { baseURL }