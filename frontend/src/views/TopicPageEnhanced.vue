<template>
  <div class="topic-list-container">
    <div class="header-section">
      <h1>Study Topic</h1>
      <p class="subtitle">Choose a topic to start your learning journey</p>
      
      <!-- Teacher controls -->
      <div v-if="isTeacher" class="teacher-controls">
        <button class="create-topic-btn" @click="createNewTopic">
          <i class="fas fa-plus"></i> Create New Topic
        </button>
        <button class="add-exercise-btn" @click="navigateToCreateExercise">
          <i class="fas fa-tasks"></i> Add New Exercise
        </button>
        <div class="view-toggle">
          <span>View as:</span>
          <select v-model="viewAs" class="view-selector">
            <option value="teacher">Teacher</option>
            <option value="student">Student</option>
          </select>
        </div>
      </div>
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
      <!-- Teacher stats summary if in teacher view -->
      <div v-if="isTeacher && viewAs === 'teacher'" class="teacher-stats">
        <div class="stat-card">
          <div class="stat-value">{{ topics.length }}</div>
          <div class="stat-label">Total Topics</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ activeStudents }}</div>
          <div class="stat-label">Active Students</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ averageCompletion }}%</div>
          <div class="stat-label">Avg. Completion</div>
        </div>
      </div>
      
      <!-- Modified left arrow button, only shown when not on the first page -->
      <button 
        v-if="scrollPosition > 0"
        class="arrow-button left-arrow" 
        @click="scrollLeft">
        <span class="arrow-icon">&#10094;</span>
      </button>
      
      <div class="topics-container" ref="scrollContainer">
        <TopicCardEnhanced 
          v-for="topic in displayedTopics" 
          :key="topic.id" 
          :topic="topic" 
        />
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
    
    <!-- Teacher modal for creating/editing topics -->
    <div v-if="showTopicModal" class="topic-modal">
      <div class="modal-content">
        <h2>{{ editingTopic ? 'Edit Topic' : 'Create New Topic' }}</h2>
        <form @submit.prevent="saveTopic">
          <div class="form-group">
            <label for="topicName">Topic Name</label>
            <input type="text" id="topicName" v-model="topicForm.name" required>
          </div>
          <div class="form-group">
            <label for="topicDescription">Description</label>
            <textarea id="topicDescription" v-model="topicForm.description" required></textarea>
          </div>
          <div class="form-group">
            <label for="topicImage">Image URL</label>
            <input type="text" id="topicImage" v-model="topicForm.image">
          </div>
          <div class="form-group">
            <label>
              <input type="checkbox" v-model="topicForm.locked">
              Locked
            </label>
          </div>
          <div class="modal-actions">
            <button type="button" class="cancel-btn" @click="closeModal">Cancel</button>
            <button type="submit" class="save-btn">Save</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import { defineComponent, ref, computed, onMounted, onUnmounted, provide } from 'vue';
import TopicCardEnhanced from '../components/TopicCardEnhanced.vue';
import { useRouter } from 'vue-router';

