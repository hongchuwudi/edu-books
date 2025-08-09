<template>
  <el-container class="layout-container">
    <!-- :class="{ 'navbar-hidden': isHomePage }" -->
    <el-header class="navbar" v-if=isShowNavbar>
      <div class="nav-container">
        <!-- 左侧导航 -->
        <div class="nav-left">
          <!-- 系统Logo -->
          <div class="logo" @click="navigateTo('/')">
            <el-icon class="logo-icon">
              <Reading />
            </el-icon>
            <span>{{ systemName }}</span>
          </div>

          <!-- 导航菜单 -->
          <el-menu :default-active="activePath" mode="horizontal" class="nav-menu" @select="handleMenuSelect">
            <!-- 首页（不折叠） -->
            <el-menu-item index="/admin/dashboard">
              <template #title>
                <el-icon>
                  <HomeFilled />
                </el-icon>
                <span>首页</span>
              </template>
            </el-menu-item>

            <!-- 教材管理（可折叠） -->
            <el-sub-menu index="material-management">
              <template #title>
                <el-icon>
                  <Reading />
                </el-icon>
                <span>教材管理</span>
              </template>
              <el-menu-item index="/admin/pub">
                <el-icon>
                  <OfficeBuilding />
                </el-icon>
                <span>出版社</span>
              </el-menu-item>
              <el-menu-item index="/admin/books">
                <el-icon>
                  <Notebook />
                </el-icon>
                <span>教材</span>
              </el-menu-item>
              <el-menu-item index="/admin/booktype">
                <el-icon>
                  <Collection />
                </el-icon>
                <span>教材类型</span>
              </el-menu-item>
            </el-sub-menu>

            <!-- 教材流通（可折叠） -->
            <el-sub-menu index="material-flow">
              <template #title>
                <el-icon>
                  <Goods />
                </el-icon>
                <span>教材流通</span>
              </template>
              <el-menu-item index="/admin/orders">
                <el-icon>
                  <ShoppingCart />
                </el-icon>
                <span>订购</span>
              </el-menu-item>
              <el-menu-item index="/admin/imports">
                <el-icon>
                  <Box />
                </el-icon>
                <span>入库</span>
              </el-menu-item>
              <el-menu-item index="/admin/issues">
                <el-icon>
                  <TakeawayBox />
                </el-icon>
                <span>领取</span>
              </el-menu-item>
            </el-sub-menu>

            <!-- 员工管理（不折叠） -->
            <el-menu-item index="/admin/users">
              <template #title>
                <el-icon>
                  <UserFilled />
                </el-icon>
                <span>用户管理</span>
              </template>
            </el-menu-item>
          </el-menu>

          <!-- 右侧用户头像 -->
          <div class="user-area">
            <el-dropdown @command="handleCommand">
              <div class="user-avatar">
                <el-avatar :size="36" :src="userInfo.picture" />
                <span class="user-name">{{ userInfo.name || userInfo.userName }}</span>
                <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon>
                      <User />
                    </el-icon>
                    个人信息
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon>
                      <SwitchButton />
                    </el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>

          <!-- 移动端菜单按钮 -->
          <div class="mobile-menu-btn">
            <el-button :icon="Menu" circle plain @click="toggleMobileMenu" />
          </div>
        </div>
      </div>
    </el-header>

    <!-- 移动端菜单 -->
    <el-drawer v-model="showMobileMenu" direction="ttb" :with-header="false" size="auto">
      <el-menu :default-active="activePath" @select="handleMobileSelect">
        <el-menu-item v-for="item in navItems" :key="item.path" :index="item.path">
          <el-icon>
            <component :is="item.icon" />
          </el-icon>
          <span>{{ item.name }}</span>
        </el-menu-item>

        <el-menu-item index="profile">
          <el-icon>
            <User />
          </el-icon>
          <span>个人信息</span>
        </el-menu-item>

        <el-menu-item index="logout">
          <el-icon>
            <SwitchButton />
          </el-icon>
          <span>退出登录</span>
        </el-menu-item>
      </el-menu>
    </el-drawer>

    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/modules/user'
