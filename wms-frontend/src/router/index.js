import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {        path: 'dashboard',        name: 'Dashboard',        component: () => import('@/views/Dashboard.vue'),        meta: { title: '仪表盘', roles: ['admin', 'salesman', 'purchaser'] }      },
      {        path: 'material-library',        name: 'MaterialLibrary',        component: () => import('@/views/MaterialLibrary.vue'),        meta: { title: '智能辅料库', roles: ['salesman', 'purchaser'] }      },

      {        path: 'requirement-management',        name: 'RequirementManagement',        component: () => import('@/views/RequirementManagement.vue'),        meta: { title: '采购需求管理', roles: ['admin', 'salesman', 'purchaser'] }      },
      {        path: 'data-analysis',        name: 'DataAnalysis',        component: () => import('@/views/DataAnalysis.vue'),        meta: { title: '数据分析与报表', roles: ['admin', 'salesman', 'purchaser'] }      },
      {
        path: 'material-management',
        name: 'MaterialManagement',
        component: () => import('@/views/Product.vue'),
        meta: { title: '辅料管理', roles: ['admin', 'salesman'] }
      },
      {
        path: 'material-recycle',
        name: 'MaterialRecycle',
        component: () => import('@/views/MaterialRecycle.vue'),
        meta: { title: '辅料回收站', roles: ['admin'] }
      },
      {
        path: 'category-management',
        name: 'CategoryManagement',
        component: () => import('@/views/Category.vue'),
        meta: { title: '分类管理', roles: ['admin'] }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/User.vue'),
        meta: { title: '用户管理', roles: ['admin'] }
      },
      {
        path: 'supplier',
        name: 'Supplier',
        component: () => import('@/views/Supplier.vue'),
        meta: { title: '供应商库', roles: ['admin', 'salesman'] },
        children: [
          {
            path: 'relationship',
            name: 'SupplierRelationship',
            component: () => import('@/views/SupplierRelationship.vue'),
            meta: { title: '供需关系管理', roles: ['admin', 'salesman'] }
          }
        ]
      },
      {
        path: 'notification-center',
        name: 'NotificationCenter',
        component: () => import('@/views/NotificationCenter.vue'),
        meta: { title: '消息中心', roles: ['admin', 'salesman', 'purchaser'] }
      },
      {
        path: 'test-similar-materials',
        name: 'TestSimilarMaterials',
        component: () => import('@/views/TestSimilarMaterials.vue'),
        meta: { title: '测试相似辅料推荐', roles: ['admin', 'salesman', 'purchaser'] }
      },
      {
        path: 'shipping-address',
        name: 'ShippingAddress',
        component: () => import('@/views/ShippingAddress.vue'),
        meta: { title: '收货地址管理', roles: ['purchaser'] }
      },
      {
        path: 'inventory-log',
        name: 'InventoryLog',
        component: () => import('@/views/InventoryLog.vue'),
        meta: { title: '库存操作记录', roles: ['admin', 'salesman'] }
      },
      {
        path: 'purchase-cart-scheme',
        name: 'PurchaseCartScheme',
        component: () => import('@/views/PurchaseCartScheme.vue'),
        meta: { title: '采购车与项目方案管理', roles: ['purchaser'] }
      },

    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  // 允许未登录用户访问智能辅料库页面
  if (to.path === '/material-library') {
    next()
    return
  }
  
  // 动态导入useUserStore，避免在模块级别调用
  const { useUserStore } = await import('@/stores/user')
  const userStore = useUserStore()
  
  // 检查是否已登录
  if (to.path !== '/login' && !userStore.user) {
    // 尝试从sessionStorage中恢复用户状态
    const token = sessionStorage.getItem('token')
    if (token) {
      try {
        // 尝试获取用户信息
        const { getCurrentUser } = await import('@/api/user')
        const res = await getCurrentUser()
        if (res.code === 200) {
          userStore.setUser(res.data)
          // 检查角色权限
          const userRole = res.data.role === 'buyer' ? 'purchaser' : res.data.role
          if (to.meta.roles && !to.meta.roles.includes(userRole) && res.data.role !== 'admin') {
            next('/dashboard')
            return
          }
          next()
          return
        }
      } catch (error) {
        console.error('获取用户信息失败:', error)
        sessionStorage.removeItem('token')
      }
    }
    next('/login')
    return
  }
  
  // 检查角色权限
  if (to.meta.roles) {
    // 管理员不能访问智能辅料库
    if (userStore.user?.role === 'admin' && to.path === '/material-library') {
      next('/dashboard')
      return
    }
    // 其他角色检查权限
    const currentRole = userStore.user?.role === 'buyer' ? 'purchaser' : userStore.user?.role
    if (!to.meta.roles.includes(currentRole) && userStore.user?.role !== 'admin') {
      next('/dashboard')
      return
    }
  }
  
  next()
})

export default router
