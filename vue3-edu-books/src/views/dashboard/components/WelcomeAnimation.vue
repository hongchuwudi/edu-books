<template>
  <div class="welcome-animation">
    <div class="ai-icon-container" :class="{ 'shrunk': isShrunk }">
      <img src="../assets/ai-icon.png" alt="AI Icon" class="ai-icon" />
    </div>
    
    <transition name="fade">
      <div class="welcome-message" v-if="showMessage">
        我是AI小机器人，你可以问我任何问题
      </div>
    </transition>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'

export default {
  emits: ['animation-complete'],
  setup(props, { emit }) {
    const isShrunk = ref(false)
    const showMessage = ref(false)
    
    onMounted(() => {
      setTimeout(() => {
        isShrunk.value = true
      }, 1500)
      
      setTimeout(() => {
        showMessage.value = true
      }, 2000)
      
      setTimeout(() => {
        showMessage.value = false
      }, 5000)
      
      setTimeout(() => {
        emit('animation-complete')
      }, 6000)
    })
    
    return {
      isShrunk,
      showMessage
    }
  }
}
</script>

<style lang="scss" scoped>
.welcome-animation {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: rgba(255, 255, 255, 0.9);
  z-index: 100;
}

.ai-icon-container {
  transition: all 1.5s cubic-bezier(0.68, -0.55, 0.27, 1.55);
  
  &.shrunk {
    position: fixed;
    top: 20px;
    right: 20px;
    transform: scale(0.5);
  }
}

.ai-icon {
  width: 150px;
  height: 150px;
  animation: pulse 2s infinite alternate;
}

@keyframes pulse {
  0% {
    transform: scale(1);
  }
  100% {
    transform: scale(1.1);
  }
}

.welcome-message {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background-color: #6e8efb;
  color: white;
  padding: 15px 25px;
  border-radius: 30px;
  font-size: 18px;
  box-shadow: 0 5px 15px rgba(110, 142, 251, 0.4);
  margin-top: 100px;
}

.fade-enter-active, .fade-leave-active {
  transition: opacity 0.5s ease;
}

.fade-enter-from, .fade-leave-to {
  opacity: 0;
}
</style>