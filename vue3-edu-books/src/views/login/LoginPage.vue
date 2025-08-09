<script setup>
import { User, Lock } from '@element-plus/icons-vue'
import { ref, watch } from 'vue'
import { userRegisterService, userLoginService } from '@/api/user'
import { useUserStore } from '@/stores'
import { useRouter } from 'vue-router'

// 是否注册状态
const isRegister = ref(false)
// 表单引用和表单数据
const form = ref()
const formModel = ref({
  username: '',
  password: '',
  repassword: ''
})

// 注册函数
const register = async () => {
  await form.value.validate()
  await userRegisterService(formModel.value)
  ElMessage.success('注册成功')
  isRegister.value = false
}

// 登录函数
const userStore = useUserStore()
const router = useRouter()
const login = async () => {
  await form.value.validate()
  try {
    // 先清除旧用户信息
    userStore.clearUserInfo()
    
    const res = await userLoginService({
      username: formModel.value.username,
      password: formModel.value.password
    })
    
    // 设置新token
    userStore.setToken(res.token)
    
    // 强制获取最新用户信息
    await userStore.getUserInfo()
    
    ElMessage.success('登录成功')
    
    // 根据角色跳转
    const role = userStore.userInfo.role
    if (role === 0) {
      router.push('/admin/dashboard')
    } else {
      router.push('/user/books')
    }
  } catch (error) {
    // ElMessage.error('登录失败: ' + (error.response?.data?.message || error.message))
    console.log('登录失败: ' + error.msg)
  }
}

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 5, max: 10, message: '用户名长度在5-10个字符之间', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9]{5,10}$/, message: '用户名只能是字母和数字', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 5, max: 10, message: '密码长度在5-10个字符之间', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9!@.*_\-]{6,20}$/, message: '密码只能是字母,数字以及!@.*_-', trigger: 'blur' }
  ],
  repassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== formModel.value.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 监听注册/登录切换，清空表单
watch(isRegister, () => {
  formModel.value = { username: '', password: '', repassword: '' }
})
</script>

<template>
  <el-row class="login-page">
    <el-col :span="12" class="bg"></el-col>
    <el-col :span="6" :offset="3" class="form">
      <!-- 注册表单 -->
      <el-form ref="form" :model="formModel" :rules="rules" size="large" autocomplete="off" v-if="isRegister"
        class="transparent-form" @submit.prevent="register">
        <el-form-item class="title-item">
          <h1 class="form-title">智慧校园-注册</h1>
        </el-form-item>
        <el-form-item prop="username">
          <el-input v-model="formModel.username" :prefix-icon="User" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="formModel.password" :prefix-icon="Lock" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item prop="repassword">
          <el-input v-model="formModel.repassword" :prefix-icon="Lock" type="password" placeholder="请再次输入密码"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button class="button" type="primary" auto-insert-space native-type="submit">
            注册
          </el-button>
        </el-form-item>
        <el-form-item class="flex">
          <el-link class="info" type="info" :underline="false" @click="isRegister = false">
            ← 返回
          </el-link>
        </el-form-item>
      </el-form>

      <!-- 登录表单 -->
      <el-form ref="form" :model="formModel" :rules="rules" size="large" autocomplete="off" v-else
        class="transparent-form" @submit.prevent="login">
        <el-form-item class="title-item">
          <h1 class="form-title">智慧校园-登录</h1>
        </el-form-item>
        <el-form-item prop="username">
          <el-input v-model="formModel.username" :prefix-icon="User" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="formModel.password" :prefix-icon="Lock" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item class="flex word">
          <div class="flex">
            <el-checkbox>记住我</el-checkbox>
            <el-link type="primary" :underline="false">&nbsp;&nbsp;&nbsp;&nbsp;忘记密码？</el-link>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button class="button" type="primary" auto-insert-space native-type="submit">登录</el-button>
        </el-form-item>
        <el-form-item class="flex">
          <el-link class="info" type="info" :underline="false" @click="isRegister = true">
            注册 →
          </el-link>
        </el-form-item>
      </el-form>
    </el-col>

  </el-row>
</template>

<style lang="scss" scoped>
.transparent-form {
  background: rgba(243, 243, 243, 0.4) !important;
  backdrop-filter: blur(5px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  padding: 20px;

  :deep(.el-input__wrapper) {
    background-color: rgba(255, 255, 255, 0.2);
    box-shadow: none;
  }

  :deep(.el-form-item__label) {
    color: white;
  }
}

.info {
  color: #000000;  /* 比默认灰色更深 */
  font-size: 14px;
  
  /* 或者添加文字阴影增强对比 */
  text-shadow: 0 1px 1px rgba(255, 255, 255, 0.3);
  
  /* 如果是链接样式 */
  &.el-link {
    color: #409EFF;  /* Element Plus 主蓝色 */
    &:hover {
      color: #337ecc;  /* 深一点的蓝色 */
    }
  }
}

.login-page {
  height: 100vh;
  background-color: #ffffff;
  background: url('@/assets/eduBooks/login_bg.png') no-repeat center / cover;

  .bg {
    background: url('@/assets/eduBooks/logo3.png') no-repeat 60% center / 240px auto;
    border-radius: 0 20px 20px 0;
  }

  /* 提示文字样式 */
  .el-form-item__label,
  .el-checkbox__label,
  .el-link {
    color: #444;  /* 深灰色 */
  }

  /* 错误提示信息 */
  .el-form-item__error {
    color: #f56c6c;  /* 保持红色错误提示 */
    font-weight: bold;
  }

  /* 链接样式 */
  .el-link {
    color: #0080ff;  /* 深蓝色 */
    &:hover {
      color: #0a4781;  /* 更深的悬停色 */
    }
  }

  .form-title {
    width: 100%; // 宽度占满容器
    text-align: center; // 文字水平居中
    margin: 0 auto; // 块级元素水平居中
    padding: 10px 0; // 上下内边距
    color: #333; // 文字颜色（可根据需要调整）
    font-size: 24px; // 字体大小
    font-weight: bold; // 加粗
  }

  .form {
    display: flex;
    flex-direction: column;
    justify-content: center;
    user-select: none;

    .title {
      margin: 0 auto;

    }

    .button {
      width: 100%;
      margin-top: 10px;
    }

    .flex {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
}
</style>