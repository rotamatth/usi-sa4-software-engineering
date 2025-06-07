<template>
  <div class="topic-list-container">
    <div class="header-section">
      <h1>Study Topics</h1>
      <p class="subtitle">Choose a topic to start your learning journey</p>
      <div class="filter-controls">
        <div class="search-box">
          <input
            v-model="searchQuery"
            type="text"
            placeholder="Search topics..."
          />
          <i class="pi pi-search search-icon"></i>
        </div>
      </div>
    </div>
    
    <div v-if="loading" class="loading-message">
      <div class="loading-spinner"></div>
      <p>Loading Topics...</p>
    </div>
    
    <div v-else-if="error" class="error-message">
      <p>{{ error }}</p>
      <button @click="retryLoading" class="retry-button">Retry</button>
    </div>
    
    <div v-else class="topics-section">
      <div v-if="filteredTopics.length === 0" class="no-results">
        <i class="pi pi-search"></i>
        <p>No topics found.</p>
      </div>
      <template v-else>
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
          <div class="topic-group">
            <TopicCard 
              v-for="(topic, index) in displayedTopics" 
              :key="topic.id" 
              :topic="topic"
              @topic-action="handleTopicAction" 
            />
          </div>
        </div>
        <!-- Right arrow button -->
        <button 
          v-if="scrollPosition + cardsToShow < filteredTopics.length"
          class="arrow-button right-arrow" 
          @click="scrollRight"
          aria-label="Next topics"
        >
          <span class="arrow-icon">&#10095;</span>
        </button>
        <!-- Pagination dots -->
        <div class="pagination-dots">
          <span 
            v-for="(_, index) in Math.ceil(filteredTopics.length / cardsToShow)" 
            :key="index" 
            :class="['dot', {'active': Math.floor(scrollPosition / cardsToShow) === index}]"
            @click="goToPage(index)"
          >
          </span>
        </div>
      </template>
    </div>
  </div>
</template>

