<template>
    <div class="exercise-list-container">
      <div class="header-section">
        <h1>Exercise Management</h1>
        <button 
          @click="openCreateExerciseModal" 
          class="create-button"
          style="cursor: pointer !important; pointer-events: auto !important; min-height: 45px; z-index: 100;"
        >
          Create Exercise
        </button>
      </div>
  
      <!-- Create Exercise Modal -->
      <div v-if="showCreateModal" class="modal-backdrop">
        <div class="modal-content">
          <h2>Create New Exercise</h2>
          
          <div class="form-group">
            <label for="title">Title</label>
            <input 
              type="text" 
              id="title" 
              v-model="newExercise.title" 
              placeholder="Enter exercise title" 
              class="form-input"
            />
          </div>
          
          <div class="form-group">
            <label for="description">Description</label>
            <textarea 
              id="description" 
              v-model="newExercise.description" 
              placeholder="Enter exercise description" 
              class="form-textarea"
              rows="4"
            ></textarea>
          </div>
          
          <div class="form-group">
            <label for="topic">Topic</label>
            <select 
              id="topic" 
              v-model="newExercise.topicId" 
              class="form-select"
            >
              <option value="" disabled>Select a topic</option>
              <option v-for="topic in topicsStore.topics" :key="topic.id" :value="topic.id">
                {{ topic.name }}
              </option>
            </select>
          </div>
          
          <div class="modal-actions">
            <button @click="closeCreateModal" class="cancel-button">Cancel</button>
            <button 
              @click="createNewExercise" 
              class="confirm-button"
              :disabled="!isFormValid || isCreating"
            >
              <span v-if="isCreating">Creating...</span>
              <span v-else>Create Exercise</span>
            </button>
          </div>
        </div>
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
                  <span :class="['status-badge', exercise.draft ? 'draft' : 'published']">
                    {{ exercise.draft ? 'Draft' : 'Published' }}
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
  
  export default defineComponent({
    name: 'TeacherExercisePage',
    setup() {
      const router = useRouter();
      const topicsStore = useTeacherTopicsStore();
      const loading = ref(true);
      const error = ref(null);
      const searchQuery = ref('');
      const selectedTopic = ref('');
      const showCreateModal = ref(false);
      const isCreating = ref(false);
      const newExercise = ref({
        title: '',
        description: '',
        topicId: ''
      });
  
      const isFormValid = computed(() => {
        return newExercise.value.title.trim() !== '' && 
               newExercise.value.description.trim() !== '' && 
               newExercise.value.topicId !== '';
      });
  
      const openCreateExerciseModal = () => {
        if (topicsStore.topics.length === 0) {
          error.value = 'No available topics, please create a topic first';
          return;
        }
        
        // Set default topic if available
        if (topicsStore.topics.length > 0 && !newExercise.value.topicId) {
          newExercise.value.topicId = topicsStore.topics[0].id;
        }
        
        showCreateModal.value = true;
      };
      
      const closeCreateModal = () => {
        showCreateModal.value = false;
        // Reset form
        newExercise.value = {
          title: '',
          description: '',
          topicId: topicsStore.topics.length > 0 ? topicsStore.topics[0].id : ''
        };
      };
      
      const createNewExercise = async () => {
        if (!isFormValid.value) return;
        
        try {
          isCreating.value = true;
          
          // Use the store method to create the exercise with the title and description
          const result = await topicsStore.createEmptyExercise(
            newExercise.value.topicId, 
            newExercise.value.title,
            newExercise.value.description
          );
          
          if (result) {
            closeCreateModal();
            await loadExercises(); // Refresh the list
            router.push(`/teacher/exercises/${result.id}/edit`);
          }
        } catch (err) {
          console.error('Failed to create exercise:', err);
          error.value = err.message || 'Failed to create exercise';
        } finally {
          isCreating.value = false;
        }
      };
  
      const loadExercises = async () => {
        try {
          loading.value = true;
          error.value = null;
          await topicsStore.fetchTopics();
          
          // Check if exercises were successfully fetched
          if (exercises.value.length === 0) {
            console.warn('No exercises found');
          }
        } catch (err) {
          console.error('Failed to load exercises:', err);
          error.value = err.message || 'Failed to load exercises';
          // If authentication error, redirect to login page
          if (err.response?.status === 401 || err.response?.status === 403) {
            window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
            return;
          }
        } finally {
          loading.value = false;
        }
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
  
      const exercises = computed(() => {
        console.log('Calculate exercise list, topics:', topicsStore.topics);
        
        return topicsStore.topics.flatMap(topic => {
          // Check if items exists and is an array
          if (!topic.items || !Array.isArray(topic.items)) {
            console.warn(`The items of topic ${topic.name} is not an array:`, topic.items);
            return [];
          }
          
          return topic.items
            // Use more reliable type detection
            .filter(item => {
              const isExercise = 
                (item.type && item.type === 'Exercise') || 
                ('draft' in item) || 
                (item.className && item.className.includes('Exercise'));
                
              if (isExercise) {
                console.log('Found exercise:', item);
              }
              return isExercise;
            })
            .map(item => {
              const exercise = {
                id: item.id,
                name: item.title || item.name,
                topicName: topic.name,
                draft: item.draft || false
              };
              console.log('Converted exercise:', exercise);
              return exercise;
            });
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
        editExercise,
        viewStats,
        publishExercise,
        showError,
        topicsStore,
        showCreateModal,
        newExercise,
        isCreating,
        isFormValid,
        openCreateExerciseModal,
        closeCreateModal,
        createNewExercise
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
  
  /* Modal styles */
  .modal-backdrop {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.5);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 1000;
  }
  
  .modal-content {
    background-color: white;
    border-radius: 12px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
    width: 90%;
    max-width: 500px;
    padding: 30px;
    animation: fadeIn 0.3s ease-out;
  }
  
  .modal-content h2 {
    margin-top: 0;
    margin-bottom: 24px;
    color: #2b2d42;
    font-size: 1.8rem;
    text-align: center;
    position: relative;
  }
  
  .modal-content h2::after {
    content: '';
    position: absolute;
    bottom: -8px;
    left: 50%;
    transform: translateX(-50%);
    width: 60px;
    height: 3px;
    background: linear-gradient(90deg, #4361ee, #3a0ca3);
    border-radius: 3px;
  }
  
  .form-group {
    margin-bottom: 20px;
    width: 100%;
    box-sizing: border-box;
  }
  
  .form-group label {
    display: block;
    margin-bottom: 8px;
    font-weight: 600;
    color: #495057;
  }
  
  .form-input,
  .form-textarea,
  .form-select {
    width: 100%;
    padding: 12px 16px;
    border: 2px solid #e9ecef;
    border-radius: 8px;
    font-size: 1rem;
    transition: all 0.3s ease;
    box-sizing: border-box;
    display: block;
    max-width: 100%;
    min-width: 100%;
  }
  
  .form-input:focus,
  .form-textarea:focus,
  .form-select:focus {
    outline: none;
    border-color: #4361ee;
    box-shadow: 0 0 0 3px rgba(67, 97, 238, 0.1);
  }
  
  .modal-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    margin-top: 24px;
  }
  
  .cancel-button {
    padding: 10px 20px;
    border: 2px solid #e9ecef;
    background-color: white;
    color: #6c757d;
    border-radius: 8px;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s ease;
  }
  
  .cancel-button:hover {
    background-color: #f8f9fa;
    border-color: #dee2e6;
  }
  
  .confirm-button {
    padding: 10px 20px;
    border: none;
    background-color: #4361ee;
    color: white;
    border-radius: 8px;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s ease;
  }
  
  .confirm-button:hover:not(:disabled) {
    background-color: #3a0ca3;
    transform: translateY(-2px);
  }
  
  .confirm-button:disabled {
    background-color: #a5b4fc;
    cursor: not-allowed;
  }
  
  @keyframes fadeIn {
    from {
      opacity: 0;
      transform: translateY(-20px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }
  </style> 