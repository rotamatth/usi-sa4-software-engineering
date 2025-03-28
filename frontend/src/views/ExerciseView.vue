<template>
  <div class="exercise-page-container">

    <!-- Exercise Header - full width -->
    <div class="exercise-header">
      <h1>Requirements Engineering/Categories-Exercise</h1>
      <div class="progress-indicator">
        <div class="question-dots">
          <div v-for="(question, index) in exercise.questions" :key="index" class="question-dot"
            :class="{ 'current': currentQuestionIndex === index }" @click="navigateToQuestion(index)">
            {{ index + 1 }}
          </div>
        </div>
      </div>
    </div>

    <!-- Main question area - 80% -->
    <div class="question-container">
      <div v-if="currentQuestion" class="question-content">
        <!-- Question text -->
        <h2>Question {{ currentQuestionIndex + 1 }}</h2>
        <p class="question-text">{{ currentQuestion.text }}</p>

        <!-- Dynamic component based on question type -->
        <component
          v-if="currentQuestion.type === 'multichoice'"
          :is="'MultipleChoiceQuestion'"
          :question="currentQuestion"
          :answer="userAnswers[currentQuestionIndex]"
          @update-answer="updateAnswer"
        />
        <div v-else class="question-placeholder">
          Component for {{ currentQuestion.type }} will be rendered here
        </div>
      </div>
      <div v-else class="no-question">
        No questions available
      </div>

      <!-- Navigation buttons -->
      <div class="question-navigation">
        <button 
          @click="previousQuestion" 
          :disabled="currentQuestionIndex === 0"
          class="nav-button"
        >
          Previous
        </button>
        <button 
          @click="nextQuestion" 
          :disabled="currentQuestionIndex === exercise.questions.length - 1"
          class="nav-button"
        >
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
              stroke-dashoffset="157" transform="rotate(-90 30 30)" />
            <text x="30" y="35" text-anchor="middle" fill="#333">0%</text>
          </svg>
        </div>

        <div class="status-legend">
          <div class="status-item">
            <div class="status-dot completed"></div>
            <span>Completed</span>
            <span class="status-count">0/{{ exercise.questions.length }}</span>
          </div>
          <div class="status-item">
            <div class="status-dot bookmarked"></div>
            <span>Bookmarked</span>
            <span class="status-count">0/{{ exercise.questions.length }}</span>
          </div>
          <div class="status-item">
            <div class="status-dot not-attempted"></div>
            <span>Not attempted</span>
            <span class="status-count">{{ exercise.questions.length }}/{{ exercise.questions.length }}</span>
          </div>
        </div>

        <button class="submit-btn">
          Submit entire exercise
        </button>
      </div>
    </div>
  </div>
</template>

<script>
// Import question component
import MultipleChoiceQuestion from '../components/MultipleChoiceQuestion.vue';

export default {
  name: 'AttemptExercisePage',
  components: {
    MultipleChoiceQuestion
  },
  data() {
    return {
      currentQuestionIndex: 0,
      userAnswers: [], // Will store user's answers for each question
      exercise: {
        id: 'exercise-123',
        title: 'Requirements Engineering/Categories-Exercise',
        questions: [
          {
            id: 'q1',
            type: 'multichoice',
            text: 'Which of the following are functional requirements?',
            options: [
              'The system shall authenticate users',
              'The system shall respond within 2 seconds',
              'The system shall store customer data',
              'The system shall have 99.9% uptime'
            ]
          },
          {
            id: 'q2',
            type: 'truefalse',
            text: 'Non-functional requirements specify what the system should do, not how it should do it.',
          },
          {
            id: 'q3',
            type: 'shortanswer',
            text: 'Name one technique used for requirements elicitation.',
          }
        ]
      },
      questionStatus: []
    };
  },
  computed: {
    currentQuestion() {
      if (!this.exercise || !this.exercise.questions || this.exercise.questions.length === 0) {
        return null;
      }
      return this.exercise.questions[this.currentQuestionIndex];
    }
  },
  created() {
    // Initialize status for all questions as not-attempted
    this.initializeQuestionStatus();
    
    // Initialize empty answers for all questions
    this.initializeUserAnswers();
  },
  methods: {
    initializeQuestionStatus() {
      // Set initial status for all questions as 'not-attempted'
      this.questionStatus = this.exercise.questions.map(() => 'not-attempted');
    },
    initializeUserAnswers() {
      // Initialize empty answers for each question based on type
      this.userAnswers = this.exercise.questions.map(question => {
        if (question.type === 'multichoice') {
          return new Set(); // for storing selected indices
        } else if (question.type === 'truefalse') {
          return null; // true, false, or null (not answered)
        } else if (question.type === 'shortanswer') {
          return ''; // empty string for short answer
        }
        return null;
      });
    },
    updateAnswer(answer) {
      // Update the answer for current question
      this.userAnswers[this.currentQuestionIndex] = answer;
      
      // Mark question as completed if it has an answer
      if (
        (answer instanceof Set && answer.size > 0) || 
        (typeof answer === 'boolean') || 
        (typeof answer === 'string' && answer.trim().length > 0)
      ) {
        this.questionStatus[this.currentQuestionIndex] = 'completed';
      }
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

/* Navbar placeholder */
.navbar-placeholder {
  grid-column: 1 / span 3;
  background-color: #f8f8f8;
  padding: 10px 20px;
  border-bottom: 1px solid #e0e0e0;
}

.nav-items {
  display: flex;
  justify-content: center;
  gap: 50px;
}

.nav-item {
  padding: 10px;
  cursor: pointer;
}

.user-icon {
  margin-left: auto;
}

/* Exercise header - spans full width */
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

</style>