<script>
import { defineComponent, ref, computed, onMounted, onUnmounted, watch } from 'vue';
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
    const searchQuery = ref("");
    
    // Initialize topics store
    const topicsStore = useTopicsStore();
    const usersStore = useUsersStore();
    const { topics, loading, error } = storeToRefs(topicsStore);

    // Initialize router
    const router = useRouter();

    // Computed properties
    const cardsToShow = computed(() => {
      if (windowWidth.value < 768) return 1;
      if (windowWidth.value < 1200) return 2;
      return 3;
    });

    const filteredTopics = computed(() => {
      if (!searchQuery.value.trim()) return topics.value;
      const query = searchQuery.value.toLowerCase();
      return topics.value.filter(
        t =>
          t.name.toLowerCase().includes(query) ||
          (t.description && t.description.toLowerCase().includes(query))
      );
    });

    const displayedTopics = computed(() => {
      return filteredTopics.value.slice(
        scrollPosition.value,
        scrollPosition.value + cardsToShow.value
      );
    });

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

    const smoothScrollToPosition = () => {
      if (scrollContainer.value) {
        const containerWidth = scrollContainer.value.offsetWidth;
        const scrollAmount = containerWidth / cardsToShow.value * scrollPosition.value;
        
        scrollContainer.value.scrollTo({
          left: scrollAmount,
          behavior: 'smooth'
        });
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
              router.push(`/topics/${topicId}`);
            } else {
              console.error('Topic not found');
            }
            break;
        }
      } catch (err) {
        console.error('Error handling topic action:', err);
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

    // get the completion of the topics and assign images based on index
    const fetchTopicsCompletionStage = async (userId) => {
      try {
        if (!userId) return;
        
        // Apply indexed images to topics
        if (topics.value && topics.value.length > 0) {
          topics.value.forEach((topic, index) => {
            // Assign image based on index, use fallback if index out of range
            topic.imageUrl = index < topicImages.length ? topicImages[index] : fallbackImage;
            // Remove 'locked' property - no longer needed
            topic.locked = false;
          });
        }
        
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

    // Watch for search/filter changes and reset scrollPosition if needed
    watch([searchQuery, filteredTopics], ([newQuery, newFiltered], [oldQuery, oldFiltered]) => {
      if (scrollPosition.value >= newFiltered.length) {
        scrollPosition.value = 0;
      }
    });

    // Lifecycle hooks
    onMounted(async () => {
      window.addEventListener('resize', handleResize);
      await topicsStore.fetchTopics();
      
      // Apply indexed images to topics
      if (topics.value && topics.value.length > 0) {
        topics.value.forEach((topic, index) => {
          topic.imageUrl = index < topicImages.length ? topicImages[index] : fallbackImage;
          // Remove 'locked' property - no longer needed
          topic.locked = false;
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
      searchQuery,
      filteredTopics,
    };
  }
});
</script>

<style scoped>
.topic-list-container {
  padding: 50px 20px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  min-height: 100vh;
  width: 100%;
  max-width: 100vw;
  overflow-x: hidden;
  margin: 0 auto;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
}

.header-section {
  margin-bottom: 60px;
  text-align: center;
  width: 100%;
  max-width: 900px;
  padding: 0 20px;
  box-sizing: border-box;
}

.header-section h1 {
  font-size: 2.5rem;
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
  width: 100%;
  max-width: 1200px;
  padding: 0;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  position: relative;
}

.topics-container {
  width: 100%;
  overflow: hidden;
  position: relative;
}

.topic-group {
  display: flex;
  justify-content: center;
  gap: 40px;
  transition: transform 0.5s ease;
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
  width: 45px;
  height: 45px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  color: #2b2d42;
}

.arrow-button:hover {
  background-color: #f8f9fa;
  transform: translateY(-50%) scale(1.05);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.15);
}

.arrow-button:focus {
  outline: none;
  box-shadow: 0 0 0 3px rgba(67, 97, 238, 0.3);
}

.arrow-icon {
  font-size: 18px;
  font-weight: bold;
}

.left-arrow {
  left: 10px;
}

.right-arrow {
  right: 10px;
}

/* Improve pagination dots */
.pagination-dots {
  display: flex;
  justify-content: center;
  margin-top: 40px;
  gap: 10px;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background-color: #dee2e6;
  cursor: pointer;
  transition: transform 0.3s ease, background-color 0.3s ease;
}

.dot.active {
  background-color: #4361ee;
  transform: scale(1.2);
}

.dot:hover {
  background-color: #adb5bd;
  transform: scale(1.1);
}

/* Loading and error messages */
.loading-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px;
  margin: 60px auto;
  max-width: 600px;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 4px solid rgba(67, 97, 238, 0.1);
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
  text-align: center;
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
  box-shadow: 0 4px 10px rgba(230, 57, 70, 0.3);
}

/* Responsive design */
@media (max-width: 1280px) {
  .topic-group {
    gap: 30px;
  }
}

@media (max-width: 768px) {
  .topic-group {
    gap: 20px;
  }
  
  .header-section h1 {
    font-size: 2rem;
  }
  
  .subtitle {
    font-size: 1rem;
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
}

.filter-controls {
  margin: 20px 0 0 0;
  display: flex;
  gap: 10px;
  justify-content: center;
  align-items: center;
  flex-wrap: wrap;
}
.search-box {
  position: relative;
  margin-right: 10px;
}
.search-box input {
  padding: 8px 16px;
  padding-right: 40px;
  border: 1px solid #e0e0e0;
  border-radius: 20px;
  width: 250px;
  font-size: 14px;
  transition: all 0.3s ease;
}
.search-box input:focus {
  outline: none;
  border-color: #4a90e2;
  box-shadow: 0 0 0 2px rgba(74, 144, 226, 0.1);
}
.search-icon {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #6c757d;
  font-size: 14px;
}
.no-results {
  text-align: center;
  padding: 40px 0;
  color: #6c757d;
  animation: fadeIn 0.5s ease-out;
}
.no-results i {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}
</style>