import {
  Menu,
  User,
  SwitchButton,
  ArrowDown,
  Reading,
  House,
  Collection,
  Notebook,
  CirclePlus,
  Tickets,
  Check,
  HomeFilled,
  OfficeBuilding,
  Goods,
  Box,
  TakeawayBox,
  ShoppingCart,
  UserFilled
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isShowNavbar = ref(true)  //  是否显示导航栏
const activePath = ref('/')
const showMobileMenu = ref(false)

// 获取用户信息
const userInfo = computed(() => userStore.userInfo)

const systemName = '教材管理系统'

const navItems = [
  { name: '首页', path: '/admin/dashboard', icon: House },
  { name: '出版社', path: '/admin/pub', icon: Collection },
  { name: '教材', path: '/admin/books', icon: Notebook },
  { name: '教材类型', path: '/admin/booktype', icon: Notebook },
  { name: '订购', path: '/admin/orders', icon: Tickets },
  { name: '入库', path: '/admin/imports', icon: CirclePlus },
  { name: '领取', path: '/admin/issues', icon: Check },
  { name: '用户管理', path: '/admin/users', icon: User }
]

// 初始化用户信息
onMounted(async () => {
  if (userStore.token && !userStore.userInfo.id) {
    await userStore.getUserInfo()
  }
  activePath.value = route.path
})

const navigateTo = (path) => {
  activePath.value = path
  if (route.path !== path) {
    router.push(path)
  }
}

const handleMenuSelect = (index) => {
  navigateTo(index)
}

const toggleMobileMenu = () => {
  showMobileMenu.value = !showMobileMenu.value
}

const handleMobileSelect = (index) => {
  if (index === 'profile') {
    viewProfile()
  } else if (index === 'logout') {
    logout()
  } else {
    navigateTo(index)
  }
  showMobileMenu.value = false
}

const handleCommand = (command) => {
  if (command === 'profile') {
    viewProfile()
  } else if (command === 'logout') {
    logout()
  }
}

const viewProfile = () => {
  router.push('/admin/profile')
}

const logout = async () => {
  try {
    // 这里可以添加退出登录的API调用
    await userStore.removeToken()
    await userStore.clearUserInfo()
    router.push('/logout')
  } catch (error) {
    console.error('退出登录失败:', error)
  }
}

// 监听路由变化
watch(
  () => route.path,
  (newPath) => {
    activePath.value = newPath
  },
  { immediate: true }
)
</script>

<style lang="scss">
// 颜色变量
$primary-color: #4361ee; // 更现代的蓝色
// $primary-color: #5b8cff; // 更明亮的蓝色
// $primary-color: #64b5f6; // 类似Material Design的浅蓝
$success-color: #4cc9f0; // 清新的青蓝色
$warning-color: #f8961e; // 温暖的橙色
$danger-color: #f72585; // 活力的粉红色
$info-color: #7209b7; // 高贵的紫色

// 中性色
$white: #ffffff;
$black: #0a0a0a;
$light-gray: #f8f9fa;
$medium-gray: #e9ecef;
$dark-gray: #495057;

// 导航栏
$navbar-height: 70px; // 稍微增高
$navbar-bg-color: rgba($white, 0.95);
$navbar-text-color: $black;
$navbar-box-shadow: 0 4px 30px rgba(0, 0, 0, 0.1);
$navbar-active-color: $primary-color;

// 布局
$container-max-width: 1400px;
$main-bg-color: $light-gray;
$border-radius: 12px;
$transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);

// 基础重置
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

// /* 确保html和body元素没有默认边距 */
// html, body, #app {
//   margin: 0;
//   padding: 0;
//   height: 100%;
//   overflow: hidden; /* 禁用默认滚动 */
// }

html {
  margin: 0;
  padding: 0;
  font-size: 16px;
  scroll-behavior: smooth;
}

body {
  margin: 0;
  padding: 0;
  font-family: 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
  line-height: 1.6;
  color: $black;
  background-color: $main-bg-color;
  overflow-x: hidden;
}

#app {
  margin: 0;
  padding: 0;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.el-main {
  flex: 1;
  overflow: hidden; // 禁止外层滚动
  display: flex;
  flex-direction: column;
}

