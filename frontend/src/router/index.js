import { createRouter, createWebHistory } from "vue-router";
import LandingPage from "../views/LandingPageView.vue";
import { useUsersStore } from "@/stores/users";
import MaterialDetailView from "../views/MaterialDetailView.vue";
import ExerciseEditView from "../views/ExerciseEditView.vue";
import publicResponseView from "../views/publicResponseView.vue";
import PracticeCalendar from "../views/PracticeCalendar.vue";

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: "/",
            name: "landing",
            component: LandingPage,
        },
        {
            path: "/practice-calendar",
            name: "practice-calendar",
            component: PracticeCalendar,
            meta: { requiresAuth: true },
        },
        {
            path: "/users",
            name: "users",
            component: () => import("../views/AllUsersView.vue"),
            meta: { requiresAuth: true }, // Only requires authentication
        },
        {
            path: "/users/:id",
            name: "other-user-profile",
            component: () => import("../views/OtherUserProfileView.vue"),
            meta: { requiresAuth: true },
        },
        {
            path: "/teacher-dashboard",
            name: "teacher-dashboard",
            component: () => import("../views/TeacherDashboardView.vue"),
            meta: { requiresAuth: true, requiresTeacher: true },
        },
        {
            path: "/topics",
            name: "topics",
            component: () => import("../views/TopicPage.vue"),
            meta: { requiresAuth: true, requiresStudent: true },
        },
        {
            path: "/teacherTopics",
            name: "teacherTopics",
            component: () => import("../views/TeacherTopicPage.vue"),
            meta: { requiresAuth: true, requiresTeacher: true },
        },

        {
            path: "/login",
            name: "login",
            component: () => import("../views/LoginView.vue"),
        },
        {
            path: "/profile",
            name: "profile",
            component: () => import("../views/UserProfileView.vue"),
            meta: { requiresAuth: true, requiresStudent: true },
        },
        {
            path: "/materials",
            name: "materials",
            component: () => import("../views/MaterialsPageView.vue"),
            meta: { requiresAuth: true, requiresStudent: true },
        },
        {
            path: "/exercises",
            name: "exercises",
            component: () => import("../views/ExercisesPageView.vue"),
            meta: { requiresAuth: true, requiresStudent: true },
        },
        {
            path: "/material/:materialId",
            name: "MaterialDetailView",
            component: MaterialDetailView,
            props: (route) => ({
                materialId: route.params.materialId,
                contentType: route.params.contentType,
                content: route.params.content,
            }),
        },
        // {
        //   path: '/currentExercise',
        //   name: 'currentExercise',
        //   component: () => import('../views/ExerciseView.vue'),
        // },

        // Current exercise which is being attempted.
        {
            path: "/exercise/:id",
            name: "Exercise",
            component: () => import("../views/ExerciseView.vue"),
            // meta: { requiresAuth: true, requiresStudent: true },
        },
        {
            path: "/exercise/:id/edit",
            name: "ExerciseEdit",
            component: () => import("../views/ExerciseEditView.vue"),
            meta: { requiresAuth: true, requiresTeacher: true },
        },
        {
            path: "/exercises/:id/attempts",
            name: "ExerciseAttempts",
            component: () => import("../views/AttemptListView.vue"),
            meta: { requiresAuth: true },
        },
        {
            path: "/StudentAttempts/:id/:Uid",
            name: "StudentExerciseAttempts",
            component: () => import("../views/StudentAttempts.vue"),
            meta: { requiresAuth: true },
        },
        {
            path: "/StudentAttempt/:attemptId/",
            name: "StudentAttempt",
            component: () => import("../views/StudentAttempt.vue"),
            meta: { requiresAuth: true },
        },
        {
            path: "/exercise-feedback/:attemptId",
            name: "ExerciseFeedback",
            component: () => import("../views/ExerciseFeedbackView.vue"),
            meta: { requiresAuth: true },
        },
        {
            path: "/exercise-feedback/:attemptId",
            name: "ExerciseFeedback",
            component: () => import("../views/ExerciseFeedbackView.vue"),
            meta: { requiresAuth: true },
        },
        {
            path: "/topics/:topicId",
            name: "test-materialPage",
            component: () => import("../views/SubtopicPage.vue"),
            meta: { requiresAuth: true, requiresStudent: true },
        },
        {
            path: "/teacherTopics/:topicId",
            name: "TeacherTopicPage",
            component: () => import("../views/TeacherSubtopicPage.vue"),
            // meta: { requiresAuth: true },
        },

        {
            path: "/teacherMaterials",
            name: "teacherMaterials",
            component: () => import("../views/TeacherMaterialPage.vue"),
            meta: { requiresAuth: true, requiresTeacher: true },
        },
        {
            path: "/materials/:materialId",
            name: "MaterialDetail",
            component: () => import("../views/MaterialDetailView.vue"),
            meta: { requiresAuth: true, requiresStudent: true },
        },
        {
            path: "/teacher/exercises",
            name: "teacherExercises",
            component: () => import("../views/TeacherExercisePageView.vue"),
            meta: { requiresAuth: true, requiresTeacher: true },
        },
        {
            path: "/teacher/exercises/:id/edit",
            name: "TeacherExerciseEdit",
            component: ExerciseEditView,
            meta: { requiresAuth: true, requiresTeacher: true },
        },
        {
            path: "/teacher/exercises/:id/publish",
            name: "TeacherExercisePublish",
            component: () => import("../views/ExercisePublishView.vue"),
            meta: { requiresAuth: true, requiresTeacher: true },
        },
        {
            path: "/teacher/exercises/:id/time",
            name: "TeacherExerciseTime",
            component: () => import("../views/ExerciseTimeEditView.vue"),
            meta: { requiresAuth: true, requiresTeacher: true },
        },
        {
            path: "/teacher/exercises/:id/stats",
            name: "ExerciseStats",
            // component: () => import('../views/ExerciseStatsView.vue'),
            component: () => import("../views/TeacherStats.vue"),
            // props: true,
            // meta: { requiresAuth: true, requiresTeacher: true},
        },
        {
            path: "/teacher/exercises/:id/test",
            name: "TeacherExerciseTest",
            component: () => import("../views/TeacherFeedbackView.vue"),
            props: true,
            meta: { requiresAuth: true, requiresTeacher: true },
        },
        {
            path: "/teacher/exercises/create",
            name: "create-exercise",
            component: () => import("../views/CreateExerciseView.vue"),
            meta: { requiresAuth: true, requiresTeacher: true },
        },
        {
            path: "/teacher/ai/getAllResponses/:fileId",
            name: "AIHistoryView",
            component: () => import("../views/AIHistoryView.vue"),
            meta: {
                requiresAuth: true,
                requiresTeacher: true,
            },
        },
        {
            // A page showing teachers all AI answers for an exercise
            path: "/teacher/ai/:eid/getAllAnswers",
            name: "AIAnswers",
            component: () => import("../views/AIAnswersView.vue"),
            meta: {
                requiresAuth: true,
                requiresTeacher: true,
            },
        },
        {
            path: "/public-response/:fileId",
            name: "PublicResponse",
            component: publicResponseView,
        },
        {
            path: "/search",
            name: "search",
            component: () => import("../views/SearchView.vue"),
        },
    ],
});

//Check befor enter each page
router.beforeEach(async (to, from, next) => {
    const usersStore = useUsersStore();

    // If authentication is required
    if (to.meta.requiresAuth) {
        // Check if the user is logged in
        if (usersStore.users.length === 0) {
            await usersStore.fetchUsers();
        }

        // If the user is not logged in, redirect to the login page
        if (usersStore.users.length === 0) {
            next({ name: "login" });
            return;
        }

        //check if student or teacher
        const currentUser = usersStore.users[0];
        const type = currentUser.userType?.toUpperCase();

        //student can not go to teacher page
        if (type === "STUDENT" && to.meta.requiresTeacher) {
            return next({ path: "/topics" });
        }

        // teacher can not go to student page
        if (type === "TEACHER" && to.meta.requiresStudent) {
            return next({ path: "/TeacherTopics" });
        }
    }

    next();
});

export default router;
