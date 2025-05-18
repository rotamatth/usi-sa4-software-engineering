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
            <div class="question-number">Question {{ index + 1 }}:</div>
            <div class="question-status" :class="{ correct: item.isCorrect, incorrect: !item.isCorrect }">
              {{ item.isCorrect ? '✓ Correct' : '✗ Incorrect' }}
            </div>
          </div>

          <div class="question-text">{{ getVariantTextForFeedback(exerciseData, index, item.variantIndex) }}</div>

          <!-- user's answer -->
          <div class="user-answer">
              <h4>Your Answer:</h4>
              <div>{{ formatUserAnswer(item, index) }}</div>
          </div>
          <div v-if = "!item.isCorrect"
               class="user-answer">
              <h4>AI feedback:</h4>
              <div v-for="(response, responseIndex) in getAIResponse(index)" 
                   :key="responseIndex" 
                   class="ai-response-box">
                <div class="ai-response-content">{{ response.response }}</div>
                <div class="ai-response-stats">
                  <span 
                    class="likes" 
                    :class="{ 'clicked': response.likes > 0 }"
                    @click="handleThumbsUp(response.id)"
                  >
                    👍 {{ response.likes }}
                  </span>
                  <span 
                    class="dislikes" 
                    :class="{ 'clicked': response.dislikes > 0 }"
                    @click="handleThumbsDown(response.id)"
                  >
                    👎 {{ response.dislikes }}
                  </span>
                </div>
              </div>
              <div v-if="isGenerating && currentGeneratingIndex === index" class="ai-response-box loading">
                <div class="ai-response-content">
                  <div class="loading-spinner"></div>
                  <p>AI is thinking, please wait......</p>
                </div>
              </div>
              <button 
                class="generate-ai-btn"
                @click="handleGenerateAIResponse(index)"
                :disabled="isGenerating"
              >
                {{ isGenerating && currentGeneratingIndex === index ? 'Generating...' : 'Generate AI Response' }}
              </button>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>



<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useFeedbackStore } from '@/stores/feedback'
import { useExerciseStore } from '@/stores/exercise'

const feedbackStore = useFeedbackStore()
const exerciseStore = useExerciseStore()
const route = useRoute()
const attemptId = route.params.attemptId
const exerciseId = computed(() => feedbackStore.feedbackData?.exerciseid)
const exerciseData = ref(null)

