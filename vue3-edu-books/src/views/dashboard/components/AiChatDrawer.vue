<template>
  <el-drawer
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    title="AI 助手"
    direction="rtl"
    :size="drawerWidth"
    :before-close="handleClose"
    class="ai-chat-drawer"
    :with-header="true"
  >
    <div class="chat-container">
      <div class="chat-messages" ref="messagesContainer">
        <div 
          v-for="(message, index) in messages" 
          :key="index" 
          class="message" 
          :class="{ 'ai-message': message.sender === 'ai', 'user-message': message.sender === 'user' }"
        >
          <div class="message-content">
            {{ message.text }}
          </div>
        </div>
      </div>
      
      <div class="chat-input-container">
        <el-input
          v-model="inputMessage"
          placeholder="输入您的问题..."
          @keyup.enter="sendMessage"
        >
          <template #append>
            <el-button :icon="Search" @click="sendMessage" />
          </template>
        </el-input>
      </div>
    </div>
    
    <div class="drawer-resize-handle" @mousedown="startResize"></div>
  </el-drawer>
</template>

<script>
import { ref, watch, nextTick } from 'vue'
import { Search } from '@element-plus/icons-vue'

export default {
  props: {
    visible: {
      type: Boolean,
      required: true
    }
  },
  emits: ['update:visible', 'close'],
  setup(props, { emit }) {
    const inputMessage = ref('')
    const messages = ref([
      { sender: 'ai', text: '你好！我是AI助手，有什么可以帮您的吗？' }
    ])
    const messagesContainer = ref(null)
    const drawerWidth = ref('30%')
    let isResizing = false
    let startX = 0
    let startWidth = 0
    
    const sendMessage = () => {
      if (inputMessage.value.trim() === '') return
      
      // 添加用户消息
      messages.value.push({
        sender: 'user',
        text: inputMessage.value
      })
      
      // 模拟AI回复
      setTimeout(() => {
        messages.value.push({
          sender: 'ai',
          text: getAiResponse(inputMessage.value)
        })
        scrollToBottom()
      }, 1000)
      
      inputMessage.value = ''
      scrollToBottom()
    }
    
    const scrollToBottom = () => {
      nextTick(() => {
        if (messagesContainer.value) {
          messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
        }
      })
    }
    
    const getAiResponse = (question) => {
      const responses = [
        '这是一个很好的问题。根据我的分析，...',
        '我理解您的疑问。通常来说，...',
        '让我为您解释一下...',
        '根据系统数据，这个问题可以这样解决...',
        '您提到的这一点很重要。我的建议是...'
      ]
      return responses[Math.floor(Math.random() * responses.length)]
    }
    
    const handleClose = (done) => {
      emit('close')
      emit('update:visible', false)
      done()
    }
    
    const startResize = (e) => {
      isResizing = true
      startX = e.clientX
      startWidth = parseInt(document.defaultView.getComputedStyle(e.target.parentElement).width, 10)
      document.addEventListener('mousemove', resize)
      document.addEventListener('mouseup', stopResize)
    }
    
    const resize = (e) => {
      if (!isResizing) return
      const width = startWidth + startX - e.clientX
      drawerWidth.value = Math.max(300, Math.min(window.innerWidth - 100, width)) + 'px'
    }
    
    const stopResize = () => {
      isResizing = false
      document.removeEventListener('mousemove', resize)
      document.removeEventListener('mouseup', stopResize)
    }
    
    watch(() => props.visible, (newVal) => {
      if (newVal) {
        nextTick(() => {
          scrollToBottom()
        })
      }
    })
    
    return {
      Search,
      inputMessage,
      messages,
      messagesContainer,
      drawerWidth,
      sendMessage,
      handleClose,
      startResize
    }
  }
}
</script>

<style lang="scss" scoped>
/* 样式保持不变 */
.ai-chat-drawer {
  .el-drawer__header {
    margin-bottom: 0;
    padding: 15px 20px;
    border-bottom: 1px solid #eee;
  }
  
  .el-drawer__body {
    padding: 0;
    display: flex;
    flex-direction: column;
    height: 100%;
  }
}

.chat-container {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.chat-messages {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #f9f9f9;
  
  .message {
    margin-bottom: 15px;
    display: flex;
    
    .message-content {
      max-width: 80%;
      padding: 10px 15px;
      border-radius: 18px;
      line-height: 1.4;
      position: relative;
      animation: fadeIn 0.3s ease;
    }
  }
  
  .ai-message {
    justify-content: flex-start;
    
    .message-content {
      background-color: white;
      border: 1px solid #eee;
      border-radius: 0 18px 18px 18px;
      box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
    }
  }
  
  .user-message {
    justify-content: flex-end;
    
    .message-content {
      background-color: #6e8efb;
      color: white;
      border-radius: 18px 0 18px 18px;
    }
  }
}

.chat-input-container {
  padding: 15px;
  border-top: 1px solid #eee;
  background-color: white;
}

.drawer-resize-handle {
  position: absolute;
  top: 0;
  left: -5px;
  width: 10px;
  height: 100%;
  cursor: col-resize;
  z-index: 1;
  
  &:hover {
    background-color: rgba(110, 142, 251, 0.1);
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>