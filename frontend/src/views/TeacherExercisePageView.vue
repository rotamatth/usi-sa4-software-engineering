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
          <div class="custom-dropdown" :class="{ 'is-open': dropdownOpen }">
            <div
              class="dropdown-trigger"
              @click="toggleDropdown"
              :class="{ 'has-value': selectedTopic }"
            >
              <span class="dropdown-text">
                {{ selectedTopic || 'All Topics' }}
              </span>
              <span class="dropdown-arrow" :class="{ 'rotated': dropdownOpen }">▼</span>
            </div>
            <div v-if="dropdownOpen" class="dropdown-menu">
              <div
                class="dropdown-item"
                @click="selectTopic('')"
                :class="{ 'selected': selectedTopic === '' }"
              >
                All Topics
              </div>
              <div
                v-for="topic in uniqueTopics"
                :key="topic"
                class="dropdown-item"
                @click="selectTopic(topic)"
                :class="{ 'selected': selectedTopic === topic }"
              >
                {{ topic }}
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Desktop Table View -->
      <div class="exercises-table desktop-view">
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
            <td data-label="Exercise">
              <router-link
                  :to="`/teacher/exercises/${exercise.id}/test`"
                  class="exercise-link"
              >
                {{ exercise.name }}
              </router-link>
            </td>
            <td data-label="Topic">{{ exercise.topicName }}</td>
            <td data-label="Status">
                  <span :class="['status-badge', getStatusClass(exercise)]">
                    {{ exercise.status }}
                  </span>
            </td>
            <td data-label="Start Time">{{ formatDateTime(exercise.startTime) }}</td>
            <td data-label="End Time">{{ formatDateTime(exercise.endTime) }}</td>
            <td data-label="Actions" class="actions-cell">
              <div class="action-buttons-container">
                <button
                    class="action-button test-exercise"
                    @click="$router.push(`/teacher/exercises/${exercise.id}/test`)"
                >
                  Test
                </button>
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
              </div>
            </td>
            <td data-label="AI Feedbacks">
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

      <!-- Mobile Card View -->
      <div class="exercises-mobile-view mobile-view">
        <div
          v-for="topic in groupedExercises"
          :key="topic.name"
          class="topic-group"
        >
          <div
            class="topic-header"
            @click="toggleTopicExpansion(topic.name)"
            :class="{ 'expanded': expandedTopic === topic.name }"
          >
            <div class="topic-info">
              <h3 class="topic-title">{{ topic.name }}</h3>
              <span class="exercise-count">{{ topic.exercises.length }} exercise{{ topic.exercises.length !== 1 ? 's' : '' }}</span>
            </div>
            <div class="topic-expand-icon">
              <i class="pi" :class="expandedTopic === topic.name ? 'pi-chevron-up' : 'pi-chevron-down'"></i>
            </div>
          </div>

          <div v-if="expandedTopic === topic.name" class="topic-exercises">
            <div
              v-for="exercise in topic.exercises"
              :key="exercise.id"
              class="exercise-card"
              :class="{ 'expanded': expandedExercise === exercise.id }"
            >
              <div class="exercise-card-header" @click="toggleExerciseDetails(exercise.id)">
                <div class="exercise-main-info">
                  <h4 class="exercise-title">{{ exercise.name }}</h4>
                  <span :class="['status-badge', getStatusClass(exercise)]">
                    {{ exercise.status }}
                  </span>
                </div>
                <div class="expand-icon">
                  <i class="pi" :class="expandedExercise === exercise.id ? 'pi-chevron-up' : 'pi-chevron-down'"></i>
                </div>
              </div>

              <div v-if="expandedExercise === exercise.id" class="exercise-card-details">
                <div class="exercise-info-grid">
                  <div class="info-item">
                    <span class="info-label">Start Time:</span>
                    <span class="info-value">{{ formatDateTime(exercise.startTime) }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">End Time:</span>
                    <span class="info-value">{{ formatDateTime(exercise.endTime) }}</span>
                  </div>
                </div>

                <div class="exercise-actions">
                  <h5>Actions</h5>
                  <div class="mobile-action-buttons">
                    <button
                        class="mobile-action-button test-exercise"
                        @click="$router.push(`/teacher/exercises/${exercise.id}/test`)"
                    >
                      <i class="pi pi-play"></i>
                      Test Exercise
                    </button>
                    <button
                        v-if="exercise.draft"
                        class="mobile-action-button edit"
                        @click="editExercise(exercise.id)"
                    >
                      <i class="pi pi-pencil"></i>
                      Edit
                    </button>
                    <button
                        class="mobile-action-button stats"
                        @click="viewStats(exercise.id)"
                    >
                      <i class="pi pi-chart-bar"></i>
                      Stats
                    </button>
                    <button
                        v-if="!exercise.draft"
                        class="mobile-action-button time"
                        @click="editTime(exercise.id)"
                    >
                      <i class="pi pi-clock"></i>
                      Update Time
                    </button>
                    <button
                        v-if="exercise.draft"
                        class="mobile-action-button publish"
                        @click="publishExercise(exercise.id)"
                        :disabled="exercise.questionsCount === 0"
                    >
                      <i class="pi pi-send"></i>
                      Publish
                    </button>
                    <button
                        class="mobile-action-button view-feedback"
                        @click="$router.push(`/teacher/ai/${exercise.id}/getAllAnswers`)"
                    >
                      <i class="pi pi-eye"></i>
                      AI Feedbacks
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Error Toast -->
    <div v-if="error" class="error-toast">
      {{ error }}
    </div>
  </div>
</template>

<script>
import {defineComponent, ref, computed, onMounted, onUnmounted} from 'vue';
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
    const expandedExercise = ref(null);
    const expandedTopic = ref(null);
    const dropdownOpen = ref(false);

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

    const groupedExercises = computed(() => {
      const groups = {};
      filteredExercises.value.forEach(exercise => {
        if (!groups[exercise.topicName]) {
          groups[exercise.topicName] = {
            name: exercise.topicName,
            exercises: []
          };
        }
        groups[exercise.topicName].exercises.push(exercise);
      });
      return Object.values(groups).sort((a, b) => a.name.localeCompare(b.name));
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

    const toggleExerciseDetails = (exerciseId) => {
      if (expandedExercise.value === exerciseId) {
        expandedExercise.value = null;
      } else {
        expandedExercise.value = exerciseId;
      }
    };

    const toggleTopicExpansion = (topicName) => {
      if (expandedTopic.value === topicName) {
        expandedTopic.value = null;
        expandedExercise.value = null; // Close any expanded exercise when closing topic
      } else {
        expandedTopic.value = topicName;
        expandedExercise.value = null; // Close any expanded exercise when switching topics
      }
    };

    const toggleDropdown = () => {
      dropdownOpen.value = !dropdownOpen.value;
    };

    const selectTopic = (topic) => {
      selectedTopic.value = topic;
      dropdownOpen.value = false;
    };

    const closeDropdownOnClickOutside = (event) => {
      const dropdown = event.target.closest('.custom-dropdown');
      if (!dropdown) {
        dropdownOpen.value = false;
      }
    };

    onMounted(() => {
      loadExercises();
      document.addEventListener('click', closeDropdownOnClickOutside);
    });

    onUnmounted(() => {
      document.removeEventListener('click', closeDropdownOnClickOutside);
    });

    return {
      loading,
      error,
      searchQuery,
      selectedTopic,
      uniqueTopics,
      filteredExercises,
      groupedExercises,
      expandedExercise,
      expandedTopic,
      dropdownOpen,
      loadExercises,
      createNewExercise,
      editExercise,
      viewStats,
      editTime,
      publishExercise,
      showError,
      getStatusClass,
      formatDateTime,
      toggleExerciseDetails,
      toggleTopicExpansion,
      toggleDropdown,
      selectTopic
    };
  }
});
</script>

