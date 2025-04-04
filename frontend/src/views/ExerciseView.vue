<template>
  <div class="exercise-page-container">

    <!-- Exercise Header - full width -->
    <div class="exercise-header">
      <h1>Requirements Engineering/Categories-Exercise</h1>
      <div class="progress-indicator">
        <div class="question-dots">
          <div
            v-for="(question, index) in exercise.questions"
            :key="index"
            class="question-dot"
            :class="{
              'completed': questionStatus[index] === 'completed',
              'bookmarked': questionStatus[index] === 'bookmarked',
              'not-attempted': questionStatus[index] === 'not-attempted',
              'current': currentQuestionIndex === index
            }"
            @click="navigateToQuestion(index)"
          >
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

        <!-- Dynamic component based on question type uncomment when other questiontype components ready-->
        <component
          :is="getQuestionComponent(currentQuestion.type)"
          :question="currentQuestion"
          :answer="userAnswers[currentQuestionIndex]"
          @update-answer="updateAnswer"
        />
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

        <button @click="submitExercise" class="submit-btn">
          Submit entire exercise
        </button>
      </div>
    </div>
  </div>
</template>

<script>
// Import question components 
// TODO: Create these components in separate files
import MultipleChoiceQuestion from '../components/MultipleChoiceQuestion.vue'; // To be created
import TrueFalseQuestion from '../components/TrueFalseQuestion.vue'; // To be created
import ShortAnswerQuestion from '../components/ShortAnswerQuestion.vue'; // To be created

