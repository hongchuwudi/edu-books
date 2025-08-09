<template>
  <div class="avatar-container">
    <el-upload class="avatar-uploader" action="#" :show-file-list="false" :http-request="handleAvatarUpload"
      :before-upload="beforeAvatarUpload">
      <img v-if="avatarUrl" :src="avatarUrl" class="avatar" />
      <el-icon v-else class="avatar-uploader-icon">
        <UserFilled />
      </el-icon>
      <template #tip>
        <div class="el-upload__tip">点击上传新头像</div>
      </template>
    </el-upload>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { UserFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/modules/user'
import { uploadAvatar, updateUserApi } from '@/api/user'

const userStore = useUserStore()
const loading = ref(false)

// 头像URL（优先使用store中的，否则使用默认）
const avatarUrl = computed(() => {
  return userStore.userInfo.picture || new URL('@/assets/default.jpg', import.meta.url).href
})

// 处理头像上传
const handleAvatarUpload = async ({ file }) => {
  try {
    loading.value = true
    // 调用上传API
    const  url  = await uploadAvatar(file)

    // 更新用户头像信息
    await updateUserApi(userStore.userInfo.id, { picture: url })

    // 刷新用户信息
    await userStore.getUserInfo()
    ElMessage.success('头像更新成功')
  } catch (error) {
    ElMessage.error('头像上传失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

// 上传前校验
const beforeAvatarUpload = (file) => {
  const isImage = ['image/jpeg', 'image/png', 'image/gif'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传JPG/PNG格式图片!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB!')
    return false
  }
  return true
}
</script>

<style scoped>
.avatar-container {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.avatar-uploader {
  text-align: center;
}

.avatar-uploader :deep(.el-upload) {
  border: 1px dashed var(--el-border-color);
  border-radius: 50%;
  cursor: pointer;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: var(--el-color-primary);
}

.avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-uploader-icon {
  width: 120px;
  height: 120px;
  font-size: 28px;
  color: #8c939d;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--el-fill-color-light);
}

.el-upload__tip {
  margin-top: 10px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>