<style scoped>
/* Prevent horizontal scrolling */
* {
  box-sizing: border-box;
}

.exercise-list-container {
  padding: 50px 30px;
  background-color: #f8f9fa;
  background-image: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  min-height: 100vh;
  width: 100%;
  max-width: 100vw;
  margin: 0 auto;
  padding-left: 70px;
  padding-right: 70px;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.05);
  border-radius: 0;
  overflow-x: hidden;
  box-sizing: border-box;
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
  position: relative;
}

/* Custom Dropdown Styles */
.custom-dropdown {
  position: relative;
  width: 100%;
}

.dropdown-trigger {
  width: 100%;
  padding: 12px 20px;
  border: 2px solid #e9ecef;
  border-radius: 8px;
  font-size: 1rem;
  background-color: white;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  justify-content: space-between;
  align-items: center;
  min-height: 48px;
}

.dropdown-trigger:hover {
  border-color: #4361ee;
}

.dropdown-trigger.has-value {
  border-color: #4361ee;
}

.dropdown-text {
  flex: 1;
  text-align: left;
  color: #495057;
  font-weight: 500;
}

.dropdown-arrow {
  color: #6c757d;
  font-size: 0.8rem;
  transition: transform 0.3s ease;
  margin-left: 8px;
}

.dropdown-arrow.rotated {
  transform: rotate(180deg);
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background: white;
  border: 2px solid #e9ecef;
  border-top: none;
  border-radius: 0 0 8px 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  max-height: 200px;
  overflow-y: auto;
}