export default {
  name: 'AttemptExercisePage',
  components: {
    MultipleChoiceQuestion,
    TrueFalseQuestion,
    ShortAnswerQuestion
  },
  data() {
    return {
      // This will come from API/store later
      exerciseId: null,
      currentQuestionIndex: 0,
      userAnswers: [], // Will store user's answers for each question
      attemptId: null, // Will be set when exercise is started

      // Placeholder exercise data - will be replaced with data from API
      exercise: {
        id: 'exercise-123',
        title: 'Requirements Engineering/Categories-Exercise',
        description: 'Practice categorizing requirements',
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
            ],
            correctAnswer: [0, 2] // indices of correct options
          },
          {
            id: 'q2',
            type: 'truefalse',
            text: 'Non-functional requirements specify what the system should do, not how it should do it.',
            correctAnswer: false
          },
          {
            id: 'q3',
            type: 'shortanswer',
            text: 'Name one technique used for requirements elicitation.',
            correctAnswer: ['interview', 'survey', 'observation', 'workshop', 'brainstorming', 'prototyping']
          },
          {
            id: 'q4',
            type: 'multichoice',
            text: 'Which of these are quality attributes in software architecture?',
            options: [
              'Reliability',
              'Documentation',
              'Usability',
              'Performance'
            ],
            correctAnswer: [0, 2, 3]
          },
          {
            id: 'q5',
            type: 'truefalse',
            text: 'Requirements should always be specific, measurable, achievable, relevant, and time-bound (SMART).',
            correctAnswer: true
          },
          {
            id: 'q6',
            type: 'shortanswer',
            text: 'What does NFR stand for in requirements engineering?',
            correctAnswer: ['non-functional requirement', 'non functional requirement', 'non functional requirements']
          },
          {
            id: 'q7',
            type: 'multichoice',
            text: 'Which of these are common requirement specification formats?',
            options: [
              'User stories',
              'SQL queries',
              'Use cases',
              'Class diagrams'
            ],
            correctAnswer: [0, 2]
          },
          {
            id: 'q8',
            type: 'shortanswer',
            text: 'What is the main purpose of a requirements traceability matrix?',
            correctAnswer: ['track', 'tracing', 'trace', 'mapping', 'map']
          },
          {
            id: 'q9',
            type: 'multichoice',
            text: 'Which are techniques for requirements validation?',
            options: [
              'Reviews',
              'Unit testing',
              'Prototyping',
              'Inspections'
            ],
            correctAnswer: [0, 2, 3]
          },
          {
            id: 'q10',
            type: 'truefalse',
            text: 'Requirements should be frozen after the initial requirements phase.',
            correctAnswer: false
          }
        ]
      },

      // Track status of each question: completed, bookmarked, not-attempted
      questionStatus: []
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
    // Initialize status for all questions as not-attempted
    this.initializeQuestionStatus();

    // Get the exercise ID from route params
    this.exerciseId = this.$route?.params?.id || 'default-exercise';

    // TODO: Fetch exercise data from API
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
    getQuestionComponent(type) {
      switch (type) {
        case 'multichoice':
          return 'MultipleChoiceQuestion';
        case 'truefalse':
          return 'TrueFalseQuestion';
        case 'shortanswer':
          return 'ShortAnswerQuestion';
        default:
          console.error(`Unknown question type: ${type}`);
          return null;
      }
    },
    updateAnswer(answer) {
      // Update the answer for current question
      this.userAnswers[this.currentQuestionIndex] = answer;

      // Mark question as completed if it has an answer
      if (this.hasValidAnswer(answer)) {
        this.questionStatus[this.currentQuestionIndex] = 'completed';
      }
    },
    hasValidAnswer(answer) {
      if (answer === null || answer === undefined) return false;

      // For multichoice (Set)
      if (answer instanceof Set) return answer.size > 0;

      // For truefalse (boolean)
      if (typeof answer === 'boolean') return true;

      // For shortanswer (string)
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
        // If already bookmarked, revert to previous status or not-attempted
        this.questionStatus[this.currentQuestionIndex] =
          this.hasValidAnswer(this.userAnswers[this.currentQuestionIndex])
            ? 'completed'
            : 'not-attempted';
      } else {
        // If not bookmarked, set to bookmarked
        this.questionStatus[this.currentQuestionIndex] = 'bookmarked';
      }
    },
    fetchExerciseData() {
      // TODO: Replace with actual API call
      // Example API call:
      // this.$api.getExercise(this.exerciseId)
      //   .then(response => {
      //     this.exercise = response.data;
      //     this.initializeQuestionStatus();
      //     this.initializeUserAnswers();
      //   })
      //   .catch(error => {
      //     console.error('Error fetching exercise:', error);
      //   });

      // For now we're using placeholder data already defined
      console.log('Fetching exercise data for ID:', this.exerciseId);
    },
    submitExercise() {
      // Prepare data for submission
      const attempt = {
        exerciseId: this.exercise.id,
        answers: this.userAnswers.map((answer, index) => {
          const question = this.exercise.questions[index];

          // Format answer according to what backend expects
          let formattedAnswer;
          if (question.type === 'multichoice') {
            formattedAnswer = Array.from(answer); // Convert Set to Array
          } else {
            formattedAnswer = answer;
          }

          return {
            questionId: question.id,
            type: question.type,
            answer: formattedAnswer
          };
        })
      };

      // TODO: Submit to backend API
      console.log('Submitting exercise attempt:', attempt);
      // this.$api.submitAttempt(attempt)
      //   .then(response => {
      //     // Navigate to feedback page
      //     this.$router.push({ 
      //       name: 'ExerciseFeedback', 
      //       params: { 
      //         attemptId: response.data.id,
      //         exerciseId: this.exercise.id 
      //       } 
      //     });
      //   })
      //   .catch(error => {
      //     console.error('Error submitting attempt:', error);
      //   });

      // For demonstration without API
      // Create a mock result object
      const mockResult = {
        id: 'attempt-' + Date.now(),
        score: Math.floor(Math.random() * 100),
        feedback: this.generateMockFeedback()
      };
      
      // Store in localStorage so the feedback page can access it
      localStorage.setItem('latestAttempt', JSON.stringify(mockResult));
      
      // Navigate to feedback page
      this.$router.push({ 
        name: 'ExerciseFeedback', 
        params: { 
          attemptId: mockResult.id,
          exerciseId: this.exercise.id 
        } 
      });
    },
    
    // Helper method to generate mock feedback data
    generateMockFeedback() {
      return this.exercise.questions.map((question, index) => {
        const userAnswer = this.userAnswers[index];
        const isCorrect = this.evaluateAnswer(question, userAnswer);
        
        return {
          questionId: question.id,
          questionText: question.text,
          userAnswer: userAnswer instanceof Set ? Array.from(userAnswer) : userAnswer,
          correctAnswer: question.correctAnswer,
          isCorrect,
          explanation: isCorrect 
            ? 'Correct answer!' 
            : 'Incorrect. The correct answer is: ' + this.formatCorrectAnswer(question)
        };
      });
    },
    
    // evaluateAnswer 
    evaluateAnswer(question, userAnswer) {
      if (!userAnswer) return false;
      
      if (question.type === 'multichoice') {
        const userAnswerArray = Array.from(userAnswer);
        if (userAnswerArray.length !== question.correctAnswer.length) return false;
        return question.correctAnswer.every(ans => userAnswerArray.includes(ans));
      } else if (question.type === 'truefalse') {
        return userAnswer === question.correctAnswer;
      } else if (question.type === 'shortanswer') {
        const userAnswerLower = userAnswer.toLowerCase().trim();
        return question.correctAnswer.some(ans => 
          userAnswerLower.includes(ans.toLowerCase())
        );
      }
      
      return false;
    },
    
    // Helper method to format the correct answer
    formatCorrectAnswer(question) {
      if (question.type === 'multichoice') {
        return question.correctAnswer.map(index => question.options[index]).join(', ');
      } else if (question.type === 'truefalse') {
        return question.correctAnswer ? 'True' : 'False';
      } else if (question.type === 'shortanswer') {
        return question.correctAnswer[0];
      }
      return '';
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