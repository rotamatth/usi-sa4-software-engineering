<template>
  <div class="topic-page">
    <NavigationBar class="navigation-bar" />

    <main class="main-content">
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
            :type="subtopic.type"
            :category="subtopic.category"
          />
        </div>

        <div class="view-options">
          <button class="view-option active">All exercises</button>
          <button class="view-option">All materials</button>
        </div>
      </div>

      <div class="progress-indicator">
        <div class="progress-circle">
          <svg width="60" height="60" viewBox="0 0 100 100">
            <circle cx="50" cy="50" r="45" stroke="#e0e0e0" stroke-width="5" fill="none" />
            <circle
              cx="50"
              cy="50"
              r="45"
              stroke="#0066cc"
              stroke-width="5"
              fill="none"
              :stroke-dasharray="circumference"
              :stroke-dashoffset="dashOffset"
              transform="rotate(-90 50 50)"
            />
          </svg>
          <span class="progress-text">{{ progress }}%</span>
        </div>
        <div class="recent-topics">
          <p>Recent Topics:</p>
          <p v-for="topic in recentTopics" :key="topic.id">{{ topic.title }}</p>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import NavigationBar from '@/components/NavigationBar.vue';
import Subtopic from './Subtopic.vue';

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
        // 添加更多 subtopics 以测试滚动条
        { id: 4, title: 'Subtopic 4', type: 'Type 4', category: 'Category 4' },
        { id: 5, title: 'Subtopic 5', type: 'Type 5', category: 'Category 5' },
        { id: 6, title: 'Subtopic 6', type: 'Type 6', category: 'Category 6' },
        { id: 7, title: 'Subtopic 7', type: 'Type 7', category: 'Category 7' },
        { id: 8, title: 'Subtopic 8', type: 'Type 8', category: 'Category 8' },
      ],
      recentTopics: [
        { id: 1, title: 'Topic A' },
        { id: 2, title: 'Topic B' },
        { id: 3, title: 'Topic C' },
      ],
    };
  },
  computed: {
    progress() {
      return 74;
    },
    circumference() {
      return 2 * Math.PI * 45;
    },
    dashOffset() {
      return this.circumference * (1 - this.progress / 100);
    },
  },
};
</script>

<style scoped>
.topic-page {
  display: flex;
  height: 100vh;
}

.navigation-bar {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 100;
}

.main-content {
  display: flex;
  flex: 1;
  padding-top: 60px; /* 调整 padding 以适应 NavigationBar 的高度 */
}

.subtopics-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.subtopics-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  margin-bottom: 30px;
}

.progress-indicator {
  width: 300px; /* 调整进度指示器宽度 */
  background-color: #f0f0f0;
  padding: 20px;
  border-radius: 8px;
  margin: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.progress-circle {
  position: relative;
  width: 60px;
  height: 60px;
  margin-bottom: 10px;
}

.progress-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-weight: bold;
}

.recent-topics {
  text-align: center;
}

.recent-topics p {
  margin: 5px 0;
}

.topic-title {
  font-size: 24px;
  margin-bottom: 20px;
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