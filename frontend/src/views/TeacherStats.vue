
<template>
  <div class="container">
    <h1 class="page-title">Exercise Statistics</h1>

    <div class="layout">
      <!-- Left -->
      <div class="left-panel">
        <div class="card title-card">
          <h2 class="exercise-title">Exercise Name</h2>
        </div>

        <div class="card question-card">
          <div class="question-label">Q1</div>
          <div class="question-text">QUESTION TEXT</div>
          <div class="question-stats">📊 Question Stats</div>
        </div>
      </div>

      <!-- Right -->
      <div class="right-panel">
        <div class="card stats-card">
          <h3>General Statistics</h3>
          <div v-if="loading">Loading...</div>
          <div v-else-if="error" class="error">{{ error }}</div>
          <div v-else>
            <ul class="stat-list">
              <li><strong>Total Students:</strong> {{ stats?.totalStudent ?? 'N/A'}}</li>
              <li><strong>Correct Attempts:</strong> {{ stats?.correctAttempt?? 'N/A' }}</li>
              <li><strong>Students Attempted:</strong> {{ stats?.noStudentAttempted ?? 'N/A' }}</li>
              <li><strong>Average Grade:</strong> {{stats?.averageGrade.toFixed(2) ?? 0 }}%</li>
            </ul>
          </div>
        </div>

        <div class="card student-list-card">
          <h3>Students Who Passed</h3>
          <ul class="student-list">
            <li
              v-for="(name, index) in stats?.studentNames"
              :key="index"
            >
              <RouterLink
                :to="`/StudentAttempts/${exerciseId}/${stats.studentUids[index]}`"
              >
                {{ name }}
              </RouterLink>
            </li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { RouterLink, useRoute } from 'vue-router' // Changed from useRouter to useRoute
import { ref, computed, onMounted } from 'vue'
import { useExerciseStatsStore } from '@/stores/TeacherStats'

const statsStore = useExerciseStatsStore()

export default {
  name: 'TeacherStatsView',
  components: {
    RouterLink
  },
  setup() {
    const route = useRoute() // Changed from useRouter to useRoute
    console.log('1', route)
    const exerciseId = route.params.id // Now this will work correctly
    const stats = ref(null)
    
    const loading = computed(() => statsStore.loading)
    const error = computed(() => statsStore.error)
    
    onMounted(async () => {
      await statsStore.fetchExerciseStats(exerciseId)
      stats.value = statsStore.stats
    })
    
    const formatPercentage = (value) => {
      if (typeof value === 'number') {
        return `${(value * 100).toFixed(1)}%`
      }
      return '-'
    }
    
    return {
      exerciseId,
      stats,
      loading,
      error,
      formatPercentage
    }
  }
}
</script>

<style scoped>
.container {
  padding: 24px;
  font-family: 'Segoe UI', sans-serif;
  background-color: #f9f9f9;
}

.page-title {
  font-size: 28px;
  margin-bottom: 24px;
  color: #333;
  text-align: center; 
}

.layout {
  display: flex;
  gap: 20px;
}

.left-panel, .right-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.card {
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  border: 1px solid #e0e0e0;
}

.title-card .exercise-title {
  font-size: 22px;
  font-weight: bold;
  color: #2c3e50;
  text-align: center; 
}

.question-card .question-label {
  font-weight: bold;
  margin-bottom: 10px;
  font-size: 18px;
  text-align: center; 
}
.question-card .question-text {
  margin-bottom: 12px;
  font-size: 16px;
}
.question-card .question-stats {
  font-style: italic;
  color: #888;
  font-size: 14px;
}

.stats-card h3,
.student-list-card h3 {
  margin-bottom: 12px;
  font-size: 20px;
  color: #34495e;
  text-align: center; 
}

.stat-list {
  list-style: none;
  padding: 0;
  line-height: 1.8;
}

.student-list {
  list-style-type: none;
  padding: 0;
  line-height: 1.6;
}
.student-list li a {
  color: #3498db;
  text-decoration: none;
}
.student-list li a:hover {
  text-decoration: underline;
}

.error {
  color: red;
  font-weight: bold;
  text-align: center; 
}
</style>