<template>
  <div class="user-profile-container">
    <el-card class="profile-card" shadow="hover" >
      <template #header>
        <div class="card-header">
          <h2>个人信息</h2>
          <div class="header-actions">
            <el-button 
              type="primary" 
              @click="refreshUserInfo" 
              :loading="loading"
              :icon="Refresh"
            >
              刷新信息
            </el-button>
            <el-button 
              type="success" 
              @click="$router.push('/admin/change-password')"
              :icon="Key"
            >
              修改密码
            </el-button>
          </div>
        </div>
      </template>

      <div class="profile-content">
        <!-- 左侧头像 -->
        <div class="avatar-section">
          <UserAvatar />
        </div>

        <!-- 用户信息展示 -->
        <div class="user-info" >
          <el-descriptions :column="1" border size="large" label-align="right" label-size="120px">
            <el-descriptions-item label="用户ID">
              <el-tag>{{ user.id || '未获取' }}</el-tag>
            </el-descriptions-item>

            <el-descriptions-item label="用户名">
              <el-text size="large">{{ user.userName }}</el-text>
            </el-descriptions-item>

            <el-descriptions-item label="姓名">
              <el-text>{{ user.name || '未设置' }}</el-text>
            </el-descriptions-item>

            <el-descriptions-item label="角色">
              <el-tag :type="getRoleTagType(user.role)">
                {{ getRoleName(user.role) }}
              </el-tag>
            </el-descriptions-item>

            <el-descriptions-item label="状态">
              <el-tag :type="user.status === 1 ? 'success' : 'danger'">
                {{ user.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </el-descriptions-item>

            <el-descriptions-item label="性别">
              <el-text>{{ user.sex || '未设置' }}</el-text>
            </el-descriptions-item>

            <el-descriptions-item label="学校">
              <el-text>{{ user.school || '未设置' }}</el-text>
            </el-descriptions-item>

            <el-descriptions-item label="邮箱">
              <el-text>{{ user.email || '未设置' }}</el-text>
            </el-descriptions-item>

            <el-descriptions-item label="创建时间">
              <el-text>{{ formatTime(user.createTime) }}</el-text>
            </el-descriptions-item>

            <el-descriptions-item label="更新时间">
              <el-text>{{ formatTime(user.updateTime) }}</el-text>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
      
      <div class="action-buttons">
        <el-button 
          type="primary" 
          @click="editUserInfo" 
          :disabled="!user.id"
          :icon="Edit"
        >
          编辑信息
        </el-button>

        <el-button 
          type="danger" 
          @click="logout" 
          :loading="logoutLoading"
          :icon="SwitchButton"
        >
          退出登录
        </el-button>
      </div>
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog 
      v-model="editDialogVisible" 
      title="编辑个人信息" 
      width="50%"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="editFormRef"
        :model="editForm" 
        :rules="editRules"
        label-width="120px"
      >
        <el-form-item label="用户名">
          <el-input v-model="editForm.username" disabled />
        </el-form-item>

        <el-form-item label="姓名" prop="name">
          <el-input v-model="editForm.name" />
        </el-form-item>

        <el-form-item label="性别" prop="sex">
          <el-select v-model="editForm.sex" placeholder="请选择性别">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>

        <el-form-item label="学校" prop="school">
          <el-input v-model="editForm.school" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" type="email" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="submitEditForm"
          :loading="submitting"
        >
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/modules/user'
import { 
  Edit,
  Refresh,
  SwitchButton,
  Key
} from '@element-plus/icons-vue'
import { formatTime } from '@/utils/format'
import UserAvatar from './UserAvatar.vue'
import { updateUserApi } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const logoutLoading = ref(false)
const editDialogVisible = ref(false)
const submitting = ref(false)
const editFormRef = ref(null)

// 表单数据
const editForm = ref({
  id: '',
  username: '',
  name: '',
  sex: '',
  school: '',
  email: ''
})

// 表单验证规则
const editRules = {
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在2到20个字符', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

// 计算属性
const token = computed(() => userStore.token)
const user = computed(() => {
  const storeUser = userStore.userInfo || {}
  return {
    ...storeUser,
    roleName: getRoleName(storeUser.role)
  }
})

// 获取角色名称
const getRoleName = (role) => {
  const roles = {
    0: '管理员',
    1: '教师',
    2: '学生'
  }
  return roles[role] || '未知角色'
}

// 获取角色标签类型
const getRoleTagType = (role) => {
  const types = {
    0: 'danger',   // 管理员
    1: 'warning',  // 教师
    2: 'success'   // 学生
  }
  return types[role] || 'info'
}

// 刷新用户信息
const refreshUserInfo = async () => {
  try {
    loading.value = true
    await userStore.getUserInfo()
    ElMessage.success('用户信息刷新成功')
  } catch (error) {
    // ElMessage.error('刷新用户信息失败: ' + error.message)
    console.log('刷新用户信息失败: ' + error.msg)
  } finally {
    loading.value = false
  }
}

// 编辑用户信息
const editUserInfo = () => {
  editForm.value = { 
    id: user.value.id,
    username: user.value.userName,
    name: user.value.name,
    sex: user.value.sex,
    school: user.value.school,
    email: user.value.email
  }
  editDialogVisible.value = true
}

// 提交编辑表单
const submitEditForm = async () => {
  try {
    await editFormRef.value.validate()
    submitting.value = true
    
    // 调用更新API
    const { id, ...updateData } = editForm.value
    await updateUserApi(id, updateData)
    
    // 更新store中的用户信息
    await userStore.getUserInfo()
    
    editDialogVisible.value = false
    ElMessage.success('信息更新成功')
  } catch (error) {
    if (error.name !== 'ValidateError') {
      ElMessage.error('更新失败: ' + (error.message || '服务器错误'))
    }
  } finally {
    submitting.value = false
  }
}

// 退出登录
const logout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      distinguishCancelAndClose: true
    })
    
    logoutLoading.value = true
    userStore.removeToken()
    userStore.clearUserInfo()
    ElMessage.success('退出登录成功')
    router.push('/login')
  } catch (error) {
    if (error === 'cancel') {
      ElMessage.info('已取消退出')
    }
  } finally {
    logoutLoading.value = false
  }
}

