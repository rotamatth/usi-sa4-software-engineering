<template>
  <div class="exercise-page-container" v-if="!exercise.draft">
    <!-- Teacher Test Feedback View -->
    <div class="teacher-feedback-container" v-if="teacherFeedback.items.length > 0">
      <div class="feedback-header">
        <h2>Exercise Test Result</h2>
        <p class="summary">Total Score: <span class="score">{{ teacherFeedback.correctCount }}/{{ teacherFeedback.totalCount }}</span></p>
      </div>
      
      <div class="feedback-list">
        <div v-for="(item, index) in teacherFeedback.items" :key="index" class="feedback-item" 
             :class="{ 'correct': item.isCorrect, 'incorrect': !item.isCorrect }">
          <div class="question-number">Question {{ index + 1 }}</div>
          <div class="question-text">{{ item.questionText }}</div>
          <div class="result-icon">{{ item.isCorrect ? '✓' : '✗' }}</div>
          <div class="answer-details">
            <div class="user-answer">
              <strong>Your Answer:</strong> {{ formatUserAnswer(item) }}
            </div>
            <div v-if="!item.isCorrect" class="correct-answer">
              <strong>Correct Answer:</strong> {{ formatCorrectAnswerForDisplay(item) }}
            </div>
            <div class="explanation">{{ item.explanation }}</div>
          </div>
        </div>
      </div>
      
      <div class="feedback-actions">
        <button @click="closeTeacherFeedback" class="back-to-test-btn">Back to Exercise</button>
      </div>
    </div>

    <!-- Regular Exercise View -->
    <template v-if="!teacherFeedback.items.length">
      <!-- Exercise Header - full width -->
      <div class="exercise-header">
        <h1>{{ exercise.title }}</h1>
        <div class="progress-indicator">
          <div class="question-dots">
            <div v-for="(question, index) in exercise.questions" :key="index" class="question-dot" :class="{
              'completed': questionStatus[index] === 'completed',
              'bookmarked': questionStatus[index] === 'bookmarked',
              'not-attempted': questionStatus[index] === 'not-attempted',
              'current': currentQuestionIndex === index
            }" @click="navigateToQuestion(index)">
              {{ index + 1 }}
            </div>
          </div>
        </div>
      </div>

      <!-- Main question area - 80% -->
      <div class="question-container">
        <button @click="toggleBookmark" class="bookmark-btn">
          <span v-if="isCurrentQuestionBookmarked">🔖</span>
          <span v-else>☐</span>
        </button>
        <div v-if="currentQuestion" class="question-content">
          <!-- Question text -->
          <h2>Question {{ currentQuestionIndex + 1 }}</h2>
          <p class="question-text">{{ currentQuestion.text }}</p>

          <!-- Dynamic component based on question questionType -->
          <component :is="getQuestionComponent(currentQuestion.questionType)" :question="currentQuestion"
            :answer="userAnswers[currentQuestionIndex]" @update-answer="updateAnswer" />
        </div>
        <div v-else class="no-question">
          No questions available
        </div>

        <!-- Navigation buttons -->
        <div class="question-navigation">
          <button @click="previousQuestion" :disabled="currentQuestionIndex === 0" class="nav-button">
            Previous
          </button>
          <button @click="nextQuestion" :disabled="currentQuestionIndex === exercise.questions.length - 1"
            class="nav-button">
            Next
          </button>
        </div>
      </div>

      <!-- Right sidebar with progress - 20% -->
      <div class="sidebar right-sidebar">
        <div class="status-indicator">
          <div class="checklist-icon">📋</div>
        </div>

        <div class="progress-summary">
          <div class="progress-circle">
            <svg width="60" height="60" viewBox="0 0 60 60">
              <circle cx="30" cy="30" r="25" fill="transparent" stroke="#e6e6e6" stroke-width="5" />
              <circle cx="30" cy="30" r="25" fill="transparent" stroke="#b3d9ff" stroke-width="5" stroke-dasharray="157"
                :stroke-dashoffset="progressOffset" transform="rotate(-90 30 30)" />
              <text x="30" y="35" text-anchor="middle" fill="#333">{{ completionPercentage }}%</text>
            </svg>
          </div>

          <div class="status-legend">
            <div class="status-item">
              <div class="status-dot completed"></div>
              <span>Completed</span>
              <span class="status-count">{{ completedCount }}/{{ exercise.questions.length }}</span>
            </div>
            <div class="status-item">
              <div class="status-dot bookmarked"></div>
              <span>Bookmarked</span>
              <span class="status-count">{{ bookmarkedCount }}/{{ exercise.questions.length }}</span>
            </div>
            <div class="status-item">
              <div class="status-dot not-attempted"></div>
              <span>Not attempted</span>
              <span class="status-count">{{ notAttemptedCount }}/{{ exercise.questions.length }}</span>
            </div>
          </div>

          <button @click="generateFeedback" class="submit-btn" 
            :class="{ 'warning': notAttemptedCount > 0 }">
            Submit entire exercise
          </button>
        </div>
      </div>
    </template>
  </div>

  <p v-else>Exercise is a draft and cannot be solved yet, come back later.</p>
