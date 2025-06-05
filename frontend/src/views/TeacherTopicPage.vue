<template>
  <div class="topic-list-container">
    <div class="header-section">
      <h1>Teaching Topic Management</h1>
      <p class="subtitle">Manage learning topics and content</p>
      
      <button @click="showAddTopicModal = true" class="add-topic-button">
        <i class="pi pi-plus"></i> Add New Topic
      </button>
    </div>
    
    <div v-if="loading" class="loading-message">
      <div class="loading-spinner"></div>
      <p>Loading...</p>
    </div>
    
    <div v-else-if="error" class="error-message">
      <p>{{ error }}</p>
      <button @click="retryLoading" class="retry-button">Retry</button>
    </div>
    
    <div v-else class="topics-section">
      <!-- Left arrow button -->
      <button 
        v-if="scrollPosition > 0"
        class="arrow-button left-arrow" 
        @click="scrollLeft"
        aria-label="Previous topics"
      >
        <span class="arrow-icon">&#10094;</span>
      </button>
      
      <div class="topics-container" ref="scrollContainer">
        <TopicCard 
          v-for="topic in displayedTopics" 
          :key="topic.id" 
          :topic="topic"
          @topic-action="handleTopicAction" 
        />
      </div>
      
      <!-- Right arrow button -->
      <button 
        v-if="scrollPosition + cardsToShow < topics.length"
        class="arrow-button right-arrow" 
        @click="scrollRight"
        aria-label="Next topics"
      >
        <span class="arrow-icon">&#10095;</span>
      </button>
      
      <!-- Pagination dots -->
      <div class="pagination-dots">
        <span 
          v-for="(_, index) in Math.ceil(topics.length / cardsToShow)" 
          :key="index" 
          :class="['dot', {'active': Math.floor(scrollPosition / cardsToShow) === index}]"
          @click="goToPage(index)">
        </span>
      </div>
    </div>
    
    <!-- Add Topic Modal -->
    <div v-if="showAddTopicModal" class="modal-overlay">
      <div class="modal-content">
        <h2>Add New Topic</h2>
        <div class="form-group">
          <label for="topicName">Topic Name</label>
          <input
            type="text"
            id="topicName"
            v-model="newTopicName"
            placeholder="Enter topic name"
            @keyup.enter="addTopic"
          />
        </div>
        <div class="modal-actions">
          <button class="cancel-button" @click="showAddTopicModal = false">Cancel</button>
          <button
            class="confirm-button"
            @click="addTopic"
            :disabled="!newTopicName.trim()"
          >Create</button>
        </div>
      </div>
    </div>

    <!-- Success Toast -->
    <div v-if="showSuccessToast" class="toast-notification success-toast">
      <div class="toast-icon">
        <i class="pi pi-check-circle"></i>
      </div>
      <div class="toast-content">
        <div class="toast-title">Success!</div>
        <div class="toast-message">{{ successMessage }}</div>
      </div>
      <button class="toast-close" @click="closeSuccessToast">
        <i class="pi pi-times"></i>
      </button>
    </div>

    <!-- Error Toast -->
    <div v-if="showErrorToast" class="toast-notification error-toast">
      <div class="toast-icon">
        <i class="pi pi-exclamation-circle"></i>
      </div>
      <div class="toast-content">
        <div class="toast-title">Error!</div>
        <div class="toast-message">{{ errorMessage }}</div>
      </div>
      <button class="toast-close" @click="closeErrorToast">
        <i class="pi pi-times"></i>
      </button>
    </div>
  </div>
</template>

<script>
import { defineComponent, ref, computed, onMounted, onUnmounted } from 'vue';
import { storeToRefs } from 'pinia';
import { useTopicsStore } from '../stores/topics';
import { useUsersStore } from '../stores/users';
import TopicCard from '../components/TopicCard.vue';
import { useRouter } from 'vue-router';

