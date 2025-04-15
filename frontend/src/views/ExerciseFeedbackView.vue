<template>
  <div class="feedback-container">
    <div class="feedback-header">
      <h1>Exercise Feedback</h1>

      <div class="score-summary">
        <div class="score-circle">
          <svg width="120" height="120" viewBox="0 0 120 120">
            <circle cx="60" cy="60" r="50" fill="transparent" stroke="#e6e6e6" stroke-width="10" />
            <circle 
              cx="60" 
              cy="60" 
              r="50" 
              fill="transparent" 
              :stroke="scoreColor" 
              stroke-width="10" 
              stroke-dasharray="314" 
              :stroke-dashoffset="scoreOffset" 
              transform="rotate(-90 60 60)" 
            />
            <text x="60" y="65" text-anchor="middle" fill="#333" font-size="24">{{ score }}%</text>
          </svg>
        </div>

        <div class="score-message">
          <h2>{{ scoreMessage }}</h2>
          <p>You answered {{ correctCount }} questions correctly out of {{ totalQuestions }}</p>
        </div>
      </div>
    </div>

    <div class="feedback-content">
      <h2>Detailed Feedback</h2>

      <div v-if="loading">Loading feedback...</div>
      <div v-else-if="error">{{ error }}</div>
      <div v-else>
        <div 
          v-for="(item, index) in feedback" 
          :key="index" 
          class="question-feedback"
        >
          <div class="question-header">
            <div class="question-number">Question {{ index + 1 }}</div>
            <div class="question-status" :class="{ correct: item.isCorrect, incorrect: !item.isCorrect }">
              {{ item.isCorrect ? '✓ Correct' : '✗ Incorrect' }}
            </div>
          </div>

          <div class="question-text">{{ item.questionText }}</div>

          <!-- user's answer -->
          <div class="user-answer">
              <h4>Your Answer:</h4>
              <div>{{ formatUserAnswer(item) }}</div>
          </div>
        </div>
      </div>
    </div>

    <div class="feedback-actions">
      <button @click="goToExerciseList" class="action-button list">Back to Exercise List</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useFeedbackStore } from '@/stores/feedback'
import { useExerciseStore } from '@/stores/exercise'

const feedbackStore = useFeedbackStore()
const exerciseStore = useExerciseStore()
const route = useRoute()
const router = useRouter()

const attemptId = route.params.attemptId
const exercise = ref(null)
const exerciseId = computed(() => feedbackStore.feedbackData?.exerciseid)

onMounted(async () => {
  await feedbackStore.fetchFeedback(attemptId)
  
  // If we have an exercise ID, fetch the exercise to get the question options
  if (exerciseId.value) {
    exercise.value = await exerciseStore.fetchExercise(exerciseId.value)
  }
})

const feedback = computed(() => feedbackStore.feedback)
const loading = computed(() => feedbackStore.loading)
const error = computed(() => feedbackStore.error)

// score information
const score = computed(() => feedbackStore.score)
const scoreOffset = computed(() => 314 * (1 - score.value / 100))
const scoreColor = computed(() => {
  if (score.value >= 80) return '#4CAF50'
  if (score.value >= 60) return '#FFC107'
  return '#F44336'
})
const correctCount = computed(() => feedbackStore.correctCount)
const totalQuestions = computed(() => feedbackStore.totalQuestions)
const scoreMessage = computed(() => {
  if (score.value >= 90) return 'Excellent!'
  if (score.value >= 80) return 'Great job!'
  if (score.value >= 70) return 'Good work!'
  if (score.value >= 60) return 'Passed!'
  return 'Keep practicing!'
})

// Format user's answer to show the actual text instead of just indices
function formatUserAnswer(item) {
  if (!item || !item.frontendValue) {
    return 'No answer provided';
  }
  
  const questionType = item.questionType;
  
  // Find the corresponding question from the fetched exercise
  const question = findQuestionByText(item.questionText);
  
  switch (questionType) {
    case 'MULTIPLE_CHOICE':
      // For multiple choice, convert indices to actual option text
      if (Array.isArray(item.frontendValue)) {
        if (item.frontendValue.length === 0) {
          return 'No option selected';
        }
        
        if (question && Array.isArray(question.options)) {
          // Map indices to actual option text
          return item.frontendValue
            .map(index => {
              const idx = Number(index);
              return !isNaN(idx) && idx < question.options.length 
                ? question.options[idx] 
                : `Option ${index}`;
            })
            .join(', ');
        }
        // Fallback if we don't have the question data
        return item.frontendValue.join(', ');
      }
      return String(item.frontendValue);
      
    case 'TRUE_FALSE':
      // Simply show "True" or "False"
      if (item.frontendValue === true) return 'True';
      if (item.frontendValue === false) return 'False';
      return String(item.frontendValue);
      
    case 'SHORT_ANSWER':
      // For short answer, just return the text
      return typeof item.frontendValue === 'string' 
        ? item.frontendValue 
        : String(item.frontendValue);
      
    default:
      // Default case, try to extract a label or stringify
      if (item.frontendValue.label) {
        return item.frontendValue.label;
      }
      if (typeof item.frontendValue === 'object') {
        return JSON.stringify(item.frontendValue);
      }
      return String(item.frontendValue);
  }
}

// Helper function to find a question by its text
function findQuestionByText(questionText) {
  if (!exercise.value || !Array.isArray(exercise.value.questions)) {
    return null;
  }
  
  return exercise.value.questions.find(q => q.text === questionText);
}

function goToExerciseList() {
  router.push('/exercises');
}
</script>

<style scoped>
.feedback-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  font-family: Arial, sans-serif;
}

.feedback-header {
  text-align: center;
  margin-bottom: 40px;
}

.exercise-title {
  font-size: 1.2rem;
  color: #666;
  margin-bottom: 20px;
}

.score-summary {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 30px;
  margin-top: 30px;
}

.score-circle {
  width: 120px;
  height: 120px;
}

.score-message {
  text-align: left;
}

.score-message h2 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #333;
}

.feedback-content {
  margin-bottom: 40px;
}

.question-feedback {
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.question-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
}

.question-number {
  font-weight: bold;
  color: #555;
}

.question-status {
  font-weight: bold;
}

.question-status.correct {
  color: #4CAF50;
}

.question-status.incorrect {
  color: #F44336;
}

.question-text {
  font-size: 1.1rem;
  margin-bottom: 20px;
}

.user-answer {
  background-color: #fff;
  padding: 15px;
  border-radius: 6px;
  border: 1px solid #e0e0e0;
}

.user-answer h4 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #555;
}

.feedback-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 40px;
}

.action-button {
  padding: 12px 24px;
  border: none;
  border-radius: 4px;
  font-weight: bold;
  cursor: pointer;
  transition: background-color 0.3s;
}

.action-button.list {
  background-color: #2196F3;
  color: white;
}

.action-button.list:hover {
  background-color: #0b7dda;
}

@media (max-width: 768px) {
  .score-summary {
    flex-direction: column;
  }
}
</style>