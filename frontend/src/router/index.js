import { createRouter, createWebHistory } from 'vue-router'
import LandingPage from '../views/LandingPage.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'landing',
      component: LandingPage,
    },
    {
      path: '/home',
      name: 'home',
      component: () => import('../views/HomeView.vue'),
    },
    {
      path: '/courses',
      name: 'courses',
      component: () => import('../views/CourseListView.vue'),
    },
    {
      path: '/users',
      name: 'users',
      component: () => import('../views/UserListView.vue'),
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/AddUserView.vue'),
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import('../views/UserProfileView.vue'),
    },
    {
      path: '/materials',
      name: 'materials',
      component: () => import('../views/MaterialsPage.vue'),
    },
    {
      path: '/exercises',
      name: 'exercises',
      component: () => import('../views/ExercisesPage.vue'),
    },
  ],
})

export default router