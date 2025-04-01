<template>
  <div class="multi-choice-container">
    <div class="exercise-header">
      <h1 class="exercise-title">{{ exercise.title }}</h1>
      <div class="exercise-meta">
        <span class="difficulty" :class="exercise.difficulty">
          {{ getDifficultyLabel(exercise.difficulty) }}
        </span>
        <span class="time-limit">
          <i class="pi pi-clock"></i> {{ exercise.timeLimit }} minutes
        </span>
        <span v-if="exercise.maxAttempts" class="attempts">
          <i class="pi pi-refresh"></i> {{ attemptsRemaining }} attempts remaining
        </span>
      </div>
      <p class="exercise-description">{{ exercise.description }}</p>
    </div>

    <div class="timer-container" v-if="isTimerActive">
      <div class="timer">
        <i class="pi pi-clock"></i> {{ formatTime(timeRemaining) }}
      </div>
    </div>

    <div class="questions-container">
      <div v-for="(question, qIndex) in exercise.questions" :key="qIndex" class="question-card">
        <div class="question-header">
          <h3 class="question-number">Question {{ qIndex + 1 }}</h3>
          <span v-if="showResults" class="question-points">
            {{ userAnswers[qIndex]?.isCorrect ? question.points : 0 }} / {{ question.points }} points
          </span>
        </div>
        
        <div class="question-content">
          <p class="question-text">{{ question.text }}</p>
          
          <div class="options-list">
            <div 
              v-for="(option, oIndex) in question.options" 
              :key="oIndex"
              class="option-item"
              :class="{
                'selected': userAnswers[qIndex]?.selectedOptions?.includes(oIndex),
                'correct': showResults && option.isCorrect,
                'incorrect': showResults && userAnswers[qIndex]?.selectedOptions?.includes(oIndex) && !option.isCorrect,
                'disabled': showResults
              }"
              @click="selectOption(qIndex, oIndex)"
            >
              <div class="option-marker">{{ String.fromCharCode(65 + oIndex) }}</div>
              <div class="option-text">{{ option.text }}</div>
              <div v-if="showResults && option.isCorrect" class="option-icon correct-icon">
                <i class="pi pi-check"></i>
              </div>
              <div v-else-if="showResults && userAnswers[qIndex]?.selectedOptions?.includes(oIndex) && !option.isCorrect" class="option-icon incorrect-icon">
                <i class="pi pi-times"></i>
              </div>
            </div>
          </div>
          
          <div v-if="showResults && question.explanation" class="explanation">
            <h4>Explanation:</h4>
            <p>{{ question.explanation }}</p>
          </div>
        </div>
      </div>
    </div>

    <div class="exercise-actions">
      <button 
        v-if="!showResults" 
        class="submit-btn" 
        :disabled="!isExerciseAttempted"
        @click="submitExercise"
      >
        Submit Answers
      </button>
      <button 
        v-else-if="canRetry" 
        class="retry-btn"
        @click="retryExercise"
      >
        Try Again
      </button>
      <button 
        v-if="showResults" 
        class="review-btn"
        @click="reviewExercise"
      >
        Review Answers
      </button>
      <button class="back-btn" @click="goBack">
        Back to Exercises
      </button>
    </div>

    <div v-if="showResults" class="results-summary">
      <h2>Exercise Results</h2>
      <div class="score-circle">
        <svg class="circle-progress" width="120" height="120" viewBox="0 0 120 120">
          <circle
            class="circle-bg"
            cx="60"
            cy="60"
            r="54"
            stroke="#e6e6e6"
            stroke-width="8"
            fill="none"
          />
          <circle
            class="circle-progress-bar"
            cx="60"
            cy="60"
            r="54"
            :stroke="getScoreColor(scorePercentage)"
            stroke-width="8"
            fill="none"
            :stroke-dasharray="circumference"
            :stroke-dashoffset="dashOffset"
          />
        </svg>
        <div class="percentage">{{ Math.round(scorePercentage) }}%</div>
      </div>
      
      <div class="score-details">
        <div class="score-item">
          <span class="score-label">Correct Answers:</span>
          <span class="score-value">{{ correctAnswersCount }} / {{ exercise.questions.length }}</span>
        </div>
        <div class="score-item">
          <span class="score-label">Points Earned:</span>
          <span class="score-value">{{ earnedPoints }} / {{ totalPoints }}</span>
        </div>
        <div class="score-item">
          <span class="score-label">Time Taken:</span>
          <span class="score-value">{{ formatTime(exercise.timeLimit * 60 - timeRemaining) }}</span>
        </div>
      </div>
      
      <div class="feedback-message" :class="getFeedbackClass(scorePercentage)">
        {{ getFeedbackMessage(scorePercentage) }}
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue';
import { useRouter } from 'vue-router';

