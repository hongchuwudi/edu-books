<template>
  <div class="change-password-container">
    <el-card class="password-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>修改密码</h2>
          <el-button 
            type="primary" 
            :icon="Refresh" 
            @click="resetForm"
          >
            重置
          </el-button>
        </div>
      </template>

      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="120px"
        label-position="right"
      >
        <el-form-item label="当前密码" prop="currentPassword">
          <el-input
            v-model="passwordForm.currentPassword"
            type="password"
            show-password
            placeholder="请输入当前密码"
          />
        </el-form-item>

        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            show-password
            placeholder="请输入新密码"
          />
        </el-form-item>

        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            show-password
            placeholder="请再次输入新密码"
          />
        </el-form-item>

        <el-form-item>
          <el-button 
            type="primary" 
            @click="submitForm"
            :loading="submitting"
          >
            提交修改
          </el-button>
          <el-button @click="$router.back()">
            返回
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/modules/user'
import { Refresh } from '@element-plus/icons-vue'
import { changePasswordApi } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()
const passwordFormRef = ref(null)
const submitting = ref(false)

// 表单数据
const passwordForm = ref({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 表单验证规则
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致!'))
  } else {
    callback()
  }
}

const passwordRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在6到20个字符', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在6到20个字符', trigger: 'blur' },
    { 
      pattern: /^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z\d]{6,20}$/,
      message: '必须包含字母和数字',
      trigger: 'blur'
    }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 提交表单
const submitForm = async () => {
  try {
    await passwordFormRef.value.validate()
    submitting.value = true
    
    await changePasswordApi({
      oldPassword: passwordForm.value.currentPassword,
      newPassword: passwordForm.value.newPassword
    })
    
    ElMessage.success('密码修改成功')
    
    // 修改成功后退出登录
    userStore.removeToken()
    userStore.clearUserInfo()
    router.push('/login')
  } catch (error) {
    if (error.name !== 'ValidateError') {
      // ElMessage.error(error.msg || '密码修改失败')
      console.error('密码修改失败:', error.msg)
    }
  } finally {
    submitting.value = false
  }
}

// 重置表单
const resetForm = () => {
  passwordFormRef.value.resetFields()
}
</script>

<style lang="scss" scoped>
.change-password-container {
  max-width: 600px;
  margin: 20px auto;
  padding: 20px;
}

.password-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-form {
  margin-top: 20px;
  
  :deep(.el-input),
  :deep(.el-select) {
    width: 100%;
  }
}
</style>