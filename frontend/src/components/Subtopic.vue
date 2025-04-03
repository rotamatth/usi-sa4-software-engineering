<template>
  <div class="subtopic-wrapper">
    <div class="subtopic-card" @click="$emit('click')">
      <h3 class="subtopic-title">{{ title }}</h3>
      
      <div class="content-section">
        <div class="subtopic-type">
          <i class="pi pi-tag"></i>
          <span>{{ type }}</span>
        </div>
        
        <div class="subtopic-category">
          <i class="pi pi-folder"></i>
          <span>{{ category }}</span>
        </div>
      </div>
      
      <div class="subtopic-progress">
        <div class="progress-bar">
          <div class="progress-fill" :style="{ width: `${progress}%` }"></div>
        </div>
        <span class="progress-text">{{ progress }}% completed</span>
      </div>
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
    },
    progress: {
      type: Number,
      default: 0
    }
  }
}
</script>

<style scoped>
.subtopic-wrapper {
  box-sizing: border-box;
  padding: 10px; /* Add padding to increase space around cards */
  margin-bottom: 30px; /* Increase bottom margin to ensure enough space between cards */
}

.subtopic-card {
  padding: 28px; /* Increase internal padding */
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.2s, box-shadow 0.2s;
  background-color: white;
  height: 100%;
  display: flex;
  flex-direction: column;
  cursor: pointer;
  position: relative;
  overflow: visible; /* Changed to visible to allow content overflow */
}

.subtopic-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.subtopic-card:before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 6px;
  height: 100%;
  background-color: #0066cc; /* Add left decoration bar */
  opacity: 0.8;
}

.subtopic-title {
  font-size: 20px;
  margin-bottom: 24px;
  font-weight: 600;
  color: #2c3e50;
  line-height: 1.3;
  word-break: break-word; /* Add automatic word wrapping */
}

.content-section {
  margin-bottom: 24px;
  flex: 1; /* Let content area occupy remaining space */
  display: flex;
  flex-direction: column;
  justify-content: flex-start; /* Align content to the top */
}

.subtopic-type,
.subtopic-category {
  margin-bottom: 16px; /* Increase spacing between type and category */
  color: #6c757d;
  display: flex;
  align-items: center;
  gap: 12px; /* Increase spacing between icon and text */
  font-size: 15px; /* Increase font size */
  padding: 6px 0; /* Add top and bottom padding */
}

.subtopic-type i,
.subtopic-category i {
  color: #0066cc; /* Icon color */
  font-size: 16px; /* Icon size */
}

.subtopic-progress {
  margin-top: auto;
  padding-top: 24px; /* Increase spacing above progress bar */
  border-top: 1px solid #f0f0f0; /* Add top separator line */
}

.progress-bar {
  height: 8px; /* Increase progress bar height */
  background-color: #e9ecef;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 12px; /* Increase spacing between progress bar and text */
}

.progress-fill {
  height: 100%;
  background-color: #0066cc;
  border-radius: 4px;
  transition: width 0.5s ease; /* Increase transition time */
}

.progress-text {
  font-size: 14px; /* Increase font size */
  color: #6c757d;
  font-weight: 500; /* Increase font weight */
}
</style>