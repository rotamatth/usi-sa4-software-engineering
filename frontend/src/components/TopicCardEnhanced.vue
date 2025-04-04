<template>
  <div class="topic-card" :class="{ 'locked': topic.locked }" :style="{ backgroundImage: `url(${getImageUrl})` }">
    <div class="image-overlay"></div>
    
    <!-- Teacher badge for teacher role -->
    <div v-if="isTeacher" class="teacher-badge">
      <i class="fas fa-chalkboard-teacher"></i>
    </div>
    
    <!-- Add lock overlay display -->
    <div v-if="topic.locked" class="lock-overlay">
      <div class="lock-icon">
        <i class="fas fa-lock"></i>
      </div>
      <p class="lock-text">Complete previous courses to unlock</p>
    </div>
    
    <div class="content-overlay">
      <h3>{{ topic.name || topic.title }}</h3>
      <p>{{ topic.description }}</p>

      <div v-if="topic.completion > 0" class="progress-container">
        <svg class="progress-circle" width="80" height="80" viewBox="0 0 100 100">
          <circle class="progress-circle-bg" cx="50" cy="50" r="45" stroke="white" stroke-width="10" fill="none" />
          <circle class="progress-circle-fg" cx="50" cy="50" r="45" stroke="#4cc9f0" stroke-width="10" fill="none" :stroke-dasharray="circumference" :stroke-dashoffset="dashOffset" />
        </svg>
        <span class="progress-percentage">{{ topic.completion }}%</span>
      </div>

      <!-- Teacher actions -->
      <div v-if="isTeacher" class="teacher-actions">
        <button class="edit-button" @click="editTopic">
          Edit
        </button>
        <button class="stats-button" @click="viewStats">
          Stats
        </button>
      </div>
      <!-- Student actions -->
      <div v-else>
        <button
          v-if="!topic.locked && topic.completion === 0"
          class="start-button"
          @click="goToTopic"
        >
          Start Learning
        </button>
        <button
          v-else-if="!topic.locked && topic.completion === 100"
          class="review-button"
          @click="goToTopic"
        >
          Review
        </button>
        <button 
          v-else-if="!topic.locked" 
          class="continue-button" 
          @click="goToTopic"
        >
          Continue Learning
        </button>
        <div v-else class="locked-message">
          Complete previous courses first
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { defineComponent, inject } from 'vue';
import { useRouter } from 'vue-router';

export default defineComponent({
  name: 'TopicCardEnhanced',
  props: {
    topic: {
      type: Object,
      required: true,
    },
  },
  setup(props) {
    const router = useRouter();
    // Inject user role from a global store or auth service
    // This is a placeholder - you'll need to implement actual role checking
    const userRole = inject('userRole', 'student');

    const goToTopic = () => {
      router.push(`/topics/${props.topic.id}`);
    };

    const editTopic = () => {
      router.push(`/topics/${props.topic.id}/edit`);
    };

    const viewStats = () => {
      router.push(`/topics/${props.topic.id}/stats`);
    };

    return {
      goToTopic,
      editTopic,
      viewStats,
      isTeacher: userRole === 'teacher'
    };
  },
  computed: {
    circumference() {
      return 2 * Math.PI * 45;
    },
    dashOffset() {
      return this.circumference * (1 - this.topic.completion / 100);
    },
    getImageUrl() {
      // Define online images for topics
      const onlineImages = {
        'Frontend Basics': 'https://images.unsplash.com/photo-1621839673705-6617adf9e890?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80',
        'Vue Framework': 'https://images.unsplash.com/photo-1607799279861-4dd421887fb3?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80',
        'Backend Development': 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80',
        'Database': 'https://images.unsplash.com/photo-1544383835-bda2bc66a55d?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80',
        'Mobile Development': 'https://images.unsplash.com/photo-1526498460520-4c246339dccb?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80',
        'Cloud Deployment': 'https://images.unsplash.com/photo-1603695762547-fba8b88ac8ad?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80',
        'Project Practice': 'https://images.unsplash.com/photo-1522071820081-009f0129c71c?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80',
        'default': 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80'
      };
      
      // Check if image path is a complete URL
      if (this.topic.image && this.topic.image.startsWith('http')) {
        return this.topic.image;
      }
      
      // If topic name matches predefined images, use corresponding image
      const topicName = this.topic.name || this.topic.title;
      if (topicName && onlineImages[topicName]) {
        return onlineImages[topicName];
      }
      
      // If there's an image name but not a complete URL, try loading from local resources
      if (this.topic.image) {
        try {
          // Try to load local image
          return `/src/assets/images/topics/${this.topic.image}`;
        } catch (error) {
          console.warn('Unable to load local image:', this.topic.image);
        }
      }
      
      // Use default image
      return onlineImages.default;
    }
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

/* Teacher badge */
.teacher-badge {
  position: absolute;
  top: 15px;
  right: 15px;
  background-color: #ff9f1c;
  color: white;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
  z-index: 10;
  animation: pulse-badge 2s infinite;
}

@keyframes pulse-badge {
  0% { transform: scale(1); }
  50% { transform: scale(1.1); }
  100% { transform: scale(1); }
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

/* Teacher actions */
.teacher-actions {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

button {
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

.teacher-actions button {
  flex: 1;
}

button:hover {
  filter: brightness(1.1);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
  transform: translateY(-2px);
}

.edit-button {
  background-color: #3a86ff;
}

.stats-button {
  background-color: #8338ec;
}

.review-button {
  background-color: #f8961e;
  width: 100%;
}

.continue-button {
  background-color: #43aa8b;
  width: 100%;
}

.start-button {
  background-color: #4361ee;
  width: 100%;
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
</style>