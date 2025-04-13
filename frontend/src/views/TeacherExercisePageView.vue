<template>
  <div class="exercise-list-container">
    <div class="header-section">
      <h1>Exercise Management</h1>
      <button 
        @click="createNewExercise" 
        class="create-button"
        style="cursor: pointer !important; pointer-events: auto !important; min-height: 45px; z-index: 100;"
      >
        Create Exercise
      </button>
    </div>

    <div v-if="loading" class="loading-message">
      <div class="loading-spinner"></div>
      <p>Loading exercises...</p>
    </div>

    <div v-else-if="error" class="error-message">
      <p>Failed to load exercises: {{ error }}</p>
      <button @click="loadExercises" class="retry-button">Retry</button>
    </div>

    <div v-else class="exercises-section">
      <div class="search-bar">
        <input 
          type="text" 
          v-model="searchQuery" 
          placeholder="Search exercises..." 
          class="search-input"
        />
        <div class="filter-container">
          <select v-model="selectedTopic" class="filter-select">
            <option value="">All Topics</option>
            <option v-for="topic in uniqueTopics" :key="topic" :value="topic">
              {{ topic }}
            </option>
          </select>
        </div>
      </div>

      <div class="exercises-table">
        <table>
          <thead>
            <tr>
              <th>Exercise</th>
              <th>Topic</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="exercise in filteredExercises" :key="exercise.id">
              <td>
                <router-link 
                  :to="`/teacher/exercises/${exercise.id}`" 
                  class="exercise-link"
                >
                  {{ exercise.name }}
                </router-link>
              </td>
              <td>{{ exercise.topicName }}</td>
              <td>
                <span :class="['status-badge', getStatusClass(exercise)]">
                  {{ exercise.status }}
                </span>
              </td>
              <td class="actions-cell">
                <button 
                  v-if="exercise.draft"
                  class="action-button edit"
                  @click="editExercise(exercise.id)"
                >
                  Edit
                </button>
                <button 
                  class="action-button stats"
                  @click="viewStats(exercise.id)"
                >
                  Stats
                </button>
                <button 
                  v-if="exercise.draft"
                  class="action-button publish"
                  @click="publishExercise(exercise.id)"
                >
                  Publish
                </button>
                <button 
                  class="action-button delete"
                  @click="deleteExercise(exercise.topicId, exercise.id)"
                >
                  Delete
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Error Toast -->
    <div v-if="error" class="error-toast">
      {{ error }}
    </div>
  </div>
</template>

<script>
import { defineComponent, ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useTeacherTopicsStore } from '../stores/TeacherTopicsStore.js';
import { useUsersStore } from '../stores/users.js';

