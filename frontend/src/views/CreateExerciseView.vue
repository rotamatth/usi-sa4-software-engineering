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
        <div class="form-group topic-select-group">
          <label for="topic">Select a topic</label>
          <div class="custom-dropdown" :class="{ 'is-open': dropdownOpen }">
            <div
              class="dropdown-trigger"
              @click="toggleDropdown"
              :class="{ 'has-value': exerciseData.topicId }"
            >
              <span class="dropdown-text">
                {{ selectedTopicName || 'Please select a topic' }}
              </span>
              <span class="dropdown-arrow" :class="{ 'rotated': dropdownOpen }">▼</span>
            </div>
            <div v-if="dropdownOpen" class="dropdown-menu">
              <div
                v-for="topic in topics"
                :key="topic.id"
                class="dropdown-item"
                @click="selectTopic(topic)"
                :class="{ 'selected': exerciseData.topicId === topic.id }"
              >
                {{ topic.name }}
              </div>
            </div>
          </div>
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
  import { ref, onMounted, onUnmounted, computed } from 'vue'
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

  const dropdownOpen = ref(false)

  const selectedTopicName = computed(() => {
    const selectedTopic = topics.value.find(topic => topic.id === exerciseData.value.topicId)
    return selectedTopic ? selectedTopic.name : ''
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
  
  const toggleDropdown = () => {
    dropdownOpen.value = !dropdownOpen.value
  }

  const selectTopic = (topic) => {
    exerciseData.value.topicId = topic.id
    dropdownOpen.value = false
    // Clear validation error when topic is selected
    if (validationErrors.value.topicId) {
      validationErrors.value.topicId = ''
    }
  }

  // Close dropdown when clicking outside
  const closeDropdownOnClickOutside = (event) => {
    if (!event.target.closest('.custom-dropdown')) {
      dropdownOpen.value = false
    }
  }

  onMounted(() => {
    loadTopics()
    document.addEventListener('click', closeDropdownOnClickOutside)
  })

  onUnmounted(() => {
    document.removeEventListener('click', closeDropdownOnClickOutside)
  })
  </script>
  
  <style scoped>
  .create-exercise {
    max-width: 600px;
    margin: 0 auto;
    padding: 2rem;

    @media (max-width: 768px) {
      padding: 1rem;
      max-width: 100%;
    }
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
    position: relative;

    @media (max-width: 768px) {
      padding: 1.5rem;
      border-radius: 12px;
      box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
    }
  }
  
  .form-group {
    margin-bottom: 1.5rem;
    position: relative;

    @media (max-width: 768px) {
      margin-bottom: 2rem;
      z-index: 1;
    }
  }

  .topic-select-group {
    position: relative;
    z-index: 5;

    @media (max-width: 768px) {
      margin-bottom: 1.5rem;
      position: relative;
      z-index: 5;
    }
  }

  .topic-select-group .custom-dropdown.is-open {
    z-index: 10000;
  }
  
  label {
    display: block;
    margin-bottom: 0.5rem;
    color: #2c3e50;
    font-weight: 500;
  }
  
  /* Custom Dropdown Styles */
  .custom-dropdown {
    position: relative;
    width: 100%;
    z-index: 10;
  }

  .custom-dropdown.is-open {
    z-index: 10000;
  }

  .dropdown-trigger {
    width: 100%;
    padding: 0.75rem;
    border: 1px solid #ddd;
    border-radius: 4px;
    font-size: 1rem;
    color: #2c3e50;
    background-color: white;
    box-sizing: border-box;
    cursor: pointer;
    display: flex;
    justify-content: space-between;
    align-items: center;
    transition: all 0.2s ease;

    @media (max-width: 768px) {
      padding: 1rem;
      font-size: 1.2rem;
      border-radius: 8px;
      min-height: 50px;
      border: 2px solid #ddd;
    }
  }

  .dropdown-trigger:hover {
    border-color: #bbb;
  }

  .dropdown-trigger.has-value {
    color: #2c3e50;
  }

  .dropdown-text {
    flex: 1;
    text-align: left;
    color: inherit;
  }

  .dropdown-trigger:not(.has-value) .dropdown-text {
    color: #999;
  }

  .dropdown-arrow {
    margin-left: 0.5rem;
    transition: transform 0.2s ease;
    font-size: 0.8rem;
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
    border: 1px solid #ddd;
    border-top: none;
    border-radius: 0 0 4px 4px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    z-index: 9999;
    max-height: 200px;
    overflow-y: auto;

    @media (max-width: 768px) {
      border-radius: 0 0 8px 8px;
      max-height: 250px;
      border: 2px solid #ddd;
      border-top: none;
      box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
      z-index: 99999;
    }
  }

  .dropdown-item {
    padding: 0.75rem;
    cursor: pointer;
    transition: background-color 0.2s ease;
    border-bottom: 1px solid #f0f0f0;

    @media (max-width: 768px) {
      padding: 1rem;
      font-size: 1.2rem;
      line-height: 1.4;
    }
  }

  .dropdown-item:hover {
    background-color: #f8f9fa;
  }

  .dropdown-item.selected {
    background-color: #e3f2fd;
    color: #1976d2;
    font-weight: 500;
  }

  .dropdown-item:last-child {
    border-bottom: none;
  }

  .custom-dropdown.is-open .dropdown-trigger {
    border-color: #1976d2;
    border-radius: 4px 4px 0 0;

    @media (max-width: 768px) {
      border-radius: 8px 8px 0 0;
    }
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

    @media (max-width: 768px) {
      flex-direction: column;
      gap: 0.75rem;
      margin-top: 1.5rem;
    }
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

    @media (max-width: 768px) {
      padding: 1rem 1.5rem;
      font-size: 1.1rem;
      font-weight: 600;
      border-radius: 8px;
      min-height: 50px;
    }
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