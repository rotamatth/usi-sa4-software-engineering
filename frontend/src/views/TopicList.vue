<template>
  <div class="course-overview">
    <header>
      <nav>
        <ul>
          <li><a href="#">Home</a></li>
          <li><a href="#" class="active">Courses</a></li>
          <li><a href="#">Favourites</a></li>
          <li><a href="#">Quizzes</a></li>
        </ul>
      </nav>
      <div class="user-icon">
        <img src="user-avatar.png" alt="User Avatar" />
      </div>
    </header>
    <h1>Software Engineering Skills</h1>
    <div class="topics-container">
      <TopicCard v-for="topic in topics" :key="topic.id" :topic="topic" />
      <button class="arrow-button">></button>
    </div>
  </div>
</template>

<script>
import { defineComponent } from 'vue';
import TopicCard from './TopicCard.vue';

export default defineComponent({
  name: 'CourseOverview',
  components: {
    TopicCard,
  },
  data() {
    return {
      topics: [
        { id: 1, name: 'Programming Fundamentals', description: 'Intro to Java, React and TypeScript', image: 'programming.jpg', completion: 100, locked: false },
        { id: 2, name: 'Web Basics', description: 'Sockets, web server, Postman', image: 'web-basics.jpg', completion: 50, locked: false },
        { id: 3, name: 'DDD Approach', description: 'Domain-driven-design basics', image: 'ddd.jpg', completion: 0, locked: true },
      ],
    };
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
  justify-content: center;
  align-items: center;
  gap: 20px;
  margin-top: 20px;
}

.arrow-button {
  background-color: transparent;
  border: none;
  font-size: 24px;
  cursor: pointer;
  margin-left: 20px; /* 调整箭头按钮与卡片之间的间距 */
}
</style>