export default defineComponent({
  name: 'TopicListEnhanced',
  components: {
    TopicCardEnhanced,
  },
  setup() {
    const scrollContainer = ref(null);
    const windowWidth = ref(window.innerWidth);
    const router = useRouter();
    
    // User role - in a real app, this would come from authentication
    const userRole = ref('teacher'); // Default to teacher for demo
    provide('userRole', userRole);
    
    const viewAs = ref('teacher');
    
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
      handleResize,
      userRole,
      viewAs,
      router
    };
  },
  data() {
    return {
      topics: [],
      scrollPosition: 0,
      loading: true,
      error: null,
      windowWidth: window.innerWidth,
      showTopicModal: false,
      editingTopic: null,
      topicForm: {
        name: '',
        description: '',
        image: '',
        locked: false,
        completion: 0
      },
      // Mock data for teacher stats
      activeStudents: 42,
    };
  },
  computed: {
    isTeacher() {
      return this.userRole === 'teacher';
    },
    cardsToShow() {
      return this.windowWidth < 768 ? 1 : 3;
    },
    displayedTopics() {
      return this.topics.slice(this.scrollPosition, this.scrollPosition + this.cardsToShow);
    },
    averageCompletion() {
      if (this.topics.length === 0) return 0;
      const total = this.topics.reduce((sum, topic) => sum + topic.completion, 0);
      return Math.round(total / this.topics.length);
    }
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
    navigateToCreateExercise() {
      this.router.push('/exercises/new');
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
          locked: false,
          enrolledStudents: 28,
          averageScore: 92
        },
        { 
          id: '2', 
          name: 'Vue Framework', 
          description: 'Master the Vue.js framework to create interactive single-page applications', 
          image: 'vue.jpg', 
          completion: 50, 
          locked: false,
          enrolledStudents: 24,
          averageScore: 85
        },
        { 
          id: '3', 
          name: 'Backend Development', 
          description: 'Learn Node.js and Express to build powerful web servers', 
          image: 'backend.jpg', 
          completion: 0, 
          locked: true,
          enrolledStudents: 18,
          averageScore: 78
        },
        { 
          id: '4', 
          name: 'Database', 
          description: 'Master SQL and NoSQL databases to effectively manage application data', 
          image: 'database.jpg', 
          completion: 100, 
          locked: false,
          enrolledStudents: 22,
          averageScore: 88
        },
        { 
          id: '5', 
          name: 'Mobile Development', 
          description: 'Create mobile-friendly applications using responsive design and mobile frameworks', 
          image: 'mobile.jpg', 
          completion: 50, 
          locked: false,
          enrolledStudents: 15,
          averageScore: 82
        },
        { 
          id: '6', 
          name: 'Cloud Deployment', 
          description: 'Learn how to deploy applications to cloud services to ensure high availability', 
          image: 'cloud.jpg', 
          completion: 0, 
          locked: true,
          enrolledStudents: 12,
          averageScore: 75
        },
        { 
          id: '7', 
          name: 'Project Practice', 
          description: 'Apply all your knowledge to complete a full web application project', 
          image: 'project.jpg', 
          completion: 100, 
          locked: false,
          enrolledStudents: 20,
          averageScore: 90
        },
      ];
    },
    goToPage(pageIndex) {
      this.scrollPosition = pageIndex * this.cardsToShow;
      if (this.scrollContainer.value) {
        this.scrollContainer.value.scrollLeft = this.scrollPosition * (this.scrollContainer.value.offsetWidth / this.cardsToShow);
      }
    },
    createNewTopic() {
      this.editingTopic = null;
      this.topicForm = {
        name: '',
        description: '',
        image: '',
        locked: false,
        completion: 0
      };
      this.showTopicModal = true;
    },
    editTopic(topic) {
      this.editingTopic = topic;
      this.topicForm = { ...topic };
      this.showTopicModal = true;
    },
    closeModal() {
      this.showTopicModal = false;
    },
    saveTopic() {
      if (this.editingTopic) {
        // Update existing topic
        const index = this.topics.findIndex(t => t.id === this.editingTopic.id);
        if (index !== -1) {
          this.topics[index] = { 
            ...this.topics[index], 
            ...this.topicForm 
          };
        }
      } else {
        // Create new topic
        const newTopic = {
          ...this.topicForm,
          id: Date.now().toString(),
          completion: 0,
          enrolledStudents: 0,
          averageScore: 0
        };
        this.topics.push(newTopic);
      }
      this.closeModal();
    },
    manageTopics() {
      this.router.push('/topics/manage');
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

/* Teacher controls */
.teacher-controls {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 15px;
  margin-top: 30px;
  flex-wrap: wrap;
}

.create-topic-btn, .manage-topics-btn, .add-exercise-btn {
  background-color: #4361ee;
  color: white;
  border: none;
  padding: 12px 20px;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.create-topic-btn:hover, .manage-topics-btn:hover, .add-exercise-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.15);
}

.create-topic-btn {
  background-color: #4cc9f0;
}

.manage-topics-btn {
  background-color: #8338ec;
}

