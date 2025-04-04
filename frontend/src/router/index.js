import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/home',
      name: 'home',
      component: () => import('../views/LandingPageView.vue'),
    },
    {
      path: '/teacher-dashboard',
      name: 'teacher-dashboard',
      component: () => import('../views/TeacherDashboardView.vue'),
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
      path: '/login',
      name: 'login',
      component: () => import('../views/LoginView.vue'),
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import('../views/UserProfileView.vue'),
    },
    {
      path: '/materials',
      name: 'materials',
      component: () => import('../views/MaterialPage.vue'),
    },
    {
      path: '/exercises',
      name: 'exercises',
      component: () => import('../views/ExerciseView.vue'),
    },
    {
      path: '/exercise/:id',
      name: 'Exercise',
      component: () => import('../views/ExerciseView.vue')
    },
    {
      path: '/exercise-feedback/:attemptId',
      name: 'ExerciseFeedback',
      component: () => import('../views/ExerciseFeedbackView.vue')
    },
    {
      path: '/topics',
      name: 'topics',
      component: () => import('../views/TopicPage.vue'), 
    },
    {
      path: '/topicPageTeacher',
      name: 'topicPageTeacher',
      component: () => import('../views/TopicPageEnhanced.vue'), 
    },
    
    {
      path: '/materials',
      name: 'materials',
      component: () => import('../views/MaterialPage.vue'), 
    },
    {
      path: '/materialPageTeacher',
      name: 'materialPageTeacher',
      component: () => import('../views/TeacherMaterialPage.vue'), 
    }
  ],
})

export default router