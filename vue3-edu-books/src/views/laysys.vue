<template>
  <div class="entry-container">
    <!-- 视频背景 -->
    <video v-if="videoLoaded" class="background-video" autoplay muted loop :src="videoBg"></video>

    <!-- 加载时的背景遮罩 -->
    <div v-if="!videoLoaded" class="loading-background"></div>

    <!-- 内容遮罩层 -->
    <div class="content-overlay">
      <!-- 左上角logo -->
      <div class="logo-container">
        <img :src="logo" alt="网站Logo" class="logo">
      </div>

      <!-- 主要内容 -->
      <div class="main-content">
        <!-- 大标题 - 有延迟动画 -->
        <h1 class="main-title" :class="{ 'title-visible': titleVisible }">
          <span class="title-line">教育知识库-西石大</span>
          <span class="title-line">智慧学习平台</span>
        </h1>

        <!-- 副标题 - 有延迟动画 -->
        <p class="subtitle" :class="{ 'subtitle-visible': subtitleVisible }">
          探索知识 · 启迪智慧 · 引领创新 · 创造未来
        </p>

        <!-- 进入按钮 - 有延迟动画 -->
        <button class="enter-button" :class="{ 'button-visible': buttonVisible }" @click="enterSite">
          <span class="button-arrow left">←</span>
          进入网站
          <span class="button-arrow right">→</span>
        </button>
      </div>

      <!-- 作者信息 -->
      <div class="author-info" :class="{ 'author-visible': authorVisible }">
        @author:hongchu
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '@/stores/modules/user'
import videoBg from '@/assets/eduBooks/ysbg.mp4'  // 直接导入视频
import { useRouter } from 'vue-router'

//  路由/用户角色/用户token
const router = useRouter()
const userStore = useUserStore()
const token = computed(() => userStore.token)
const user = computed(() => {
  const storeUser = userStore.userInfo || {}
  return { ...storeUser } //  js深拷贝
})
// 动画控制变量
const videoLoaded = ref(false)
const titleVisible = ref(false)
const subtitleVisible = ref(false)
const buttonVisible = ref(false)
const authorVisible = ref(false)
// 资源路径
const logo = new URL('@/assets/eduBooks/logo3.png', import.meta.url).href

//  延迟加载
onMounted(() => {
  // 先开始动画
  startAnimations()

  // 视频加载处理
  const videoElement = document.createElement('video')
  videoElement.src = videoBg
  videoElement.addEventListener('loadeddata', () => {
    videoLoaded.value = true
  })
  videoElement.load() // 主动触发加载
})
const startAnimations = () => {
  setTimeout(() => {
    titleVisible.value = true
    setTimeout(() => {
      subtitleVisible.value = true
      setTimeout(() => {
        buttonVisible.value = true
        authorVisible.value = true
      }, 500)
    }, 1000)
  }, 1000)
}

// 角色判断-路由进入网站
const enterSite = () => {
  console.log(token)
    if (!token.value) router.push('/login')                                 // 没有token
    else if (user.value.role === 0) router.push('/admin/dashboard')   // 管理端
    else if (user.value.role >= 1) router.push('/user')               // 教师端
}
</script>


<style scoped>
/* 加载背景样式 */
.loading-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: #000;
  z-index: 1;
  animation: backgroundFade 2.5s ease-in-out forwards;
}

@keyframes backgroundFade {

  0%,
  80% {
    opacity: 1;
  }

  100% {
    opacity: 0;
  }
}

/* 视频样式 */
.background-video {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  z-index: 1;
  filter: brightness(30%) grayscale(10%);
  animation: grayscaleFade 3s ease-in-out forwards;
}

/*暗度过渡*/
@keyframes grayscaleFade {
  0% {
    filter: brightness(40%) grayscale(10%);
  }

  100% {
    filter: brightness(100%) grayscale(16%);
  }
}

.entry-container {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
}

.content-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 2;
  display: flex;
  flex-direction: column;
}

.logo-container {
  padding: 2rem;
}

.logo {
  height: 50px;
  transition: transform 0.3s ease;
}

.logo:hover {
  transform: scale(1.05);
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding-bottom: 10%;
}

.main-title {
  color: white;
  font-size: 4rem;
  font-weight: 700;
  text-align: center;
  margin-bottom: 1.5rem;
  opacity: 0;
  transform: translateY(20px);
  transition: opacity 0.8s ease, transform 0.8s ease;
}

.title-line {
  display: block;
}

.title-visible {
  opacity: 1;
  transform: translateY(0);
}

.subtitle {
  color: rgba(255, 255, 255, 0.8);
  font-size: 1.5rem;
  margin-bottom: 3rem;
  opacity: 0;
  transform: translateY(20px);
  transition: opacity 0.8s ease 0.3s, transform 0.8s ease 0.3s;
}

.subtitle-visible {
  opacity: 1;
  transform: translateY(0);
}

.enter-button {
  background: linear-gradient(135deg, #3a7bd5, #00d2ff);
  color: white;
  border: none;
  padding: 1rem 2.5rem;
  font-size: 1.2rem;
  border-radius: 50px;
  cursor: pointer;
  opacity: 0;
  transform: translateY(20px);
  transition: all 0.5s ease 0.6s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.8rem;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
  position: relative;
  overflow: hidden;
}

.enter-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: 0.5s;
}

.enter-button:hover::before {
  left: 100%;
}

.button-visible {
  opacity: 1;
  transform: translateY(0);
}

.button-arrow {
  transition: all 0.3s ease;
  opacity: 0.8;
}

.enter-button:hover .button-arrow.left {
  transform: translateX(-5px);
  opacity: 1;
}

.enter-button:hover .button-arrow.right {
  transform: translateX(5px);
  opacity: 1;
}

.author-info {
  position: absolute;
  left: 2rem;
  bottom: 2rem;
  color: rgba(255, 255, 255, 0.6);
  font-size: 0.9rem;
  opacity: 0;
  transition: opacity 0.5s ease 1s;
}

.author-visible {
  opacity: 1;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-title {
    font-size: 2.5rem;
  }

  .subtitle {
    font-size: 1.2rem;
  }

  .logo {
    height: 40px;
  }

  .enter-button {
    padding: 0.8rem 2rem;
    font-size: 1rem;
    gap: 0.5rem;
  }
}

/* 动画效果 */
@keyframes fadeIn {
  from {
    opacity: 0;
  }

  to {
    opacity: 1;
  }
}
</style>