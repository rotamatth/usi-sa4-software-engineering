<script>
import { RouterLink } from "vue-router";
import { useUsersStore } from '@/stores/users';

export default {
  name: 'Header',
  components: { RouterLink },
  data() {
    return {
      isLoading: true
    }
  },
  computed: {
    isLandingPage() {
      return this.$route.path === '/landing';
    },
    currentUserType() {
      const store = useUsersStore()
      return store.users[0]?.userType?.toUpperCase() || null
    }
  },
  async created() {
    const store = useUsersStore()
    if (store.users.length === 0) {
      await store.fetchUsers()
    }
    this.isLoading = false
  }
}
</script>

<template>
  <header class="header" :class="{ 'landing-header': isLandingPage }">
    <div class="logo-container">
      <RouterLink :to="currentUserType === 'TEACHER' ? '/TeacherTopics' : '/topics'" class="logo-link">
        <img src="@/assets/whitelogo.png" alt="SEWorld Logo" class="logo-image" />
      </RouterLink>
    </div>
    <div class="nav-container">
      <!-- Link to LIST of ALL Topics -->
      <RouterLink
        :to="currentUserType === 'TEACHER' ? '/TeacherTopics' : '/topics'"
        class="nav-link"
      >Topics</RouterLink>
      <!-- Link to LIST of ALL materials -->
      <RouterLink
        v-if="currentUserType === 'TEACHER'"
        :to="currentUserType === 'TEACHER' ? '/teacherMaterials' : '/materials'"
        class="nav-link"
      >Materials</RouterLink>
      <!-- link to LIST of ALL exercises -->
      <RouterLink
        v-if="currentUserType === 'TEACHER'"
        :to="currentUserType === 'TEACHER' ? '/teacher/exercises' : '/exercises'"
        class="nav-link"
      >Exercises</RouterLink>  
      
      <RouterLink
        to="/practice-calendar"
        class="nav-link"
      >Practice Calendar</RouterLink>
      
      <RouterLink
        to="/search"
        class="nav-link"
      >Search</RouterLink>
      
    </div>
    <RouterLink
  :to="currentUserType === 'TEACHER' ? '/teacher-dashboard' : '/profile'"
  class="profile-icon"
  :class="{ 'landing-profile': isLandingPage }"
>
      <i class="pi pi-user"></i>
    </RouterLink>
  </header>
</template>

<style scoped>
.header {
  display: flex;
  align-items: center;
  padding: 15px 20px;
  position: relative;
  background-color: transparent;
  width: 100%;
  box-sizing: border-box;
}

.logo-container {
  display: flex;
  align-items: center;
  position: absolute;
  left: 10px;
}

.logo-link {
  text-decoration: none;
}

.logo-image {
  height: 60px;
  width: auto;
  animation: slideIn 1s ease;
}

@keyframes slideIn {
  from { transform: translateX(-20px); opacity: 0; }
  to { transform: translateX(0); opacity: 1; }
}

.nav-container {
  display: flex;
  justify-content: center;
  gap: 40px;
  flex-grow: 1;
  margin: 0 auto;
}

.nav-link {
  text-decoration: none;
  color: black;
  font-size: 18px;
  padding: 5px 0;
  position: relative;
  transition: color 0.3s ease;
}

.nav-link:hover {
  color: #555;
}

.nav-link::after {
  content: '';
  position: absolute;
  width: 0;
  height: 2px;
  bottom: 0;
  left: 0;
  background-color: #000;
  transition: width 0.3s ease;
}

.nav-link:hover::after {
  width: 100%;
}

.profile-icon {
  width: 40px;
  height: 40px;
  background-color: #e9ecef;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  position: absolute;
  right: 20px;
}
</style>