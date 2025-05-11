<template>
  <div class="container">
    <h1 class="page-title">Exercise Statistics</h1>

    <div class="layout">
      <!-- Left -->
      <div class="left-panel">
        <div class="card question-card">
          <div class="navigation-buttons">
            <button @click="prevQuestion" class="nav-button" :disabled="currentQuestionIndex === 0">
              <i class="pi pi-chevron-left"></i>
            </button>
            <div class="question-label">Q{{ currentQuestionIndex + 1 }}</div>
            <button @click="nextQuestion" class="nav-button" :disabled="currentQuestionIndex >= (exercise?.questions?.length - 1 || 0)">
              <i class="pi pi-chevron-right"></i>
            </button>
          </div>
          
          <div class="question-text" v-if="exercise && exercise.questions && exercise.questions.length > 0">
            {{ exercise.questions[currentQuestionIndex]?.text || 'No question text available' }}
          </div>
          <div class="question-text" v-else>Loading question...</div>
          
          <div class="question-stats" v-if="stats && questionStats && questionStats[currentQuestionIndex]">
            <div class="stat-item">
              <strong>Total Correct Answers:</strong> {{ questionStats[currentQuestionIndex].numberOfCorrectAnswersOfAllAttempts }}<strong> submissions</strong>
            </div>
            <div class="stat-item">
              <strong>Total Number of Answers:</strong> {{ questionStats[currentQuestionIndex].totalNumberOfAnswers }}
            </div>
            <div class="stat-item">
              <strong>Average Accuracy Rate:</strong> {{ (questionStats[currentQuestionIndex].averageCorrectAnswers).toFixed(1) }}%
            </div>
            <div class="stat-item">
              <strong>Number of Students with Correct Answers:</strong> {{ questionStats[currentQuestionIndex].howManyStudentsAnsweredThisCorrectly }}
            </div>
            <div class="stat-item">
              <strong>Student Success Rate:</strong> {{ (questionStats[currentQuestionIndex].averageSuccessRate).toFixed(1) }}%
            </div>
          </div>
          <div class="question-stats" v-else>
            No statistics available for this question
          </div>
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
              <li><strong>Total Students who passed:</strong> {{ stats?.totalStudent ?? 'N/A'}}</li>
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
        
        <div class="card student-attempts-card">
          <h3>All Student Attempts</h3>
          <div v-if="loadingAttempts" class="loading-attempts">
            Loading attempts data...
          </div>
          <div v-else-if="attemptsError" class="error">
            {{ attemptsError }}
          </div>
          <div v-else>
            <table class="attempts-table" v-if="studentsWithAttempts.length > 0">
              <thead>
                <tr>
                  <th>Student Name</th>
                  <th>Attempt Count</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="student in studentsWithAttempts" :key="student.id">
                  <td>{{ student.name }}</td>
                  <td>{{ student.attemptCount }}</td>
                  <td>
                    <RouterLink
                      :to="`/StudentAttempts/${exerciseId}/${student.id}`"
                      class="view-details-link"
                    >
                      Details
                    </RouterLink>
                  </td>
                </tr>
              </tbody>
            </table>
            <p v-else class="no-attempts">No attempts data available</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { RouterLink, useRoute } from 'vue-router'
import { ref, computed, onMounted } from 'vue'
import { useExerciseStatsStore } from '@/stores/TeacherStats'
import { useExerciseStore } from '@/stores/exercise'
import { useUsersStore } from '@/stores/users'

