<template>
  <div class="topic-list-page">
    <div class="topic-list-container">
      <div class="header-section">
        <h1>Software Engineering Topics</h1>
      </div>

      <div v-if="loading" class="status-message loading-message">
        <div class="loading-spinner"></div>
        <p>Loading Available Topics...</p>
      </div>

      <div v-else-if="error" class="status-message error-message">
        <p class="error-icon">⚠️</p>
        <p>Oops! Something went wrong while fetching topics.</p>
        <p class="error-detail">{{ error }}</p>
        <button @click="retryLoading" class="retry-button">Try Again</button>
      </div>

      <div v-else class="topics-carousel-section">
        <div class="carousel-wrapper">
          <!-- Left arrow button -->
          <button
            v-if="scrollPosition > 0"
            class="arrow-button left-arrow"
            @click="scrollLeft"
            aria-label="Previous Topics">
            <span class="arrow-icon">❮</span>
          </button>

          <div class="topics-container" ref="scrollContainer">
             <!-- We display all topics for layout, but control visibility/position via JS scroll -->
            <TopicCard
              v-for="topic in topics"
              :key="topic.id"
              :topic="topic"
              @topic-action="handleTopicAction"
              class="topic-card-item"
            />
          </div>

          <!-- Right arrow button -->
          <button
            v-if="scrollPosition + cardsToShow < topics.length"
            class="arrow-button right-arrow"
            @click="scrollRight"
            aria-label="Next Topics">
            <span class="arrow-icon">❯</span>
          </button>
        </div>

        <!-- Pagination dots -->
        <div class="pagination-dots">
          <span
            v-for="(_, index) in Math.ceil(topics.length / cardsToShow)"
            :key="index"
            :class="['dot', {'active': Math.floor(scrollPosition / cardsToShow) === index}]"
            @click="goToPage(index)"
            :aria-label="`Go to page ${index + 1}`">
          </span>
        </div>
      </div>

    </div>
  </div>
</template>

<script>
import { defineComponent, ref, computed, onMounted, onUnmounted } from 'vue';
import { storeToRefs } from 'pinia';
import { useTopicsStore } from '../stores/topics';
import TopicCard from '../components/TopicCard.vue';

export default defineComponent({
  name: 'TopicList',
  components: {
    TopicCard,
  },
  setup() {
    const scrollContainer = ref(null);
    const windowWidth = ref(window.innerWidth);
    const scrollPosition = ref(0); // Index of the first visible card

    // Initialize topics store
    const topicsStore = useTopicsStore();
    const { topics, loading, error } = storeToRefs(topicsStore);

    // --- Computed properties ---
    const cardsToShow = computed(() => {
      if (windowWidth.value < 768) return 1;
      if (windowWidth.value < 1024) return 2; // Added breakpoint
      return 3; // Default for larger screens
    });

    // NOTE: displayedTopics computed property is removed.
    // We now render all topics in the template for simpler CSS/layout,
    // and rely on the scrollContainer's scrollLeft controlled by JS
    // to show the correct items. The logic in scrollLeft/Right/goToPage handles this.

    // --- Methods ---
    const handleResize = () => {
      const oldCardsToShow = cardsToShow.value;
      windowWidth.value = window.innerWidth;
      const newCardsToShow = cardsToShow.value;

      if (oldCardsToShow !== newCardsToShow && scrollContainer.value) {
         const currentFirstVisibleCardIndex = scrollPosition.value;
         const maxScrollPosition = Math.max(0, topics.value.length - newCardsToShow);
         scrollPosition.value = Math.min(currentFirstVisibleCardIndex, maxScrollPosition);
         scrollToCurrentPage();
      }
    };

    const scrollToCurrentPage = () => {
       if (scrollContainer.value) {
        const cardWidth = scrollContainer.value.scrollWidth / topics.value.length;
        const targetScrollLeft = scrollPosition.value * cardWidth;
        scrollContainer.value.scrollTo({
          left: targetScrollLeft,
          behavior: 'smooth'
        });
      }
    }

    const scrollRight = () => {
      const maxScrollPosition = topics.value.length - cardsToShow.value;
      if (scrollPosition.value < maxScrollPosition) {
        // Move by 'cardsToShow' amount, but don't exceed max
        scrollPosition.value = Math.min(scrollPosition.value + cardsToShow.value, maxScrollPosition);
        scrollToCurrentPage();
      }
    };

    const scrollLeft = () => {
      if (scrollPosition.value > 0) {
         // Move by 'cardsToShow' amount, but don't go below 0
        scrollPosition.value = Math.max(0, scrollPosition.value - cardsToShow.value);
        scrollToCurrentPage();
      }
    };

     const goToPage = (pageIndex) => {
        const newScrollPosition = pageIndex * cardsToShow.value;
        const maxScrollPosition = Math.max(0, topics.value.length - cardsToShow.value);
        scrollPosition.value = Math.min(newScrollPosition, maxScrollPosition);
        scrollToCurrentPage();
    };

    const retryLoading = async () => {
      await topicsStore.fetchTopics();
    };

    const handleTopicAction = async (action, topicId) => {
      // console.log(`Action: ${action}, Topic ID: ${topicId}`); // For debugging
      try {
        switch (action) {
          case 'start':
          case 'continue':
          case 'review':
            // Potentially navigate or trigger further actions
            // Example: router.push(`/topics/${topicId}`)
            console.log(`Initiating action '${action}' for topic ${topicId}`);
            // If you need detailed topic data *before* navigating, fetch it:
            // await topicsStore.fetchTopicById(topicId);
            break;
        }
      } catch (err) {
        console.error('Error handling topic action:', err);
        // Optionally update UI to show an error
      }
    };

    // --- Lifecycle hooks ---
    onMounted(async () => {
      window.addEventListener('resize', handleResize);
      await topicsStore.fetchTopics();
      // Ensure initial scroll position is set correctly after topics load
      // This might require waiting for the next tick if topics load async
      // and affect scrollContainer dimensions.
      // nextTick(() => {
      //   handleResize(); // Call resize to set initial cardsToShow and scroll
      // });
       handleResize(); // Call initially as well
    });

    onUnmounted(() => {
      window.removeEventListener('resize', handleResize);
    });

    // Watch for topics changes to potentially reset scroll
    // watch(topics, (newTopics) => {
    //   if (newTopics && newTopics.length > 0) {
    //     scrollPosition.value = 0;
    //     nextTick(scrollToCurrentPage);
    //   }
    // }, { immediate: true }); // Use immediate carefully

    return {
      scrollContainer,
      topics,
      loading,
      error,
      scrollPosition, // Still needed for pagination/arrow logic
      cardsToShow,    // Still needed for pagination/arrow logic
      // displayedTopics, // Removed
      scrollRight,
      scrollLeft,
      goToPage,
      retryLoading,
      handleTopicAction
    };
  }
});
</script>

