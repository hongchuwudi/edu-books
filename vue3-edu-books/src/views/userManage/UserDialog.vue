<template>
  <el-dialog
    v-model="visible"
    :title="dialogTitle"
    width="600px"
    :before-close="handleClose"
  >
    <el-form
      ref="userFormRef"
      :model="formData"
      :rules="rules"
      label-width="100px"
      label-position="right"
    >
      <el-form-item label="用户名" prop="username">
        <el-input
          v-model="formData.username"
          placeholder="请输入用户名"
          :disabled="dialogType === 'edit'"
        />
      </el-form-item>
      
      <el-form-item label="密码" prop="password" v-if="dialogType === 'create'">
        <el-input
          v-model="formData.password"
          placeholder="请输入密码"
          type="password"
          show-password
        />
      </el-form-item>
      
      <el-form-item label="姓名" prop="name">
        <el-input v-model="formData.name" placeholder="请输入姓名" />
      </el-form-item>
      
      <el-form-item label="角色" prop="role">
        <el-select v-model="formData.role" placeholder="请选择角色">
          <el-option label="管理员" :value="0" />
          <el-option label="教师" :value="1" />
          <el-option label="学生" :value="2" />
        </el-select>
      </el-form-item>
      
      <el-form-item label="状态" prop="status">
        <el-switch
          v-model="formData.status"
          :active-value="1"
          :inactive-value="0"
          active-text="启用"
          inactive-text="禁用"
        />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="formData.email" placeholder="请输入邮箱" />
      </el-form-item>
      <el-form-item label="学校" prop="school">
        <el-input v-model="formData.school" placeholder="请输入学校" />
      </el-form-item>
      <el-form-item label="身份证号" prop="idNumber">
        <el-input v-model="formData.idNumber" placeholder="请输入身份证号" />
      </el-form-item>
    </el-form>
    
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="submitForm" :loading="submitting">
        确定
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import {createUserApi,updateUserApi} from '@/api/user'

const props = defineProps({
  modelValue: Boolean,
  dialogType: {
    type: String,
    default: 'create',
    validator: (value) => ['create', 'edit'].includes(value)
  },
  userData: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'refresh'])

const visible = ref(false)
const submitting = ref(false)
const userFormRef = ref(null)

// 表单数据
const formData = ref({
  username: '',
  password: '',
  name: '',
  role: null,
  status: 1,
  email: '',
  school: '',
  idNumber: ''
})

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '长度在4到20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在6到20个字符', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  idNumber: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { 
      pattern: /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/,
      message: '请输入正确的身份证号',
      trigger: 'blur'
    }
  ]
}

// 对话框标题
const dialogTitle = computed(() => props.dialogType === 'create' ? '新增用户' : '编辑用户')

// 监听visible变化
watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val) {
    // 重置表单
    if (userFormRef.value) {
      userFormRef.value.resetFields()
    }
    
    // 编辑模式下填充数据
    if (props.dialogType === 'edit' && props.userData) {
      formData.value = { ...props.userData }
    } else {
      // 创建模式重置表单
      formData.value = {
        username: '',
        password: '',
        name: '',
        role: null,
        status: 1,
        email: '',
        school: '',
        idNumber: ''
      }
    }
  }
})

// 监听visible变化并emit
watch(visible, (val) => {
  emit('update:modelValue', val)
})

// 关闭对话框
const handleClose = () => {
  visible.value = false
}

// 提交表单
const submitForm = async () => {
  try {
    await userFormRef.value.validate()
    submitting.value = true
    
    if (props.dialogType === 'create') {
      await createUserApi(formData.value)
      ElMessage.success('新增用户成功')
    } else {
      await updateUserApi(formData.value.id, formData.value)
      ElMessage.success('更新用户成功')
    }
    
    handleClose()
    emit('refresh')
  } catch (error) {
    if (error.name !== 'ValidateError') {
      // ElMessage.error(props.dialogType === 'create' ? '新增用户失败' : '更新用户失败')
      console.error('更新/编辑操作失败:', error.msg)
    }
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.el-form {
  padding-right: 20px;
  
  :deep(.el-input),
  :deep(.el-select) {
    width: 100%;
  }
}
</style>