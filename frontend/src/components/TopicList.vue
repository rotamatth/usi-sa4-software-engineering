<template>
  <div class="course-overview">
    <header>
      <NavigationBar />
      <div class="user-icon">
        <img src="user-avatar.png" alt="User Avatar" />
      </div>
    </header>
    <h1>{{ title }}</h1>
    <div class="topics-container" ref="scrollContainer">
      <button v-if="scrollPosition > 0" class="arrow-button left-arrow" @click="scrollLeft"><</button>
      <div class="black-line" :class="{ visible: scrollPosition > 0 }"></div>
      <TopicCard v-for="topic in displayedTopics" :key="topic.id" :topic="topic" />
      <button v-if="scrollPosition + 3 < topics.length" class="arrow-button right-arrow" @click="scrollRight">></button>
    </div>
  </div>
</template>

<script>
import { defineComponent, ref, computed } from 'vue';
import TopicCard from '../components/TopicCard.vue';
import NavigationBar from '@/components/NavigationBar.vue';

export default defineComponent({
  name: 'SubtopicTasks',
  components: {
    TopicCard,
    NavigationBar,
  },
  props: {
    title: {
      type: String,
      required: true,
    },
  },
  data() {
    return {
      topics: [
        { id: 1, name: 'Task 1', description: 'Description for task 1', image: 'task1.jpg', completion: 100, locked: false },
        { id: 2, name: 'Task 2', description: 'Description for task 2', image: 'task2.jpg', completion: 50, locked: false },
        { id: 3, name: 'Task 3', description: 'Description for task 3', image: 'task3.jpg', completion: 0, locked: true },
        { id: 4, name: 'Task 4', description: 'Description for task 4', image: 'task4.jpg', completion: 100, locked: false },
        { id: 5, name: 'Task 5', description: 'Description for task 5', image: 'task5.jpg', completion: 50, locked: false },
        { id: 6, name: 'Task 6', description: 'Description for task 6', image: 'task6.jpg', completion: 0, locked: true },
        { id: 7, name: 'Task 7', description: 'Description for task 7', image: 'task7.jpg', completion: 100, locked: false },
      ],
      scrollPosition: 0,
    };
  },
  setup() {
    const scrollContainer = ref(null);
    return {
      scrollContainer,
    };
  },
  computed: {
    displayedTopics() {
      return this.topics.slice(this.scrollPosition, this.scrollPosition + 3);
    },
  },
  methods: {
    scrollRight() {
      if (this.scrollPosition + 3 < this.topics.length) {
        this.scrollPosition += 3;
        this.scrollContainer.value.scrollLeft += this.scrollContainer.value.offsetWidth;
      }
    },
    scrollLeft() {
      if (this.scrollPosition > 0) {
        this.scrollPosition -= 3;
        this.scrollContainer.value.scrollLeft -= this.scrollContainer.value.offsetWidth;
      }
    },
  },
});
</script>

<style scoped>
.course-overview {
  padding: 20px;
  background-color: #f9f9f9;
  text-align: center;
}

header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 20px;
  background: white;
  border-bottom: 1px solid #ddd;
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
}

.arrow-button {
  background-color: transparent;
  border: none;
  font-size: 24px;
  cursor: pointer;
  z-index: 1; /* 确保箭头按钮在黑线之上 */
}

.left-arrow {
  position: absolute;
  left: 0;
}

.right-arrow {
  position: absolute;
  right: 0;
}

.black-line {
  position: absolute;
  top: 50%;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: black;
  transform: translateY(-50%);
  z-index: 0; 
  visibility: hidden; 
}

.black-line.visible {
  visibility: visible;
}
</style>