// 初始化加载用户信息
onMounted(() => {
  if (token.value && !user.value.id) {
    refreshUserInfo()
  }
})
</script>

<style lang="scss" scoped>
.user-profile-container {
  max-width: 1200px;  // 增大最大宽度
  width: 80%;        // 使用百分比宽度
  margin: 20px auto;
  padding: 20px;
}

.profile-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  .header-actions {
    display: flex;
    gap: 10px;
  }
}
.profile-content {
  display: flex;
  gap: 40px;
  align-items: center; // 确保整体垂直居中
  
  .avatar-section {
    width: 200px;
    height: 200px; // 固定高度确保圆形头像完美显示
    display: flex;
    justify-content: center;
    align-items: center;
    margin: auto;
    padding: 20px;
    border-radius: 50%; // 如果是圆形头像
    // background: #0cb6f4; // 可选背景色
    
    // 如果使用UserAvatar组件
    :deep(.user-avatar) {
      width: 100%;
      height: 100%;
      object-fit: cover; // 确保头像适应容器
    }
  }

  .user-info {
    flex: 1;
  }
}

.avatar-section {
  width: 200px;
  display: flex;
}

.user-info {
  flex: 1;
}

.action-buttons {
  margin-top: 20px;
  display: flex;
  justify-content: center;
  gap: 20px;
}

.el-tag {
  margin-right: 8px;
}

.el-descriptions {
  margin-top: 20px;
}

.el-text {
  display: inline-block;
  min-width: 100px;
}

@media (max-width: 768px) {
  .profile-content {
    flex-direction: column;
    align-items: center;
  }
  
  .avatar-section {
    margin-bottom: 20px;
  }
}
</style>