export default {
  name: 'TeacherStatsView',
  components: {
    RouterLink
  },
  setup() {
    const route = useRoute()
    const exerciseId = route.params.id
    const stats = ref(null)
    const questionStats = ref(null)
    const exercise = ref(null)
    const currentQuestionIndex = ref(0)
    
    const statsStore = useExerciseStatsStore()
    const exerciseStore = useExerciseStore()
    const usersStore = useUsersStore()
    
    const loading = computed(() => statsStore.loading)
    const error = computed(() => statsStore.error)
    
    // For student attempts data
    const loadingAttempts = ref(true)
    const attemptsError = ref(null)
    const allAttempts = ref([])
    const students = ref([])
    const studentsWithAttempts = ref([])
    
    const fetchExerciseDetails = async () => {
      try {
        exercise.value = await exerciseStore.fetchExercise(exerciseId)
        console.log('Exercise fetched:', exercise.value)
      } catch (err) {
        console.error('Error fetching exercise details:', err)
      }
    }
    
    const fetchAllAttempts = async () => {
      try {
        loadingAttempts.value = true;
        attemptsError.value = null;
        
        const response = await fetch('http://localhost:8080/attempts/stuattempts', {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
          },
          credentials: 'include'
        });
        
        if (!response.ok) {
          if (response.status === 500) {
            // use alternative method to fetch data
            await fetchAttemptsAlternative();
            return;
          }
          throw new Error(`Failed to get attempts: ${response.status}`);
        }
        
        const data = await response.json();
        allAttempts.value = data;
      } catch (err) {
        console.error('Error fetching attempts:', err);
        attemptsError.value = err.message || 'Failed to fetch attempts';
      }
    };
    
    // add alternative method as a separate function
    const fetchAttemptsAlternative = async () => {
      try {
        await usersStore.fetchAllUsers();
        const userIds = usersStore.allUsers
          .filter(user => user.userType === 'STUDENT' || user.userType === 'student')
          .map(user => user.id);
        
        // collect all student attempts data
        const allStudentAttempts = [];
        for (const userId of userIds) {
          try {
            const userResponse = await fetch(`http://localhost:8080/attempts/myattempts/${userId}`, {
              method: 'GET',
              headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
              },
              credentials: 'include'
            });
            
            if (userResponse.ok) {
              const userAttempts = await userResponse.json();
              allStudentAttempts.push(...userAttempts);
            }
          } catch (userErr) {
            console.error(`Error fetching attempts for user ${userId}:`, userErr);
          }
        }
        
        allAttempts.value = allStudentAttempts;
      } catch (err) {
        console.error('Error in alternative fetch method:', err);
        attemptsError.value = 'Failed to get student attempts data';
      }
    };
    
    const fetchAllStudents = async () => {
      try {
        await usersStore.fetchAllUsers()
        students.value = usersStore.allUsers.filter(user => 
          user.userType === 'STUDENT' || user.userType === 'student'
        )
      } catch (err) {
        console.error('Error fetching student information:', err)
        attemptsError.value = err.message || 'Failed to fetch student information'
      }
    }
    
    const processAttemptsData = () => {
      if (!allAttempts.value.length || !students.value.length) return
      
      // Filter attempts for current exercise
      const exerciseAttempts = allAttempts.value.filter(
        attempt => attempt.exerciseid === exerciseId
      )
      
      // Calculate attempt count for each student
      const studentAttemptsMap = {}
      
      exerciseAttempts.forEach(attempt => {
        if (!studentAttemptsMap[attempt.userid]) {
          studentAttemptsMap[attempt.userid] = 0
        }
        studentAttemptsMap[attempt.userid]++
      })
      
      // Combine student information with attempt counts
      studentsWithAttempts.value = students.value.map(student => ({
        id: student.id,
        name: student.name,
        attemptCount: studentAttemptsMap[student.id] || 0
      }))
      
      // Add users with attempts who might not be in the student list
      const studentIds = new Set(students.value.map(student => student.id))
      
      Object.keys(studentAttemptsMap).forEach(userId => {
        if (!studentIds.has(userId)) {
          studentsWithAttempts.value.push({
            id: userId,
            name: `User ${userId.substring(0, 8)}...`,
            attemptCount: studentAttemptsMap[userId]
          })
        }
      })
      
      // Sort by attempt count in descending order
      studentsWithAttempts.value.sort((a, b) => b.attemptCount - a.attemptCount)
      
      // Only show students with attempts
      studentsWithAttempts.value = studentsWithAttempts.value.filter(student => student.attemptCount > 0)
    }
    
    onMounted(async () => {
      await Promise.all([
        statsStore.fetchExerciseStats(exerciseId),
        fetchExerciseDetails(),
        fetchAllAttempts(),
        fetchAllStudents()
      ])
      
      stats.value = statsStore.stats
      questionStats.value = statsStore.questionStats
      processAttemptsData()
      loadingAttempts.value = false
      
      console.log('Stats loaded:', stats.value)
      console.log('questionStats loaded:', questionStats.value)
    })
    
    const nextQuestion = () => {
      if (exercise.value && exercise.value.questions && 
          currentQuestionIndex.value < exercise.value.questions.length - 1) {
        currentQuestionIndex.value++
      }
    }
    
    const prevQuestion = () => {
      if (currentQuestionIndex.value > 0) {
        currentQuestionIndex.value--
      }
    }
    
    const formatPercentage = (value) => {
      if (typeof value === 'number') {
        return `${(value * 100).toFixed(1)}%`
      }
      return '-'
    }
    
    return {
      exerciseId,
      stats,
      questionStats,
      exercise,
      loading,
      error,
      currentQuestionIndex,
      nextQuestion,
      prevQuestion,
      formatPercentage,
      // Student attempts data
      loadingAttempts,
      attemptsError,
      studentsWithAttempts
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

.navigation-buttons {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 15px;
}

.nav-button {
  background: #f0f0f0;
  border: 1px solid #ddd;
  border-radius: 50%;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
}

.nav-button:hover:not(:disabled) {
  background: #e0e0e0;
}

.nav-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.question-label {
  font-weight: bold;
  font-size: 18px;
  text-align: center;
  flex-grow: 1;
}

.question-text {
  margin-bottom: 20px;
  font-size: 16px;
  line-height: 1.5;
  padding: 10px;
  background: #f7f7f7;
  border-radius: 8px;
  min-height: 80px;
}

.question-stats {
  border-top: 1px solid #eee;
  padding-top: 15px;
  color: #555;
  font-size: 14px;
}

.stat-item {
  margin-bottom: 8px;
}

.student-list-card {
  height: 200px; /* Fixed height for the entire card */
  display: flex;
  flex-direction: column;
}

.student-list-card h3 {
  margin-bottom: 5px;
  font-size: 20px;
  color: #34495e;
  text-align: center;
}

.stats-card h3 {
  margin-bottom: 5px;
  font-size: 20px;
  color: #34495e;
  text-align: center;
}

.student-list {
  list-style-type: none;
  padding: 0;
  line-height: 1.6;
  flex: 1; 
  overflow-y: auto; 
  margin: 0; 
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
  max-height: 300px;
  overflow-y: auto;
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

.action-card {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 15px;
  margin-top: 20px;
}

.view-attempts-button {
  display: inline-block;
  padding: 10px 20px;
  background-color: #3498db;
  color: white;
  border-radius: 6px;
  text-decoration: none;
  font-weight: 500;
  text-align: center;
  transition: background-color 0.3s;
  width: 100%;
}

.view-attempts-button:hover {
  background-color: #2980b9;
}

.student-attempts-card {
  height: auto; /* Allow the card to expand based on content */
  max-height: 400px; /* Set a maximum height */
  display: flex;
  flex-direction: column;
  overflow-y: auto; /* Add scrolling if content exceeds max height */
}

.student-attempts-card h3 {
  margin-bottom: 5px;
  font-size: 20px;
  color: #34495e;
  text-align: center;
}

.loading-attempts {
  text-align: center;
  padding: 10px;
}

.attempts-table {
  width: 100%;
  border-collapse: collapse;
}

.attempts-table th, .attempts-table td {
  padding: 8px;
  text-align: center;
  border-bottom: 1px solid #ddd;
}

.attempts-table th {
  background-color: #f8f8f8;
}

.view-details-link {
  color: #3498db;
  text-decoration: none;
}

.view-details-link:hover {
  text-decoration: underline;
}

.no-attempts {
  text-align: center;
  padding: 10px;
}
</style>