export default defineComponent({
  name: 'TopicList',
  components: {
    TopicCard,
  },
  setup() {
    const scrollContainer = ref(null);
    const windowWidth = ref(window.innerWidth);
    const scrollPosition = ref(0);
    const currentUserId = ref(null);
    const showAddTopicModal = ref(false);
    const newTopicName = ref('');
    const showSuccessToast = ref(false);
    const showErrorToast = ref(false);
    const successMessage = ref('');
    const errorMessage = ref('');
    
    // Initialize topics store
    const topicsStore = useTopicsStore();
    const usersStore = useUsersStore();
    const { topics, loading, error } = storeToRefs(topicsStore);

    // Initialize router
    const router = useRouter();

    // Computed properties
    const cardsToShow = computed(() => {
      return windowWidth.value < 768 ? 1 : 3;
    });

    const displayedTopics = computed(() => {
      return topics.value.slice(
        scrollPosition.value,
        scrollPosition.value + cardsToShow.value
      );
    });

    // Methods
    const handleResize = () => {
      windowWidth.value = window.innerWidth;
      // Ensure the current scroll position is valid
      const maxScrollPosition = Math.max(0, topics.value.length - cardsToShow.value);
      scrollPosition.value = Math.min(scrollPosition.value, maxScrollPosition);
    };

    const scrollRight = () => {
      if (scrollPosition.value + cardsToShow.value < topics.value.length) {
        scrollPosition.value += cardsToShow.value;
        smoothScrollToPosition();
      }
    };

    const scrollLeft = () => {
      if (scrollPosition.value > 0) {
        scrollPosition.value -= cardsToShow.value;
        smoothScrollToPosition();
      }
    };

    const goToPage = (pageIndex) => {
      scrollPosition.value = pageIndex * cardsToShow.value;
      smoothScrollToPosition();
    };

    const retryLoading = async () => {
      await topicsStore.fetchTopics();
    };

    const handleTopicAction = async (action, topicId) => {
      try {
        switch (action) {
          case 'start':
          case 'continue':
          case 'review':
            const topic = await topicsStore.fetchTopicById(topicId);
            if (topic) {
              router.push(`/teacherTopics/${topicId}`);
            } else {
              console.error('Topic not found');
            }
            break;
        }
      } catch (err) {
        console.error('Error handling topic action:', err);
      }
    };

    // Toast notification functions
    const showSuccessNotification = (message) => {
      successMessage.value = message;
      showSuccessToast.value = true;
      setTimeout(() => {
        showSuccessToast.value = false;
        successMessage.value = '';
      }, 3000);
    };

    const showErrorNotification = (message) => {
      errorMessage.value = message;
      showErrorToast.value = true;
      setTimeout(() => {
        showErrorToast.value = false;
        errorMessage.value = '';
      }, 4000);
    };

    // Close toast functions
    const closeSuccessToast = () => {
      showSuccessToast.value = false;
      successMessage.value = '';
    };

    const closeErrorToast = () => {
      showErrorToast.value = false;
      errorMessage.value = '';
    };

    // Add topic function
    const addTopic = async () => {
      if (!newTopicName.value.trim()) return;

      try {
        const topicName = newTopicName.value.trim();
        await topicsStore.createTopic({ name: topicName });
        showAddTopicModal.value = false;
        newTopicName.value = '';

        // Show success toast
        showSuccessNotification(`Topic "${topicName}" created successfully!`);
      } catch (err) {
        console.error('Error creating topic:', err);
        // Show error toast
        showErrorNotification(`Failed to create topic: ${err.message || 'Unknown error'}`);
      }
    };

    // get user info
    const fetchUserInfo = async () => {
      try {
        const userData = await usersStore.checkLogin();
        if (userData && userData.length > 0) {
          currentUserId.value = userData[0].id;
          return userData[0].id;
        }
      } catch (error) {
        console.error('Error fetching user info:', error);
      }
      return null;
    };

    // get the completion of the topics
    const fetchTopicsCompletionStage = async (userId) => {
      try {
        if (!userId) return;
        
        const completionPromises = topics.value.map(async (topic) => {
          try {
            const completionData = await topicsStore.fetchTopicCompletionStage(topic.id, userId);
            if (completionData) {
              const passCount = completionData.pass || 0;
              const totalCount = completionData.total || 0;
              const completion = totalCount > 0 ? Math.round((passCount / totalCount) * 100) : 0;
              
              // update the completion of the topic
              topic.completion = completion;
              // save the original data, for display use
              topic.completionData = completionData;
              
              // Ensure image is assigned even if completion data is not available yet
              if (!topic.imageUrl) {
                const topicIndex = topics.value.findIndex(t => t.id === topic.id);
                topic.imageUrl = topicIndex !== -1 && topicIndex < topicImages.length ? topicImages[topicIndex] : fallbackImage;
              }
            }
          } catch (error) {
            console.error(`Error fetching completion for topic ${topic.id}:`, error);
          }
        });
        
        await Promise.all(completionPromises);
      } catch (error) {
        console.error('Error fetching topics completion:', error);
      }
    };

    // Array of high-quality images for topics (indexed)
    const topicImages = [
      'https://images.unsplash.com/photo-1587620962725-abab7fe55159?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80', // Coding
      'https://images.unsplash.com/photo-1498050108023-c5249f4df085?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80', // Coding workspace
      'https://images.unsplash.com/photo-1542831371-29b0f74f9713?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80', 
      'https://images.unsplash.com/photo-1579403124614-197f69d8187b?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80', 
      'https://images.unsplash.com/photo-1623479322729-28b25c16b011?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80', 
      'https://images.unsplash.com/photo-1607799279861-4dd421887fb3?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80', 
      'https://images.unsplash.com/photo-1593720219276-0b1eacd0aef4?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80', 
      'https://images.unsplash.com/photo-1603695762547-fba8b88ac8ad?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80', 
      'https://images.unsplash.com/photo-1591439657848-9f4b55b650d4?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80', 
      'https://images.unsplash.com/photo-1522071820081-009f0129c71c?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80' 
    ];

    // Fallback image in case the index is out of range
    const fallbackImage = 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80';

    // Smooth scrolling function
    const smoothScrollToPosition = () => {
      if (scrollContainer.value) {
        const containerWidth = scrollContainer.value.offsetWidth;
        // Calculate the target scroll position based on the number of cards to show and the current scroll position index
        // Divide by cardsToShow.value to get the width of one "page" or group of cards
        const scrollAmount = (containerWidth / cardsToShow.value) * scrollPosition.value;
        
        scrollContainer.value.scrollTo({
          left: scrollAmount,
          behavior: 'smooth'
        });
      }
    };

    // Lifecycle hooks
    onMounted(async () => {
      window.addEventListener('resize', handleResize);
      await topicsStore.fetchTopics();
      
      // Apply indexed images to topics
      if (topics.value && topics.value.length > 0) {
        topics.value.forEach((topic, index) => {
          topic.imageUrl = index < topicImages.length ? topicImages[index] : fallbackImage;
        });
      }
      
      const userId = await fetchUserInfo();
      if (userId) {
        await fetchTopicsCompletionStage(userId);
      }
    });

    onUnmounted(() => {
      window.removeEventListener('resize', handleResize);
    });

    return {
      scrollContainer,
      topics,
      loading,
      error,
      scrollPosition,
      cardsToShow,
      displayedTopics,
      scrollRight,
      scrollLeft,
      goToPage,
      retryLoading,
      handleTopicAction,
      currentUserId,
      showAddTopicModal,
      newTopicName,
      addTopic,
      topicImages,
      fallbackImage,
      showSuccessToast,
      showErrorToast,
      successMessage,
      errorMessage,
      closeSuccessToast,
      closeErrorToast
    };
  }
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
  max-width: 100vw; /* Ensure no horizontal overflow */
  box-sizing: border-box; /* Include padding in width */
}

.header-section {
  margin-bottom: 60px;
  flex-shrink: 0;
  position: relative;
  width: 100%; /* Ensure it takes full width */
  max-width: 900px; /* Optional: max width for content */
  margin-left: auto; /* Center the block */
  margin-right: auto; /* Center the block */
  padding: 0 20px; /* Add some padding on smaller screens */
  box-sizing: border-box; /* Include padding in width */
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

.add-topic-button {
  background-color: #4361ee;
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 8px;
  margin-top: 30px;
  cursor: pointer;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(67, 97, 238, 0.3);
}

.add-topic-button:hover {
  background-color: #3a0ca3;
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(67, 97, 238, 0.4);
}

.topics-section {
  flex-grow: 1;
  padding: 20px 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
  margin-top: -40px;
  width: 100%; /* Ensure it takes full width */
  max-width: 1200px; /* Optional: max width for content */
  margin-left: auto; /* Center the block */
  margin-right: auto; /* Center the block */
}

.topics-container {
  display: flex;
  justify-content: center;
  gap: 40px;
  margin: 0 auto 50px;
  padding: 20px 0;
  width: 100%;
  overflow-x: hidden;
  /* scroll-behavior: smooth; */ /* Managed by JS */
  flex-wrap: nowrap;
  align-items: flex-start;
}

/* 美化卡片样式 */
:deep(.topic-card) {
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  border-radius: 16px;
  overflow: hidden;
  min-width: 300px; /* Adjust min-width if needed */
  max-width: 340px; /* Adjust max-width if needed */
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  margin-top: -20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

:deep(.topic-card:hover) {
  transform: translateY(-15px) scale(1.02);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.2);
}

/* Improve the arrow buttons */
.arrow-button {
  background-color: white;
  border: none;
  cursor: pointer;
  z-index: 10;
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 45px; /* Smaller size */
  height: 45px; /* Smaller size */
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1); /* Softer shadow */
  transition: all 0.3s ease;
  color: #2b2d42;
}

.arrow-button:hover {
  background-color: #f8f9fa; /* Lighter hover background */
  transform: translateY(-50%) scale(1.05); /* Slightly less aggressive scale */
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.15); /* Slightly larger shadow on hover */
}

