<template>
  <div class="topic-card" :style="{ backgroundImage: `url(${topic.image})` }">
    <div class="content-overlay">
      <h3>{{ topic.title }}</h3>
      <p>{{ topic.description }}</p>

      <div v-if="topic.completion > 0" class="progress-container">
        <svg class="progress-circle" width="80" height="80" viewBox="0 0 100 100">
          <circle class="progress-circle-bg" cx="50" cy="50" r="45" stroke="white" stroke-width="10" fill="none" />
          <circle class="progress-circle-fg" cx="50" cy="50" r="45" stroke="blue" stroke-width="10" fill="none" :stroke-dasharray="circumference" :stroke-dashoffset="dashOffset" />
        </svg>
        <span class="progress-percentage">{{ topic.completion }}%</span>
      </div>

      <button
        v-if="topic.completion === 0"
        class="start-button"
        @click="goToTopic"
      >
        Start
      </button>
      <button
        v-else-if="topic.completion === 100"
        class="review-button"
        @click="goToTopic"
      >
        Review
      </button>
      <button v-else class="continue-button" @click="goToTopic">
        Continue
      </button>
    </div>
  </div>
</template>

<script>
import { defineComponent } from 'vue';
import { useRouter } from 'vue-router';

export default defineComponent({
  name: 'TopicCard',
  props: {
    topic: {
      type: Object,
      required: true,
    },
  },
  setup(props) {
    const router = useRouter();

    const goToTopic = () => {
      router.push(`/topics/${props.topic.id}`);
    };

    return {
      goToTopic,
    };
  },
  computed: {
    circumference() {
      return 2 * Math.PI * 45; // 圆的周长
    },
    dashOffset() {
      return this.circumference * (1 - this.topic.completion / 100); // 计算偏移量
    },
  },
});
</script>

<style scoped>
.topic-card {
  width: 300px;
  height: 400px;
  border-radius: 20px;
  overflow: hidden;
  background-size: cover;
  background-position: center;
  position: relative;
  display: flex;
  align-items: flex-end;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.2);
}

.content-overlay {
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 20px;
  width: 100%;
  text-align: center;
}

.progress-container {
  position: relative;
  width: 80px;
  height: 80px;
  margin: 10px auto;
}

.progress-circle {
  transform: rotate(-90deg); /* 将起始点设置为顶部 */
}

.progress-circle-bg {
  stroke: white;
}

.progress-circle-fg {
  stroke: blue;
  transition: stroke-dashoffset 0.3s ease;
}

.progress-percentage {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 14px;
}

button {
  width: 100%;
  padding: 10px;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 16px;
  color: white;
}

.review-button {
  background-color: #d89240;
}

.continue-button {
  background-color: #28a745;
}

.start-button {
  background-color: #dc3545;
}
</style>