// 布局容器
.layout-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;

  .navbar {
    height: $navbar-height;
    background: $navbar-bg-color;
    backdrop-filter: blur(12px);
    color: $navbar-text-color;
    box-shadow: $navbar-box-shadow;
    padding: 0;
    position: sticky;
    top: 0;
    z-index: 1000;
    border-bottom: 1px solid rgba($black, 0.05);
    transition: $transition;

    &:hover {
      background: rgba($white, 0.98);
      box-shadow: 0 6px 35px rgba(0, 0, 0, 0.15);
    }

    .nav-container {
      display: flex;
      justify-content: space-between;
      align-items: center;
      width: 100%;
      height: 100%;
      max-width: $container-max-width;
      margin: 0 auto;
      padding: 0 1rem;

      .nav-left {
        display: flex;
        align-items: center;
        flex-grow: 1;
        /* 占据剩余空间 */
        height: 100%;
        justify-content: space-between;

        .logo {
          display: flex;
          align-items: center;
          margin-right: 3rem;
          font-size: 1.5rem;
          font-weight: 700;
          cursor: pointer;
          color: $primary-color;
          transition: $transition;

          &:hover {
            transform: translateY(-2px);
          }

          .logo-icon {
            margin-right: 0.75rem;
            font-size: 1.75rem;
            color: inherit;
          }
        }

        .nav-menu {
          flex: 1;
          height: 100%;
          background: transparent;
          border-bottom: none;

          .el-menu-item {
            height: 100%;
            color: $navbar-text-color;
            font-weight: 500;
            letter-spacing: 0.5px;
            padding: 0 1.5rem;
            transition: $transition;

            &:hover {
              background: rgba($primary-color, 0.05);
              color: $primary-color;
              transform: translateY(-2px);
            }

            &.is-active {
              background: rgba($primary-color, 0.1);
              color: $primary-color;
              border-bottom: 3px solid $primary-color;
            }

            .el-icon {
              color: inherit;
              font-size: 1.2rem;
              margin-right: 0.5rem;
            }
          }
        }
      }

      .user-area {
        margin-left: auto;
        /* 将用户区域推到最右边 */
        padding-right: 20px;

        .user-avatar {
          display: flex;
          align-items: center;
          cursor: pointer;
          transition: $transition;

          &:hover {
            transform: translateY(-2px);
          }

          .user-name {
            margin: 0 0.75rem;
            color: $navbar-text-color;
            font-size: 0.95rem;
            font-weight: 500;
          }

          .el-icon {
            color: $navbar-text-color;
            font-size: 1.2rem;
          }
        }

        .el-dropdown-menu {
          border-radius: $border-radius;
          box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
          padding: 0.5rem 0;

          .el-dropdown-menu__item {
            padding: 0.75rem 1.5rem;
            transition: $transition;

            &:hover {
              background: rgba($primary-color, 0.1);
              color: $primary-color;
            }

            .el-icon {
              margin-right: 0.75rem;
              font-size: 1.1rem;
            }
          }
        }
      }

      .mobile-menu-btn {
        display: none;
        background: transparent;
        border: none;

        .el-button {
          color: $navbar-text-color;
          background: transparent;
          border: none;
          font-size: 1.5rem;
          padding: 0.5rem;

          &:hover {
            color: $primary-color;
            background: rgba($primary-color, 0.1);
          }
        }
      }
    }
  }

  .el-main {
    flex: 1;
    padding: 2rem;
    background: $main-bg-color;
    transition: $transition;
  }
}

// 响应式设计
@media (max-width: 992px) {
  .layout-container {
    .navbar {
      .nav-container {
        padding: 0 1.5rem;

        .nav-left {
          .logo {
            margin-right: 1.5rem;
            font-size: 1.3rem;
          }

          .nav-menu {
            .el-menu-item {
              padding: 0 1rem;
            }
          }
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .layout-container {
    .navbar {
      .nav-container {
        padding: 0 1rem;

        .nav-left {
          .logo {
            margin-right: 1rem;
            font-size: 1.2rem;

            .logo-icon {
              font-size: 1.5rem;
            }
          }

          .nav-menu {
            display: none;
          }
        }

        .user-area {
          display: none;
        }

        .mobile-menu-btn {
          display: block;
        }
      }
    }

    .el-main {
      padding: 1.5rem;
    }
  }

  .el-drawer {
    .el-menu {
      padding: 1rem 0;
      border-right: none;

      .el-menu-item {
        height: 56px;
        line-height: 56px;
        font-size: 1rem;

        .el-icon {
          font-size: 1.2rem;
          margin-right: 0.75rem;
        }
      }
    }
  }
}

// 全局按钮样式
.el-button {
  border-radius: $border-radius;
  font-weight: 500;
  letter-spacing: 0.5px;
  transition: $transition;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  &.el-button--primary {
    background: $primary-color;
    border-color: $primary-color;

    &:hover {
      background: darken($primary-color, 5%);
      border-color: darken($primary-color, 5%);
    }
  }
}

// 全局卡片样式
.el-card {
  border-radius: $border-radius;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  transition: $transition;
  border: none;

  &:hover {
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
    transform: translateY(-5px);
  }

  .el-card__header {
    border-bottom: 1px solid $medium-gray;
    font-weight: 600;
    padding: 1.25rem;
  }
}

// 全局表单样式
.el-form {
  .el-form-item {
    margin-bottom: 1.5rem;

    .el-form-item__label {
      font-weight: 500;
      padding-bottom: 0.5rem;
    }

    //  输入框聚焦轮廓
    // .el-input,
    // .el-select,
    // .el-textarea {

    //   .el-input__inner,
    //   .el-textarea__inner {
    //     border-radius: $border-radius;
    //     transition: $transition;

    //     &:focus {
    //       border-color: $primary-color;
    //       box-shadow: 0 0 0 2px rgba($primary-color, 0.2);
    //     }
    //   }
    // }
  }
}
</style>