.arrow-button:focus {
  outline: none;
  box-shadow: 0 0 0 3px rgba(67, 97, 238, 0.3); /* Focus ring */
}

/* add the disabled state style */
.arrow-button.disabled {
  opacity: 0.5;
  cursor: not-allowed;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transform: translateY(-50%); /* Prevent scale on disabled */
  background-color: white; /* Prevent background change on disabled */
}

.arrow-icon {
  font-size: 18px; /* Smaller icon */
  font-weight: bold;
}

.left-arrow {
  left: 10px; /* Closer to the edge */
}

.right-arrow {
  right: 10px; /* Closer to the edge */
}

/* Improve pagination dots */
.pagination-dots {
  display: flex;
  justify-content: center;
  margin-top: 40px;
  gap: 10px; /* Smaller gap */
}

.dot {
  width: 10px; /* Smaller dots */
  height: 10px; /* Smaller dots */
  border-radius: 50%;
  background-color: #dee2e6;
  cursor: pointer;
  transition: transform 0.3s ease, background-color 0.3s ease;
}

.dot.active {
  background-color: #4361ee;
  transform: scale(1.2); /* Slightly smaller scale on active */
}

.dot:hover {
  background-color: #adb5bd;
  transform: scale(1.1); /* Slightly smaller scale on hover */
}

