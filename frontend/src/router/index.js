import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView,
    },
    {
      path: '/courses',
      name: 'courses',
      // loaded when the route is visited.
      component: () => import('../views/CourseListView.vue'),
    },
    {
      path: '/users',
      name: 'users',
      // loaded when the route is visited.
      component: () => import('../views/UserListView.vue'),
    },
    {
      path: '/register',
      name: 'register',
      // loaded when the route is visited.
      component: () => import('../views/AddUserView.vue'),
    },
    {
      path: '/profile',
      name: 'profile',
      // loaded when the route is visited.
      component: () => import('../views/UserProfileView.vue'),
    },

  ],
})

export default router