.add-exercise-btn {
  background-color: #7dcfb6;
}

.view-toggle {
  display: flex;
  align-items: center;
  gap: 10px;
  background-color: white;
  padding: 8px 15px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.view-toggle span {
  color: #6c757d;
  font-weight: 500;
}

.view-selector {
  border: 1px solid #dee2e6;
  border-radius: 4px;
  padding: 6px 10px;
  background-color: #f8f9fa;
  cursor: pointer;
  font-size: 14px;
  color: #495057;
}

/* Teacher stats */
.teacher-stats {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 40px;
  flex-wrap: wrap;
}

.stat-card {
  background-color: white;
  border-radius: 12px;
  padding: 20px;
  min-width: 150px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.stat-value {
  font-size: 2.5rem;
  font-weight: 700;
  color: #4361ee;
  margin-bottom: 5px;
}

.stat-label {
  color: #6c757d;
  font-size: 0.9rem;
  font-weight: 500;
}

.topics-section {
  flex-grow: 1;
  padding: 20px 0;
  padding: 20px 0;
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

/* Style card */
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

/* Style arrow buttons */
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

/* Add disabled state style */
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

/* Style pagination dots */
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

/* Style loading and error messages */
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

/* Topic modal styles */
.topic-modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 100;
  backdrop-filter: blur(5px);
}

.modal-content {
  background-color: white;
  border-radius: 12px;
  padding: 30px;
  width: 90%;
  max-width: 600px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  animation: modal-appear 0.3s ease-out;
}

@keyframes modal-appear {
  from {
    opacity: 0;
    transform: translateY(-30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.modal-content h2 {
  color: #2b2d42;
  margin-bottom: 25px;
  font-size: 1.8rem;
  text-align: left;
}

.form-group {
  margin-bottom: 20px;
  text-align: left;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #495057;
}

.form-group input[type="text"],
.form-group textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ced4da;
  border-radius: 6px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.form-group input[type="text"]:focus,
.form-group textarea:focus {
  border-color: #4361ee;
  outline: none;
  box-shadow: 0 0 0 3px rgba(67, 97, 238, 0.2);
}

.form-group textarea {
  min-height: 120px;
  resize: vertical;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 30px;
}

.cancel-btn, .save-btn {
  padding: 12px 24px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.cancel-btn {
  background-color: #e9ecef;
  color: #495057;
  border: none;
}

.cancel-btn:hover {
  background-color: #dee2e6;
}

.save-btn {
  background-color: #4361ee;
  color: white;
  border: none;
}

.save-btn:hover {
  background-color: #3a0ca3;
  transform: translateY(-2px);
}

/* Teacher analytics dashboard */
.analytics-dashboard {
  background-color: white;
  border-radius: 12px;
  padding: 25px;
  margin-bottom: 40px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.dashboard-title {
  font-size: 1.5rem;
  color: #2b2d42;
  font-weight: 600;
  text-align: left;
}

.dashboard-filters {
  display: flex;
  gap: 15px;
}

.filter-select {
  padding: 8px 12px;
  border: 1px solid #dee2e6;
  border-radius: 6px;
  background-color: #f8f9fa;
}

.analytics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.analytics-card {
  background-color: #f8f9fa;
  border-radius: 10px;
  padding: 20px;
  text-align: left;
}

.analytics-card-title {
  font-size: 0.9rem;
  color: #6c757d;
  margin-bottom: 10px;
}

.analytics-card-value {
  font-size: 2rem;
  font-weight: 700;
  color: #2b2d42;
}

.analytics-chart {
  height: 300px;
  margin-top: 20px;
  background-color: #f8f9fa;
  border-radius: 10px;
  padding: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-placeholder {
  color: #6c757d;
  font-style: italic;
}

/* Responsive adjustments */
@media (max-width: 768px) {
  .teacher-controls {
    flex-direction: column;
    align-items: stretch;
  }
  
  .analytics-grid {
    grid-template-columns: 1fr;
  }
  
  .stat-card {
    width: 100%;
  }
}
</style>