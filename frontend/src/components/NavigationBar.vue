<script>
import {RouterLink} from "vue-router";

export default {
  name: "Header",
  components: {RouterLink}
}
</script>

<template>
    <nav>
      <RouterLink to="/">Home</RouterLink>
      <RouterLink to="/courses">Courses</RouterLink>
      <RouterLink to="/users">Users</RouterLink>
      <RouterLink to="/profile">Profile</RouterLink>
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
</style>