</template>

<script>
import MultipleChoiceQuestion from '../components/MultipleChoiceQuestion.vue';
import TrueFalseQuestion from '../components/TrueFalseQuestion.vue';
import ShortAnswerQuestion from '../components/ShortAnswerQuestion.vue';

import { useExerciseStore } from "@/stores/exercise.js";

const exerciseStore = useExerciseStore();

export default {
  name: 'TeacherFeedbackView',
  components: {
    MultipleChoiceQuestion,
    TrueFalseQuestion,
    ShortAnswerQuestion
  },
  data() {
    return {
      exerciseId: null,
      currentQuestionIndex: 0,
      userAnswers: [], // Store user answers
      submitting: false,

      // Exercise data
      exercise: {
        id: null,
        title: '',
        description: '',
        draft: false,
        questions: []
      },

      // Question status tracking: completed, bookmarked, not-attempted
      questionStatus: [],
      
      // Teacher feedback data
      teacherFeedback: {
        correctCount: 0,
        totalCount: 0,
        items: []
      }
    };
  },
  computed: {
    currentQuestion() {
      if (!this.exercise || !this.exercise.questions || this.exercise.questions.length === 0) {
        return null;
      }
      return this.exercise.questions[this.currentQuestionIndex];
    },
    isCurrentQuestionBookmarked() {
      return this.questionStatus[this.currentQuestionIndex] === 'bookmarked';
    },
    completedCount() {
      return this.questionStatus.filter(status => status === 'completed').length;
    },
    bookmarkedCount() {
      return this.questionStatus.filter(status => status === 'bookmarked').length;
    },
    notAttemptedCount() {
      return this.questionStatus.filter(status => status === 'not-attempted').length;
    },
    completionPercentage() {
      return Math.round((this.completedCount / this.exercise.questions.length) * 100);
    },
    progressCircumference() {
      return 2 * Math.PI * 25; // 2πr where r=25
    },
    progressOffset() {
      const progress = this.completedCount / this.exercise.questions.length;
      return this.progressCircumference * (1 - progress);
    }
  },
  created() {
    // Initialize all question status as not attempted
    this.initializeQuestionStatus();

    // Get exercise ID from route
    this.exerciseId = this.$route?.params?.id || 'default-exercise';

    this.fetchExerciseData();

    // Initialize empty answers for all questions
    this.initializeUserAnswers();
  },
  methods: {
    initializeQuestionStatus() {
      // Set initial status for all questions as 'not-attempted'
      this.questionStatus = this.exercise.questions.map(() => 'not-attempted');
    },
    initializeUserAnswers() {
      // Initialize empty answers based on question type
      this.userAnswers = this.exercise.questions.map(question => {
        if (question.questionType === 'MULTIPLE_CHOICE') {
          return new Set(); // Store selected indices
        } else if (question.questionType === 'TRUE_FALSE') {
          return null; // true, false, or null (unanswered)
        } else if (question.questionType === 'SHORT_ANSWER') {
          return ''; // Empty string for short answer
        }
        return null;
      });
    },
    getQuestionComponent(questionType) {
      switch (questionType) {
        case 'MULTIPLE_CHOICE':
          return 'MultipleChoiceQuestion';
        case 'TRUE_FALSE':
          return 'TrueFalseQuestion';
        case 'SHORT_ANSWER':
          return 'ShortAnswerQuestion';
        default:
          console.error(`Unknown question type: ${questionType}`);
          return null;
      }
    },
    updateAnswer(answer) {
      // Update answer for current question
      this.userAnswers[this.currentQuestionIndex] = answer;

      // Mark question as completed if there's a valid answer
      if (this.hasValidAnswer(answer)) {
        this.questionStatus[this.currentQuestionIndex] = 'completed';
      }
    },
    hasValidAnswer(answer) {
      if (answer === null || answer === undefined) return false;

      // Multiple choice (Set)
      if (answer instanceof Set) return answer.size > 0;

      // True/False (boolean)
      if (typeof answer === 'boolean') return true;

      // Short answer (string)
      if (typeof answer === 'string') return answer.trim().length > 0;

      return false;
    },
    nextQuestion() {
      if (this.currentQuestionIndex < this.exercise.questions.length - 1) {
        this.currentQuestionIndex++;
      }
    },
    previousQuestion() {
      if (this.currentQuestionIndex > 0) {
        this.currentQuestionIndex--;
      }
    },
    navigateToQuestion(index) {
      if (index >= 0 && index < this.exercise.questions.length) {
        this.currentQuestionIndex = index;
      }
    },
    toggleBookmark() {
      const currentStatus = this.questionStatus[this.currentQuestionIndex];
      if (currentStatus === 'bookmarked') {
        // If already bookmarked, restore to previous status or not attempted
        this.questionStatus[this.currentQuestionIndex] =
          this.hasValidAnswer(this.userAnswers[this.currentQuestionIndex])
            ? 'completed'
            : 'not-attempted';
      } else {
        // If not bookmarked, set as bookmarked
        this.questionStatus[this.currentQuestionIndex] = 'bookmarked';
      }
    },
    async fetchExerciseData() {
      try {
        this.exercise = await exerciseStore.fetchExercise(this.exerciseId);
        if (!this.exercise || !this.exercise.questions) {
          console.error('exercise data format error');
          alert('exercise data format error, please contact admin');
          return;
        }
        
        console.log('Retrieved exercise data:', this.exercise);
        console.log('Question example:', this.exercise.questions[0]);
        this.initializeQuestionStatus();
        this.initializeUserAnswers();
      } catch (error) {
        console.error('fetch exercise failed:', error);
        alert('load exercise failed: ' + error.message);
      }
    },
    generateFeedback() {
      // Ensure this is teacher mode, no attempt is submitted
      console.log('Teacher mode: Generating local feedback only, no data will be sent to server');
      
      try {
        // Generate feedback data
        const feedback = this.generateFeedbackData();
        
        // Calculate score
        const correctCount = feedback.filter(item => item.isCorrect).length;
        const totalCount = feedback.length;
        
        // Update feedback data
        this.teacherFeedback = {
          correctCount,
          totalCount,
          items: feedback
        };
        
        console.log('Local feedback generated successfully, total: ' + totalCount + ' questions, correct: ' + correctCount);
      } catch (error) {
        console.error('Error generating feedback:', error);
        alert('Error generating feedback: ' + error.message);
      }
    },
    generateFeedbackData() {
      return this.exercise.questions.map((question, index) => {
        const userAnswer = this.userAnswers[index];
        console.log('Question:', question);
        console.log('User answer type:', userAnswer instanceof Set ? 'Set' : typeof userAnswer);
        console.log('User answer value:', userAnswer instanceof Set ? Array.from(userAnswer) : userAnswer);
        
        // Process user answer
        let processedUserAnswer;
        if (userAnswer instanceof Set) {
          processedUserAnswer = Array.from(userAnswer);
          console.log('Processed user answer:', processedUserAnswer);
        } else {
          processedUserAnswer = userAnswer;
        }
        
        const isCorrect = this.evaluateAnswer(question, userAnswer);

        // fetch correct answer display value
        let correctAnswerDisplay = '';
        if (question.questionType === 'MULTIPLE_CHOICE') {
          const correctAnswer = question.correctAnswerValue || question.correctAnswer;
          if (correctAnswer && Array.isArray(correctAnswer) && question.options) {
            correctAnswerDisplay = correctAnswer.map(idx => question.options[idx]).join(', ');
          }
        } else if (question.questionType === 'SHORT_ANSWER') {
          // for short answer, show all possible correct answers
          const correctAnswer = question.correctAnswerValue || question.correctAnswer;
          if (correctAnswer && Array.isArray(correctAnswer)) {
            correctAnswerDisplay = correctAnswer.join(' or ');
          }
        } else if (question.questionType === 'TRUE_FALSE') {
          const correctAnswer = question.correctAnswerValue || question.correctAnswer;
          correctAnswerDisplay = correctAnswer ? 'True' : 'False';
        }
        
        // fetch user answer display value
        let userAnswerDisplay = '';
        if (question.questionType === 'MULTIPLE_CHOICE' && processedUserAnswer && processedUserAnswer.length > 0) {
          userAnswerDisplay = processedUserAnswer.map(idx => question.options[idx]).join(', ');
        } else if (question.questionType === 'TRUE_FALSE' && processedUserAnswer !== null && processedUserAnswer !== undefined) {
          userAnswerDisplay = processedUserAnswer ? 'True' : 'False';
        } else if (question.questionType === 'SHORT_ANSWER' && processedUserAnswer) {
          userAnswerDisplay = processedUserAnswer;
        }

        return {
          questionId: question.id,
          questionText: question.text,
          questionType: question.questionType,
          userAnswer: processedUserAnswer,
          userAnswerDisplay: userAnswerDisplay || undefined,
          correctAnswer: question.correctAnswerValue || question.correctAnswer,
          correctAnswerDisplay: correctAnswerDisplay || undefined,
          isCorrect,
          explanation: isCorrect
            ? 'Correct answer!'
            : 'Incorrect. The correct answer is: ' + this.formatCorrectAnswer(question)
        };
      });
    },
    evaluateAnswer(question, userAnswer) {
      if (!userAnswer) return false;

      if (question.questionType === 'MULTIPLE_CHOICE') {
        const userAnswerArray = Array.from(userAnswer);
        const correctAnswer = question.correctAnswerValue || question.correctAnswer;
        if (!correctAnswer || !Array.isArray(correctAnswer) || userAnswerArray.length !== correctAnswer.length) return false;
        return correctAnswer.every(ans => userAnswerArray.includes(ans));
      } else if (question.questionType === 'TRUE_FALSE') {
        const correctAnswer = question.correctAnswerValue || question.correctAnswer;
        return userAnswer === correctAnswer;
      } else if (question.questionType === 'SHORT_ANSWER') {
        const userAnswerLower = userAnswer.toLowerCase().trim();
        const correctAnswer = question.correctAnswerValue || question.correctAnswer;
        if (!correctAnswer || !Array.isArray(correctAnswer) || correctAnswer.length === 0) return false;
        return correctAnswer.some(ans =>
          userAnswerLower.includes(ans.toLowerCase())
        );
      }

      return false;
    },
    formatCorrectAnswer(question) {
      if (question.questionType === 'MULTIPLE_CHOICE') {
        const correctAnswer = question.correctAnswerValue || question.correctAnswer;
        if (!correctAnswer || !Array.isArray(correctAnswer) || !question.options) return '';
        return correctAnswer.map(index => question.options[index]).join(', ');
      } else if (question.questionType === 'TRUE_FALSE') {
        const correctAnswer = question.correctAnswerValue || question.correctAnswer;
        return correctAnswer ? 'True' : 'False';
      } else if (question.questionType === 'SHORT_ANSWER') {
        const correctAnswer = question.correctAnswerValue || question.correctAnswer;
        if (!correctAnswer || !Array.isArray(correctAnswer) || correctAnswer.length === 0) return '';
        // show all possible correct answers, joined by "or"
        return correctAnswer.join(' or ');
      }
      return '';
    },
    formatUserAnswer(item) {
      // if has pre-calculated display value, use it directly
      if (item.userAnswerDisplay) {
        return item.userAnswerDisplay;
      }
      
      const userAnswer = item.userAnswer;
      
      console.log('Formatting user answer:', item.questionType, userAnswer);
      
      if (!userAnswer) {
        return 'Not answered';
      }
      
      if (item.questionType === 'MULTIPLE_CHOICE') {
        if (Array.isArray(userAnswer) && userAnswer.length > 0) {
          const question = this.exercise.questions.find(q => q.id === item.questionId);
          console.log('Found question for answer:', question);
          if (question && question.options) {
            return userAnswer.map(index => question.options[index]).join(', ');
          }
        }
        return 'Not selected';
      } else if (item.questionType === 'TRUE_FALSE') {
        if (userAnswer === true) return 'True';
        if (userAnswer === false) return 'False';
        return 'Not answered';
      } else if (item.questionType === 'SHORT_ANSWER') {
        return userAnswer || 'Not answered';
      }
      
      return JSON.stringify(userAnswer);
    },
    formatCorrectAnswerForDisplay(item) {
      // 如果有预先计算的显示值，直接使用它
      if (item.correctAnswerDisplay) {
        return item.correctAnswerDisplay;
      }
      
      if (item.questionType === 'MULTIPLE_CHOICE') {
        const question = this.exercise.questions.find(q => q.id === item.questionId);
        if (question && question.options && item.correctAnswer && Array.isArray(item.correctAnswer)) {
          return item.correctAnswer.map(index => question.options[index]).join(', ');
        }
      } else if (item.questionType === 'TRUE_FALSE') {
        return item.correctAnswer ? 'True' : 'False';
      } else if (item.questionType === 'SHORT_ANSWER') {
        if (!item.correctAnswer) return '';
        // Show all possible correct answers, joined by "or"
        if (Array.isArray(item.correctAnswer)) {
          return item.correctAnswer.join(' or ');
        } else {
          return item.correctAnswer;
        }
      }
      
      return JSON.stringify(item.correctAnswer);
    },
    closeTeacherFeedback() {
      // Clear feedback data, return to exercise view
      this.teacherFeedback = {
        correctCount: 0,
        totalCount: 0,
        items: []
      };
    }
  }
};
</script>

