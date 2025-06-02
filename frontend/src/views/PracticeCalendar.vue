<template>
  <div class="practice-calendar">
    <h1>Practice Calendar</h1>
    <div class="calendar-layout">
      <div class="calendar-container">
        <Calendar
          :attributes="calendarAttributes"
          :masks="masks"
          is-expanded
          trim-weeks
          :first-day-of-week="1"
          :theme="theme"
          locale="en-US"
          @update:from-page="updateCurrentMonth"
        />
      </div>
      <div class="exercise-list">
        <div v-if="currentMonthExercises.length === 0" class="no-exercises">
          No exercises scheduled for this month
        </div>
        <div v-else class="exercise-items">
          <div v-for="exercise in sortedMonthExercises" 
               :key="exercise.id" 
               class="exercise-item" 
               :class="{ 
                 'expired': isExpired(exercise.endTime),
                 'clickable': !isExpired(exercise.endTime)
               }"
               @click="!isExpired(exercise.endTime) && navigateToExercise(exercise.id)">
            <div class="exercise-title">{{ exercise.title }}</div>
            <div class="exercise-duration">
              {{ formatDate(exercise.startTime) }} - {{ formatDate(exercise.endTime) }}
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { Calendar } from 'v-calendar'
import 'v-calendar/style.css'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()

const masks = {
  weekdays: 'WWW',
  title: 'MMMM YYYY',
}

// Define calendar theme
const theme = {
  dayContent: {
    height: '100%',
  },
  dayCell: {
    height: '100%',
  },
}

// Define available colors array
const colors = ['blue', 'green', 'red', 'purple', 'orange', 'teal', 'pink']

// Generate color based on exercise ID
const getColorForExercise = (id) => {
  const hash = id.split('').reduce((acc, char) => {
    return char.charCodeAt(0) + ((acc << 5) - acc)
  }, 0)
  return colors[Math.abs(hash) % colors.length]
}

const calendarAttributes = ref([])
const currentMonth = ref('')
const exercises = ref([])

// Format date to readable string
const formatDate = (date) => {
  return new Date(date).toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric'
  })
}

// Update current month when calendar page changes
const updateCurrentMonth = (page) => {
  currentMonth.value = page.toLocaleDateString('en-US', { month: 'long', year: 'numeric' })
}

// Get exercises for current month
const currentMonthExercises = computed(() => {
  if (!currentMonth.value) return []
  
  const [month, year] = currentMonth.value.split(' ')
  const monthIndex = new Date(`${month} 1, ${year}`).getMonth()
  const yearNum = parseInt(year)
  
  return exercises.value.filter(exercise => {
    const startDate = new Date(exercise.startTime)
    const endDate = new Date(exercise.endTime)
    return (startDate.getMonth() === monthIndex && startDate.getFullYear() === yearNum) ||
           (endDate.getMonth() === monthIndex && endDate.getFullYear() === yearNum)
  })
})

// Sort exercises by end time (from farthest to nearest)
const sortedMonthExercises = computed(() => {
  return [...currentMonthExercises.value].sort((a, b) => {
    return new Date(a.endTime) - new Date(b.endTime)
  })
})

// Check if exercise is expired
const isExpired = (endTime) => {
  return new Date(endTime) < new Date()
}

// Fetch practice data from backend
const fetchPracticeData = async () => {
  try {
    const response = await axios.get('/api/exercises')
    exercises.value = response.data
    
    // Convert exercise data to calendar attributes
    calendarAttributes.value = exercises.value.map(exercise => ({
      key: exercise.id,
      highlight: {
        color: isExpired(exercise.endTime) ? 'gray' : getColorForExercise(exercise.id),
        fillMode: 'light',
        contentStyle: {
          height: '4px',
          marginTop: '2px',
          marginBottom: '2px',
          opacity: isExpired(exercise.endTime) ? '0.5' : '1',
        },
      },
      dates: {
        start: new Date(exercise.startTime),
        end: new Date(exercise.endTime),
      },
      popover: {
        label: exercise.title || 'Exercise',
      },
    }))
    
    // Set initial month
    if (calendarAttributes.value.length > 0) {
      const firstDate = new Date(calendarAttributes.value[0].dates.start)
      currentMonth.value = firstDate.toLocaleDateString('en-US', { month: 'long', year: 'numeric' })
    }
  } catch (error) {
    console.error('Failed to fetch exercise data:', error)
  }
}

// Navigate to exercise detail page
const navigateToExercise = (exerciseId) => {
  router.push(`/exercise/${exerciseId}`)
}

onMounted(() => {
  fetchPracticeData()
})
</script>

<style scoped>
.practice-calendar {
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  min-height: 100vh;
}

.calendar-layout {
  display: flex;
  gap: 20px;
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
  position: relative;
}

.calendar-container {
  flex: 1;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 20px;
  height: fit-content;
  align-self: flex-start;
}

.exercise-list {
  width: 300px;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  max-height: calc(100vh - 100px);
  overflow-y: auto;
}

h1 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  width: 100%;
}

h2 {
  color: #333;
  margin-bottom: 20px;
  font-size: 1.2em;
  position: sticky;
  top: 0;
  background: white;
  padding: 10px 0;
  z-index: 1;
}

.no-exercises {
  color: #666;
  font-style: italic;
}

.exercise-items {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.exercise-item {
  padding: 10px;
  border-radius: 4px;
  background: #f5f5f5;
  transition: all 0.3s ease;
}

.exercise-item.clickable {
  cursor: pointer;
}

.exercise-item.clickable:hover {
  background: #e8e8e8;
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.exercise-item.expired {
  background: #e0e0e0;
  opacity: 0.7;
  cursor: not-allowed;
}

.exercise-item.expired:hover {
  background: #e0e0e0;
  transform: none;
  box-shadow: none;
}

.exercise-item.expired .exercise-title {
  color: #666;
}

.exercise-item.expired .exercise-duration {
  color: #999;
}

.exercise-title {
  font-weight: bold;
  margin-bottom: 5px;
}

.exercise-duration {
  font-size: 0.9em;
  color: #666;
}

:deep(.vc-container) {
  width: 100%;
  margin: 0 auto;
}

:deep(.vc-day-content) {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
}

:deep(.vc-highlight) {
  width: 100%;
  margin: 2px 0;
}

.exercise-list::-webkit-scrollbar {
  width: 6px;
}

.exercise-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.exercise-list::-webkit-scrollbar-thumb {
  background: #888;
  border-radius: 3px;
}

.exercise-list::-webkit-scrollbar-thumb:hover {
  background: #555;
}
</style> 