<style scoped>
/* Base page styling */
.topic-list-page {
  width: 100%;
  min-height: 100vh;
  background-color: #f7f8fc; /* Lighter, cleaner background */
  background-image: linear-gradient(135deg, #f7f8fc 0%, #e8ebf5 100%);
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
  display: flex; /* Center content vertically */
  justify-content: center;
  align-items: center;
  padding: 40px 20px; /* Responsive padding */
  box-sizing: border-box;
}

/* Main content container */
.topic-list-container {
  width: 100%;
  max-width: 1300px; /* Max width for content */
  margin: 0 auto;
  text-align: center;
  display: flex;
  flex-direction: column;
  gap: 50px; /* Space between header and carousel/status */
}

/* Header Section */
.header-section {
  margin-bottom: 10px; /* Reduced margin, gap handles spacing */
  margin-top: -9%;
}

.header-section h1 {
  font-size: clamp(2.2rem, 5vw, 3rem); /* Responsive font size */
  color: #1e2a3b; /* Darker, less harsh blue/black */
  font-weight: 700;
  margin-bottom: 15px;
  position: relative;
  display: inline-block;
  letter-spacing: -0.5px; /* Slightly tighter spacing */
}

/* Enhanced underline effect */
.header-section h1::after {
  content: '';
  position: absolute;
  bottom: -8px; /* Closer to text */
  left: 50%;
  transform: translateX(-50%);
  width: 70px; /* Slightly smaller */
  height: 5px; /* Thicker */
  background: linear-gradient(90deg, #5e7bff, #7a52f0); /* Updated gradient */
  border-radius: 3px; /* Rounded ends */
  box-shadow: 0 2px 8px rgba(94, 123, 255, 0.4); /* Subtle glow */
}

/* Status Messages (Loading/Error) */
.status-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px 20px;
  margin: 40px auto;
  max-width: 500px;
  border-radius: 12px;
  min-height: 300px; /* Ensure it takes up some space */
}

.loading-message {
  color: #3a5078;
}

.loading-spinner {
  width: 55px;
  height: 55px;
  border: 6px solid rgba(94, 123, 255, 0.15);
  border-radius: 50%;
  border-top-color: #5e7bff;
  animation: spin 0.8s linear infinite;
  margin-bottom: 25px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-message p {
  font-size: 1.1rem;
  font-weight: 500;
}

.error-message {
  background-color: rgba(255, 99, 97, 0.08);
  color: #d6334b; /* Slightly deeper red */
  border: 1px solid rgba(255, 99, 97, 0.2);
}

.error-icon {
  font-size: 2.5rem;
  margin-bottom: 15px;
}

.error-message p {
  margin-bottom: 8px;
  font-size: 1.1rem;
  font-weight: 500;
}
.error-detail {
  font-size: 0.95rem;
  color: #a04050; /* Darker red for details */
  margin-top: 10px;
  font-style: italic;
}

.retry-button {
  background: linear-gradient(90deg, #ff6361, #e63946);
  color: white;
  border: none;
  padding: 12px 28px;
  border-radius: 25px; /* Pill shape */
  margin-top: 25px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
  letter-spacing: 0.3px;
  box-shadow: 0 4px 12px rgba(230, 57, 70, 0.3);
}

.retry-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(230, 57, 70, 0.4);
}
.retry-button:active {
  transform: translateY(-1px);
  box-shadow: 0 3px 10px rgba(230, 57, 70, 0.35);
}


/* Topics Carousel Section */
.topics-carousel-section {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.carousel-wrapper {
  position: relative;
  width: 100%;
  max-width: 1150px; /* Adjust based on card width and spacing */
  margin: 0 auto; /* Center the carousel wrapper */
  padding: 0 60px; /* Space for arrows inside the wrapper */
  box-sizing: border-box;
}

.topics-container {
  display: flex;
  gap: 30px; /* Space between cards */
  padding: 20px 0; 
  width: 100%;
  overflow-x: auto; /* Use auto for native scroll feel */
  scroll-behavior: smooth;
  flex-wrap: nowrap;
  align-items: stretch; /* Ensure cards are same height if content varies */
}
.topics-container::-webkit-scrollbar {
  display: none; /* Chrome, Safari, Opera */
}


/* Styling applied via :deep to child TopicCard component */
:deep(.topic-card-item) {
  flex: 0 0 auto; /* Prevent flex shrinking/growing */
  width: calc((100% - 60px) / 3); /* Default: 3 cards visible, adjust gap */
  min-width: 280px; /* Minimum card width */
  /* max-width: 350px; */ /* Max card width can be useful */
  transition: transform 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275),
              box-shadow 0.4s ease;
  border-radius: 18px; 
  overflow: hidden;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(0, 0, 0, 0.05); /* Subtle border */
  margin-bottom: 10px; 
}

:deep(.topic-card-item:hover) {
  transform: translateY(-12px); /* Refined hover effect */
  box-shadow: 0 18px 40px rgba(0, 0, 0, 0.12);
}

/* Responsive Card Widths */
@media (max-width: 1023px) {
  :deep(.topic-card-item) {
    width: calc((100% - 30px) / 2); /* 2 cards visible */
  }
  .carousel-wrapper {
     max-width: 750px; /* Adjust for 2 cards */
  }
}

@media (max-width: 767px) {
   :deep(.topic-card-item) {
    width: calc(100% / 1); /* 1 card visible */
    min-width: 260px;
  }
   .carousel-wrapper {
     max-width: 380px; /* Adjust for 1 card */
     padding: 0 45px; /* Less padding for arrows */
  }
}


/* Arrow Buttons */
.arrow-button {
  background-color: #ffffff;
  border: 1px solid #e0e4e8; /* Subtle border */
  color: #3a5078;
  cursor: pointer;
  z-index: 10;
  position: absolute;
  top: 50%;
  transform: translateY(-50%); /* Center vertically */
  width: 48px;  /* Slightly smaller */
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.arrow-button:hover {
  background-color: #f8f9fa;
  transform: translateY(-50%) scale(1.1); /* Enhance hover */
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
  border-color: #d8dde0;
}
.arrow-button:active {
   transform: translateY(-50%) scale(1.05);
   box-shadow: 0 3px 10px rgba(0, 0, 0, 0.1);
}

.arrow-icon {
  font-size: 20px;
  font-weight: bold;
}

.left-arrow {
  left: 0px; /* Position relative to carousel-wrapper padding */
}

.right-arrow {
  right: 0px; /* Position relative to carousel-wrapper padding */
}


/* Pagination Dots */
.pagination-dots {
  display: flex;
  justify-content: center;
  margin-top: 35px; /* Increased spacing */
  gap: 14px; /* Increased spacing */
}

.dot {
  width: 11px; /* Slightly smaller base */
  height: 11px;
  border-radius: 50%;
  background-color: #ced4da; /* Lighter inactive */
  cursor: pointer;
  transition: all 0.4s ease; /* Smoother transition */
}

.dot.active {
  background-color: #6c87ff; /* Match button/underline color */
  transform: scale(1.3); /* More pronounced active state */
  box-shadow: 0 0 8px rgba(108, 135, 255, 0.5);
}

.dot:hover:not(.active) {
  background-color: #adb5bd;
  transform: scale(1.1);
}


/* Media Queries for finer adjustments */
@media (max-width: 767px) {
  .topic-list-page {
    padding: 30px 15px;
  }
  .header-section h1 {
    margin-bottom: 10px;
  }
  .subtitle {
    margin-top: 15px;
  }
  .arrow-button {
    width: 42px;
    height: 42px;
  }
  .arrow-icon {
    font-size: 18px;
  }
  .left-arrow { left: -5px; } /* Adjust arrow pos */
  .right-arrow { right: -5px; }
  .pagination-dots { margin-top: 30px; }
}

</style>