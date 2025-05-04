<template>
  <div class="progress-card">
    <h2 class="title">Progress</h2>
    
    <!-- Circular progress indicator -->
    <div class="circle-progress-container">
      <svg class="circle-progress" width="120" height="120" viewBox="0 0 120 120">
        <circle
          class="circle-bg"
          cx="60"
          cy="60"
          r="54"
          stroke="#e6e6e6"
          stroke-width="8"
          fill="none"
        />
        <circle
          class="circle-progress-bar"
          cx="60"
          cy="60"
          r="54"
          :stroke="hasIncompleteItems ? '#ff3b30' : '#0b59d6'"
          stroke-width="8"
          fill="none"
          :stroke-dasharray="circumference"
          :stroke-dashoffset="dashOffset"
        />
      </svg>
      <div class="percentage">{{ progressData.totalProgress }}%</div>
    </div>
    
    <!-- Linear progress bars -->
    <div class="linear-progress-container">
      <div v-for="(item, index) in progressData.progressItems" :key="index" class="progress-item">
        <div class="progress-label">{{ item.name }}</div>
        <div class="progress-value">{{ item.progress }}%</div>
        <div class="linear-progress">
          <div 
            class="linear-progress-bar" 
            :style="{ width: item.progress + '%', backgroundColor: item.progress < 100 ? '#ff3b30' : item.color }"
          ></div>
        </div>
      </div>
    </div>
    
    <!-- Stars achieved -->
    <div class="stars-section">
      <div class="stars-label">Stars Achieved</div>
      <div class="stars-container">
        <span 
          v-for="n in progressData.totalStars" 
          :key="n" 
          class="star"
          :class="{ 'star-achieved': n <= progressData.achievedStars }"
        >★</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';

// -------------------- UNCOMMENT THESE IMPORTS WHEN STORE IS READY --------------------
// import { useStore } from 'vuex';
// const store = useStore();

// using Pinia:
// import { useProgressStore } from '../stores/progressStore';
// const progressStore = useProgressStore();
// ---------------------------------------------------------------------------------

// Default progress data (showing 0% progress)
const progressData = ref({
  totalProgress: 0,
  progressItems: [
    { name: 'Introduction', progress: 0, color: '#4CAF50' },
    { name: 'Java', progress: 0, color: '#4CAF50' },
    { name: 'React', progress: 0, color: '#FFEB3B' }
  ],
  achievedStars: 0,
  totalStars: 8
});

// 计算是否有未完成的项目
const hasIncompleteItems = computed(() => {
  return progressData.value.progressItems.some(item => item.progress < 100);
});

onMounted(() => {
  // -------------------- UNCOMMENT THIS SECTION WHEN STORE IS READY --------------------
  // Load data from Vuex store
  /*
  try {
    // For Vuex
    const storeData = store.state.user.progress; // Adjust path as needed
    
    // For Pinia
    // const storeData = progressStore.progressData;
    
    if (storeData) {
      progressData.value = {
        totalProgress: storeData.totalProgress || 0,
        progressItems: storeData.progressItems || progressData.value.progressItems,
        achievedStars: storeData.achievedStars || 0,
        totalStars: storeData.totalStars || 8
      };
    }
  */
  // ---------------------------------------------------------------------------------
  
  // FOR TESTING: sample data
  
  setTimeout(() => {
    progressData.value = {
      totalProgress: 74,
      progressItems: [
        { name: 'Introduction', progress: 100, color: '#4CAF50' },
        { name: 'Java', progress: 100, color: '#4CAF50' },
        { name: 'React', progress: 25, color: '#FFEB3B' }
      ],
      achievedStars: 5,
      totalStars: 8
    };
  }, 1000);
  
});

// Function to update progress data - can be called from parent component
// -------------------- UNCOMMENT THIS FUNCTION WHEN NEEDED --------------------
/*
const updateProgress = (newData) => {
  progressData.value = {
    ...progressData.value,
    ...newData
  };
};

// If you need to expose this function to parent components
defineExpose({
  updateProgress
});
*/
// ---------------------------------------------------------------------------------

// For the circle progress calculation
const circumference = computed(() => 2 * Math.PI * 54);
const dashOffset = computed(() => {
  return circumference.value * (1 - progressData.value.totalProgress / 100);
});
</script>

<style scoped>
.progress-card {
  background-color: #f5f5f5;
  border-radius: 12px;
  padding: 20px;
  width: 280px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  font-family: Arial, sans-serif;
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #000000;
}

.title {
  font-size: 24px;
  margin-top: 0;
  margin-bottom: 15px;
  text-align: center;
}

.circle-progress-container {
  position: relative;
  width: 120px;
  height: 120px;
  margin-bottom: 20px;
}

.circle-progress {
  transform: rotate(-90deg);
}

.percentage {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 28px;
  font-weight: bold;
}

.linear-progress-container {
  width: 100%;
  margin-bottom: 20px;
}

.progress-item {
  margin-bottom: 12px;
  width: 100%;
}

.progress-label {
  display: inline-block;
  font-size: 16px;
}

.progress-value {
  float: right;
  font-size: 16px;
}

.linear-progress {
  height: 8px;
  background-color: #e6e6e6;
  border-radius: 4px;
  overflow: hidden;
  margin-top: 5px;
}

.linear-progress-bar {
  height: 100%;
  border-radius: 4px;
  transition: width 0.3s ease;
}

.stars-section {
  width: 100%;
}

.stars-label {
  font-size: 16px;
  margin-bottom: 5px;
}

.stars-container {
  display: flex;
  flex-wrap: wrap;
  font-size: 24px;
}

.star {
  color: #e0e0e0;
  margin-right: 5px;
}

.star-achieved {
  color: #ffc400;
  animation: star-jump 1s ease-in-out alternate;
}

@keyframes star-jump {
  0% {
    transform: translateY(0);
  }
  100% {
    transform: translateY(-5px);
  }
}

</style>