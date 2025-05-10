<!-- Student Attempts Overview Page -->
<template>
  <div class="container">
    <h1 class="page-title">Student Attempts Overview</h1>
    
    <div class="card attempts-card">
      <div v-if="loading" class="loading-message">
        <div class="loading-spinner"></div>
        <p>Loading data...</p>
      </div>
      <div v-else-if="error" class="error-message">
        {{ error }}
      </div>
      <div v-else>
        <div class="table-container">
          <table class="attempts-table">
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
                    class="view-button"
                  >
                    View Details
                  </RouterLink>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        
        <div class="actions">
          <button @click="goBack" class="back-button">Return</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useExerciseStatsStore } from '@/stores/TeacherStats'
import { useUsersStore } from '@/stores/users'

export default {
  name: 'StudentAttemptsOverview',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const exerciseId = route.params.id
    const statsStore = useExerciseStatsStore()
    const usersStore = useUsersStore()
    
    const loading = ref(true)
    const error = ref(null)
    const allAttempts = ref([])
    const students = ref([])
    const studentsWithAttempts = ref([])
    
    const fetchAllAttempts = async () => {
      try {
        loading.value = true;
        error.value = null;
        
        // add timeout
        const controller = new AbortController();
        const timeoutId = setTimeout(() => controller.abort(), 10000);
        
        const response = await fetch('http://localhost:8080/attempts/stuattempts', {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
          },
          credentials: 'include',
          signal: controller.signal
        });
        
        clearTimeout(timeoutId);
        
        if (!response.ok) {
          console.error('Server responded with status:', response.status);
          if (response.status === 500) {
            // try to use alternative method to fetch data
            console.log('Trying alternative approach to fetch data');
            const allUsers = await usersStore.fetchAllUsers();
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
            return;
          }
          
          throw new Error(`Failed to get attempts: ${response.status}`);
        }
        
        const data = await response.json();
        allAttempts.value = data;
      } catch (err) {
        console.error('Error fetching attempts:', err);
        if (err.name === 'AbortError') {
          error.value = 'Request timeout, please try again later';
        } else {
          error.value = err.message || 'Failed to fetch attempts';
        }
      }
    }
    
    const fetchAllStudents = async () => {
      try {
        await usersStore.fetchAllUsers()
        students.value = usersStore.allUsers.filter(user => 
          user.userType === 'STUDENT' || user.userType === 'student'
        )
        console.log('Retrieved student list:', students.value)
      } catch (err) {
        console.error('Error fetching student information:', err)
        error.value = err.message || 'Failed to fetch student information'
      }
    }
    
    const processData = () => {
      if (!allAttempts.value.length) {
        console.log('No attempt data')
        return
      }
      
      if (!students.value.length) {
        console.log('No student data')
        return
      }
      
      console.log('Processing data:', allAttempts.value.length, 'attempts,', students.value.length, 'students')
      
      // Filter attempts for current exercise
      const exerciseAttempts = allAttempts.value.filter(
        attempt => attempt.exerciseid === exerciseId
      )
      
      console.log('Current exercise attempts:', exerciseAttempts.length)
      
      // Calculate attempt count for each student
      const studentAttemptsMap = {}
      
      exerciseAttempts.forEach(attempt => {
        if (!studentAttemptsMap[attempt.userid]) {
          studentAttemptsMap[attempt.userid] = 0
        }
        studentAttemptsMap[attempt.userid]++
      })
      
      console.log('Student attempts mapping:', studentAttemptsMap)
      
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
      
      console.log('Final processed student attempt data:', studentsWithAttempts.value)
    }
    
    const goBack = () => {
      router.push(`/teacher/exercises/${exerciseId}/stats`)
    }
    
    onMounted(async () => {
      try {
        await Promise.all([fetchAllAttempts(), fetchAllStudents()])
        processData()
      } catch (err) {
        console.error('Error initializing data:', err)
        error.value = 'Failed to load data'
      } finally {
        loading.value = false
      }
    })
    
    return {
      exerciseId,
      loading,
      error,
      studentsWithAttempts,
      goBack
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

.card {
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  border: 1px solid #e0e0e0;
}

.loading-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 5px solid rgba(0, 102, 204, 0.1);
  border-radius: 50%;
  border-top-color: #0066cc;
  animation: spin 1s linear infinite;
  margin-bottom: 20px;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.error-message {
  background-color: #ffebee;
  color: #d32f2f;
  padding: 20px;
  border-radius: 8px;
  margin: 20px 0;
  text-align: center;
}

.table-container {
  overflow-x: auto;
}

.attempts-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 20px;
}

.attempts-table th,
.attempts-table td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #e0e0e0;
}

.attempts-table th {
  background-color: #f5f5f5;
  font-weight: 600;
  color: #333;
}

.attempts-table tr:hover {
  background-color: #f9f9f9;
}

.view-button {
  display: inline-block;
  padding: 6px 12px;
  background-color: #3498db;
  color: white;
  border-radius: 4px;
  text-decoration: none;
  font-size: 14px;
  transition: background-color 0.3s;
}

.view-button:hover {
  background-color: #2980b9;
}

.actions {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.back-button {
  padding: 10px 20px;
  background-color: #607d8b;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
  transition: background-color 0.3s;
}

.back-button:hover {
  background-color: #455a64;
}
</style> 