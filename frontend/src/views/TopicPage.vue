<template>
  <div class="topic-list-container">
    <div class="header-section">
      <h1>Study Topic</h1>
      <p class="subtitle">Choose a topic to start your learning journey</p>
    </div>
    
    <div v-if="loading" class="loading-message">
      <div class="loading-spinner"></div>
      <p>Loading Topic...</p>
    </div>
    
    <div v-else-if="error" class="error-message">
      <p>Error loading topics: {{ error }}</p>
      <button @click="loadLocalTopics" class="retry-button">Retry</button>
    </div>
    
    <div v-else class="topics-section">
      <!-- Modified left arrow button, only shown when not on the first page -->
      <button 
        v-if="scrollPosition > 0"
        class="arrow-button left-arrow" 
        @click="scrollLeft">
        <span class="arrow-icon">&#10094;</span>
      </button>
      
      <div class="topics-container" ref="scrollContainer">
        <TopicCard v-for="topic in displayedTopics" :key="topic.id" :topic="topic" />
      </div>
      
      <!-- Modified right arrow button, only shown when not on the last page -->
      <button 
        v-if="scrollPosition + cardsToShow < topics.length"
        class="arrow-button right-arrow" 
        @click="scrollRight">
        <span class="arrow-icon">&#10095;</span>
      </button>
      
      <div class="pagination-dots">
        <span 
          v-for="(_, index) in Math.ceil(topics.length / cardsToShow)" 
          :key="index" 
          :class="['dot', {'active': Math.floor(scrollPosition / cardsToShow) === index}]"
          @click="goToPage(index)">
        </span>
      </div>
    </div>
  </div>
</template>

<script>
import { defineComponent, ref, computed, onMounted, onUnmounted } from 'vue';
import TopicCard from '../components/TopicCard.vue';

export default defineComponent({
  name: 'TopicList',
  components: {
    TopicCard,
  },
  setup() {
    const scrollContainer = ref(null);
    const windowWidth = ref(window.innerWidth);

    const handleResize = () => {
      windowWidth.value = window.innerWidth;
    };

    onMounted(() => {
      window.addEventListener('resize', handleResize);
    });

    onUnmounted(() => {
      window.removeEventListener('resize', handleResize);
    });

    return {
      scrollContainer,
      windowWidth,
      handleResize
    };
  },
  data() {
    return {
      topics: [],
      scrollPosition: 0,
      loading: true,
      error: null,
      windowWidth: window.innerWidth,
    };
  },
  computed: {
    cardsToShow() {
      return this.windowWidth < 768 ? 1 : 3;
    },
    displayedTopics() {
      return this.topics.slice(this.scrollPosition, this.scrollPosition + this.cardsToShow);
    },
  },
  methods: {
    scrollRight() {
      if (this.scrollPosition + this.cardsToShow < this.topics.length) {
        this.scrollPosition += this.cardsToShow;
        this.scrollContainer.value.scrollLeft += this.scrollContainer.value.offsetWidth;
      }
    },
    scrollLeft() {
      if (this.scrollPosition > 0) {
        this.scrollPosition -= this.cardsToShow;
        this.scrollContainer.value.scrollLeft -= this.scrollContainer.value.offsetWidth;
      }
    },
    handleResize() {
      this.windowWidth = window.innerWidth;
    },
    loadLocalTopics() {
      this.loading = false;
      this.topics = [
        { 
          id: '1', 
          name: 'Frontend Basics', 
          description: 'Learn the basics of HTML, CSS and JavaScript to build the fundamental structure of websites', 
          image: 'frontend.jpg', 
          completion: 100, 
          locked: false 
        },
        { 
          id: '2', 
          name: 'Vue Framework', 
          description: 'Master the Vue.js framework to create interactive single-page applications', 
          image: 'vue.jpg', 
          completion: 50, 
          locked: false 
        },
        { 
          id: '3', 
          name: 'Backend Development', 
          description: 'Learn Node.js and Express to build powerful web servers', 
          image: 'backend.jpg', 
          completion: 0, 
          locked: true 
        },
        { 
          id: '4', 
          name: 'Database', 
          description: 'Master SQL and NoSQL databases to effectively manage application data', 
          image: 'database.jpg', 
          completion: 100, 
          locked: false 
        },
        { 
          id: '5', 
          name: 'Mobile Development', 
          description: 'Create mobile-friendly applications using responsive design and mobile frameworks', 
          image: 'mobile.jpg', 
          completion: 50, 
          locked: false 
        },
        { 
          id: '6', 
          name: 'Cloud Deployment', 
          description: 'Learn how to deploy applications to cloud services to ensure high availability', 
          image: 'cloud.jpg', 
          completion: 0, 
          locked: true 
        },
        { 
          id: '7', 
          name: 'Project Practice', 
          description: 'Apply all your knowledge to complete a full web application project', 
          image: 'project.jpg', 
          completion: 100, 
          locked: false 
        },
      ];
    },
    goToPage(pageIndex) {
      this.scrollPosition = pageIndex * this.cardsToShow;
      if (this.scrollContainer.value) {
        this.scrollContainer.value.scrollLeft = this.scrollPosition * (this.scrollContainer.value.offsetWidth / this.cardsToShow);
      }
    }
  },
  mounted() {
    this.loadLocalTopics();
    window.addEventListener('resize', this.handleResize);
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize);
  },
});
</script>