<style scoped>
.exercise-page-container {
  display: grid;
  grid-template-columns: 80fr 20fr;
  /* 80% for main content, 20% for status */
  grid-template-rows: auto 1fr;
  /* First row for title, second for content */
  height: 100vh;
  width: 100%;
  box-sizing: border-box;
  font-family: Arial, sans-serif;
}

/* Teacher feedback container */
.teacher-feedback-container {
  grid-column: 1 / span 2;
  grid-row: 1 / span 2;
  padding: 30px;
  background-color: #fff;
  overflow-y: auto;
}

.feedback-header {
  text-align: center;
  margin-bottom: 30px;
}

.feedback-header h2 {
  font-size: 1.8rem;
  margin-bottom: 10px;
}

.summary {
  font-size: 1.2rem;
}

.score {
  font-weight: bold;
  font-size: 1.4rem;
}

.feedback-list {
  max-width: 800px;
  margin: 0 auto;
}

.feedback-item {
  margin-bottom: 25px;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: relative;
}

.feedback-item.correct {
  background-color: #f0f9f0;
  border-left: 5px solid #4CAF50;
}

.feedback-item.incorrect {
  background-color: #fff9f9;
  border-left: 5px solid #F44336;
}

.question-number {
  font-weight: bold;
  margin-bottom: 10px;
  font-size: 1.1rem;
}