/* beautify the loading and error message */
.loading-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px;
  margin: 60px auto; /* Adjusted margin */
  max-width: 600px;
}

.loading-spinner {
  width: 50px; /* Smaller spinner */
  height: 50px; /* Smaller spinner */
  border: 4px solid rgba(67, 97, 238, 0.1); /* Thinner border */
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
  text-align: center; /* Center text */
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
  box-shadow: 0 4px 10px rgba(230, 57, 70, 0.3); /* Added shadow on hover */
}


/* Modal styles */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background-color: white;
  padding: 30px;
  border-radius: 16px;
  width: 90%;
  max-width: 500px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
}

.modal-content h2 {
  margin-top: 0;
  color: #2b2d42;
  margin-bottom: 20px;
}

.form-group {
  margin-bottom: 25px;
  text-align: left;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #495057;
}

.form-group input {
  width: 100%;
  padding: 12px 15px;
  border: 1px solid #ced4da;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s ease;
}

.form-group input:focus {
  outline: none;
  border-color: #4361ee;
  box-shadow: 0 0 0 3px rgba(67, 97, 238, 0.1);
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 30px;
}

.cancel-button {
  background-color: #e9ecef;
  color: #495057;
  border: none;
  padding: 10px 20px;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
}

.cancel-button:hover {
  background-color: #dee2e6;
}

.confirm-button {
  background-color: #4361ee;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
}

.confirm-button:hover:not(:disabled) {
  background-color: #3a0ca3;
}

.confirm-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Mobile responsiveness for modal */
@media (max-width: 768px) {
  .modal-content {
    width: 95%;
    padding: 20px;
    margin: 20px;
    max-width: none;
  }

  .modal-content h2 {
    font-size: 1.25rem;
    margin-bottom: 16px;
  }

  .form-group {
    margin-bottom: 20px;
  }

  .form-group input {
    padding: 14px 16px;
    font-size: 16px;
    border-radius: 10px;
  }

  .modal-actions {
    flex-direction: column;
    gap: 12px;
    margin-top: 24px;
  }

  .cancel-button,
  .confirm-button {
    width: 100%;
    padding: 14px 20px;
    font-size: 16px;
    border-radius: 10px;
  }
}

@media (max-width: 480px) {
  .modal-content {
    width: 95%;
    padding: 16px;
    margin: 15px;
  }

  .modal-content h2 {
    font-size: 1.125rem;
    margin-bottom: 14px;
  }

  .form-group {
    margin-bottom: 18px;
  }

  .form-group label {
    font-size: 15px;
    margin-bottom: 6px;
  }

  .form-group input {
    padding: 16px;
    font-size: 16px;
    border-radius: 12px;
  }

  .modal-actions {
    margin-top: 20px;
    gap: 10px;
  }

  .cancel-button,
  .confirm-button {
    padding: 16px 20px;
    font-size: 16px;
    border-radius: 12px;
  }
}

/* Responsive design */
@media (max-width: 1280px) {
  .topics-container {
    gap: 30px; /* Adjusted gap */
  }
}

