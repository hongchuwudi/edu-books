<template>
  <div class="not-found-container">
    <el-card class="not-found-card" shadow="hover">
      <div class="not-found-content">
        <div class="not-found-animation">
          <el-icon :size="100" color="#F56C6C">
            <Warning />
          </el-icon>
        </div>
        <h1 class="not-found-title">404</h1>
        <p class="not-found-message">哎呀，页面走丢了！</p>
        <p class="not-found-submessage">您访问的页面不存在或已被移除</p>
        
        <div class="not-found-actions">
          <el-button type="primary" @click="goHome" round>
            <el-icon><HomeFilled /></el-icon>
            <span>返回首页</span>
          </el-button>
          <el-button @click="goBack" round>
            <el-icon><ArrowLeft /></el-icon>
            <span>返回上一页</span>
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { 
  Warning, 
  HomeFilled, 
  ArrowLeft 
} from '@element-plus/icons-vue'

const router = useRouter()

const goHome = () => {
  router.push('/')
}

const goBack = () => {
  router.go(-1)
}
</script>

<style scoped>
.not-found-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f7fa;
  /* padding: 20px; */
  height: 100%;
}

.not-found-card {
  width: 100%;
  max-width: 600px;
  text-align: center;
  border: none;
}

.not-found-content {
  padding: 40px 20px;
}

.not-found-animation {
  margin-bottom: 20px;
  animation: bounce 2s infinite;
}

.not-found-title {
  font-size: 5rem;
  margin: 0;
  color: #F56C6C;
  line-height: 1;
}

.not-found-message {
  font-size: 1.5rem;
  margin: 10px 0;
  color: #606266;
}

.not-found-submessage {
  color: #909399;
  margin-bottom: 30px;
}

.not-found-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 30px;
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-20px);
  }
  60% {
    transform: translateY(-10px);
  }
}
</style>