onMounted(async () => {
  await feedbackStore.fetchFeedback(attemptId)

  const id = feedbackStore.feedbackData?.exerciseid
  if (id) {
    try {
      const exercise = await exerciseStore.fetchExercise(id)
      exerciseData.value = exercise
      console.log('ExerciseData in FeedbackView:', JSON.stringify(exerciseData.value, null, 2));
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

// Helper to get the specific variant's text
function getVariantTextForFeedback(exercise, questionIndexInAttempt, variantIndexAnswered) {
  if (!exercise || !exercise.questions || !exercise.questions[questionIndexInAttempt]) {
    return 'Question data not loaded.';
  }
  // exercise.questions[questionIndexInAttempt] is a VariableQuestionDTO
  const variableQuestion = exercise.questions[questionIndexInAttempt];
  if (variableQuestion && variableQuestion.variants && variableQuestion.variants[variantIndexAnswered]) {
    return variableQuestion.variants[variantIndexAnswered].text;
  }
  return 'Specific question variant text not found.';
}

// show answer
function formatCorrectAnswer(item, index) {
  // 'item' is a feedback item, 'index' is its index in the feedback array (question index in attempt)
  // We need the original VariableQuestionDTO to get all its variants, then select the one specified by item.variantIndex
  const variableQuestion = exerciseData.value?.questions?.[index]; // This is the VariableQuestionDTO
  if (!variableQuestion || !variableQuestion.variants) return 'Correct answer data not available';

  const answeredVariantIndex = item.variantIndex; // Assuming this will be populated by the store
  if (answeredVariantIndex === undefined || answeredVariantIndex < 0 || answeredVariantIndex >= variableQuestion.variants.length) {
    return 'Variant index missing or invalid for correct answer';
  }
  const actualVariant = variableQuestion.variants[answeredVariantIndex]; // This is the specific variant DTO (e.g., TrueFalseQuestionDTO)

  if (!actualVariant) return 'Correct answer variant not found';

  if (actualVariant.questionType === 'MULTIPLE_CHOICE') {
    if (!Array.isArray(actualVariant.options)) return 'Options not available';
    const correctIndexes = actualVariant.correctAnswerValue || []; // Assuming correctAnswerValue holds the indices for MCQs in the variant
    return correctIndexes.map(i => actualVariant.options[i] || 'Invalid Option Index').join(', ');
  } else if (actualVariant.questionType === 'TRUE_FALSE') {
    return actualVariant.correctAnswerValue ? 'True' : 'False';
  } else if (actualVariant.questionType === 'SHORT_ANSWER') {
    // For SHORT_ANSWER, the 'correctAnswerSentence' might be on the variant or you might have specific keywords.
    // Assuming 'correctAnswerSentence' is a property on the SHORT_ANSWER variant.
    return actualVariant.correctAnswerSentence || 'Correct sentence not available';
  }
  return 'Correct answer not applicable for this question type';
}

function formatUserAnswer(item, index) {
  // 'item' is a feedback item from feedbackStore.feedback. It contains the user's raw answer (frontendValue).
  // 'index' is the question's index within the attempt.
  // We need the original VariableQuestionDTO to access its variants, and then the specific variant using item.variantIndex
  // to correctly interpret MULTIPLE_CHOICE answers if options are needed.

  const variableQuestion = exerciseData.value?.questions?.[index]; // This is the VariableQuestionDTO for the question.
  if (!variableQuestion || !variableQuestion.variants) return 'Loading answer details...';

  const answeredVariantIndex = item.variantIndex; // Assuming this will be populated by the store
  if (answeredVariantIndex === undefined || answeredVariantIndex < 0 || answeredVariantIndex >= variableQuestion.variants.length) {
    // If variantIndex is not available, we can only show the raw frontendValue.
    return item.frontendValue !== undefined ? String(item.frontendValue) : 'No answer provided (variant info missing)';
  }
  const actualVariant = variableQuestion.variants[answeredVariantIndex]; // The specific variant DTO

  if (!actualVariant) return 'Answer details not available (variant not found)';

  if (actualVariant.questionType === 'MULTIPLE_CHOICE') {
    const frontendValue = item.frontendValue; // This should be an array of selected indices
    if (!Array.isArray(actualVariant.options)) return 'Options not available for this question.';

    if (Array.isArray(frontendValue)) {
      return frontendValue.map(i => actualVariant.options[i] || 'Invalid Option Index').join(', ') || 'No selection';
    } else if (typeof frontendValue === 'number') { // Fallback for single selection, though less likely for our DTO
      return actualVariant.options[frontendValue] || 'Invalid Option Index';
    } else {
      return 'No answer provided or invalid format for Multiple Choice';
    }
  } else if (actualVariant.questionType === 'TRUE_FALSE') {
    if (item.frontendValue === true) return 'True';
    if (item.frontendValue === false) return 'False';
    return 'No answer provided for True/False';
  } else if (actualVariant.questionType === 'SHORT_ANSWER') {
    return item.frontendValue || 'No answer provided for Short Answer';
  }
  
  return item.frontendValue !== undefined ? String(item.frontendValue) : 'No answer provided';
}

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

// For like or dislike
const handleThumbsUp = async (aiId) => {
  try {
    const userId = feedbackStore.feedbackData?.userid
    if (!userId) {
      console.error('No user ID found')
      return
    }
    await feedbackStore.thumbsUp(aiId, userId)
  } catch (error) {
    console.error('Error handling thumbs up:', error)
  }
}

const handleThumbsDown = async (aiId) => {
  try {
    const userId = feedbackStore.feedbackData?.userid
    if (!userId) {
      console.error('No user ID found')
      return
    }
    await feedbackStore.thumbsDown(aiId, userId)
  } catch (error) {
    console.error('Error handling thumbs down:', error)
  }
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
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.likes:hover, .dislikes:hover {
  background-color: #f0f0f0;
}

.likes.clicked {
  color: #4CAF50;
}

.dislikes.clicked {
  color: #F44336;
}

.generate-ai-btn {
  background-color: #4CAF50;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  margin-top: 10px;
  transition: background-color 0.3s;
}

.generate-ai-btn:hover {
  background-color: #45a049;
}

.generate-ai-btn:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.loading {
  background-color: #f8f9fa;
  border: 1px solid #e9ecef;
}

.loading-spinner {
  width: 20px;
  height: 20px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 10px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>