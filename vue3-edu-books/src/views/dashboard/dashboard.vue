<template>
  <div class="game-container">
    <div class="game-info">
      <h1>404 - 页面未找到</h1>
      <p>哎呀，看起来你迷路了...不如玩个小游戏吧！</p>
      <button class="restart-btn" @click="restartGame">重新开始</button>
    </div>

    <div class="game-wrapper">
      <div class="game" ref="gameContainer">
        <div class="dino" :class="{ 'dino-jump': isJumping }" ref="dino"></div>
        <div class="cactus" :style="cactusStyle" ref="cactus"></div>
        <div class="ground"></div>
        <div class="score">得分: {{ score }}</div>
        <div class="game-over" v-if="gameOver">游戏结束!</div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onBeforeUnmount } from 'vue'

export default {
  setup() {
    const isJumping = ref(false)
    const gameOver = ref(false)
    const score = ref(0)
    const cactusStyle = ref({ left: '600px' })
    const gameContainer = ref(null)
    const dino = ref(null)
    const cactus = ref(null)
    let gameSpeed = 5
    let scoreInterval
    let animationFrame
    let isGameRunning = false

    const jump = () => {
      if (isJumping.value || gameOver.value) return
      
      isJumping.value = true
      let jumpHeight = 0
      let jumpUp = true
      const jumpSpeed = 15
      const gravity = 0.5
      
      const jumpAnimation = () => {
        if (jumpUp) {
          jumpHeight += jumpSpeed
          if (jumpHeight >= 150) {
            jumpUp = false
          }
        } else {
          jumpHeight -= jumpSpeed - gravity
          if (jumpHeight <= 0) {
            jumpHeight = 0
            isJumping.value = false
            return
          }
        }
        
        dino.value.style.bottom = `${50 + jumpHeight}px`
        animationFrame = requestAnimationFrame(jumpAnimation)
      }
      
      jumpAnimation()
    }

    const startGame = () => {
      gameOver.value = false
      score.value = 0
      cactusStyle.value.left = '600px'
      isGameRunning = true
      
      // 重置恐龙位置
      dino.value.style.bottom = '50px'
      
      // 开始计分
      clearInterval(scoreInterval)
      scoreInterval = setInterval(() => {
        score.value++
        // 每100分增加游戏速度
        if (score.value % 100 === 0) {
          gameSpeed += 0.5
        }
      }, 100)
      
      // 开始游戏循环
      gameLoop()
    }

    const gameLoop = () => {
      if (gameOver.value) return
      
      // 移动仙人掌
      let cactusLeft = parseInt(cactusStyle.value.left)
      cactusLeft -= gameSpeed
      cactusStyle.value.left = `${cactusLeft}px`
      
      // 如果仙人掌移出屏幕，重置位置
      if (cactusLeft < -20) {
        cactusLeft = 600
        cactusStyle.value.left = `${cactusLeft}px`
      }
      
      // 碰撞检测
      if (
        cactusLeft < 50 && 
        cactusLeft > 0 && 
        parseInt(dino.value.style.bottom) < 80
      ) {
        endGame()
      }
      
      animationFrame = requestAnimationFrame(gameLoop)
    }

    const endGame = () => {
      gameOver.value = true
      isGameRunning = false
      clearInterval(scoreInterval)
      cancelAnimationFrame(animationFrame)
    }

    const restartGame = () => {
      gameSpeed = 5
      startGame()
    }

    const handleKeyDown = (e) => {
      if ((e.code === 'Space' || e.key === 'ArrowUp') && !isGameRunning && gameOver.value) {
        restartGame()
      } else if (e.code === 'Space' || e.key === 'ArrowUp') {
        jump()
      }
    }

    onMounted(() => {
      window.addEventListener('keydown', handleKeyDown)
      gameContainer.value.addEventListener('click', () => {
        if (!isGameRunning) {
          restartGame()
        } else {
          jump()
        }
      })
      startGame()
    })

    onBeforeUnmount(() => {
      window.removeEventListener('keydown', handleKeyDown)
      clearInterval(scoreInterval)
      cancelAnimationFrame(animationFrame)
    })

    return {
      isJumping,
      gameOver,
      score,
      cactusStyle,
      gameContainer,
      dino,
      cactus,
      restartGame
    }
  }
}
</script>

<style lang="scss" scoped>
.game-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100vh;
  background-color: #f7f7f7;
  font-family: 'Arial', sans-serif;
}

.game-info {
  text-align: center;
  margin-bottom: 30px;
  
  h1 {
    font-size: 2.5rem;
    color: #333;
    margin-bottom: 10px;
  }
  
  p {
    font-size: 1.2rem;
    color: #666;
    margin-bottom: 20px;
  }
}

.restart-btn {
  padding: 10px 20px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 5px;
  font-size: 1rem;
  cursor: pointer;
  transition: background-color 0.3s;
  
  &:hover {
    background-color: #45a049;
  }
}

.game-wrapper {
  width: 600px;
  height: 200px;
  position: relative;
  overflow: hidden;
  background-color: white;
  border: 2px solid #ddd;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.game {
  width: 100%;
  height: 100%;
  position: relative;
}

.dino {
  width: 40px;
  height: 60px;
  background-color: #555;
  position: absolute;
  bottom: 50px;
  left: 50px;
  z-index: 2;
  transition: bottom 0.3s;
  
  &::before {
    content: '';
    position: absolute;
    width: 20px;
    height: 10px;
    background-color: #555;
    top: -10px;
    left: 10px;
  }
  
  &::after {
    content: '';
    position: absolute;
    width: 10px;
    height: 30px;
    background-color: #555;
    bottom: -10px;
    right: -5px;
  }
}

.dino-jump {
  animation: none; /* 由JavaScript控制跳跃 */
}

.cactus {
  width: 20px;
  height: 40px;
  background-color: #4CAF50;
  position: absolute;
  bottom: 50px;
  right: 0;
  z-index: 2;
  
  &::before {
    content: '';
    position: absolute;
    width: 10px;
    height: 10px;
    background-color: #4CAF50;
    top: -10px;
    left: 5px;
  }
}

.ground {
  width: 100%;
  height: 20px;
  background-color: #777;
  position: absolute;
  bottom: 0;
  z-index: 1;
}

.score {
  position: absolute;
  top: 10px;
  right: 10px;
  font-size: 1.2rem;
  color: #333;
  z-index: 3;
}

.game-over {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 2rem;
  color: #f44336;
  z-index: 3;
  text-align: center;
  
  &::after {
    content: '点击或按空格键重新开始';
    display: block;
    font-size: 1rem;
    margin-top: 10px;
    color: #666;
  }
}

@keyframes jump {
  0% {
    bottom: 50px;
  }
  50% {
    bottom: 200px;
  }
  100% {
    bottom: 50px;
  }
}

@media (max-width: 650px) {
  .game-wrapper {
    width: 90vw;
    height: 150px;
  }
  
  .dino {
    width: 30px;
    height: 45px;
    left: 30px;
    
    &::before {
      width: 15px;
      top: -8px;
      left: 8px;
    }
    
    &::after {
      width: 8px;
      height: 20px;
    }
  }
  
  .cactus {
    width: 15px;
    height: 30px;
    
    &::before {
      width: 8px;
      top: -8px;
      left: 4px;
    }
  }
}
</style>