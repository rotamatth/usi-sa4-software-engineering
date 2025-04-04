<template>
  <div class="topic-page">
    <main class="main-content">
      <div class="content-wrapper">
        <div class="subtopics-container">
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
          </div>

          <div class="subtopics-list">
            <Subtopic
              v-for="subtopic in subtopics"
              :key="subtopic.id"
              :title="subtopic.title"
            />
          </div>
        </div>

        <div class="sidebar">
          <div class="sidebar-content">
            <div class="view-options">
              <button class="view-option active">All exercises</button>
              <button class="view-option">All materials</button>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import NavigationBar from '../components/NavigationBar.vue';
import Subtopic from '../components/Subtopic.vue';

export default {
  name: 'TopicPage',
  components: {
    Subtopic,
    NavigationBar,
  },
  data() {
    return {
      subtopics: [
        { id: 1, title: 'Lecture.pdf', type: 'Domain Properties', category: 'Software Requirements' },
        { id: 2, title: 'Something.mp4', type: 'Youtube.com/Requirements-engineering', category: 'Exercise' },
        { id: 3, title: 'Lecture.pdf', type: 'Domain Properties', category: 'Software Requirements' },
        { id: 4, title: 'Subtopic 4', type: 'Type 4', category: 'Category 4' },
        { id: 5, title: 'Subtopic 5', type: 'Type 5', category: 'Category 5' },
        { id: 6, title: 'Subtopic 6', type: 'Type 6', category: 'Category 6' },
        { id: 7, title: 'Subtopic 7', type: 'Type 7', category: 'Category 7' },
        { id: 8, title: 'Subtopic 8', type: 'Type 8', category: 'Category 8' },
      ],
    };
  },
};
</script>

<style scoped>
.topic-page {
  display: flex;
  min-height: 100vh;
  background-color: #f8f9fa;
  overflow: hidden; /* 防止整个页面滚动 */
}

.main-content {
  flex: 1;
  height: calc(100vh - 80px); /* 减去导航栏高度 */
  overflow: hidden; /* 隐藏主内容区域的滚动 */
  position: relative; /* 为侧边栏定位提供参考 */
}
.content-wrapper {
  display: flex;
  min-height: 100%;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
  position: relative;
}

.subtopics-container {
  flex: 1;
  padding: 30px 40px;
  margin-right: 300px; /* Space for sidebar */
}

.topic-title {
  font-size: 28px;
  margin-bottom: 25px;
  color: #2c3e50;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  background-color: white;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.sort-control {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #555;
}

.sort-select {
  padding: 8px 12px;
  border-radius: 6px;
  border: 1px solid #ddd;
  background-color: #f8f9fa;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.sort-select:hover {
  border-color: #0066cc;
}

.subtopics-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
  overflow-y: auto; /* 只有这个区域可以滚动 */
  flex-grow: 1; /* 占据剩余空间 */
}

/* Sidebar styles */
.sidebar {
  position: fixed;
  right: 0;
  width: 300px;
  height: 100%;
  background-color: white;
  border-left: 1px solid #e0e0e0;
  box-shadow: -2px 0 8px rgba(0,0,0,0.03);
  display: flex;
  justify-content: center;
  align-items: center;
}

.sidebar-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.view-options {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.view-option {
  padding: 12px 20px;
  background-color: #f0f2f5;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
  text-align: center;
}

.view-option:hover {
  background-color: #e1e4e8;
}

.view-option.active {
  background-color: #0066cc;
  color: white;
  box-shadow: 0 2px 6px rgba(0,102,204,0.2);
}

/* Responsive styles */
@media (max-width: 1024px) {
  .subtopics-container {
    margin-right: 250px;
  }
  
  .sidebar {
    width: 250px;
    right: 0;
  }
}

@media (max-width: 768px) {
  .content-wrapper {
    flex-direction: column;
  }
  
  .subtopics-container {
    margin-right: 0;
    padding: 20px;
  }
  
  .sidebar {
    position: static;
    width: 100%;
    height: auto;
    border-left: none;
    border-top: 1px solid #e0e0e0;
    box-shadow: 0 -2px 8px rgba(0,0,0,0.03);
    padding: 20px;
  }
  
  .sidebar-content {
    padding: 20px;
  }
  
  .view-options {
    flex-direction: row;
  }
  
  .subtopics-list {
    max-height: none;
  }
}

@media (max-width: 480px) {
  .subtopics-container {
    padding: 15px;
  }
  
  .controls {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
  
  .subtopics-list {
    grid-template-columns: 1fr;
  }
  
  .view-options {
    flex-direction: column;
  }
}
</style>