.question-text {
  margin-bottom: 15px;
  font-size: 1.1rem;
}

.result-icon {
  position: absolute;
  top: 15px;
  right: 15px;
  font-size: 1.5rem;
  font-weight: bold;
}

.feedback-item.correct .result-icon {
  color: #4CAF50;
}

.feedback-item.incorrect .result-icon {
  color: #F44336;
}

.answer-details {
  background-color: #f9f9f9;
  padding: 15px;
  border-radius: 4px;
}

.user-answer, .correct-answer {
  margin-bottom: 10px;
}

.explanation {
  margin-top: 15px;
  font-style: italic;
  color: #555;
}

.feedback-actions {
  text-align: center;
  margin-top: 40px;
}

.back-to-test-btn {
  padding: 12px 24px;
  background-color: #4a90e2;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: bold;
}

.back-to-test-btn:hover {
  background-color: #3a7bc8;
}

/* 以下是从 ExerciseView 复制的样式 */
.exercise-header {
  grid-column: 1 / span 2;
  grid-row: 1;
  padding: 20px;
  text-align: center;
  border-bottom: 1px solid #e0e0e0;
}

.exercise-header h1 {
  margin: 0;
  font-size: 1.5rem;
}

/* Main question area */
.question-container {
  grid-column: 1;
  grid-row: 2;
  padding: 30px;
  overflow-y: auto;
}

