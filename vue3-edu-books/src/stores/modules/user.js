import { defineStore } from "pinia"
import { ref } from "vue"
import { userGetInfoService } from "@/api/user"
import pinia from ".."

export const useUserStore = defineStore('edu-books', () => {
  // 用户token
  const token = ref('')
  const setToken = (newToken) => token.value = newToken   // 设置token
  const getToken = () => token.value                      // 获取token
  const removeToken = () => token.value = ''              // 清除token
  // token 过期检查方法
  const isTokenExpired = () => {
    if (!token.value) return true
    try {
      // JWT 通常由三部分组成，用点分隔
      const payload = JSON.parse(atob(token.value.split('.')[1]))
      const exp = payload.exp
      // 检查过期时间（exp 是 Unix 时间戳，单位秒）
      return Date.now() >= exp * 1000
    } catch (e) {
      console.error('解析 token 失败:', e)
      return true // 解析失败视为过期
    }
  }

  // 用户信息对象
  const userInfo = ref({
    id: null,
    userName: '',
    role: null,       // 0-管理员 1-普通用户(根据您的返回数据)
    roleName: '',
    pubId: null       // 根据token解析可能有出版社ID
  })
  // 获取用户信息 (根据API返回结构调整)
  const getUserInfo = async () => {
    if (isTokenExpired()) {
      removeToken()
      clearUserInfo()
      return null  // 依然返回null保持一致性
    }

    try {
      const res = await userGetInfoService()
      if (res) {
        userInfo.value = {
          id: res.id,                 // 主键id
          userName: res.username,     // 用户名 唯一
          role: res.role,             // 用户密码，sha-256单向加密存储 64位16进制码
          roleName: res.roleName || (res.role === 0 ? '管理员' : '普通用户'),// 用户角色 0-admin,1-teacher教师, 2-student学生,...
          status: res.status,         // 用户账号状态 0:禁用，1:启用
          sex: res.sex,               // 性别 男或女
          name: res.name,             // 用户姓名
          idNumber: res.idNumber,     // 身份证号 18位字符串
          school: res.school,         // 所在学校
          email: res.email,           // 电子邮箱
          createTime: res.createTime, // 创建时间
          updateTime: res.updateTime, // 修改时间
          picture: res.picture || '@/assets/eduBooks/OIP-C.jpg', // 用户头像信息
        }
        console.log('获取用户信息成功:', userInfo.value)
        return res
      }
      return null
    } catch (error) {
      console.error('获取用户信息失败:', error)
      return null
    }
  }
  // 设置用户信息
  const setUserInfo = (info) => {
    userInfo.value = {
      ...userInfo.value,
      ...info
    }
  }
  // 清除用户信息 (退出登录时使用)
  const clearUserInfo = () => {
    userInfo.value = {
      id: null,
      userName: '',
      role: null,
      roleName: '',
      pubId: null
    }
  }
  // 判断是否是管理员
  const isAdmin = () => userInfo.value.role === 0

  return {
    token,
    userInfo,
    setToken,
    getToken,
    removeToken,
    getUserInfo,
    setUserInfo,
    clearUserInfo,
    isAdmin,
    isTokenExpired
  }
}, {
  persist: {
    key: 'edu-books-user',                // 自定义存储的key
    paths: ['token', 'userInfo'],         // 只持久化token和userInfo
    storage: localStorage                 // 默认是localStorage
  }
})