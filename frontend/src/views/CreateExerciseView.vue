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
    
    <form v-else @submit.prevent="createExercise" class="exercise-form">
      <div class="form-group">
        <label for="topic">Select Topic</label>
        <select 
          id="topic" 
          v-model="exerciseData.topicId" 
          required
          :disabled="loading"
        >
          <option value="">Please select a topic</option>
          <option v-for="topic in topics" :key="topic.id" :value="topic.id">
            {{ topic.name }}
          </option>
        </select>
      </div>
      
      <div class="form-actions">
        <button 
          type="submit" 
          :disabled="loading || !exerciseData.topicId"
          class="create-button"
        >
          {{ loading ? 'Creating...' : 'Create Exercise' }}
        </button>
        <button 
          type="button" 
          @click="router.back()" 
          class="cancel-button"
          :disabled="loading"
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
import { useTopicsStore } from '../stores/topics'

const router = useRouter()
const topicsStore = useTopicsStore()

const loading = ref(false)
const error = ref(null)
const topics = ref([])

const exerciseData = ref({
  topicId: ''
})

const loadTopics = async () => {
  try {
    loading.value = true
    error.value = null
    await topicsStore.fetchTopics()
    topics.value = topicsStore.topics
  } catch (err) {
    console.error('Error loading topics:', err)
    error.value = 'Failed to load topics, please try again'
  } finally {
    loading.value = false
  }
}

const createExercise = async () => {
  if (!exerciseData.value.topicId) {
    error.value = 'Please select a topic'
    return
  }

  try {
    loading.value = true
    error.value = null

    const newExercise = await topicsStore.createEmptyExercise(exerciseData.value.topicId)
    router.push(`/teacher/exercises/${newExercise.id}/edit`)
  } catch (err) {
    console.error('Error creating exercise:', err)
    error.value = err.message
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
}

select:disabled {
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
}

button:disabled {
  opacity: 0.7;
  cursor: not-allowed !important;
}

.create-button {
  background-color: #3498db;
  color: white;
  flex: 1;
  cursor: pointer !important;
}

.create-button:hover:not(:disabled) {
  background-color: #2980b9;
  cursor: pointer !important;
}

.cancel-button {
  background-color: #e74c3c;
  color: white;
  cursor: pointer !important;
}

.cancel-button:hover:not(:disabled) {
  background-color: #c0392b;
  cursor: pointer !important;
}
</style> 