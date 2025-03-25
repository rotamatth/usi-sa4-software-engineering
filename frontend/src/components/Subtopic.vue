<template>
    <div class="subtopic">
      <div class="subtopic-content">
        <div class="subtopic-title">{{ title }}</div>
        <div class="subtopic-type">{{ type }}</div>
        <div class="subtopic-category">{{ category }}</div>
      </div>
    </div>
  </template>
  
  <script>
  export default {
    name: 'Subtopic',
    props: {
      title: {
        type: String,
        required: true
      },
      type: {
        type: String,
        required: true
      },
      category: {
        type: String,
        required: true
      }
    }
  }
  </script>
  
  <style scoped>
  .subtopic {
    background-color: white;
    border: 1px solid #e0e0e0;
    border-radius: 8px;
    padding: 15px 20px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  }
  
  .subtopic-content {
    display: flex;
    width: 100%;
    justify-content: space-between;
  }
  
  .subtopic-title {
    font-weight: bold;
    flex: 1;
  }
  
  .subtopic-type {
    flex: 1;
    color: #666;
  }
  
  .subtopic-category {
    flex: 1;
    text-align: right;
    color: #0066cc;
    font-weight: 500;
  }
  </style>