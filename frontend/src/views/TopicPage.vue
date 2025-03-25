<template>
    <div class="topic-page">
      <header class="header">
        <nav class="navigation">
          <a href="#" class="nav-link">Home</a>
          <a href="#" class="nav-link active">Topics</a>
          <a href="#" class="nav-link">Favourites</a>
          <a href="#" class="nav-link">Quizzes</a>
        </nav>
      </header>
  
      <main class="main-content">
        <h1 class="topic-title">Requirements Engineering/</h1>
        
        <div class="controls">
          <div class="sort-control">
            <span>Sort by</span>
            <select class="sort-select">
              <option>Progress</option>
              <option>Name</option>
              <option>Date</option>
            </select>
          </div>
          
          <div class="progress-indicator">
            <span>74%</span>
          </div>
        </div>
  
        <div class="subtopics-container">
          <Subtopic 
            title="Lecture.pdf"
            type="Domain Properties"
            category="Software Requirements"
          />
          <Subtopic 
            title="Something.mp4"
            type="Youtube.com/Requirements-engineering"
            category="Exercise"
          />
          <Subtopic 
            title="Lecture.pdf"
            type="Domain Properties"
            category="Software Requirements"
          />
        </div>
  
        <div class="view-options">
          <button class="view-option active">All exercises</button>
          <button class="view-option">All materials</button>
        </div>
      </main>
    </div>
  </template>
  
  <script>
  import Subtopic from './Subtopic.vue';
  
  export default {
    name: 'TopicPage',
    components: {
      Subtopic
    }
  }
  </script>
  
  <style scoped>
  .topic-page {
    font-family: Arial, sans-serif;
    max-width: 1200px;
    margin: 0 auto;
    padding: 20px;
  }
  
  .header {
    margin-bottom: 30px;
  }
  
  .navigation {
    display: flex;
    gap: 20px;
    padding-bottom: 10px;
    border-bottom: 1px solid #e0e0e0;
  }
  
  .nav-link {
    text-decoration: none;
    color: #333;
    font-weight: 500;
  }
  
  .nav-link.active {
    color: #0066cc;
    font-weight: bold;
  }
  
  .topic-title {
    font-size: 24px;
    margin-bottom: 20px;
    color: #333;
  }
  
  .controls {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
  }
  
  .sort-control {
    display: flex;
    align-items: center;
    gap: 10px;
  }
  
  .sort-select {
    padding: 5px 10px;
    border-radius: 4px;
    border: 1px solid #ccc;
  }
  
  .progress-indicator {
    background-color: #f0f0f0;
    padding: 5px 15px;
    border-radius: 20px;
    font-weight: bold;
  }
  
  .subtopics-container {
    display: flex;
    flex-direction: column;
    gap: 15px;
    margin-bottom: 30px;
  }
  
  .view-options {
    display: flex;
    gap: 15px;
  }
  
  .view-option {
    padding: 8px 16px;
    background-color: #f0f0f0;
    border: none;
    border-radius: 4px;
    cursor: pointer;
  }
  
  .view-option.active {
    background-color: #0066cc;
    color: white;
  }
  </style>