.dropdown-item {
  padding: 12px 20px;
  cursor: pointer;
  transition: background-color 0.2s ease;
  font-size: 1rem;
  color: #495057;
  border-bottom: 1px solid #f8f9fa;
}

.dropdown-item:last-child {
  border-bottom: none;
}

.dropdown-item:hover {
  background-color: #f8f9fa;
}

.dropdown-item.selected {
  background-color: #4361ee;
  color: white;
  font-weight: 600;
}

.dropdown-item.selected:hover {
  background-color: #3a0ca3;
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

.action-buttons-container {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-start;
}

.action-button {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
  white-space: nowrap;
  min-height: 36px;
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

.action-button.test-exercise {
  background-color: #e74c3c;
  color: white;
}

.mobile-action-button.test-exercise {
  background-color: #e74c3c;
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

/* Desktop/Mobile View Toggle */
.desktop-view {
  display: block;
}

.mobile-view {
  display: none;
}

/* Mobile Card Styles */
.exercises-mobile-view {
  flex-direction: column;
  gap: 20px;
  width: 100%;
  max-width: 100%;
  overflow-x: hidden;
}

/* Topic Group Styles */
.topic-group {
  background-color: white;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  border: 1px solid rgba(67, 97, 238, 0.1);
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
}

.topic-header {
  padding: 24px 28px;
  background: linear-gradient(135deg, #4361ee 0%, #3a0ca3 100%);
  color: white;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: all 0.3s ease;
  position: relative;
}

.topic-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.topic-header:hover::before {
  opacity: 1;
}

.topic-header.expanded {
  background: linear-gradient(135deg, #3a0ca3 0%, #2d0a87 100%);
}

.topic-info {
  flex: 1;
}

.topic-title {
  font-size: 1.3rem;
  font-weight: 700;
  margin: 0 0 6px 0;
  color: white;
  letter-spacing: 0.5px;
}

.exercise-count {
  font-size: 0.95rem;
  opacity: 0.9;
  color: rgba(255, 255, 255, 0.85);
  font-weight: 500;
}

.topic-expand-icon {
  color: white;
  font-size: 1.4rem;
  transition: transform 0.3s ease;
  opacity: 0.9;
}

.topic-header.expanded .topic-expand-icon {
  transform: rotate(180deg);
}

.topic-exercises {
  padding: 24px;
  background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
  animation: slideDown 0.3s ease-out;
}

.exercise-card {
  background-color: white;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  transition: all 0.3s ease;
  margin-bottom: 16px;
  border: 1px solid #f1f3f4;
}

.exercise-card:last-child {
  margin-bottom: 0;
}

.exercise-card.expanded {
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12);
  border-color: rgba(67, 97, 238, 0.2);
}

.exercise-card-header {
  padding: 20px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: white;
}

.exercise-card-header:hover {
  background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
}

.exercise-main-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.exercise-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: #2b2d42;
  margin: 0;
  line-height: 1.3;
}

.exercise-topic {
  font-size: 0.9rem;
  color: #6c757d;
  margin: 0;
}

.expand-icon {
  color: #6c757d;
  font-size: 1.2rem;
  transition: transform 0.3s ease;
}

.exercise-card.expanded .expand-icon {
  transform: rotate(180deg);
}

.exercise-card-details {
  padding: 0 24px 24px 24px;
  border-top: 1px solid #f1f3f4;
  animation: slideDown 0.3s ease-out;
  background: linear-gradient(135deg, #fafbfc 0%, #ffffff 100%);
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.exercise-info-grid {
  margin-bottom: 24px;
  background: white;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f8f9fa;
}

.info-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.info-label {
  font-weight: 600;
  color: #495057;
  font-size: 0.95rem;
}

.info-value {
  color: #2b2d42;
  font-size: 0.95rem;
  font-weight: 500;
}

.exercise-actions {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.exercise-actions h5 {
  margin: 0 0 18px 0;
  font-size: 1rem;
  color: #2b2d42;
  font-weight: 600;
}

.mobile-action-buttons {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 12px;
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
}

.mobile-action-button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 12px 8px;
  border: none;
  border-radius: 12px;
  font-size: 0.85rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  min-height: 48px;
  color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.mobile-action-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.mobile-action-button.edit {
  background-color: #16a085;
}

.mobile-action-button.stats {
  background-color: #5048c4;
}

.mobile-action-button.time {
  background-color: #2ecc71;
}

.mobile-action-button.publish {
  background-color: #cc2e38;
}

.mobile-action-button.view-feedback {
  background-color: #6f42c1;
}

.mobile-action-button:disabled {
  background-color: #e9ecef;
  color: #6c757d;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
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

@media (max-width: 1100px) {
  .exercise-list-container {
    padding: 25px 16px;
    background: #f5f7fa;
    padding-left: 16px;
    padding-right: 16px;
    max-width: 100vw;
    overflow-x: hidden;
  }

  .header-section {
    flex-direction: column;
    align-items: stretch;
    gap: 25px;
    margin-bottom: 35px;
  }

  .header-section h1 {
    font-size: 1.8rem;
    text-align: center;
    padding-right: 0;
    margin-bottom: 10px;
  }

   .header-section h1::after {
    left: 50%;
    transform: translateX(-50%);
    width: 60px;
  }

  .create-button {
    margin-left: 0;
    width: 100%;
    justify-content: center;
    padding: 18px 24px;
    font-size: 1.1rem;
    min-height: 56px;
    border-radius: 14px;
    font-weight: 600;
    box-shadow: 0 4px 12px rgba(67, 97, 238, 0.3);
  }

  .search-bar {
    flex-direction: column;
    gap: 18px;
    margin-bottom: 25px;
  }

  .search-input {
    padding: 16px 20px;
    font-size: 16px;
    border-radius: 12px;
    border: 2px solid #e1e5e9;
    background: white;
  }

  .filter-container {
    min-width: auto;
    width: 100%;
  }

  /* Custom dropdown mobile styles */
  .dropdown-trigger {
    padding: 16px 20px;
    font-size: 16px;
    border-radius: 12px;
    border: 2px solid #e1e5e9;
    min-height: 52px;
  }

  .dropdown-text {
    font-size: 16px;
  }

  .dropdown-arrow {
    font-size: 0.9rem;
  }

  .dropdown-menu {
    border-radius: 0 0 12px 12px;
    max-height: 180px;
  }

  .dropdown-item {
    padding: 14px 20px;
    font-size: 16px;
  }

  /* Switch to mobile view on tablets and smaller */
  .desktop-view {
    display: none;
  }

  .mobile-view {
    display: block;
  }

  /* Mobile view spacing */
  .exercises-mobile-view {
    display: flex;
    gap: 25px;
  }

  /* Mobile topic and card optimizations */
  .topic-header {
    padding: 20px 24px;
  }

  .topic-title {
    font-size: 1.2rem;
  }

  .exercise-count {
    font-size: 0.9rem;
  }

  .topic-exercises {
    padding: 20px;
  }

  .exercise-card {
    margin-bottom: 14px;
  }

  .exercise-card-header {
    padding: 18px 20px;
  }

  .exercise-title {
    font-size: 1.05rem;
  }

  .exercise-card-details {
    padding: 0 20px 20px 20px;
  }

  .exercise-info-grid {
    padding: 14px;
    margin-bottom: 20px;
  }

  .exercise-actions {
    padding: 18px;
  }

  .mobile-action-buttons {
    grid-template-columns: repeat(auto-fit, minmax(100px, 1fr));
    gap: 8px;
  }

  .mobile-action-button {
    padding: 12px 8px;
    font-size: 0.8rem;
    min-height: 44px;
    gap: 4px;
  }
}

@media (max-width: 480px) {
  .exercise-list-container {
    padding: 20px 12px;
    background: #f5f7fa;
    padding-left: 12px;
    padding-right: 12px;
    max-width: 100vw;
    overflow-x: hidden;
  }

  .header-section {
    gap: 20px;
    margin-bottom: 30px;
  }

  .header-section h1 {
    font-size: 1.7rem;
  }

  .header-section h1::after {
    width: 50px;
  }

  .create-button {
    padding: 20px 24px;
    font-size: 1.15rem;
    min-height: 60px;
    border-radius: 16px;
    font-weight: 700;
    box-shadow: 0 6px 16px rgba(67, 97, 238, 0.4);
  }

  .search-bar {
    gap: 20px;
    margin-bottom: 30px;
  }

  .search-input {
    padding: 18px 20px;
    font-size: 16px;
    border-radius: 14px;
    border: 2px solid #e1e5e9;
  }

  /* Custom dropdown small mobile styles */
  .dropdown-trigger {
    padding: 18px 20px;
    font-size: 16px;
    border-radius: 14px;
    border: 2px solid #e1e5e9;
    min-height: 56px;
  }

  .dropdown-text {
    font-size: 16px;
    font-weight: 500;
  }

  .dropdown-arrow {
    font-size: 1rem;
  }

  .dropdown-menu {
    border-radius: 0 0 14px 14px;
    max-height: 160px;
  }

  .dropdown-item {
    padding: 16px 20px;
    font-size: 16px;
  }

  /* Mobile view spacing */
  .exercises-mobile-view {
    gap: 30px;
  }

  /* Small mobile optimizations */
  .topic-group {
    border-radius: 20px;
    box-shadow: 0 6px 24px rgba(0, 0, 0, 0.1);
  }

  .topic-header {
    padding: 18px 20px;
  }

  .topic-title {
    font-size: 1.15rem;
  }

  .exercise-count {
    font-size: 0.85rem;
  }

  .topic-exercises {
    padding: 18px;
  }

  .exercise-card {
    border-radius: 16px;
    margin-bottom: 12px;
  }

  .exercise-card-header {
    padding: 16px 18px;
  }

  .exercise-title {
    font-size: 1rem;
  }

  .exercise-card-details {
    padding: 0 18px 18px 18px;
  }

  .exercise-info-grid {
    padding: 16px;
    margin-bottom: 18px;
  }

  .exercise-actions {
    padding: 16px;
  }

  .mobile-action-buttons {
    grid-template-columns: 1fr;
    gap: 10px;
    width: 100%;
  }

  .mobile-action-button {
    padding: 16px 12px;
    font-size: 0.9rem;
    min-height: 52px;
    border-radius: 14px;
    gap: 8px;
    font-weight: 600;
    width: 100%;
    max-width: 100%;
  }

  .info-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
    padding: 10px 0;
  }

  .info-label {
    font-size: 0.85rem;
  }

  .info-value {
    font-size: 0.9rem;
    font-weight: 500;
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