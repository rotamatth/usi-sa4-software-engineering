<template>
    <div class="create-exercise">
      <h1>Create New Exercise</h1>
      
      <div v-if="loading" class="loading">
        <div class="spinner"></div>
        <p>Loading topics...</p>
      </div>
      
      <div v-else-if="error" class="error">
        <p>{{ error }}</p>
        <button @click="loadTopics">Retry</button>
      </div>
      
      <form v-else class="exercise-form" @submit.prevent="validateAndCreateExercise">
        <div class="form-group">
          <label for="topic">Select a topic</label>
          <select 
            id="topic" 
            v-model="exerciseData.topicId" 
            required
          >
            <option value="">Please select a topic</option>
            <option v-for="topic in topics" :key="topic.id" :value="topic.id">
              {{ topic.name }}
            </option>
          </select>
          <div v-if="validationErrors.topicId" class="error-text">{{ validationErrors.topicId }}</div>
        </div>
        
        <div class="form-group">
          <label for="title">Exercise Title <span class="required">*</span></label>
          <input 
            id="title" 
            v-model="exerciseData.title" 
            type="text" 
            placeholder="Enter exercise title"
            required
          />
          <div v-if="validationErrors.title" class="error-text">{{ validationErrors.title }}</div>
        </div>
        
        <div class="form-group">
          <label for="description">Exercise Description <span class="required">*</span></label>
          <textarea 
            id="description" 
            v-model="exerciseData.description" 
            rows="3" 
            placeholder="Enter exercise description"
            required
          ></textarea>
          <div v-if="validationErrors.description" class="error-text">{{ validationErrors.description }}</div>
        </div>
        
        <div class="form-actions">
          <button 
            type="submit" 
            :disabled="loading"
            class="create-button"
            style="cursor: pointer !important; pointer-events: auto !important;"
          >
            {{ loading ? 'Creating...' : 'Create Exercise' }}
          </button>
          <button 
            type="button" 
            @click="router.back()" 
            class="cancel-button"
            style="cursor: pointer !important; pointer-events: auto !important;"
          >
            Cancel
          </button>
        </div>
      </form>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { useTeacherTopicsStore } from '../stores/TeacherTopicsStore'
  
  const router = useRouter()
  const topicsStore = useTeacherTopicsStore()
  
  const loading = ref(false)
  const error = ref(null)
  const topics = ref([])
  
  const exerciseData = ref({
    topicId: '',
    title: '',
    description: ''
  })
  
  const validationErrors = ref({
    topicId: '',
    title: '',
    description: ''
  })
  
  const loadTopics = async () => {
    try {
      loading.value = true
      error.value = null
      console.log('Begin to load topics...')
      await topicsStore.fetchTopics()
      topics.value = topicsStore.topics
      console.log('Loaded topics:', topics.value)
    } catch (err) {
      console.error('Failed to load topics:', err)
      error.value = 'Failed to load topics, please try again'
    } finally {
      loading.value = false
    }
  }
  
  const validateAndCreateExercise = () => {
    // Reset validation errors
    validationErrors.value = {
      topicId: '',
      title: '',
      description: ''
    }
    
    let isValid = true
    
    // Validate topic selection
    if (!exerciseData.value.topicId) {
      validationErrors.value.topicId = 'Please select a topic'
      isValid = false
    }
    
    // Validate title
    if (!exerciseData.value.title.trim()) {
      validationErrors.value.title = 'Exercise title is required'
      isValid = false
    }
    
    // Validate description
    if (!exerciseData.value.description.trim()) {
      validationErrors.value.description = 'Exercise description is required'
      isValid = false
    }
    
    if (isValid) {
      createExercise()
    }
  }
  
  const createExercise = async () => {
    try {
      loading.value = true
      error.value = null
      console.log('Begin to create exercise, topic ID:', exerciseData.value.topicId)
  
      const newExercise = await topicsStore.createEmptyExercise(
        exerciseData.value.topicId,
        {
          title: exerciseData.value.title,
          description: exerciseData.value.description
        }
      )
      console.log('Exercise created, new exercise:', newExercise)
      router.push(`/teacher/exercises/${newExercise.id}/edit?source=exercises`)
    } catch (err) {
      console.error('Failed to create exercise:', err)
      error.value = err.message || 'Failed to create exercise, please try again'
    } finally {
      loading.value = false
    }
  }
  
  onMounted(() => {
    loadTopics()
  })
  </script>
  
  <style scoped>
  .create-exercise {
    max-width: 600px;
    margin: 0 auto;
    padding: 2rem;
  }
  
  h1 {
    margin-bottom: 2rem;
    color: #2c3e50;
  }
  
  .loading {
    text-align: center;
    padding: 2rem;
  }
  
  .spinner {
    width: 40px;
    height: 40px;
    margin: 0 auto 1rem;
    border: 4px solid #f3f3f3;
    border-top: 4px solid #3498db;
    border-radius: 50%;
    animation: spin 1s linear infinite;
  }
  
  @keyframes spin {
    0% { transform: rotate(0deg); }
    100% { transform: rotate(360deg); }
  }
  
  .error {
    color: #e74c3c;
    text-align: center;
    padding: 1rem;
    margin-bottom: 1rem;
    background-color: #fdf3f2;
    border-radius: 4px;
  }
  
  .exercise-form {
    background: white;
    padding: 2rem;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }
  
  .form-group {
    margin-bottom: 1.5rem;
  }
  
  label {
    display: block;
    margin-bottom: 0.5rem;
    color: #2c3e50;
    font-weight: 500;
  }
  
  select {
    width: 100%;
    padding: 0.75rem;
    border: 1px solid #ddd;
    border-radius: 4px;
    font-size: 1rem;
    color: #2c3e50;
    background-color: white;
    box-sizing: border-box;
    -webkit-appearance: none;  
    -moz-appearance: none;     
    appearance: none;          
    background-image: url("data:image/svg+xml;charset=utf-8,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24'%3E%3Cpath fill='%232c3e50' d='M7 10l5 5 5-5z'/%3E%3C/svg%3E");
    background-repeat: no-repeat;
    background-position: right 0.75rem center;
  }
  
  select:disabled {
    background-color: #f5f5f5;
    cursor: not-allowed;
  }
  
  input, textarea {
    width: 100%;
    padding: 0.75rem;
    border: 1px solid #ddd;
    border-radius: 4px;
    font-size: 1rem;
    color: #2c3e50;
    background-color: white;
    box-sizing: border-box;
  }
  
  textarea {
    resize: vertical;
    min-height: 100px;
  }
  
  input:disabled, textarea:disabled {
    background-color: #f5f5f5;
    cursor: not-allowed;
  }
  
  .form-actions {
    display: flex;
    gap: 1rem;
    margin-top: 2rem;
  }
  
  button {
    padding: 0.75rem 1.5rem;
    border: none;
    border-radius: 4px;
    font-size: 1rem;
    cursor: pointer !important;
    transition: all 0.2s;
    min-height: 45px;
    color: white !important;
    pointer-events: auto !important;
  }
  
  button:disabled {
    opacity: 0.7;
    cursor: not-allowed !important;
    pointer-events: auto !important;
  }
  
  .create-button {
    background-color: #3498db;
    color: white;
    flex: 1;
  }
  
  .create-button:hover:not(:disabled) {
    background-color: #2980b9;
  }
  
  .cancel-button {
    background-color: #e74c3c;
    color: white;
  }
  
  .cancel-button:hover:not(:disabled) {
    background-color: #c0392b;
  }
  
  .error-text {
    color: #e74c3c;
    font-size: 0.85rem;
    margin-top: 0.5rem;
  }
  
  .required {
    color: #e74c3c;
  }
  </style> 