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
      >
        <i class="pi pi-book"></i>
        <span>Topics</span>
      </RouterLink>
      <!-- Link to LIST of ALL materials -->
      <RouterLink
        v-if="currentUserType === 'TEACHER'"
        :to="currentUserType === 'TEACHER' ? '/teacherMaterials' : '/materials'"
        class="nav-link"
      >
        <i class="pi pi-file"></i>
        <span>Materials</span>
      </RouterLink>
      <!-- link to LIST of ALL exercises -->
      <RouterLink
        v-if="currentUserType === 'TEACHER'"
        :to="currentUserType === 'TEACHER' ? '/teacher/exercises' : '/exercises'"
        class="nav-link"
      >
        <i class="pi pi-pencil"></i>
        <span>Exercises</span>
      </RouterLink>  
      
      <RouterLink
        to="/practice-calendar"
        class="nav-link"
      >
        <i class="pi pi-calendar"></i>
        <span>Practice Calendar</span>
      </RouterLink>
      
      <RouterLink
        to="/search"
        class="nav-link"
      >
        <i class="pi pi-search"></i>
        <span>Search</span>
      </RouterLink>
      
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
  flex-wrap: wrap;
}

.logo-container {
  display: flex;
  align-items: center;
  margin-right: auto;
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
  margin: 0;
  flex-wrap: wrap;
}

.nav-link {
  text-decoration: none;
  color: black;
  font-size: 18px;
  padding: 5px 0;
  position: relative;
  transition: color 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-link i {
  font-size: 20px;
  display: none;
}

.nav-link span {
  display: inline;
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
  margin-left: 10px;
}

/* Responsive styles */

/* Tablet and smaller desktops */
@media (max-width: 1024px) {
  .header {
    padding: 15px;
  }

  .logo-image {
    height: 50px;
  }

  .nav-container {
    gap: 30px;
  }

  .nav-link {
    font-size: 16px;
    gap: 6px;
  }

  .nav-link i {
    font-size: 18px;
  }

  .profile-icon {
    width: 36px;
    height: 36px;
  }
}

/* Large phones and tablets */
@media (max-width: 768px) {
  .header {
    padding: 10px;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
  }

  .logo-container {
    margin-right: 0;
    margin-bottom: 0;
  }

  .logo-image {
    height: 35px;
  }

  .nav-container {
    width: auto;
    gap: 15px;
    justify-content: center;
    margin: 0 10px;
    flex-grow: 0;
  }

  .nav-link {
    font-size: 15px;
    padding: 8px;
    flex-direction: column;
    gap: 2px;
    justify-content: center;
    align-items: center;
  }

  .nav-link i {
    font-size: 20px;
    display: block;
  }

  .nav-link span {
    display: none;
  }

  .nav-link::after {
    display: none;
  }

  .profile-icon {
    width: 35px;
    height: 35px;
    margin-left: 0;
  }
}

/* Small phones */
@media (max-width: 480px) {
  .header {
    padding: 8px;
  }

  .logo-image {
    height: 30px;
  }

  .nav-container {
    gap: 10px;
  }

  .nav-link {
    font-size: 14px;
    padding: 6px;
  }

  .nav-link i {
    font-size: 18px;
  }

  .profile-icon {
    width: 30px;
    height: 30px;
  }
}

/* Adjustments for very small screens if needed */
@media (max-width: 360px) {
  .header {
    padding: 6px;
  }

  .logo-image {
    height: 28px;
  }

  .nav-container {
    gap: 8px;
  }

  .nav-link {
    font-size: 13px;
    padding: 4px;
  }

  .nav-link i {
    font-size: 16px;
  }

  .profile-icon {
    width: 28px;
    height: 28px;
  }
}
</style>