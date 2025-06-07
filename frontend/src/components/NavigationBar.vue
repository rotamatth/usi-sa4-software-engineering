<script>
import { RouterLink } from "vue-router";
import { useUsersStore } from '@/stores/users';

export default {
  name: 'Header',
  components: { RouterLink },
  data() {
    return {
      isLoading: true,
      isMenuOpen: false,
      windowWidth: window.innerWidth
    }
  },
  computed: {
    isLandingPage() {
      return this.$route.path === '/landing';
    },
    currentUserType() {
      const store = useUsersStore()
      return store.users[0]?.userType?.toUpperCase() || null
    },
    isMobile() {
      return this.windowWidth <= 768;
    }
  },
  methods: {
    toggleMenu() {
      this.isMenuOpen = !this.isMenuOpen;
    },
    handleResize() {
      this.windowWidth = window.innerWidth;
    },
    handleClickOutside(event) {
      if (this.isMenuOpen &&
          this.$refs.mobileNav && !this.$refs.mobileNav.contains(event.target) &&
          this.$refs.menuButton && !this.$refs.menuButton.contains(event.target)) {
        this.isMenuOpen = false;
      }
    }
  },
  mounted() {
    window.addEventListener('resize', this.handleResize);
    document.addEventListener('click', this.handleClickOutside);
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize);
    document.removeEventListener('click', this.handleClickOutside);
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
    <!-- Mobile Menu Button -->
    <button class="menu-button" ref="menuButton" @click="toggleMenu" v-if="isMobile">
      <i class="pi pi-bars"></i>
    </button>

    <!-- Mobile Navigation Menu -->
    <div class="mobile-nav" ref="mobileNav" :class="{ 'show': isMenuOpen }" v-if="isMobile">
      <RouterLink
        :to="currentUserType === 'TEACHER' ? '/TeacherTopics' : '/topics'"
        class="nav-link"
        @click="toggleMenu"
      >
        <i class="pi pi-book"></i>
        <span>Topics</span>
      </RouterLink>
      <RouterLink
        v-if="currentUserType === 'TEACHER'"
        :to="currentUserType === 'TEACHER' ? '/teacherMaterials' : '/materials'"
        class="nav-link"
        @click="toggleMenu"
      >
        <i class="pi pi-file"></i>
        <span>Materials</span>
      </RouterLink>
      <RouterLink
        v-if="currentUserType === 'TEACHER'"
        :to="currentUserType === 'TEACHER' ? '/teacher/exercises' : '/exercises'"
        class="nav-link"
        @click="toggleMenu"
      >
        <i class="pi pi-pencil"></i>
        <span>Exercises</span>
      </RouterLink>
      <RouterLink
        to="/practice-calendar"
        class="nav-link"
        @click="toggleMenu"
      >
        <i class="pi pi-calendar"></i>
        <span>Practice Calendar</span>
      </RouterLink>
      <RouterLink
        to="/search"
        class="nav-link"
        @click="toggleMenu"
      >
        <i class="pi pi-search"></i>
        <span>Search</span>
      </RouterLink>
    </div>

    <div class="logo-container">
      <RouterLink :to="currentUserType === 'TEACHER' ? '/TeacherTopics' : '/topics'" class="logo-link">
        <img src="@/assets/whitelogo.png" alt="SEWorld Logo" class="logo-image" />
      </RouterLink>
    </div>

    <div class="nav-container" v-if="!isMobile">
      <RouterLink
        :to="currentUserType === 'TEACHER' ? '/TeacherTopics' : '/topics'"
        class="nav-link"
      >
        <span>Topics</span>
      </RouterLink>
      <!-- Link to LIST of ALL materials -->
      <RouterLink
        v-if="currentUserType === 'TEACHER'"
        :to="currentUserType === 'TEACHER' ? '/teacherMaterials' : '/materials'"
        class="nav-link"
      >
        <span>Materials</span>
      </RouterLink>
      <!-- link to LIST of ALL exercises -->
      <RouterLink
        v-if="currentUserType === 'TEACHER'"
        :to="currentUserType === 'TEACHER' ? '/teacher/exercises' : '/exercises'"
        class="nav-link"
      >
        <span>Exercises</span>
      </RouterLink>  
      
      <RouterLink
        to="/practice-calendar"
        class="nav-link"
      >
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

/* Mobile Menu Button */
.menu-button {
  display: none;
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  padding: 8px;
  color: #000;
  z-index: 1001;
}

/* Mobile Navigation */
.mobile-nav {
  display: none;
  position: fixed;
  top: 70px;
  left: 0;
  width: 100%;
  background-color: white;
  box-shadow: 0 2px 5px rgba(0,0,0,0.1);
  padding: 20px;
  z-index: 1000;
  transform: translateY(-100%);
  transition: transform 0.3s ease;
}

/* State when menu is open */
.mobile-nav.show {
  display: flex;
  transform: translateY(0);
  flex-direction: column;
  gap: 15px;
}

/* Responsive styles for logo size */
/* Tablet and smaller desktops */
@media (max-width: 1024px) {
  .logo-image {
    height: 65px;
  }
}

/* Large phones and tablets */
@media (max-width: 768px) {
  .header {
    padding: 10px;
    justify-content: space-between;
  }

  .menu-button {
    display: block;
  }

  .mobile-nav {
    top: 70px;
  }

  .nav-container {
    display: none;
  }

  .logo-container {
    position: absolute;
    left: 50%;
    transform: translateX(-50%);
  }

  .logo-image {
    height: 60px;
  }

  .profile-icon {
    margin-left: auto;
  }

  .nav-link {
    font-size: 16px;
    padding: 10px;
    flex-direction: row;
    gap: 10px;
  }

  .nav-link i {
    display: inline-block;
  }

  .nav-link span {
    display: inline;
  }
}

/* Small phones */
@media (max-width: 480px) {
  .logo-image {
    height: 60px;
  }

  .mobile-nav {
    top: 60px; /* Adjust for smaller header */
  }
}

/* Adjustments for very small screens if needed */
@media (max-width: 360px) {
  .mobile-nav {
    top: 50px; 
  }
}
</style>