@media (max-width: 768px) {
  .topics-container {
    gap: 20px; /* Adjusted gap */
  }
  
  .header-section h1 {
    font-size: 2rem;
  }
  
  .subtitle {
    font-size: 1rem;
  }
  
  .arrow-button {
    width: 40px; /* Slightly smaller on mobile */
    height: 40px; /* Slightly smaller on mobile */
  }
  
  .arrow-icon {
    font-size: 16px; /* Slightly smaller icon on mobile */
  }
}

@media (max-width: 480px) {
  .topic-list-container {
    padding: 30px 15px;
  }
  
  .header-section {
    margin-bottom: 40px;
  }
  
  .header-section h1 {
    font-size: 1.8rem;
  }

  .topics-container {
    padding: 10px 0; /* Reduced padding */
  }

  .arrow-button {
    width: 35px; /* Even smaller on small mobile */
    height: 35px; /* Even smaller on small mobile */
  }

  .arrow-icon {
    font-size: 14px; /* Even smaller icon on small mobile */
  }

  .left-arrow {
    left: 5px; /* Closer to edge */
  }

  .right-arrow {
    right: 5px; /* Closer to edge */
  }
}
/* Ensure TopicCard width responsiveness */
@media (max-width: 1280px) {
  :deep(.topic-card) {
    min-width: 280px;
    max-width: 320px;
  }
}

@media (max-width: 768px) {
  :deep(.topic-card) {
    min-width: 250px;
    max-width: none; /* Allow card to take up more width on smaller screens */
  }
}

@media (max-width: 480px) {
  :deep(.topic-card) {
    min-width: 220px;
  }
}


/* Toast Notifications */
.toast-notification {
  position: fixed;
  top: 20px;
  right: 20px;
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  border: 1px solid #e1e5e9;
  z-index: 1000;
  animation: slideInRight 0.3s ease-out;
  max-width: 400px;
  min-width: 320px;
  display: flex;
  align-items: flex-start;
  padding: 16px;
  gap: 12px;
}

.success-toast {
  border-left: 4px solid #10b981;
  animation: slideInRight 0.3s ease-out, fadeOutRight 0.3s ease-out 2.7s;
}

.error-toast {
  border-left: 4px solid #ef4444;
}

.toast-icon {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  margin-top: 2px;
}

.success-toast .toast-icon {
  background-color: #dcfce7;
  color: #16a34a;
}

.error-toast .toast-icon {
  background-color: #fef2f2;
  color: #dc2626;
}

.toast-content {
  flex: 1;
  min-width: 0;
}

.toast-title {
  font-weight: 600;
  font-size: 14px;
  color: #111827;
  margin-bottom: 4px;
  line-height: 1.2;
}

.toast-message {
  font-size: 13px;
  color: #6b7280;
  line-height: 1.4;
  word-wrap: break-word;
}

.toast-close {
  flex-shrink: 0;
  background: none;
  border: none;
  color: #9ca3af;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  font-size: 12px;
  line-height: 1;
  transition: all 0.2s ease;
  margin-top: -2px;
}

.toast-close:hover {
  background-color: #f3f4f6;
  color: #6b7280;
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(100%);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes fadeOutRight {
  from {
    opacity: 1;
    transform: translateX(0);
  }
  to {
    opacity: 0;
    transform: translateX(100%);
  }
}

/* Mobile responsiveness for toasts */
@media (max-width: 768px) {
  .toast-notification {
    top: 20px;
    left: 50%;
    right: auto;
    transform: translateX(-50%);
    max-width: 90%;
    min-width: 280px;
    width: auto;
    padding: 14px 16px;
    gap: 12px;
  }

  .toast-icon {
    width: 24px;
    height: 24px;
    font-size: 14px;
    margin-top: 1px;
  }

  .toast-title {
    font-size: 15px;
    margin-bottom: 4px;
  }

  .toast-message {
    font-size: 14px;
    line-height: 1.4;
  }

  .toast-close {
    padding: 6px;
    font-size: 12px;
    margin-top: -1px;
    min-width: 28px;
    min-height: 28px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .toast-notification {
    top: 15px;
    max-width: 95%;
    min-width: 260px;
    padding: 12px 14px;
  }

  .toast-icon {
    width: 22px;
    height: 22px;
    font-size: 13px;
  }

  .toast-title {
    font-size: 14px;
  }

  .toast-message {
    font-size: 13px;
  }

  .toast-close {
    min-width: 26px;
    min-height: 26px;
    padding: 5px;
    font-size: 11px;
  }
}
/* Add general styles for the input field */
input#topicName {
    width: 100%;
    box-sizing: border-box; 
}
</style>