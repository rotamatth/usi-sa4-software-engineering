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
            <th>Start Time</th>
            <th>End Time</th>
            <th>Actions</th>
            <th>AI Feedbacks</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="exercise in filteredExercises" :key="exercise.id">
            <td>
              <router-link
                  :to="`/teacher/exercises/${exercise.id}/test`"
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
            <td>{{ formatDateTime(exercise.startTime) }}</td>
            <td>{{ formatDateTime(exercise.endTime) }}</td>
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
                  v-if="!exercise.draft"
                  class="action-button time"
                  @click="editTime(exercise.id)"
              >
                Update Time
              </button>
              <button
                  v-if="exercise.draft"
                  class="action-button publish"
                  @click="publishExercise(exercise.id)"
                  :disabled="exercise.questionsCount === 0"
              >
                Publish
              </button>
            </td>
            <td>
              <button
                  class="action-button view-feedback"
                  @click="$router.push(`/teacher/ai/${exercise.id}/getAllAnswers`)"
              >
                View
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
import {defineComponent, ref, computed, onMounted} from 'vue';
import {useRouter} from 'vue-router';
import {useTeacherTopicsStore} from '../stores/TeacherTopicsStore.js';
import {useUsersStore} from '../stores/users.js';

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

        // Get current user information
        const userData = await usersStore.checkLogin();
        if (!userData) {
          throw new Error('User not logged in');
        }
        currentUserId.value = userData[0].id; // Get user ID

        // Get all topics
        await topicsStore.fetchTopics();

        // Get each topic's exercises
        const exercisesPromises = topicsStore.topics.map(async (topic) => {
          try {
            const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topic.id}/exercises`, {
              credentials: 'include'
            });

            if (!response.ok) {
              // if authentication error, redirect to login page
              if (response.status === 401 || response.status === 403) {
                window.location.href = '${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id';
                return [];
              }
              console.warn(`Failed to fetch exercises for topic ${topic.id}:`, response.status);
              return [];
            }

            const exercises = await response.json();
            return exercises.map(exercise => ({
              ...exercise,
              topicName: topic.name
            }));
          } catch (err) {
            console.error(`Error fetching exercises for topic ${topic.id}:`, err);
            return [];
          }
        });

        const exercisesResults = await Promise.all(exercisesPromises);
        allExercises.value = exercisesResults.flat();

        // Get completed exercises - use direct fetch instead of through store
        if (currentUserId.value) {
          const completedResponse = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/completed/${currentUserId.value}`, {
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
        // if authentication error, redirect to login page
        if (err.response?.status === 401 || err.response?.status === 403) {
          window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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

    const editTime = (exerciseId) => {
      router.push(`/teacher/exercises/${exerciseId}/time`);
    };

    const publishExercise = async (exerciseId) => {
      router.push(`/teacher/exercises/${exerciseId}/publish`);
    };

    const isUpcoming = (startTime) => {
      if (!startTime) return false;
      return new Date(startTime) > new Date();
    };
    const isPastDue = (endTime) => {
      if (!endTime) return false;
      return new Date(endTime) < new Date();
    };
    const isAvailable = (startTime, endTime) => {
      const now = new Date();
      const start = startTime ? new Date(startTime) : null;
      const end = endTime ? new Date(endTime) : null;
      return (!start || start <= now) && (!end || end >= now);
    };

    const exercises = computed(() => {
      return allExercises.value.map(exercise => {
        let status = '';
        if (exercise.draft) {
          status = 'Draft';
        } else if (isUpcoming(exercise.startTime)) {
          status = 'Upcoming';
        } else if (isPastDue(exercise.endTime)) {
          status = 'Past due';
        } else if (isAvailable(exercise.startTime, exercise.endTime)) {
          status = 'Available';
        } else {
          status = 'Available'; // fallback
        }
        return {
          id: exercise.id,
          name: exercise.title || exercise.name,
          topicName: exercise.topicName,
          draft: exercise.draft || false,
          status,
          questionsCount: exercise.questions.length,
          startTime: exercise.startTime,
          endTime: exercise.endTime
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
      if (exercise.draft) return 'draft';
      if (exercise.status === 'Upcoming') return 'upcoming';
      if (exercise.status === 'Available') return 'available';
      if (exercise.status === 'Past due') return 'past-due';
      return '';
    };

    const formatDateTime = (dateTimeStr) => {
      if (!dateTimeStr) return '-';
      const date = new Date(dateTimeStr);
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      });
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
      editTime,
      publishExercise,
      showError,
      getStatusClass,
      formatDateTime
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

.status-badge.upcoming {
  background-color: #e3f2fd;
  color: #1976d2;
}

.status-badge.available {
  background-color: #d4edda;
  color: #155724;
}

.status-badge.past-due {
  background-color: #ffeaea;
  color: #c62828;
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
  background-color: #16a085;
  color: white;
}

.action-button.stats {
  background-color: #5048c4;
  color: white;
}

.action-button.publish {
  background-color: #cc2e38;
  color: white;
}

.action-button.view-feedback {
  background-color: #5048c4;
  color: white;
}

.action-button.time {
  background-color: #2ecc71;
  color: white;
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
  to {
    transform: rotate(360deg);
  }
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
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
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

@media (max-width: 768px) {
  .exercise-list-container {
    padding: 20px;
  }

  .header-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 20px;
  }

  .header-section h1 {
    font-size: 2rem;
    text-align: left;
    padding-right: 0;
  }

   .header-section h1::after {
    left: 0;
    transform: translateX(0%);
  }

  .create-button {
    margin-left: 0;
    width: 100%;
    justify-content: center;
  }

  .search-bar {
    flex-direction: column;
    gap: 15px;
  }

  .filter-container {
    min-width: auto;
    width: 100%;
  }

  .filter-select {
    width: 100%;
  }

  .exercises-table table,
  .exercises-table tbody,
  .exercises-table tr,
  .exercises-table td {
    display: block;
    width: 100%;
  }

  .exercises-table thead {
    display: none;
  }

  .exercises-table tr {
    margin-bottom: 20px;
    border: 1px solid #dee2e6;
    border-radius: 8px;
    background-color: white;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
    padding: 15px;
  }

  .exercises-table td {
    border-bottom: 1px solid #e9ecef;
    padding: 10px 0;
    text-align: right !important;
    position: relative;
    padding-left: 50%;
  }

  .exercises-table td::before {
    content: attr(data-label);
    position: absolute;
    left: 10px;
    width: calc(50% - 20px);
    padding-right: 10px;
    white-space: nowrap;
    font-weight: 600;
    color: #495057;
    text-align: left;
  }

   .actions-cell {
     justify-content: flex-end;
     padding-top: 10px;
     border-bottom: none;
   }
}

@media (max-width: 480px) {
  .exercise-list-container {
    padding: 15px;
    padding-left: 20px;
    padding-right: 20px;
  }

  .header-section h1 {
    font-size: 1.8rem;
  }

  .create-button {
    padding: 10px 20px;
    font-size: 0.9rem;
  }

  .search-input,
  .filter-select {
    padding: 10px 15px;
    font-size: 0.9rem;
  }

  .exercises-table tr {
    padding: 10px;
    margin-bottom: 15px;
  }

  .exercises-table td {
     padding: 8px 0;
     padding-left: 40%;
     font-size: 0.9rem;
  }

  .exercises-table td::before {
    width: calc(40% - 15px);
    padding-right: 5px;
    font-size: 0.9rem;
  }

  .actions-cell {
    flex-direction: column;
    align-items: flex-end;
    gap: 5px;
  }

  .action-button {
    width: auto;
    text-align: center;
    justify-content: center;
    padding: 8px 12px;
    font-size: 0.9rem;
  }

  .loading-message {
    padding: 30px;
  }

  .loading-spinner {
    width: 40px;
    height: 40px;
    border-width: 4px;
    margin-bottom: 20px;
  }

  .error-message {
    padding: 20px;
  }

  .retry-button {
    padding: 10px 20px;
    font-size: 0.9rem;
  }
}
</style>