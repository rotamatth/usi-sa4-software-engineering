<template>
  <div class="topic-list-container">
    <h1>Topics</h1>
    <div v-if="loading">Loading topics...</div>
    <div v-else-if="error">Error loading topics: {{ error }}</div>
    <div v-else class="topics-container" ref="scrollContainer">
      <button v-if="scrollPosition > 0" class="arrow-button left-arrow" @click="scrollLeft"><</button>
      <div class="black-line" :class="{ visible: scrollPosition > 0 }"></div>
      <TopicCard v-for="topic in displayedTopics" :key="topic.id" :topic="topic" />
      <button 
        v-if="scrollPosition + cardsToShow < topics.length" 
        class="arrow-button right-arrow" 
        @click="scrollRight">></button>
    </div>
  </div>
</template>

<script>
import { defineComponent, ref, computed, onMounted, onUnmounted } from 'vue';
import TopicCard from '../components/TopicCard.vue';
// import axios from 'axios'; // 导入 axios

export default defineComponent({
  name: 'TopicList',
  components: {
    TopicCard,
  },
  data() {
    return {
      topics: [],
      scrollPosition: 0,
      loading: true,
      error: null,
      windowWidth: window.innerWidth, // 新增：跟踪窗口宽度
    };
  },
  setup() {
    const scrollContainer = ref(null);
    return {
      scrollContainer,
    };
  },
  computed: {
    // 修改：根据窗口宽度决定显示的卡片数量
    cardsToShow() {
      return this.windowWidth < 768 ? 1 : 3;
    },
    displayedTopics() {
      return this.topics.slice(this.scrollPosition, this.scrollPosition + this.cardsToShow);
    },
  },
  methods: {
    scrollRight() {
      if (this.scrollPosition + this.cardsToShow < this.topics.length) { // 修改：使用cardsToShow
        this.scrollPosition += this.cardsToShow;
        this.scrollContainer.value.scrollLeft += this.scrollContainer.value.offsetWidth;
      }
    },
    scrollLeft() {
      if (this.scrollPosition > 0) {
        this.scrollPosition -= this.cardsToShow; // 修改：使用cardsToShow
        this.scrollContainer.value.scrollLeft -= this.scrollContainer.value.offsetWidth;
      }
    },
    // 新增：处理窗口大小变化
    handleResize() {
      this.windowWidth = window.innerWidth;
    },
    async fetchTopics() {
      this.loading = true;
      this.error = null;
      try {
        const response = await axios.get('/api/topics'); // 替换为你的后端 API 端点
        this.topics = response.data.map(topic => ({
          id: topic.id,
          name: topic.name,
          description: 'Description not provided', // 假设后端不提供描述
          image: 'default.jpg', // 假设后端不提供图片
          completion: 0, // 假设后端不提供完成度
          locked: false, // 假设后端不提供锁定状态
        }));
      } catch (err) {
        this.error = err.message;
      } finally {
        this.loading = false;
      }
    },
    // local testing data
    loadLocalTopics() {
      this.loading = false;
      this.topics = [
        { id: '1', name: 'Task 1', description: 'Description for task 1', image: 'task1.jpg', completion: 100, locked: false },
        { id: '2', name: 'Task 2', description: 'Description for task 2', image: 'task2.jpg', completion: 50, locked: false },
        { id: '3', name: 'Task 3', description: 'Description for task 3', image: 'task3.jpg', completion: 0, locked: true },
        { id: '4', name: 'Task 4', description: 'Description for task 4', image: 'task4.jpg', completion: 100, locked: false },
        { id: '5', name: 'Task 5', description: 'Description for task 5', image: 'task5.jpg', completion: 50, locked: false },
        { id: '6', name: 'Task 6', description: 'Description for task 6', image: 'task6.jpg', completion: 0, locked: true },
        { id: '7', name: 'Task 7', description: 'Description for task 7', image: 'task7.jpg', completion: 100, locked: false },
      ];
    }
  },
  mounted() {
    // this.fetchTopics(); // enable this when backend is ready
    this.loadLocalTopics(); // use local data for testing
    window.addEventListener('resize', this.handleResize); // 新增：添加窗口大小变化监听
  },
  // 新增：组件卸载时移除事件监听
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize);
  },
});
</script>

<style scoped>
.topic-list-container {
  padding: 20px;
  background-color: #f9f9f9;
  text-align: center; /* 将标题居中 */
  position: relative;
}

.topic-list-container h1 {
  margin-bottom: 20px; /* 为标题添加一些底部间距 */
}

nav ul {
  display: flex;
  list-style: none;
  gap: 20px;
  padding: 0;
  margin: 0;
}

nav a {
  text-decoration: none;
  color: black;
  font-weight: bold;
}

nav .active {
  text-decoration: underline;
}

.user-icon {
  /* Replace text characters with images */
}

.user-icon img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
}

.topics-container {
  display: flex;
  overflow-x: auto;
  scroll-behavior: smooth;
  gap: 20px;
  margin-top: 20px;
  position: relative; /* 添加 position: relative; 以便黑线定位 */
  justify-content: center;
  z-index: 0;
  align-items: center; /* 新增：垂直居中 */
  padding: 0 40px; /* 新增：为箭头留出空间 */
}

.arrow-button {
  background-color: transparent;
  border: none;
  font-size: 24px;
  cursor: pointer;
  z-index: 1; /* 确保箭头按钮在黑线之上 */
  top: 50%; /* 将顶部定位到50% */
  transform: translateY(-50%); /* 向上移动自身高度的50%以实现垂直居中 */
}

.left-arrow {
  position: absolute;
  left: 0;
}

.right-arrow {
  position: absolute;
  right: 0;
}

/* .black-line {
  position: absolute;
  top: 50%;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: black;
  transform: translateY(-50%);
  z-index: 1; 
  visibility: hidden; 
} */

.black-line.visible {
  visibility: visible;
}

/* 新增：响应式样式 */
@media (max-width: 767px) {
  .topics-container {
    padding: 0 30px; /* 在小屏幕上减少内边距 */
  }
  
  .arrow-button {
    font-size: 20px; /* 在小屏幕上减小箭头大小 */
  }
}

.black-line.visible {
  visibility: visible;
}
</style>