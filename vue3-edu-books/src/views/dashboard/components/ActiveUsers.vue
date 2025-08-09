<template>
  <div class="active-users-container">
    <div class="podium">
      <div class="podium-place second" v-if="users.length > 1">
        <div class="avatar-container">
          <img :src="users[1].avatar" :alt="users[1].name" class="avatar" />
        </div>
        <div class="user-info">
          <div class="user-name">{{ users[1].name }}</div>
          <div class="user-score">{{ users[1].activity }}分</div>
        </div>
      </div>
      
      <div class="podium-place first" v-if="users.length > 0">
        <div class="crown">👑</div>
        <div class="avatar-container">
          <img :src="users[0].avatar" :alt="users[0].name" class="avatar" />
        </div>
        <div class="user-info">
          <div class="user-name">{{ users[0].name }}</div>
          <div class="user-score">{{ users[0].activity }}分</div>
        </div>
      </div>
      
      <div class="podium-place third" v-if="users.length > 2">
        <div class="avatar-container">
          <img :src="users[2].avatar" :alt="users[2].name" class="avatar" />
        </div>
        <div class="user-info">
          <div class="user-name">{{ users[2].name }}</div>
          <div class="user-score">{{ users[2].activity }}分</div>
        </div>
      </div>
    </div>
    
    <div class="confetti"></div>
  </div>
</template>

<script>
import { onMounted } from 'vue'

export default {
  props: {
    users: {
      type: Array,
      required: true
    }
  },
  setup() {
    onMounted(() => {
      // 添加彩带效果
      const confetti = document.querySelector('.confetti')
      if (confetti) {
        for (let i = 0; i < 50; i++) {
          const particle = document.createElement('div')
          particle.classList.add('particle')
          particle.style.left = `${Math.random() * 100}%`
          particle.style.animationDelay = `${Math.random() * 3}s`
          particle.style.backgroundColor = getRandomColor()
          confetti.appendChild(particle)
        }
      }
    })
    
    const getRandomColor = () => {
      const colors = ['#6e8efb', '#a777e3', '#f56c6c', '#67c23a', '#e6a23c']
      return colors[Math.floor(Math.random() * colors.length)]
    }
    
    return {
      getRandomColor
    }
  }
}
</script>

<style lang="scss" scoped>
.active-users-container {
  height: 300px;
  position: relative;
  overflow: hidden;
}

.podium {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  height: 200px;
  margin-top: 50px;
  gap: 20px;
}

.podium-place {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  
  .avatar-container {
    width: 60px;
    height: 60px;
    border-radius: 50%;
    overflow: hidden;
    border: 3px solid white;
    box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
    margin-bottom: 10px;
    
    .avatar {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }
  
  .user-info {
    text-align: center;
    
    .user-name {
      font-weight: 500;
      margin-bottom: 5px;
    }
    
    .user-score {
      font-size: 14px;
      color: #666;
    }
  }
}

.first {
  height: 180px;
  width: 100px;
  background: linear-gradient(to bottom, #ffd700, #ffcc00);
  border-radius: 10px 10px 0 0;
  padding-top: 20px;
  animation: bounce 2s infinite;
  
  .crown {
    font-size: 24px;
    margin-bottom: 10px;
    animation: shine 2s infinite;
  }
  
  .avatar-container {
    border-color: #ffd700;
    transform: scale(1.2);
  }
}

.second {
  height: 140px;
  width: 80px;
  background: linear-gradient(to bottom, #c0c0c0, #b0b0b0);
  border-radius: 10px 10px 0 0;
  padding-top: 40px;
  animation: bounce 2.2s infinite;
  
  .avatar-container {
    border-color: #c0c0c0;
  }
}

.third {
  height: 100px;
  width: 80px;
  background: linear-gradient(to bottom, #cd7f32, #b87333);
  border-radius: 10px 10px 0 0;
  padding-top: 60px;
  animation: bounce 2.4s infinite;
  
  .avatar-container {
    border-color: #cd7f32;
  }
}

.confetti {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
  
  .particle {
    position: absolute;
    width: 8px;
    height: 8px;
    border-radius: 50%;
    animation: fall linear infinite;
    
    @for $i from 1 through 50 {
      &:nth-child(#{$i}) {
        left: random(100) * 1%;
        animation-duration: random(10) + 5s;
        animation-delay: random(5) * 1s;
        opacity: random(100) * 0.01 + 0.3;
        transform: scale(random(100) * 0.01 + 0.5);
      }
    }
  }
}

@keyframes fall {
  0% {
    transform: translateY(-100px) rotate(0deg);
  }
  100% {
    transform: translateY(calc(100vh + 100px)) rotate(360deg);
  }
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

@keyframes shine {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.2);
    opacity: 0.8;
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}
</style>