export default {
  name: 'MultiChoiceComponent',
  props: {
    exerciseId: {
      type: [String, Number],
      required: true
    },
    previewMode: {
      type: Boolean,
      default: false
    }
  },
  setup(props) {
    const router = useRouter();
    
    // Exercise data
    const exercise = ref({
      id: props.exerciseId,
      title: 'Loading exercise...',
      description: '',
      difficulty: 'medium',
      timeLimit: 30,
      maxAttempts: 3,
      questions: []
    });
    
    // User interaction state
    const userAnswers = ref([]);
    const showResults = ref(false);
    const attemptsRemaining = ref(3);
    const timeRemaining = ref(0);
    const timerInterval = ref(null);
    const isTimerActive = ref(false);
    
    // Timer functions
    const startTimer = () => {
      isTimerActive.value = true;
      timerInterval.value = setInterval(() => {
        if (timeRemaining.value > 0) {
          timeRemaining.value--;
        } else {
          clearInterval(timerInterval.value);
          submitExercise();
        }
      }, 1000);
    };
    
    const stopTimer = () => {
      clearInterval(timerInterval.value);
      isTimerActive.value = false;
    };
    
    const formatTime = (seconds) => {
      const minutes = Math.floor(seconds / 60);
      const remainingSeconds = seconds % 60;
      return `${minutes}:${remainingSeconds < 10 ? '0' : ''}${remainingSeconds}`;
    };
    
    // Option selection function
    const selectOption = (questionIndex, optionIndex) => {
      if (showResults.value) return;
      
      const currentAnswers = userAnswers.value[questionIndex];
      const optionIndexPos = currentAnswers.selectedOptions.indexOf(optionIndex);
      
      if (optionIndexPos === -1) {
        // Add selected option
        currentAnswers.selectedOptions.push(optionIndex);
      } else {
        // Remove selected option
        currentAnswers.selectedOptions.splice(optionIndexPos, 1);
      }
      
      // Update correctness status
      const question = exercise.value.questions[questionIndex];
      const allCorrectSelected = question.options
        .filter((_, i) => currentAnswers.selectedOptions.includes(i))
        .every(opt => opt.isCorrect);
      const allRequiredSelected = question.options
        .filter(opt => opt.isCorrect)
        .every((_, i) => currentAnswers.selectedOptions.includes(i));
      
      currentAnswers.isCorrect = allCorrectSelected && allRequiredSelected;
    };
    
    const submitExercise = () => {
      stopTimer();
      showResults.value = true;
      attemptsRemaining.value--;
      
      // In a real app, you would send the results to the server here
      console.log('Exercise submitted:', {
        exerciseId: exercise.value.id,
        answers: userAnswers.value,
        timeSpent: exercise.value.timeLimit * 60 - timeRemaining.value
      });
    };
    
    const retryExercise = () => {
      showResults.value = false;
      userAnswers.value = exercise.value.questions.map(() => ({ 
        selectedOptions: [], // Initialize as array
        isCorrect: false 
      }));
      timeRemaining.value = exercise.value.timeLimit * 60;
      startTimer();
    };
    
    const reviewExercise = () => {
      // Scroll to the top to review questions
      window.scrollTo({ top: 0, behavior: 'smooth' });
    };
    
    const goBack = () => {
      router.push('/exercises');
    };
    
    // Computed properties
    const isExerciseAttempted = computed(() => {
      return userAnswers.value.some(answer => answer.selectedOptions?.length > 0);
    });
    
    const canRetry = computed(() => {
      return attemptsRemaining.value > 0;
    });
    
    const correctAnswersCount = computed(() => {
      return userAnswers.value.filter(answer => answer.isCorrect).length;
    });
    
    const totalPoints = computed(() => {
      return exercise.value.questions.reduce((total, question) => total + question.points, 0);
    });
    
    const earnedPoints = computed(() => {
      return exercise.value.questions.reduce((total, question, index) => {
        return total + (userAnswers.value[index]?.isCorrect ? question.points : 0);
      }, 0);
    });
    
    const scorePercentage = computed(() => {
      return (earnedPoints.value / totalPoints.value) * 100;
    });
    
    // Circle progress calculation for results
    const circumference = computed(() => 2 * Math.PI * 54);
    const dashOffset = computed(() => {
      return circumference.value * (1 - scorePercentage.value / 100);
    });
    
    // Helper functions
    const getDifficultyLabel = (difficulty) => {
      const labels = {
        easy: 'Easy',
        medium: 'Medium',
        hard: 'Hard'
      };
      return labels[difficulty] || 'Medium';
    };
    
    const getScoreColor = (percentage) => {
      if (percentage >= 80) return '#4CAF50'; // Green
      if (percentage >= 60) return '#FFC107'; // Yellow
      return '#F44336'; // Red
    };
    
    const getFeedbackClass = (percentage) => {
      if (percentage >= 80) return 'feedback-excellent';
      if (percentage >= 60) return 'feedback-good';
      return 'feedback-needs-improvement';
    };
    
    const getFeedbackMessage = (percentage) => {
      if (percentage >= 80) return 'Excellent work! You have a strong understanding of the concepts.';
      if (percentage >= 60) return 'Good job! You understand most of the concepts, but there\'s room for improvement.';
      return 'Keep practicing! Review the material and try again to improve your understanding.';
    };
    
    // Fetch exercise data
    const fetchExercise = async () => {
      try {
        // In a real app, this would be an API call
        // For now, we'll use mock data
        setTimeout(() => {
          exercise.value = {
            id: props.exerciseId,
            title: 'Data Structures and Algorithms Quiz',
            description: 'Test your knowledge of basic data structures and algorithms concepts.',
            difficulty: 'medium',
            timeLimit: 30,
            maxAttempts: 3,
            questions: [
              {
                text: 'What is the time complexity of binary search?',
                points: 10,
                options: [
                  { text: 'O(1)', isCorrect: false },
                  { text: 'O(log n)', isCorrect: true },
                  { text: 'O(n)', isCorrect: false },
                  { text: 'O(n log n)', isCorrect: false }
                ],
                explanation: 'Binary search has a time complexity of O(log n) because it divides the search interval in half with each step.'
              },
              {
                text: 'Which data structures operate on a LIFO (Last In First Out) principle? (Select all that apply)',
                points: 10,
                options: [
                  { text: 'Queue', isCorrect: false },
                  { text: 'Stack', isCorrect: true },
                  { text: 'Array', isCorrect: false },
                  { text: 'Call Stack', isCorrect: true }
                ],
                explanation: 'Both Stack and Call Stack follow the Last In First Out (LIFO) principle, where the last element added is the first one to be removed.'
              },
              {
                text: 'Which of the following sorting algorithms have O(n log n) average time complexity? (Select all that apply)',
                points: 10,
                options: [
                  { text: 'Bubble Sort', isCorrect: false },
                  { text: 'Quick Sort', isCorrect: true },
                  { text: 'Merge Sort', isCorrect: true },
                  { text: 'Insertion Sort', isCorrect: false }
                ],
                explanation: 'Quick Sort and Merge Sort both have an average time complexity of O(n log n), while Bubble Sort and Insertion Sort have O(n²).'
              }
            ]
          };
          
          // Initialize user answers
          userAnswers.value = exercise.value.questions.map(() => ({ 
            selectedOptions: [], 
            isCorrect: false 
          }));
          
          // Set timer if not in preview mode
          if (!props.previewMode) {
            timeRemaining.value = exercise.value.timeLimit * 60; // Convert minutes to seconds
            startTimer();
          }
          
          // Set attempts remaining
          attemptsRemaining.value = exercise.value.maxAttempts;
        }, 500);
      } catch (error) {
        console.error('Error fetching exercise:', error);
      }
    };
    
    // Lifecycle hooks
    onMounted(() => {
      fetchExercise();
    });
    
    onBeforeUnmount(() => {
      stopTimer();
    });
    
    return {
      exercise,
      userAnswers,
      showResults,
      attemptsRemaining,
      timeRemaining,
      isTimerActive,
      isExerciseAttempted,
      canRetry,
      correctAnswersCount,
      totalPoints,
      earnedPoints,
      scorePercentage,
      circumference,
      dashOffset,
      selectOption,
      submitExercise,
      retryExercise,
      reviewExercise,
      goBack,
      formatTime,
      getDifficultyLabel,
      getScoreColor,
      getFeedbackClass,
      getFeedbackMessage
    };
  }
};
</script>

