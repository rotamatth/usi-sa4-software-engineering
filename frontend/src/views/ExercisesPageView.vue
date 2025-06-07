<template>
  <div class="exercise-list-container">
    <div class="header-section">
      <h1>All Exercises</h1>
    </div>

    <div v-if="loading" class="loading-message">
      <div class="loading-spinner"></div>
      <p>Loading Exercises...</p>
    </div>

    <div v-else-if="error" class="error-message">
      <p>Error loading exercises: {{ error }}</p>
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
                <!-- <router-link 
                  :to="`/exercise/${exercise.id}`" 
                  class="exercise-link"
                > -->
                  {{ exercise.title }}
                <!-- </router-link> -->
              </td>
              <td>{{ exercise.topicName }}</td>
              <td>
                <span :class="['status-badge', exercise.status.toLowerCase()]">
                  {{ exercise.status }}
                </span>
                <span v-if="exercise.draft" class="status-badge draft">
                  Draft
                </span>
              </td>
              <td>
                <button 
                  class="action-button"
                  @click="goToExercise(exercise)"
                  :class="{ 'disabled-button': exercise.draft }"
                  :disabled="exercise.draft"
                >
                  {{ exercise.isCompleted ? 'Review' : (exercise.draft ? 'Unavailable' : 'Start') }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script>
import { defineComponent, ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useTopicsStore } from '../stores/topics.js';
import { useUsersStore } from '../stores/users.js';

export default defineComponent({
  name: 'ExercisePage',
  setup() {
    const router = useRouter();
    const topicsStore = useTopicsStore();
    const usersStore = useUsersStore();
    const loading = ref(true);
    const error = ref(null);
    const searchQuery = ref('');
    const selectedTopic = ref('');
    const completedExercises = ref([]);
    const currentUserId = ref(null);
    const allExercises = ref([]);

    const loadExercises = async () => {
      try {
        loading.value = true;
        error.value = null;
        
        // Get current user information
        const userData = await usersStore.checkLogin();
        if (!userData) {
          throw new Error('User not logged in');
        }
        currentUserId.value = userData[0].id; // Get user ID
        
        // Get all topics
        await topicsStore.fetchTopics();
        
        // Get exercises for each topic
        const exercisesPromises = topicsStore.topics.map(async (topic) => {
          const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topic.id}/exercises`, {credentials: 'include'});
          if (response.ok) {
            const exercises = await response.json();
            return exercises.map(exercise => ({
              ...exercise,
              topicName: topic.name
            }));
          }
          return [];
        });
        
        const exercisesResults = await Promise.all(exercisesPromises);
        allExercises.value = exercisesResults.flat();
        
        // Get completed exercises
        const completedResponse = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/completed/${currentUserId.value}`, {credentials: 'include'});
        if (completedResponse.ok) {
          completedExercises.value = await completedResponse.json();
        }
      } catch (err) {
        error.value = err.message || 'Failed to load exercises';
      } finally {
        loading.value = false;
      }
    };

    // const goToExercise = async (exercise) => {
    //   try {
    //     // Check if exercise is completed
    //     const isCompleted = completedExercises.value.some(
    //       completedExercise => completedExercise.id === exercise.id
    //     );

    //     if (isCompleted) {
    //       // Navigate directly to feedback page
    //       router.push(`/exercises/${exercise.id}/${currentUserId.value}/feedback`);
    //     } else {
    //       // Navigate to exercise page
    //       router.push(`/exercises/${exercise.id}`);
    //     }
    //   } catch (error) {
    //     console.error('Error navigating to exercise:', error);
    //   }
    // };


const goToExercise = async (exercise) => {
  try {
    // Instead of checking for completion, always navigate to the attempts page
    router.push(`/exercises/${exercise.id}/attempts`);
  } catch (error) {
    console.error('Error navigating to exercise:', error);
  }
};

    const exercises = computed(() => {
      return allExercises.value
      .filter(exercise => !exercise.draft)
      .map(exercise => {
        const isCompleted = completedExercises.value.some(
          completedExercise => completedExercise.id === exercise.id
        );
        return {
          id: exercise.id,
          title: exercise.title,
          topicName: exercise.topicName,
          status: isCompleted ? 'Completed' : 'Incomplete',
          isCompleted,
          draft: exercise.draft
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
          exercise.title.toLowerCase().includes(query) ||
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
      goToExercise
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
}

.header-section h1 {
  font-size: 2.8rem;
  color: #2b2d42;
  font-weight: 700;
  margin-bottom: 15px;
  position: relative;
  display: inline-block;
  letter-spacing: 1px;
  text-align: center;
  width: 100%; 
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

.status-badge.completed {
  background-color: #e3fcef;
  color: #0d9f6e;
}

.status-badge.not-started {
  background-color: #f1f3f5;
  color: #495057;
}

.status-badge.draft {
  background-color: #f8d7da;
  color: #842029;
  margin-left: 5px;
}

.action-button {
  background-color: #4361ee;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.3s ease;
}

.action-button:hover {
  background-color: #3a0ca3;
  transform: translateY(-1px);
}

.disabled-button {
  background-color: #adb5bd;
  cursor: not-allowed;
  transform: none !important;
}

.disabled-button:hover {
  background-color: #adb5bd;
  transform: none !important;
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
</style> 