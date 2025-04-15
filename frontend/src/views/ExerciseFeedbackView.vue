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

      <div v-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
        <p>Loading feedback...</p>
      </div>
      
      <div v-else-if="error" class="error-state">
        <div class="error-icon">❌</div>
        <p>{{ error }}</p>
        <button @click="retryFetch" class="retry-button">Try Again</button>
      </div>
      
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

          <div class="answer-section">
            <!-- User's answer -->
            <div class="user-answer">
              <h4>Your Answer:</h4>
              <div v-html="formatUserAnswer(item)"></div>
            </div>
            
            <!-- Correct answer -->
            <div v-if="!item.isCorrect" class="correct-answer">
              <h4>Correct Answer:</h4>
              <div v-html="formatCorrectAnswer(item)"></div>
            </div>
          </div>
          
          <div v-if="item.explanation" class="explanation">
            <h4>Explanation:</h4>
            <p>{{ item.explanation }}</p>
          </div>
        </div>
      </div>
    </div>

    <div class="feedback-actions">
      <button @click="retryExercise" class="action-button retry">🔁 Try Again</button>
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
  if (exerciseId.value) {
    exercise.value = await exerciseStore.fetchExercise(exerciseId.value)
  }
})

const feedback = computed(() => feedbackStore.feedback)
const loading = computed(() => feedbackStore.loading)
const error = computed(() => feedbackStore.error)

// Score information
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

// Enhanced display of user answers
function formatUserAnswer(item) {
  if (!item || !item.frontendValue) {
    return '<em>No answer provided</em>';
  }
  
  const questionType = item.questionType;
  
  switch (questionType) {
    case 'MULTIPLE_CHOICE':
      // Handle user's multiple choice answers
      if (Array.isArray(item.frontendValue)) {
        if (item.frontendValue.length === 0) {
          return '<em>No option selected</em>';
        }
        
        // Try to find the original question to get option text
        const question = findQuestion(item.questionId);
        if (question && question.options) {
          const selectedOptions = item.frontendValue.map(index => {
            // Make sure the index is a number and within bounds
            const optionIndex = parseInt(index);
            if (isNaN(optionIndex) || optionIndex >= question.options.length) {
              return `Option ${index}`;
            }
            return question.options[optionIndex];
          });
          
          return selectedOptions
            .map(option => `<div class="selected-option">${option}</div>`)
            .join('');
        }
        // Fallback if we can't find the original question
        return item.frontendValue.map(index => `Option ${index}`).join(', ');
      }
      return String(item.frontendValue);
      
    case 'TRUE_FALSE':
      // Handle true/false answers
      if (item.frontendValue === true) return 'True';
      if (item.frontendValue === false) return 'False';
      return String(item.frontendValue);
      
    case 'SHORT_ANSWER':
      // Handle short answer
      if (typeof item.frontendValue === 'string') {
        return item.frontendValue || '<em>No text entered</em>';
      }
      return String(item.frontendValue);
      
    default:
      // Generic fallback
      if (item.frontendValue.label) {
        return item.frontendValue.label;
      }
      return String(item.frontendValue);
  }
}

// Enhanced display of correct answers
function formatCorrectAnswer(item) {
  if (!item) return '';
  
  const questionType = item.questionType;
  const question = findQuestion(item.questionId);
  
  switch (questionType) {
    case 'MULTIPLE_CHOICE':
      if (question && question.options && Array.isArray(question.correctOptions)) {
        return question.correctOptions
          .map(index => {
            const optionIndex = parseInt(index);
            if (isNaN(optionIndex) || optionIndex >= question.options.length) {
              return `Option ${index}`;
            }
            return question.options[optionIndex];
          })
          .map(option => `<div class="correct-option">${option}</div>`)
          .join('');
      }
      return '<em>Correct option information not available</em>';
      
    case 'TRUE_FALSE':
      if (question && question.correctAnswerValue !== undefined) {
        return question.correctAnswerValue ? 'True' : 'False';
      }
      return '<em>Correct answer information not available</em>';
      
    case 'SHORT_ANSWER':
      if (question && Array.isArray(question.requiredKeywords)) {
        if (question.requiredKeywords.length === 0) {
          return '<em>No keywords defined</em>';
        }
        return `<div>Required keywords: ${question.requiredKeywords.join(', ')}</div>`;
      }
      return '<em>Correct answer information not available</em>';
      
    default:
      return '<em>Correct answer information not available</em>';
  }
}

// Helper function to find the original question
function findQuestion(questionId) {
  if (!exercise.value || !exercise.value.questions) {
    return null;
  }

  if (questionId) {
    return exercise.value.questions.find(q => q.id === questionId);
  }
  
  // Fallback: try to match by text with the feedback item
  for (const item of feedback.value) {
    const matchingQuestion = exercise.value.questions.find(q => 
      q.text === item.questionText
    );
    if (matchingQuestion) {
      return matchingQuestion;
    }
  }
  
  return null;
}

// Actions
function retryFetch() {
  feedbackStore.fetchFeedback(attemptId);
  if (exerciseId.value) {
    exerciseStore.fetchExercise(exerciseId.value);
  }
}

function retryExercise() {
  if (exerciseId.value) {
    router.push(`/exercises/${exerciseId.value}`);
  } else {
    router.push('/exercises');
  }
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

.answer-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 15px;
}

.user-answer, .correct-answer {
  background-color: #fff;
  padding: 15px;
  border-radius: 6px;
  border: 1px solid #e0e0e0;
}

.user-answer h4, .correct-answer h4 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #555;
}

.explanation {
  background-color: #e8f4fd;
  padding: 15px;
  border-radius: 6px;
  color: #0277bd;
  margin-top: 15px;
}

.explanation h4 {
  margin-top: 0;
  margin-bottom: 10px;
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

.action-button.retry {
  background-color: #4CAF50;
  color: white;
}

.action-button.retry:hover {
  background-color: #3e8e41;
}

.action-button.list {
  background-color: #2196F3;
  color: white;
}

.action-button.list:hover {
  background-color: #0b7dda;
}

.loading-state, .error-state {
  text-align: center;
  padding: 40px;
  background-color: #f9f9f9;
  border-radius: 8px;
  margin-bottom: 20px;
}

.loading-spinner {
  display: inline-block;
  width: 40px;
  height: 40px;
  border: 4px solid rgba(0, 0, 0, 0.1);
  border-radius: 50%;
  border-top-color: #3498db;
  animation: spin 1s ease-in-out infinite;
  margin-bottom: 15px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.error-icon {
  font-size: 40px;
  margin-bottom: 15px;
  color: #e74c3c;
}

.retry-button {
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 8px 16px;
  cursor: pointer;
  font-weight: bold;
  margin-top: 15px;
}

.selected-option, .correct-option {
  padding: 8px 12px;
  border-radius: 4px;
  margin-bottom: 5px;
}

.selected-option {
  background-color: #e3f2fd;
  border-left: 3px solid #2196F3;
}

.correct-option {
  background-color: #e8f5e9;
  border-left: 3px solid #4CAF50;
}

@media (max-width: 768px) {
  .score-summary {
    flex-direction: column;
  }
  
  .answer-section {
    grid-template-columns: 1fr;
  }
  
  .feedback-actions {
    flex-direction: column;
    gap: 10px;
  }
  
  .action-button {
    width: 100%;
  }
}
</style>