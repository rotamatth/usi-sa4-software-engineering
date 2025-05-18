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

          <div class="question-text">{{ exerciseData?.questions?.[index]?.variants?.[0]?.text || 'Loading question...' }}</div>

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

          <!-- Published AI Responses Section -->
          <div v-if="hasPublishedResponses(index)" class="user-answer">
            <h4>Published AI Responses:</h4>
            <button 
              class="view-published-btn"
              @click="showPublishedResponses(index)"
            >
              View Published Responses
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Published Responses Popup -->
    <div v-if="showPopup" class="popup-overlay" @click="closePopup">
      <div class="popup-content" @click.stop>
        <div class="popup-header">
          <h3>Published AI Responses</h3>
          <button class="close-btn" @click="closePopup">&times;</button>
        </div>
        <div class="popup-body">
          <div v-if="loadingPublishedResponses[currentPopupIndex]" class="ai-response-box loading">
            <div class="ai-response-content">
              <div class="loading-spinner"></div>
              <p>Loading published responses...</p>
            </div>
          </div>
          <div v-else-if="publishedResponses[currentPopupIndex]?.length === 0" class="no-responses">
            No published responses available
          </div>
          <div v-else>
            <div v-for="(response, responseIndex) in publishedResponses[currentPopupIndex]" 
                 :key="responseIndex" 
                 class="ai-response-box">
              <div class="question-text">{{ responseQuestionTexts[response.id] || 'Loading question...' }}</div>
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
              <div v-if="response.comment" class="comment-section">
                <p class="comment-text">Teacher's comment: {{ response.comment }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>



<script setup>
import { ref, onMounted, computed, watch } from 'vue'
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



// show answer
function formatCorrectAnswer(item, index) {
  const question = exerciseData.value?.questions?.[index]
  if (!question) return 'Unknown Correct Answer' // Guard against undefined question

  if (item.questionType === 'MULTIPLE_CHOICE') {
    if (!Array.isArray(question.options)) return 'Options not available';
    const correctIndexes = question.correctAnswerValue || [];
    return correctIndexes.map(i => question.options[i] || 'Invalid Option Index').join(', ');
  } else if (item.questionType === 'TRUE_FALSE') {
    return question.correctAnswerValue ? 'True' : 'False';
  } else if (item.questionType === 'SHORT_ANSWER') {
    // For students, we typically don't show the exact correct sentence here
    // but if we needed to, it would be from question.correctAnswerSentence
    return ''; // Or a generic message like "Refer to explanation"
  }
  return 'Correct answer not applicable';
}

function formatUserAnswer(item, index) {
  const question = exerciseData.value?.questions?.[index];
  if (!question) return 'Loading answer...'; // Or handle as an error

  if (item.questionType === 'MULTIPLE_CHOICE') {
    const frontend = item.frontendValue
    if (!Array.isArray(question.options)) return 'Options not available for this question.'

    if (Array.isArray(frontend)) {
      return frontend.map(i => question.options[i] || 'Invalid Option Index').join(', ') || 'No selection';
    } else if (typeof frontend === 'number') {
      return question.options[frontend] || 'Invalid Option Index';
    } else {
      return 'No answer provided or invalid format';
    }
  } else if (item.questionType === 'TRUE_FALSE') {
    if (item.frontendValue === true) return 'True';
    if (item.frontendValue === false) return 'False';
    return 'No answer provided';
  } else if (item.questionType === 'SHORT_ANSWER') {
    return item.frontendValue || 'No answer provided'; // Directly show the student's text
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
    const updatedResponse = await feedbackStore.thumbsUp(aiId, userId)
    
    // Update local data
// Check if it is in the published answer
    for (const index in publishedResponses.value) {
      const responses = publishedResponses.value[index]
      const responseIndex = responses.findIndex(r => r.id === aiId)
      if (responseIndex !== -1) {
        publishedResponses.value[index][responseIndex] = updatedResponse
        break
      }
    }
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
    const updatedResponse = await feedbackStore.thumbsDown(aiId, userId)
    
    // Update local data
    // Check if it is in the published answer
    for (const index in publishedResponses.value) {
      const responses = publishedResponses.value[index]
      const responseIndex = responses.findIndex(r => r.id === aiId)
      if (responseIndex !== -1) {
        publishedResponses.value[index][responseIndex] = updatedResponse
        break
      }
    }
  } catch (error) {
    console.error('Error handling thumbs down:', error)
  }
}

// Published responses state
const publishedResponses = ref({});
const loadingPublishedResponses = ref({});

// Store question texts for each response
const responseQuestionTexts = ref({});

// Add a flag to track loading status
const isLoading = ref(false);

