<script>
import { RouterLink } from "vue-router";

export default {
  name: "Header",
  components: { RouterLink },
  computed: {
    isLandingPage() {
      return this.$route.path === '/landing';
    }
  }
}
</script>

<template>
  <header class="header" :class="{ 'landing-header': isLandingPage }">
    <div class="nav-container">
      <!-- Link to LIST of ALL Topics -->
      <RouterLink to="/topics" class="nav-link">Home</RouterLink>
      <!-- Link to LIST of ALL materials -->
      <RouterLink to="/materials" class="nav-link">Materials</RouterLink>
      <!-- link to LIST of ALL exercises -->
      <RouterLink to="/exercises" class="nav-link">Exercises</RouterLink>  
      
    </div>
    <RouterLink to="/profile" class="profile-icon" :class="{ 'landing-profile': isLandingPage }">
      <i class="pi pi-user"></i>
    </RouterLink>
  </header>
</template>

<style scoped>
.header {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 15px 20px;
  position: relative;
  background-color: transparent;
}

.nav-container {
  display: flex;
  justify-content: center;
  gap: 40px;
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
  position: absolute;
  right: 20px;
  width: 40px;
  height: 40px;
  background-color: #e9ecef;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>