<template>
  <div class="order-carousel-container">
    <div class="order-list" :style="{ transform: `translateY(-${currentIndex * 100}%)` }">
      <div class="order-item" v-for="(order, index) in orders" :key="order.id">
        <div class="order-id">订单 #{{ order.id }}</div>
        <div class="order-customer">{{ order.customer }}</div>
        <div class="order-amount">¥{{ order.amount.toFixed(2) }}</div>
        <div class="order-status" :class="getStatusClass(order.status)">{{ order.status }}</div>
        <div class="order-time">{{ order.time }}</div>
      </div>
    </div>
    
    <div class="carousel-indicators">
      <div 
        v-for="(order, index) in orders" 
        :key="'indicator-'+order.id" 
        class="indicator" 
        :class="{ active: currentIndex === index }"
        @click="currentIndex = index"
      ></div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'

export default {
  props: {
    orders: {
      type: Array,
      required: true
    }
  },
  setup(props) {
    const currentIndex = ref(0)
    
    const getStatusClass = (status) => {
      switch(status) {
        case '已完成': return 'completed'
        case '已发货': return 'shipped'
        case '待付款': return 'pending'
        case '已取消': return 'cancelled'
        case '待发货': return 'processing'
        default: return ''
      }
    }
    
    // 自动轮播
    onMounted(() => {
      setInterval(() => {
        currentIndex.value = (currentIndex.value + 1) % props.orders.length
      }, 3000)
    })
    
    return {
      currentIndex,
      getStatusClass
    }
  }
}
</script>

<style lang="scss" scoped>
.order-carousel-container {
  height: 300px;
  overflow: hidden;
  position: relative;
}

.order-list {
  transition: transform 0.5s ease;
}

.order-item {
  height: 60px;
  display: grid;
  grid-template-columns: 80px 1fr 100px 100px 80px;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #eee;
  
  &:last-child {
    border-bottom: none;
  }
}

.order-id {
  font-weight: 500;
  color: #666;
}

.order-customer {
  font-weight: 500;
}

.order-amount {
  font-weight: 700;
  color: #6e8efb;
}

.order-status {
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  text-align: center;
  color: white;
  
  &.completed {
    background-color: #67c23a;
  }
  
  &.shipped {
    background-color: #409eff;
  }
  
  &.pending {
    background-color: #e6a23c;
  }
  
  &.cancelled {
    background-color: #f56c6c;
  }
  
  &.processing {
    background-color: #909399;
  }
}

.carousel-indicators {
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
}

.indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #ddd;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &.active {
    background-color: #6e8efb;
    transform: scale(1.3);
  }
  
  &:hover {
    transform: scale(1.2);
  }
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.order-item {
  animation: slideIn 0.5s ease forwards;
  opacity: 0;
  
  @for $i from 1 through 10 {
    &:nth-child(#{$i}) {
      animation-delay: $i * 0.1s;
    }
  }
}
</style>