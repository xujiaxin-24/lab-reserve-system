import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('../views/Home.vue'),
        meta: { title: '主页' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/UserManage.vue'),
        meta: { title: '用户管理', perm: 'user:list' }
      },
      {
        path: 'roles',
        name: 'Roles',
        component: () => import('../views/RoleManage.vue'),
        meta: { title: '角色管理', perm: 'role:list' }
      },
      {
        path: 'labs',
        name: 'Labs',
        component: () => import('../views/LabManage.vue'),
        meta: { title: '实验室管理', perm: 'lab:list' }
      },
      {
        path: 'devices',
        name: 'Devices',
        component: () => import('../views/DeviceManage.vue'),
        meta: { title: '设备管理', perm: 'device:list' }
      },
      {
        path: 'reservations',
        name: 'Reservations',
        component: () => import('../views/ReservationManage.vue'),
        meta: { title: '预约管理', perm: 'reservation:list' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/home'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录跳转登录页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
