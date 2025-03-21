<script>
import {RouterLink} from "vue-router";

export default {
  name: "Header",
  components: {RouterLink}
}
</script>

<template>
  <header>
    <nav>
      <RouterLink to="/">Home</RouterLink>
      <RouterLink to="/courses">Courses</RouterLink>
      <RouterLink to="/users">Users</RouterLink>
      <RouterLink to="/profile">Profile</RouterLink>
    </nav>
  </header>
</template>

<style scoped>

</style>