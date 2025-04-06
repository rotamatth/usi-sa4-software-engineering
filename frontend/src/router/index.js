import {createRouter, createWebHistory} from 'vue-router'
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
            path: '/teacher-dashboard',
            name: 'teacher-dashboard',
            component: () => import('../views/TeacherDashboardView.vue'),
        },
        {
            path: '/topics',
            name: 'topics',
            component: () => import('../views/TopicPage.vue'),
        },
        {
            path: '/TeacherTopics',
            name: 'TeacherTopics',
            component: () => import('../views/TopicPageEnhanced.vue'),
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
            // TODO change later when Yujia is done with the page. List of ALL materials.
            path: '/materials',
            name: 'materials',
            component: () => import('../views/MaterialsPageView.vue'),
        },
        {
            //TODO change later when Yujia is done with the page. List of ALL Exercises.
            path: '/exercises',
            name: 'exercises',
            component: () => import('../views/ExercisesPageView.vue'),
        },
        // {
        //   path: '/currentExercise',
        //   name: 'currentExercise',
        //   component: () => import('../views/ExerciseView.vue'),
        // },

        // Current exercise which is being attempted.
        {
            path: '/exercise/:id',
            name: 'Exercise',
            component: () => import('../views/ExerciseView.vue')
        },
        {
            path: '/exerciseEdit/:id',
            name: 'ExerciseEdit',
            component: () => import('../views/ExerciseEditView.vue')
        },
        {
            path: '/exercise-feedback/:attemptId',
            name: 'ExerciseFeedback',
            component: () => import('../views/ExerciseFeedbackView.vue')
        },
        {
            // Topic page, contains materials + exercises for selected Topic.
            path: '/materialPage',
            name: 'test-materialPage',
            component: () => import('../views/MaterialPage.vue'),
        },
        {
            path: '/teacherMaterials',
            name: 'teacherMaterials',
            component: () => import('../views/TeacherMaterialPage.vue'),
        }
    ],
})

export default router