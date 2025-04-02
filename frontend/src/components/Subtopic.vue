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
  border-radius: 10px;
  padding: 18px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 6px rgba(0,0,0,0.04);
  transition: all 0.2s ease;
  height: 100%;
}

.subtopic:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
  border-color: #0066cc;
}

.subtopic-content {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}

.subtopic-title {
  font-weight: 600;
  color: #2c3e50;
  font-size: 16px;
  line-height: 1.4;
}

.subtopic-type {
  color: #666;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.subtopic-type::before {
  content: "•";
  color: #999;
}

.subtopic-category {
  color: #0066cc;
  font-weight: 500;
  font-size: 14px;
  background-color: rgba(0,102,204,0.1);
  padding: 4px 8px;
  border-radius: 4px;
  display: inline-block;
  width: fit-content;
}
</style>