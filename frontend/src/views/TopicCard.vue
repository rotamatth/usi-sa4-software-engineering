<template>
  <div class="topic-card" :style="{ backgroundImage: `url(${topic.image})` }">
    <div class="content-overlay">
      <h3>{{ topic.name }}</h3>
      <p>{{ topic.description }}</p>
      <button v-if="topic.locked" class="locked-button">
        <span class="lock-icon">🔒</span>
      </button>
      <button v-else-if="topic.completion === 100" class="review-button" @click="goToTopic">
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

button {
  width: 100%;
  padding: 10px;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 16px;
}

.review-button {
  background-color: #d89240;
  color: white;
}

.continue-button {
  background-color: #28a745;
  color: white;
}

.locked-button {
  background-color: transparent;
  border: none;
  font-size: 24px;
}

.lock-icon {
  color: red;
}
</style>
