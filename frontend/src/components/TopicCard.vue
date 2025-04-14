<template>
  <div class="topic-card" :class="{ 'locked': topic.locked }" :style="{ backgroundImage: `url(${topic.imageUrl})` }">
    <div class="image-overlay"></div>
    
    <!-- Lock overlay display -->
    <div v-if="topic.locked" class="lock-overlay">
      <div class="lock-icon">
        <i class="fas fa-lock"></i>
      </div>
      <p class="lock-text">Complete previous topics first</p>
    </div>
    
    <div class="content-overlay">
      <h3>{{ topic.name }}</h3>
      <p>{{ topic.description || `Learn about ${topic.name}` }}</p>

      <div class="progress-container" v-if="hasExercises">
        <svg class="progress-circle" width="80" height="80" viewBox="0 0 100 100">
          <circle class="progress-circle-bg" cx="50" cy="50" r="45" stroke="white" stroke-width="10" fill="none" />
          <circle class="progress-circle-fg" cx="50" cy="50" r="45" stroke="#4cc9f0" stroke-width="10" fill="none" :stroke-dasharray="circumference" :stroke-dashoffset="dashOffset" />
        </svg>
        <span class="progress-percentage">{{ topic.completion || 0 }}%</span>
        <div class="progress-detail">
          {{ completedExercises }}/{{ totalExercises }} exercises completed
        </div>
      </div>

      <button
        v-if="!topic.locked && !hasExercises"
        class="start-button"
        @click="navigateToSubtopicPage"
      >
        Start Learning
      </button>
      <button
        v-else-if="!topic.locked && topic.completion === 100"
        class="review-button"
        @click="navigateToSubtopicPage"
      >
        Review
      </button>
      <button 
        v-else-if="!topic.locked && hasExercises" 
        class="continue-button" 
        @click="navigateToSubtopicPage"
      >
        Continue Learning
      </button>
      <div v-else class="locked-message">
        Complete previous topics first
      </div>
    </div>
  </div>
</template>

<script>
import { defineComponent, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useTopicsStore } from '../stores/topics';

export default defineComponent({
  name: 'TopicCard',
  props: {
    topic: {
      type: Object,
      required: true,
      validator: (topic) => {
        return topic && topic.id && topic.name;
      }
    },
  },
  emits: ['topic-action'],
  setup(props, { emit }) {
    const router = useRouter();
    const topicsStore = useTopicsStore();

    // calculate the completion of the topic
    const hasExercises = computed(() => {
      // check if the topic has completion information or has exercises
      return props.topic.completion > 0 || 
             (props.topic.completionData && props.topic.completionData.total > 0) ||
             (props.topic.items && props.topic.items.length > 0);
    });

    const totalExercises = computed(() => {
      return props.topic.completionData ? props.topic.completionData.total : 0;
    });

    const completedExercises = computed(() => {
      return props.topic.completionData ? props.topic.completionData.pass : 0;
    });

    const circumference = computed(() => {
      return 2 * Math.PI * 45;
    });
    
    const dashOffset = computed(() => {
      return circumference.value * (1 - (props.topic.completion || 0) / 100);
    });

    // Direct navigation function - always navigate to subtopic page
    const navigateToSubtopicPage = () => {
      console.log(`Navigating to subtopic page for topic ID: ${props.topic.id}`);
      
      // First emit the action for any parent components that need this info
      const action = props.topic.completion === 100 ? 'review' : 
                    hasExercises.value ? 'continue' : 'start';
      emit('topic-action', action, props.topic.id);
      
      // Then navigate directly to the subtopic page
      router.push(`/topics/${props.topic.id}`);
    };

    return {
      navigateToSubtopicPage,
      hasExercises,
      totalExercises,
      completedExercises,
      circumference,
      dashOffset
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
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
  transition: all 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
  transform-origin: center bottom;
}

.topic-card:hover {
  transform: translateY(-8px) rotateZ(1.5deg) scale(1.02);
  box-shadow: 0 16px 32px rgba(0, 0, 0, 0.3);
  filter: brightness(1.05);
}

.topic-card.locked {
  filter: grayscale(0.7);
}

.topic-card.locked:hover {
  transform: translateY(-5px) scale(1.01);
  filter: grayscale(0.5) brightness(1.05);
}

.lock-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  z-index: 3;
}

.lock-icon {
  font-size: 3rem;
  color: white;
  margin-bottom: 15px;
  animation: pulse 2s infinite;
}

.lock-text {
  color: white;
  font-size: 1.2rem;
  text-align: center;
  max-width: 80%;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
}

@keyframes pulse {
  0% { transform: scale(1); opacity: 0.9; }
  50% { transform: scale(1.1); opacity: 1; }
  100% { transform: scale(1); opacity: 0.9; }
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(to bottom, rgba(0, 0, 0, 0.1), rgba(0, 0, 0, 0.4));
  z-index: 1;
}

.content-overlay {
  background: linear-gradient(to top, rgba(0, 0, 0, 0.9), rgba(0, 0, 0, 0.5), rgba(0, 0, 0, 0));
  color: white;
  padding: 25px;
  width: 100%;
  text-align: center;
  backdrop-filter: blur(3px);
  position: relative;
  z-index: 2;
}

.content-overlay h3 {
  font-size: 1.5rem;
  margin-bottom: 15px;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
}

.content-overlay p {
  margin-bottom: 20px;
  line-height: 1.5;
  opacity: 0.9;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

.progress-container {
  position: relative;
  width: 80px;
  height: 80px;
  margin: 15px auto;
  display: flex;
  align-items: center;
  justify-content: center;
}

.progress-circle-bg {
  opacity: 0.4;
}

.progress-circle-fg {
  stroke-linecap: round;
  transition: stroke-dashoffset 0.5s ease-out;
  filter: drop-shadow(0 0 6px rgba(76, 201, 240, 0.8));
}

.progress-percentage {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 16px;
  font-weight: bold;
  color: white;
  z-index: 2;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

button {
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  color: white;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.2);
}

button:hover {
  filter: brightness(1.1);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
}

.review-button {
  background-color: #f8961e;
}

.review-button:hover {
  background-color: #f3722c;
}

.continue-button {
  background-color: #43aa8b;
}

.continue-button:hover {
  background-color: #4d908e;
}

.start-button {
  background-color: #4361ee;
}

.start-button:hover {
  background-color: #3a0ca3;
}

.locked-message {
  background-color: rgba(255, 255, 255, 0.15);
  padding: 12px;
  border-radius: 8px;
  font-size: 0.9rem;
  color: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(5px);
}

.progress-detail {
  position: absolute;
  top: 105%;
  left: 50%;
  transform: translateX(-50%);
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  white-space: nowrap;
}
</style>