<style scoped>
.multi-choice-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  font-family: Arial, sans-serif;
}

.exercise-header {
  margin-bottom: 24px;
  text-align: center;
}

.exercise-title {
  font-size: 28px;
  margin-bottom: 12px;
  color: #333;
}

.exercise-meta {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 16px;
  font-size: 14px;
}

.difficulty {
  padding: 4px 8px;
  border-radius: 4px;
  font-weight: bold;
}

.difficulty.easy {
  background-color: #d1fae5;
  color: #065f46;
}

.difficulty.medium {
  background-color: #fef3c7;
  color: #92400e;
}

.difficulty.hard {
  background-color: #fee2e2;
  color: #991b1b;
}

.time-limit, .attempts {
  color: #6b7280;
}

.exercise-description {
  font-size: 16px;
  color: #4b5563;
  max-width: 600px;
  margin: 0 auto;
}

.timer-container {
  position: sticky;
  top: 0;
  z-index: 10;
  background-color: white;
  padding: 8px 0;
  border-bottom: 1px solid #e5e7eb;
  margin-bottom: 16px;
}

.timer {
  display: inline-block;
  padding: 8px 16px;
  background-color: #f3f4f6;
  border-radius: 20px;
  font-weight: bold;
  color: #4b5563;
}

.questions-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
  margin-bottom: 32px;
}

