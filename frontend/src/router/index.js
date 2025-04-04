import { createRouter, createWebHistory } from 'vue-router'
import LandingPage from '../views/LandingPageView.vue'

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
      path: '/teacher-dashboard',
      name: 'teacher-dashboard',
      component: () => import('../views/TeacherDashboardView.vue'),
    },
    {
      path: '/courses',
      name: 'courses',
      component: () => import('../views/TopicListView.vue'),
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
      component: () => import('../views/MaterialsPageView.vue'),
    },
    {
      path: '/exercises',
      name: 'exercises',
      component: () => import('../views/ExercisesPageView.vue'),
    },
    {
      path: '/currentExercise',
      name: 'currentExercise',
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
      path: '/topicPage',
      name: 'test-topicPage',
      component: () => import('../views/TopicPage.vue'), 
    },
    {
      path: '/materialPage',
      name: 'test-materialPage',
      component: () => import('../views/MaterialPage.vue'), 
    },
    {
      path: '/teacher',
      name: 'teacher',
      component: () => import('../views/TeacherMaterialPage.vue'), 
    },
    {
      path: '/topicteacher',
      name: 'topicteacher',
      component: () => import('../views/TopicPageEnhanced.vue'), 
    }
  ],
})

export default router