export default defineComponent({
  name: 'TeacherExercisePage',
  setup() {
    const router = useRouter();
    const topicsStore = useTeacherTopicsStore();
    const usersStore = useUsersStore();
    const loading = ref(true);
    const error = ref(null);
    const searchQuery = ref('');
    const selectedTopic = ref('');
    const allExercises = ref([]);
    const completedExercises = ref([]);
    const currentUserId = ref(null);

    const loadExercises = async () => {
      try {
        loading.value = true;
        error.value = null;
        
        // 获取当前用户信息
        const userData = await usersStore.checkLogin();
        if (!userData) {
          throw new Error('用户未登录');
        }
        currentUserId.value = userData[0].id; // 获取用户ID
        
        // 获取所有topics
        await topicsStore.fetchTopics();
        
        // 获取每个topic的exercises
        const exercisesPromises = topicsStore.topics.map(async (topic) => {
          try {
            const response = await fetch(`http://localhost:8080/topics/${topic.id}/exercises`, {
              credentials: 'include'
            });
            
            if (!response.ok) {
              // If authentication error, redirect to login page
              if (response.status === 401 || response.status === 403) {
                window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                return [];
              }
              console.warn(`Failed to fetch exercises for topic ${topic.id}:`, response.status);
              return [];
            }
            
            const exercises = await response.json();
            return exercises.map(exercise => ({
              ...exercise,
              topicName: topic.name,
              topicId: topic.id
            }));
          } catch (err) {
            console.error(`Error fetching exercises for topic ${topic.id}:`, err);
            return [];
          }
        });
        
        const exercisesResults = await Promise.all(exercisesPromises);
        allExercises.value = exercisesResults.flat();
        
        // Fetch completed exercises
        if (currentUserId.value) {
          const completedResponse = await fetch(`http://localhost:8080/exercises/completed/${currentUserId.value}`, {
            credentials: 'include'
          });
          
          if (completedResponse.ok) {
            completedExercises.value = await completedResponse.json();
            console.log('Fetched completed exercises:', completedExercises.value);
          } else {
            console.warn('Failed to fetch completed exercises:', completedResponse.status);
            completedExercises.value = [];
          }
        }
        
        console.log('Loaded exercises:', allExercises.value);
        console.log('Completed exercises:', completedExercises.value);
        
        if (allExercises.value.length === 0) {
          console.warn('No exercises found');
        }
      } catch (err) {
        console.error('Failed to load exercises:', err);
        error.value = err.message || 'Failed to load exercises';
        // If network error, possibly due to CORS issues, try redirecting to login page
        if (err.response?.status === 401 || err.response?.status === 403) {
          window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
          return;
        }
      } finally {
        loading.value = false;
      }
    };

    const createNewExercise = () => {
      if (topicsStore.topics.length === 0) {
        error.value = 'No available topics, please create a topic first';
        return;
      }
      
      // Open the dialog or navigate directly to the create page
      router.push('/teacher/exercises/create');
    };

    const editExercise = (exerciseId) => {
      console.log('Edit exercise, ID:', exerciseId);
      router.push(`/teacher/exercises/${exerciseId}/edit`);
    };

    const viewStats = (exerciseId) => {
      router.push(`/teacher/exercises/${exerciseId}/stats`);
    };

    const publishExercise = async (exerciseId) => {
      try {
        // Use the correct API endpoint to publish the exercise
        const response = await fetch(`http://localhost:8080/exercises/${exerciseId}/closeDraftMode`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            'Origin': 'http://localhost:3000'
          },
          credentials: 'include',
          mode: 'cors'
        });

        if (!response.ok) {
          // If authentication error, redirect to login page
          if (response.status === 401 || response.status === 403) {
            window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
            return;
          }
          throw new Error('Failed to publish exercise');
        }

        await loadExercises(); // Reload data to update status
      } catch (err) {
        console.error('Error publishing exercise:', err);
        error.value = 'Failed to publish exercise';
        // If network error, possibly due to CORS issues, try redirecting to login page
        if (err.message === 'Failed to fetch') {
          window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
        }
      }
    };

    const deleteExercise = async (topicId, exerciseId) => {
      if (!confirm('Are you sure you want to delete this exercise?')) {
        return;
      }
      
      try {
        const response = await fetch(`http://localhost:8080/topics/${topicId}/${exerciseId}`, {
          method: 'DELETE',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            'Origin': 'http://localhost:3000'
          },
          credentials: 'include',
          mode: 'cors'
        });

        if (!response.ok) {
          // Authentication error, redirect to login page
          if (response.status === 401 || response.status === 403) {
            window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
            return;
          }
          throw new Error('Failed to delete exercise');
        }

        await loadExercises(); // Reload data to update list
      } catch (err) {
        console.error('Error deleting exercise:', err);
        error.value = 'Failed to delete exercise';
        // If network error, possibly due to CORS issues, try redirecting to login page
        if (err.message === 'Failed to fetch') {
          window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
        }
      }
    };

    const exercises = computed(() => {
      return allExercises.value.map(exercise => {
        const isCompleted = completedExercises.value && completedExercises.value.some(
          completedExercise => completedExercise.id === exercise.id
        );
        return {
          id: exercise.id,
          name: exercise.title || exercise.name,
          topicName: exercise.topicName,
          topicId: exercise.topicId,
          draft: exercise.draft || false,
          status: isCompleted ? 'Completed' : (exercise.draft ? 'Draft' : 'Published'),
          isCompleted
        };
      });
    });

    const uniqueTopics = computed(() => {
      return [...new Set(exercises.value.map(e => e.topicName))].sort();
    });

    const filteredExercises = computed(() => {
      let result = exercises.value;
      
      if (searchQuery.value) {
        const query = searchQuery.value.toLowerCase();
        result = result.filter(exercise => 
          exercise.name.toLowerCase().includes(query) ||
          exercise.topicName.toLowerCase().includes(query)
        );
      }
      
      if (selectedTopic.value) {
        result = result.filter(exercise => 
          exercise.topicName === selectedTopic.value
        );
      }
      
      return result;
    });

    const showError = (message) => {
      error.value = message;
      setTimeout(() => {
        error.value = null;
      }, 3000);
    };

    const getStatusClass = (exercise) => {
      if (exercise.isCompleted) return 'completed';
      if (exercise.draft) return 'draft';
      return 'published';
    };

    onMounted(() => {
      loadExercises();
    });

    return {
      loading,
      error,
      searchQuery,
      selectedTopic,
      uniqueTopics,
      filteredExercises,
      loadExercises,
      createNewExercise,
      editExercise,
      viewStats,
      publishExercise,
      deleteExercise,
      showError,
      getStatusClass
    };
  }
});
</script>