.question-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background-color: #f9fafb;
  border-bottom: 1px solid #e5e7eb;
}

.question-number {
  font-size: 18px;
  margin: 0;
  color: #374151;
}

.question-points {
  font-weight: bold;
  color: #4b5563;
}

.question-content {
  padding: 16px;
}

.question-text {
  font-size: 16px;
  margin-bottom: 16px;
  color: #1f2937;
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.option-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.option-item:hover:not(.disabled) {
  background-color: #f3f4f6;
}

.option-item.selected:not(.correct):not(.incorrect) {
  border-color: #3b82f6;
  background-color: #eff6ff;
}

.option-item.correct {
  border-color: #10b981;
  background-color: #d1fae5;
}

.option-item.incorrect {
  border-color: #ef4444;
  background-color: #fee2e2;
}

.option-item.disabled {
  cursor: default;
}

.option-marker {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background-color: #f3f4f6;
  margin-right: 12px;
  font-weight: bold;
  color: #4b5563;
}

.selected .option-marker {
  background-color: #3b82f6;
  color: white;
}

.correct .option-marker {
  background-color: #10b981;
  color: white;
}

.incorrect .option-marker {
  background-color: #ef4444;
  color: white;
}

.option-text {
  flex: 1;
}

.option-icon {
  margin-left: 12px;
}

.correct-icon {
  color: #10b981;
}

.incorrect-icon {
  color: #ef4444;
}

.explanation {
  margin-top: 16px;
  padding: 12px;
  background-color: #f3f4f6;
  border-radius: 6px;
  font-size: 14px;
}

.explanation h4 {
  margin-top: 0;
  margin-bottom: 8px;
  color: #4b5563;
}

.explanation p {
  margin: 0;
  color: #6b7280;
}

.exercise-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 32px;
}

.submit-btn, .retry-btn, .review-btn, .back-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.submit-btn {
  background-color: #3b82f6;
  color: white;
}

.submit-btn:hover:not(:disabled) {
  background-color: #2563eb;
}

.submit-btn:disabled {
  background-color: #93c5fd;
  cursor: not-allowed;
}

.retry-btn {
  background-color: #10b981;
  color: white;
}

.retry-btn:hover {
  background-color: #059669;
}

.review-btn {
  background-color: #6b7280;
  color: white;
}

.review-btn:hover {
  background-color: #4b5563;
}

.back-btn {
  background-color: #f3f4f6;
  color: #4b5563;
}

.back-btn:hover {
  background-color: #e5e7eb;
}

.results-summary {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  padding: 24px;
  text-align: center;
}

.results-summary h2 {
  font-size: 24px;
  margin-top: 0;
  margin-bottom: 24px;
  color: #1f2937;
}

.score-circle {
  position: relative;
  width: 120px;
  height: 120px;
  margin: 0 auto 24px;
}

.circle-progress {
  transform: rotate(-90deg);
}

.percentage {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 28px;
  font-weight: bold;
  color: #1f2937;
}

.score-details {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 24px;
}

.score-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #e5e7eb;
}

.score-label {
  color: #6b7280;
}

.score-value {
  font-weight: bold;
  color: #1f2937;
}

.feedback-message {
  padding: 16px;
  border-radius: 6px;
  font-size: 16px;
  font-weight: bold;
}

.feedback-excellent {
  background-color: #d1fae5;
  color: #065f46;
}

.feedback-good {
  background-color: #fef3c7;
  color: #92400e;
}

.feedback-needs-improvement {
  background-color: #fee2e2;
  color: #991b1b;
}

@media (max-width: 640px) {
  .exercise-meta {
    flex-direction: column;
    gap: 8px;
  }
  
  .exercise-actions {
    flex-direction: column;
  }
}
</style>