<style scoped>
.topic-list-container {
  padding: 50px 30px;
  background-color: #f8f9fa;
  background-image: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  text-align: center;
  position: relative;
  min-height: 100vh;
  width: 100%;
  margin: 0 auto;
  padding-left: 70px;
  padding-right: 70px;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.05);
  border-radius: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.header-section {
  margin-bottom: 60px;
  flex-shrink: 0;
  position: relative;
}

.header-section h1 {
  font-size: 2.8rem;
  color: #2b2d42;
  font-weight: 700;
  margin-bottom: 15px;
  position: relative;
  display: inline-block;
  letter-spacing: 1px;
}

.header-section h1::after {
  content: '';
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 80px;
  height: 4px;
  background: linear-gradient(90deg, #4361ee, #3a0ca3);
  border-radius: 4px;
}

.subtitle {
  font-size: 1.2rem;
  color: #6c757d;
  max-width: 600px;
  margin: 0 auto;
  margin-top: 20px;
  line-height: 1.6;
}

.topics-section {
  flex-grow: 1;
  padding: 20px 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
  margin-top: -40px;
}

.topics-container {
  display: flex;
  justify-content: center;
  gap: 40px;
  margin: 0 auto 50px;
  padding: 20px 0;
  width: 100%;
  overflow-x: hidden;
  scroll-behavior: smooth;
  flex-wrap: nowrap;
  align-items: flex-start;
}

/* 美化卡片样式 */
:deep(.topic-card) {
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  border-radius: 16px;
  overflow: hidden;
  min-width: 300px;
  max-width: 340px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  margin-top: -20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

:deep(.topic-card:hover) {
  transform: translateY(-15px) scale(1.02);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.2);
}

/* 美化箭头按钮 */
.arrow-button {
  background-color: rgba(255, 255, 255, 0.95);
  border: none;
  cursor: pointer;
  z-index: 10;
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
  transition: all 0.3s ease;
  color: #2b2d42;
}

/* 添加禁用状态样式 */
.arrow-button.disabled {
  opacity: 0.5;
  cursor: not-allowed;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.arrow-button.disabled:hover {
  background-color: rgba(255, 255, 255, 0.95);
  transform: translateY(-50%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.arrow-icon {
  font-size: 22px;
  font-weight: bold;
}

.arrow-button:hover {
  background-color: white;
  transform: translateY(-50%) scale(1.1);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.18);
}

.left-arrow {
  left: 25px;
}

.right-arrow {
  right: 25px;
}

/* 美化分页点 */
.pagination-dots {
  display: flex;
  justify-content: center;
  margin-top: 40px;
  gap: 12px;
}

.dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: #dee2e6;
  cursor: pointer;
  transition: all 0.3s ease;
}

.dot.active {
  background-color: #4361ee;
  transform: scale(1.3);
}

.dot:hover {
  background-color: #adb5bd;
}

/* 美化加载和错误信息 */
.loading-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px;
  margin: 30px auto;
  max-width: 600px;
}

.loading-spinner {
  width: 60px;
  height: 60px;
  border: 5px solid rgba(67, 97, 238, 0.1);
  border-radius: 50%;
  border-top-color: #4361ee;
  animation: spin 1s linear infinite;
  margin-bottom: 30px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.error-message {
  background-color: rgba(255, 99, 71, 0.1);
  color: #e63946;
  padding: 30px;
  border-radius: 12px;
  margin: 30px auto;
  max-width: 600px;
  border: 1px solid rgba(230, 57, 70, 0.2);
}

.retry-button {
  background-color: #e63946;
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 8px;
  margin-top: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.retry-button:hover {
  background-color: #d00000;
  transform: translateY(-2px);
}
</style>