.question-content {
  margin-bottom: 40px;
}

.question-text {
  font-size: 1.1rem;
  margin-bottom: 20px;
}

.question-placeholder {
  padding: 20px;
  border: 1px dashed #ccc;
  border-radius: 4px;
  text-align: center;
  color: #666;
}

.question-navigation {
  display: flex;
  justify-content: space-between;
  margin-top: 30px;
}

.nav-button {
  padding: 10px 20px;
  background-color: #4a90e2;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.nav-button:disabled {
  background-color: #a0a0a0;
  cursor: not-allowed;
}

/* Right sidebar with progress */
.right-sidebar {
  grid-column: 2;
  grid-row: 2;
  padding: 20px;
  border-left: 1px solid #e0e0e0;
  background-color: #f9f9f9;
}

/* Question navigation dots */
.question-dots {
  display: flex;
  justify-content: center;
  gap: 10px;
  flex-wrap: wrap;
  margin: 20px 0;
}

.question-dot {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-weight: bold;
  transition: all 0.2s ease;
  border: 2px solid #ccc;
  background-color: #ff9999;
  color: #990000;
}

.question-dot.current {
  border-color: #333;
  box-shadow: 0 0 0 2px rgba(0, 0, 0, 0.2);
}

/* Bookmark button */
.bookmark-container {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 10px;
}