<style scoped>
.exercise-list-container {
  padding: 50px 30px;
  background-color: #f8f9fa;
  background-image: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  min-height: 100vh;
  width: 100%;
  margin: 0 auto;
  padding-left: 70px;
  padding-right: 70px;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.05);
  border-radius: 0;
}

.header-section {
  margin-bottom: 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0;
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
}

.header-section h1 {
  font-size: 2.8rem;
  color: #2b2d42;
  font-weight: 700;
  margin: 0;
  position: relative;
  letter-spacing: 1px;
  flex: 1;
  text-align: center;
  padding-right: 200px;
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

.create-button {
  background-color: #4361ee;
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer !important;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s ease;
  margin-left: -180px;
  white-space: nowrap;
}

.create-button:hover {
  background-color: #3a0ca3;
  transform: translateY(-2px);
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.create-button i {
  font-size: 1rem;
}

.subtitle {
  font-size: 1.2rem;
  color: #6c757d;
  max-width: 600px;
  margin: 0 auto;
  margin-top: 20px;
  line-height: 1.6;
}

.search-bar {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
  align-items: center;
}

.search-input {
  flex: 1;
  padding: 12px 20px;
  border: 2px solid #e9ecef;
  border-radius: 8px;
  font-size: 1rem;
  transition: all 0.3s ease;
  background-color: white;
}

.search-input:focus {
  outline: none;
  border-color: #4361ee;
  box-shadow: 0 0 0 3px rgba(67, 97, 238, 0.1);
}

.filter-container {
  min-width: 200px;
}

.filter-select {
  width: 100%;
  padding: 12px 20px;
  border: 2px solid #e9ecef;
  border-radius: 8px;
  font-size: 1rem;
  background-color: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.filter-select:focus {
  outline: none;
  border-color: #4361ee;
  box-shadow: 0 0 0 3px rgba(67, 97, 238, 0.1);
}

.exercises-table {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  padding: 16px 24px;
  text-align: left;
  border-bottom: 1px solid #e9ecef;
}

th {
  background-color: #f8f9fa;
  font-weight: 600;
  color: #495057;
  text-transform: uppercase;
  font-size: 0.85rem;
  letter-spacing: 0.5px;
}

tr:hover {
  background-color: #f8f9fa;
}

.exercise-link {
  color: #4361ee;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s ease;
}

.exercise-link:hover {
  color: #3a0ca3;
  text-decoration: underline;
}

.status-badge {
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 500;
  text-transform: capitalize;
}

.status-badge.draft {
  background-color: #fff3cd;
  color: #856404;
}

.status-badge.published {
  background-color: #d4edda;
  color: #155724;
}

.status-badge.completed {
  background-color: #e3fcef;
  color: #0d9f6e;
}

.actions-cell {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.action-button {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.action-button.edit {
  background-color: #4361ee;
  color: white;
}

.action-button.stats {
  background-color: #3a0ca3;
  color: white;
}

.action-button.publish {
  background-color: #2ecc71;
  color: white;
}

.action-button.delete {
  background-color: #dc3545;
  color: white;
  border: 1px solid #dc3545;
}

.action-button.delete:hover {
  background-color: #c82333;
  border-color: #bd2130;
}

.action-button:hover:not(:disabled) {
  opacity: 0.9;
  transform: translateY(-1px);
}

.action-button:disabled {
  background-color: #e9ecef;
  color: #6c757d;
  cursor: not-allowed;
}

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

.error-toast {
  position: fixed;
  bottom: 20px;
  right: 20px;
  background-color: #f8d7da;
  color: #721c24;
  padding: 15px 25px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.2);
  z-index: 1000;
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}
</style> 