// Fetch question text for a response
const fetchQuestionText = async (response) => {
  console.log('Fetching question text for response:', response);
  if (!response.attemptId || response.index === undefined) {
    console.log('Missing attemptId or index:', { attemptId: response.attemptId, index: response.index });
    return;
  }
  
  // If the question text already exists, it will not be retrieved again
  if (responseQuestionTexts.value[response.id]) {
    console.log('Question text already exists for response:', response.id);
    return;
  }
  
  try {
    // Use the question text from exerciseData
    if (exerciseData.value?.questions?.[response.index]?.variants?.[0]?.text) {
      console.log('Using question text from exerciseData');
      responseQuestionTexts.value[response.id] = exerciseData.value.questions[response.index].variants[0].text;
      return;
    }

    // If exerciseData is not available, try to get it from the API
    console.log('Fetching question text from API');
    const questionText = await feedbackStore.getQuestionText(response.attemptId, response.index);
    console.log('Question text fetched from API:', questionText);
    responseQuestionTexts.value[response.id] = questionText;
  } catch (error) {
    console.error('Error fetching question text:', error);
    responseQuestionTexts.value[response.id] = 'Question text not available';
  }
};

// Modify fetchPublishedResponses to include question text fetching
const fetchPublishedResponses = async (index) => {
  console.log('Fetching published responses for index:', index);
  if (!attemptId) {
    console.log('No attemptId available');
    return;
  }
  
  // If it is already loading, it will not be loaded again.
  if (loadingPublishedResponses.value[index]) {
    console.log('Already loading responses for index:', index);
    return;
  }
  
  loadingPublishedResponses.value[index] = true;
  try {
    const responses = await feedbackStore.fetchPublishedResponses(attemptId, index);
    console.log('Published responses fetched:', responses);
    
    // Filter out responses from current attempt
    const filteredResponses = responses.filter(response => {
      const isFromCurrentAttempt = response.attemptId === attemptId;
      console.log('Response attemptId:', response.attemptId, 'Current attemptId:', attemptId, 'Is from current attempt:', isFromCurrentAttempt);
      return !isFromCurrentAttempt;
    });
    
    console.log('Filtered responses:', filteredResponses);
    
    // Update only if the response has changed
    if (JSON.stringify(publishedResponses.value[index]) !== JSON.stringify(filteredResponses)) {
      publishedResponses.value[index] = filteredResponses;
      
      // Make sure each response has attemptId and index
      const responsesWithIndex = filteredResponses.map(response => ({
        ...response,
        attemptId: response.attemptId,
        index
      }));
      
      // Fetch question text for each response
      for (const response of responsesWithIndex) {
        await fetchQuestionText(response);
      }
    }
  } catch (error) {
    console.error('Error fetching published responses:', error);
  } finally {
    loadingPublishedResponses.value[index] = false;
  }
};

// Fetch published responses when feedback is loaded
watch(feedback, async (newFeedback) => {
  console.log('Feedback changed:', newFeedback);
  if (isLoading.value) {
    console.log('Already loading data, skipping...');
    return;
  }
  
  if (newFeedback && newFeedback.length > 0) {
    isLoading.value = true;
    try {
      // Use Promise.all to load all responses in parallel
      await Promise.all(
        newFeedback.map(async (_, index) => {
          console.log('Starting to fetch responses for index:', index);
          await fetchPublishedResponses(index);
        })
      );
    } catch (error) {
      console.error('Error loading published responses:', error);
    } finally {
      isLoading.value = false;
    }
  }
}, { immediate: true });

// Modify the listener of exerciseData
watch(exerciseData, (newExerciseData) => {
  console.log('Exercise data changed:', newExerciseData);
  if (isLoading.value) {
    console.log('Already loading data, skipping exercise data update...');
    return;
  }
  
  if (newExerciseData && Object.keys(publishedResponses.value).length > 0) {
    console.log('Updating question texts for all responses');
    // When exerciseData is updated, re-fetch the question text for all responses
    Object.entries(publishedResponses.value).forEach(async ([index, responses]) => {
      console.log('Processing responses for index:', index);
      for (const response of responses) {
        // Make sure each response has attemptId and index
        await fetchQuestionText({
          ...response,
          attemptId,
          index: parseInt(index)
        });
      }
    });
  }
}, { immediate: true });

// Add popup state
const showPopup = ref(false);
const currentPopupIndex = ref(null);

// Add popup methods
const showPublishedResponses = (index) => {
  currentPopupIndex.value = index;
  showPopup.value = true;
};

const closePopup = () => {
  showPopup.value = false;
  currentPopupIndex.value = null;
};

// Add method to check if there are published responses
const hasPublishedResponses = (index) => {
  return publishedResponses.value[index]?.length > 0;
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

.comment-section {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #e0e0e0;
}

.comment-text {
  color: #666;
  font-style: italic;
  margin: 0;
}

.no-responses {
  text-align: center;
  color: #666;
  padding: 20px;
  font-style: italic;
}

/* Popup styles */
.popup-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.popup-content {
  background-color: white;
  border-radius: 8px;
  width: 80%;
  max-width: 800px;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #e0e0e0;
}

.popup-header h3 {
  margin: 0;
  color: #333;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #666;
  padding: 0;
  line-height: 1;
}

.close-btn:hover {
  color: #333;
}

.popup-body {
  padding: 20px;
  overflow-y: auto;
}

.view-published-btn {
  background-color: #2196F3;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  margin-top: 10px;
  transition: background-color 0.3s;
}

.view-published-btn:hover {
  background-color: #1976D2;
}

/* Adjust existing styles for popup context */
.popup-content .ai-response-box {
  margin-bottom: 15px;
}

.popup-content .question-text {
  font-weight: bold;
  margin-bottom: 10px;
  color: #333;
}
</style>