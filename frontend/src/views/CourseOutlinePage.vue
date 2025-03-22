<template>
    <div class="container">
      <NavBar />
      <CourseTitle title="Programming Fundamentals" />
      <LearningPath />
      <ProgressSection />
    </div>
  </template>
  
  <script>
  import NavBar from '@/components/NavBar.vue'
  import CourseTitle from '@/components/CourseTitle.vue'
  import LearningPath from '@/components/LearningPath.vue'
  import ProgressSection from '@/components/ProgressSection.vue'
  
  export default {
    name: 'CourseOutlinePage',
    components: {
      NavBar,
      CourseTitle,
      LearningPath,
      ProgressSection
    }
  }
  </script>
  
  <style>
  * {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: Arial, sans-serif;
  }
  body {
    background-color: white;
  }
  .container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 20px;
  }
  </style>