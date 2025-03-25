<template>
    <div class="container">
      <div class="main-content">
        <CourseTitle title="Programming Fundamentals" />
        <LearningPath />
      </div>
      <div class="sidebar">
        <ProgressTracker />
      </div>
    </div>
  </template>
  
  <script>
  import CourseTitle from '@/components/CourseTitle.vue'
  import LearningPath from '@/components/LearningPath.vue'
  import ProgressTracker from '@/components/ProgressTracker.vue'
  
  export default {
    name: 'CourseOutlinePage',
    components: {
      CourseTitle,
      LearningPath,
      ProgressTracker
    },
    methods: {
      handleTopicSelection(topic) {
        console.log(`select: ${topic}`);
      }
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
    padding-bottom: 60px;
    display: flex;
    position: relative;
  }
  
  .main-content {
    flex: 1;
    margin-right: 200px; 
  }
  
  .sidebar {
    position: fixed;
    right: 100px; 
    top: 200px; 
    width: 280px;
  }
  
  @media (max-width: 1200px) {
    .sidebar {
      right: 20px;
    }
  }
  
  @media (max-width: 900px) {
    .container {
      flex-direction: column;
    }
    .main-content {
      margin-right: 0;
    }
    .sidebar {
      position: static;
      width: 100%;
      margin-top: 20px;
    }
  }
  </style>