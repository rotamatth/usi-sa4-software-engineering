<template>
  <div class="topic-list-container">
    <h1>Topics</h1>
    <div v-if="loading">Loading topics...</div>
    <div v-else-if="error">Error loading topics: {{ error }}</div>
    <div v-else>
      <button 
        v-if="scrollPosition > 0" 
        class="arrow-button left-arrow" 
        @click="scrollLeft">
        <
      </button>
      
      <div class="topics-container" ref="scrollContainer">
        <TopicCard v-for="topic in displayedTopics" :key="topic.id" :topic="topic" />
      </div>
      
      <button 
        v-if="scrollPosition + cardsToShow < topics.length" 
        class="arrow-button right-arrow" 
        @click="scrollRight">
        >
      </button>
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
  data() {
    return {
      topics: [],
      scrollPosition: 0,
      loading: true,
      error: null,
      windowWidth: window.innerWidth,
    };
  },
  setup() {
    const scrollContainer = ref(null);
    return {
      scrollContainer,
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
  padding: 30px;
  background-color: #f8f9fa;
  text-align: center;
  position: relative;
  min-height: 100vh;
  max-width: 1200px;
  margin: 0 auto;
  padding-left: 70px;
  padding-right: 70px;
}

.topic-list-container h1 {
  margin-bottom: 30px;
  font-size: 2.5rem;
  color: #2b2d42;
  font-weight: 700;
  text-shadow: 1px 1px 3px rgba(0, 0, 0, 0.1);
}

.topics-container {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin: 30px auto;
  padding: 20px 0;
  width: 100%;
}

.arrow-button {
  background-color: rgba(255, 255, 255, 0.8);
  border: none;
  font-size: 28px;
  cursor: pointer;
  z-index: 10;
  position: fixed;
  top: 50%;
  transform: translateY(-50%);
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  color: #2b2d42;
}

.arrow-button:hover {
  background-color: white;
  transform: translateY(-50%) scale(1.1);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.left-arrow {
  left: 20px;
}

.right-arrow {
  right: 20px;
}

@media (max-width: 1024px) {
  .topic-list-container {
    padding-left: 60px;
    padding-right: 60px;
  }
}

@media (max-width: 767px) {
  .topic-list-container {
    padding-left: 50px;
    padding-right: 50px;
  }
  
  .topic-list-container h1 {
    font-size: 2rem;
    margin-bottom: 20px;
  }
  
  .topics-container {
    gap: 20px;
    padding: 10px 0;
  }
  
  .arrow-button {
    width: 40px;
    height: 40px;
    font-size: 20px;
  }

  .left-arrow {
    left: 10px;
  }
  
  .right-arrow {
    right: 10px;
  }
}

@media (max-width: 480px) {
  .topic-list-container {
    padding-left: 45px;
    padding-right: 45px;
  }
  
  .topics-container {
    gap: 15px;
  }
}
</style>