.bookmark-btn {
  width: 40px;
  height: 40px;
  font-size: 1.5rem;
  background: none;
  border: none;
  cursor: pointer;
}

/* Progress tracking */
.progress-circle {
  width: 80px;
  height: 80px;
  margin-bottom: 20px;
}

.progress-summary {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}

.status-legend {
  width: 100%;
}

.status-item {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.status-dot {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  margin-right: 10px;
}

.status-dot.completed {
  background-color: #a0e4a0;
}

.status-dot.bookmarked {
  background-color: #ffe066;
}

.status-dot.not-attempted {
  background-color: #ff9999;
}

.status-count {
  margin-left: auto;
}

.submit-btn {
  padding: 12px 20px;
  background-color: #4caf50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
  margin-top: 20px;
  width: 100%;
  transition: background-color 0.3s;
}

.submit-btn:hover {
  background-color: #3e9142;
}

.submit-btn.warning {
  background-color: #ff9800;
}

.submit-btn.warning:hover {
  background-color: #e68a00;
}

/* Question navigation dots */
.progress-indicator {
  margin-top: 15px;
}

.nav-button:hover:not(:disabled) {
  background-color: #3a7bc8;
}

.no-question {
  text-align: center;
  padding: 40px;
  color: #666;
}

.checklist-icon {
  font-size: 30px;
  text-align: center;
  margin-bottom: 20px;
}

.question-dot.completed {
  background-color: #a0e4a0;
  border-color: #a0e4a0;
  color: #006600;
}

.question-dot.bookmarked {
  background-color: #ffe066;
  border-color: #ffe066;
  color: #806600;
}

.question-dot.not-attempted {
  background-color: #ff9999;
  border-color: #ff9999;
  color: #990000;
}
</style>