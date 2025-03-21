<script>
import {RouterLink} from "vue-router";

export default {
  name: "Header",
  components: {RouterLink}
}
</script>

<template>
  <nav>
    <RouterLink to="/"><i class="pi pi-home"></i>Home</RouterLink>
    <RouterLink to="/courses"><i class="pi pi-graduation-cap"></i>Courses</RouterLink>
    <RouterLink to="/users"><i class="pi pi-users"></i>Users</RouterLink>
    <RouterLink to="/profile"><i class="pi pi-user"></i>Profile</RouterLink>
  </nav>
</template>

<style scoped>
nav {
  background-color: lightgrey;
  height: 7vh;
  display: flex;
  align-items: center;
}

a {
  margin: 10px;
  text-decoration: none;
  color: black;
  padding: 5px 10px;
  border-radius: 5px;
  transition: background-color 0.3s;
}

a:hover {
  background-color: white;
}

i {
  margin-right: 5px;
}
</style>