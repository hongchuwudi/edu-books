import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/modules/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // 入口首页
    {
      path: '/',
      name: 'PortLayout',
      component: () => import('@/views/laysys.vue'),
      meta: { title: '入口首页' }
    },
    // 登录页
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/LoginPage.vue'),
      meta: { title: '登录' }
    },
    //  测试路由（可删除） 仅用于开发测试，实际项目中可删除
    {
      path: '/test',
      name: 'Test',
      component: () => import('@/views/TestPage.vue'),
      meta: { title: '测试页面' }
    },
    // 重定向
    { path: '/', redirect: '/' },

    // 管理端路由
    {
      path: '/admin',
      component: () => import('@/views/layout/AdminLayout.vue'),
      meta: { requiresAuth: true, role: 'admin' },
      children: [
        // 重定向
        { path: '/', redirect: '/admin/dashboard' },
        // 仪表盘
        {
          path: '/admin/dashboard',
          name: 'AdminDashboard',
          component: () => import('@/views/dinosaur/index.vue'),
          meta: { title: '管理首页' }
        },

        // 出版社管理
        {
          path: '/admin/pub',
          name: 'PublisherList',
          component: () => import('@/views/PubList.vue'),
          meta: { title: '出版社管理' }
        },

        // 教材管理
        {
          path: '/admin/books',
          name: 'BookList',
          component: () => import('@/views/books/BookList.vue'),
          meta: { title: '教材管理' }
        },

        // 教材类型管理
        {
          path: '/admin/booktype',
          name: 'BookTypeList',
          component: () => import('@/views/booktype/BookTypeManagement.vue'),
          meta: { title: '教材类型管理' }
        },

        // 订单管理
        {
          path: '/admin/orders',
          name: 'OrderList',
          component: () => import('@/views/order/OrderIndex.vue'),
          meta: { title: '订单管理' }
        },

        // 入库管理
        {
          path: '/admin/imports',
          name: 'ImportList',
          component: () => import('@/views/import/ImportIndex.vue'),
          meta: { title: '入库管理' }
        },

        // 领取管理
        {
          path: '/admin/issues',
          name: 'IssueList',
          component: () => import('@/views/issue/IssueIndex.vue'),
          meta: { title: '领取管理' }
        },

        // 用户管理
        {
          path: '/admin/users',
          name: 'UserList',
          component: () => import('@/views/userManage/UserManagement.vue'),
          meta: { title: '用户管理' }
        },

        // 个人中心
        {
          path: '/admin/profile',
          name: 'AdminProfile', // 管理员个人中心
          component: () => import('@/views/user/UserProfile.vue'),
          meta: { title: '个人中心' },
        },
        // 修改密码
        {
          path: '/admin/change-password',
          name: 'AdminPassword',
          component: () => import('@/views/user/UserPassword.vue'),
          meta: { title: '修改密码', icon: 'el-icon-user' }
        },
        // router/index.js
        {
          path: '/logout',
          redirect: () => {
            // 执行退出逻辑
            const userStore = useUserStore()
            userStore.removeToken()
            userStore.clearUserInfo()
            return '/login' // 最终跳转到登录页
          }
        }
      ]
    },

    // 用户端路由 (教师/学生)
    {
      path: '/user',
      component: () => import('@/views/layout/UserLayout.vue'),
      meta: { requiresAuth: true, role: 'user' },
      children: [
        // 首页重定向到教材浏览
        {
          path: '/',
          redirect: '/user/books'
        },

        // 教材浏览
        {
          path: '/user/books',
          name: 'UserBookList',
          component: () => import('@/views/books/BookUserView.vue'),
          meta: { title: '教材浏览', icon: 'el-icon-notebook-2' }
        },

        // 订单记录
        {
          path: '/user/orders',
          name: 'UserOrders',
          component: () => import('@/views/order/OrderUserView.vue'),
          meta: { title: '我的订单', icon: 'el-icon-document' }
        },

        // 待领取课本
        {
          path: '/user/pending-books',
          name: 'UserPendingBooks',
          component: () => import('@/views/issue/PendingBooks.vue'),
          meta: { title: '待领取课本', icon: 'el-icon-collection' }
        },

        // 个人信息
        {
          path: '/user/profile',
          name: 'UserProfile',
          component: () => import('@/views/user/UserProfile.vue'),
          meta: { title: '个人信息', icon: 'el-icon-user' }
        },
        // 修改密码
        {
          path: '/user/change-password',
          name: 'UserPassword',
          component: () => import('@/views/user/UserPassword.vue'),
          meta: { title: '修改密码', icon: 'el-icon-user' }
        }
      ]
    },
    // 404 页面
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/404error.vue'),
      meta: { title: '页面不存在' }
    }
  ]
})

// 启用路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()

  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} | 系统名称` : '系统名称'

  // 放行无需认证的路由
  if (!to.meta.requiresAuth) {
    next()
    return
  }

  // 检查token
  if (!userStore.token) {
    next('/login')
    return
  }

  // 加载用户信息（如果未加载）
  if (!userStore.userInfo.id) {
    try {
      await userStore.getUserInfo()
    } catch (error) {
      userStore.removeToken()
      next('/login')
      return
    }
  }

  // 角色验证逻辑
  const userRole = userStore.userInfo.role

  // 如果是管理员(0)且访问的是/admin路径下的路由，直接放行
  if (userRole === 0 && to.path.startsWith('/admin')) {
    next()
    return
  }

  // 如果是普通用户且访问的是/user路径下的路由，直接放行
  if (userRole !== 0 && to.path.startsWith('/user')) {
    next()
    return
  }

  // 默认重定向逻辑
  const defaultPath = userRole === 0 ? '/admin/dashboard' : '/user/books'
  next(defaultPath)
})

export default router