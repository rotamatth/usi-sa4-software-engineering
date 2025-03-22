<script>
import {RouterLink, useRoute} from "vue-router";

export default {
  name: "Header",
  components: {RouterLink},
  computed: {
    isLandingPage() {
      return this.$route.path === '/landing';
    }
  }
}
</script>

<template>
  <nav :class="{ 'landing-nav': isLandingPage }">
    <RouterLink to="/"><i class="pi pi-home"></i>Home</RouterLink>
    <RouterLink to="/courses"><i class="pi pi-graduation-cap"></i>Courses</RouterLink>
    <RouterLink to="/users"><i class="pi pi-users"></i>Users</RouterLink>
    <RouterLink to="/profile"><i class="pi pi-user"></i>Profile</RouterLink>
  </nav>
</template>

<style scoped>
nav {
  background-color: transparent;
  height: 7vh;
  display: flex;
  align-items: center;
  justify-content: center;
}

a {
  margin: 10px;
  text-decoration: none;
  color: black;
  padding: 5px 10px;
  border-radius: 5px;
  transition: all 0.3s;
  background-color: transparent;
}

a:hover {
  background-color: white;
}

i {
  margin-right: 5px;
}

.landing-nav {
  background-color: #121212;
}

.landing-nav a {
  color: white;
}

.landing-nav a:hover {
  background-color: #333;
}
</style>