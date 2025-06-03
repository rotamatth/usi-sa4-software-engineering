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

          <div class="question-text">{{ exerciseData?.questions?.[index]?.variants?.[0]?.text || 'Loading question...' }}</div>

          <!-- user's answer -->
          <div class="user-answer">
              <h4>Your Answer:</h4>
              <div>{{ formatUserAnswer(item, index) }}</div>
          </div>
          <div v-if = "!item.isCorrect && getAIResponse(index).length > 0"
               class="user-answer">
              <h4>AI feedback:</h4>
              <div v-for="(response, responseIndex) in getAIResponse(index)" 
                   :key="responseIndex" 
                   class="ai-response-box"
                   v-show="responseIndex === 0 || !collapsedResponses[`${item.id}-${index}`]">
                <div class="ai-response-content">{{ response.response }}</div>
                <div class="ai-response-stats">
                  <span class="likes">👍 {{ response.likes }}</span>
                  <span class="dislikes">👎 {{ response.dislikes }}</span>
                </div>
              </div>
              <div v-if="getAIResponse(index).length > 1" 
                   class="toggle-responses" 
                   @click="toggleResponse(item.id, index)">
                  <span>{{ collapsedResponses[`${item.id}-${index}`] ? 'Show More Responses' : 'Show Less Responses' }}</span>
                  <i class="pi" :class="collapsedResponses[`${item.id}-${index}`] ? 'pi-chevron-down' : 'pi-chevron-up'"></i>
              </div>
          </div>

          <!-- <div class="explanation">{{ item.explanation }}</div> -->
        </div>
      </div>
    </div>

    <div class="feedback-actions">
      
      <button @click="returnToPrevious" class="action-button retry">Return</button>
    </div>
  </div>
</template>



<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute,useRouter  } from 'vue-router'
import { useFeedbackStore } from '@/stores/feedback' 
import { useExerciseStore } from '@/stores/exercise'

const feedbackStore = useFeedbackStore()
const exerciseStore = useExerciseStore()
const route = useRoute()
const router = useRouter()
const attemptId = route.params.attemptId
const exerciseId = computed(() => feedbackStore.feedbackData?.exerciseid)
const studentId = computed(() => feedbackStore.feedbackData?.userid)
const exerciseData = ref(null)  

onMounted(async () => {
  await feedbackStore.fetchFeedback(attemptId)

  const id = feedbackStore.feedbackData?.exerciseid
  if (id) {
    try {
      const exercise = await exerciseStore.fetchExercise(id)
      exerciseData.value = exercise
    } catch (err) {
      console.error('Error fetching exercise:', err)
    }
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




function formatUserAnswer(item, index) {
  if (item.questionType === 'MULTIPLE_CHOICE') {
    const frontend = item.frontendValue
    const question = exerciseData.value?.questions?.[index]
    if (!question || !Array.isArray(question.options)) return 'Unknown'

    if (Array.isArray(frontend)) {
      return frontend.map(i => question.options[i]).join(', ')
    } else if (typeof frontend === 'number') {
      return question.options[frontend]
    } else {
      return 'Invalid Answer'
    }
  }

  function formatCorrectAnswer(item, index) {
  const question = exerciseData.value?.questions?.[index]
  if (!question || !Array.isArray(question.options)) return 'Unknown'

  const correctIndexes = question.correctAnswerValue || []
  return correctIndexes.map(i => question.options[i]).join(', ')
}


  return JSON.stringify(item.frontendValue)
}


 const returnToPrevious = () => {
  router.push(`/StudentAttempts/${exerciseId.value}/${studentId.value}`); 
};

// get all AI response
const getAIResponse = (index) => {
  const aiResponses = feedbackStore.feedbackData?.aiResponses || []
  return aiResponses.filter(r => r.index === index)
}

const isGenerating = ref(false)
const currentGeneratingIndex = ref(null)

const handleGenerateAIResponse = async (index) => {
  if (isGenerating.value) return
  
  isGenerating.value = true
  currentGeneratingIndex.value = index
  try {
    await feedbackStore.generateAIResponse(attemptId, index)
  } catch (error) {
    console.error('Error generating AI response:', error)
  } finally {
    isGenerating.value = false
    currentGeneratingIndex.value = null
  }
}

const collapsedResponses = ref({});

const toggleResponse = (itemId, index) => {
    const key = `${itemId}-${index}`;
    collapsedResponses.value[key] = !collapsedResponses.value[key];
};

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

@media (max-width: 768px) {
  .score-summary {
    flex-direction: column;
  }
  
  .answer-section {
    grid-template-columns: 1fr;
  }
}

.ai-response-box {
  background-color: #f0f7ff;
  border: 1px solid #b3d4ff;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 10px;
}

.ai-response-content {
  margin-bottom: 10px;
  line-height: 1.5;
}

.ai-response-stats {
  display: flex;
  gap: 15px;
  color: #666;
  font-size: 0.9em;
}

.likes, .dislikes {
  display: flex;
  align-items: center;
  gap: 5px;
}

.toggle-responses {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 12px;
    background-color: #f8f9fa;
    border-radius: 6px;
    cursor: pointer;
    transition: background-color 0.3s ease;
    margin: 10px 0;
    font-size: 14px;
    color: #495057;
}

.toggle-responses:hover {
    background-color: #e9ecef;
}

.toggle-responses i {
    color: #6c757d;
    transition: transform 0.3s ease;
}

.toggle-responses:hover i {
    color: #495057;
}

</style>