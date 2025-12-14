import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { message } from 'ant-design-vue'
import { isLoggedIn, getUser } from '@/utils/auth'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import MeetingList from '../views/MeetingList.vue'
import BookMeeting from '../views/BookMeeting.vue'
import MeetingApproval from '../views/MeetingApproval.vue'
import CreateMeetingRoom from '../views/CreateMeetingRoom.vue'
import MeetingRoomList from '../views/MeetingRoomList.vue'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    redirect: '/meeting'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
    meta: { requiresAuth: false }
  },
  {
    path: '/meeting',
    name: 'MeetingList',
    component: MeetingList,
    meta: { requiresAuth: true }
  },
  {
    path: '/rooms',
    name: 'MeetingRoomList',
    component: MeetingRoomList,
    meta: { requiresAuth: true }
  },
  {
    path: '/book',
    name: 'BookMeeting',
    component: BookMeeting,
    meta: { requiresAuth: true, requiresUser: true }
  },
  {
    path: '/create-room',
    name: 'CreateMeetingRoom',
    component: CreateMeetingRoom,
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/approval',
    name: 'MeetingApproval',
    component: MeetingApproval,
    meta: { requiresAuth: true, requiresAdmin: true }
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const requiresAuth = to.meta.requiresAuth !== false
  const requiresAdmin = to.meta.requiresAdmin === true
  const requiresUser = to.meta.requiresUser === true
  const user = getUser()
  
  if (requiresAuth && !isLoggedIn()) {
    next('/login')
  } else if (to.path === '/login' && isLoggedIn()) {
    next('/meeting')
  } else if (requiresAdmin) {
    if (!user || user.role !== 'admin') {
      message.error('需要管理员权限')
      next('/meeting')
    } else {
      next()
    }
  } else if (requiresUser) {
    if (!user || user.role === 'admin') {
      message.error('此功能仅限普通用户使用')
      next('/meeting')
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router

