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
          :disabled="loading || newTopicName.length > 0"
        >
          <option value="">Please select a topic</option>
          <option v-for="topic in topics" :key="topic.id" :value="topic.id">
            {{ topic.name }}
          </option>
        </select>
      </div>
      
      <div class="form-group">
        <label for="newTopicName">Or Create New Topic</label>
        <input 
          id="newTopicName" 
          v-model="newTopicName" 
          type="text" 
          placeholder="Enter new topic name"
          :disabled="loading || exerciseData.topicId !== ''"
          class="topic-input"
        />
      </div>
      
      <div class="form-actions">
        <button 
          type="submit" 
          :disabled="loading || (!exerciseData.topicId && !newTopicName)"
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
const newTopicName = ref('')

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
  if (!exerciseData.value.topicId && !newTopicName.value) {
    error.value = 'Please select a topic or create a new one'
    return
  }

  try {
    loading.value = true
    error.value = null
    
    let topicId = exerciseData.value.topicId
    
    // 如果没有选择现有主题，则创建新主题
    if (!topicId && newTopicName.value) {
      console.log('Creating new topic:', newTopicName.value)
      const newTopic = await topicsStore.createTopic({ name: newTopicName.value })
      
      if (!newTopic || !newTopic.id) {
        console.error('Failed to create topic: No topic returned')
        error.value = 'Failed to create topic: No topic returned from server'
        return
      }
      
      console.log('Created new topic with ID:', newTopic.id)
      topicId = newTopic.id
    }

    console.log('Creating exercise for topic:', topicId)
    const newExercise = await topicsStore.createEmptyExercise(topicId)
    console.log('Received exercise from store:', newExercise)
    
    if (!newExercise) {
      console.error('Failed to create exercise: No exercise returned')
      error.value = 'Failed to create exercise: No exercise returned from server'
      return
    }
    
    if (!newExercise.id) {
      console.error('Failed to create exercise: No ID returned', newExercise)
      error.value = 'Failed to create exercise: No ID returned from server'
      return
    }
    
    console.log('Created new exercise with ID:', newExercise.id)
    router.push(`/teacher/exercises/${newExercise.id}/edit`)
  } catch (err) {
    console.error('Error creating exercise:', err)
    error.value = err.message || 'Failed to create exercise'
    if (err.response?.status === 401 || err.response?.status === 403) {
      window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id'
      return
    }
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

.topic-input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  background-color: white;
  transition: border-color 0.3s ease;
}

.topic-input:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 2px rgba(52, 152, 219, 0.2);
}

.topic-input:disabled {
  background-color: #f5f5f5;
  cursor: not-allowed;
}

select {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  color: #2c3e50;
  background-color: white;
  transition: border-color 0.3s ease;
}

select:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 2px rgba(52, 152, 219, 0.2);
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