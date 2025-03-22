<template>
  <h1 class="course-title">{{ title }}</h1>
</template>

<script>
export default {
  name: 'CourseTitle',
  props: {
    title: {
      type: String,
      required: true
    }
  }
}
</script>

<style scoped>
.course-title {
  font-size: 42px;
  margin: 30px 0;
  color: #212529;
  text-align: center;
}
</style>