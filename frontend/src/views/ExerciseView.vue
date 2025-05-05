<template>
  <div class="exercise-page-container" v-if="!exercise.draft">

    <!-- Teacher Test Feedback View -->
    <div v-if="showTeacherFeedback" class="teacher-feedback-container">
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
    
    <!-- Student Feedback View -->
    <div v-else-if="showStudentFeedback" class="student-feedback-container">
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

        <div v-if="loadingFeedback">Loading feedback...</div>
        <div v-else-if="feedbackError">{{ feedbackError }}</div>
        <div v-else>
          <div 
            v-for="(item, index) in feedbackItems" 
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
                <div>{{ formatFeedbackUserAnswer(item, index) }}</div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="feedback-actions">
        <button @click="goToExercisesList" class="action-button list">Back to Exercises</button>
      </div>
    </div>

    <!-- Regular Exercise View (hidden when feedback is shown) -->
    <template v-if="!showTeacherFeedback && !showStudentFeedback">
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

          <!-- Dynamic component based on question questionType uncomment when other questionType components ready-->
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
              <circle cx="30" cy="30" r="25" fill="transparent" 
                :stroke="notAttemptedCount > 0 ? '#ff3b30' : '#b3d9ff'" 
                stroke-width="5" stroke-dasharray="157"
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

          <button @click="submitAttempt" class="submit-btn" 
            :class="{ 'warning': notAttemptedCount > 0 }"
            :disabled="submitting">
            <span v-if="submitting">Submitting...</span>
            <span v-else>Submit entire exercise</span>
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
import { useUsersStore } from "@/stores/users.js";
import { useFeedbackStore } from "@/stores/feedback.js";

const exerciseStore = useExerciseStore();
const usersStore = useUsersStore();
const feedbackStore = useFeedbackStore();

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
      submitting: false, // New flag to track submission state

      // Actual exercise will be set when exercise data is fetched
      exercise: {
        id: null,
        title: '',
        description: '',
        draft: false,
        questions: []
      },

      // Track status of each question: completed, bookmarked, not-attempted
      questionStatus: [],
      
      // Teacher test mode feedback
      showTeacherFeedback: false,
      teacherFeedback: {
        correctCount: 0,
        totalCount: 0,
        items: []
      },
      
      // Student feedback section (new)
      showStudentFeedback: false,
      loadingFeedback: false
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
    },
    isTeacherTestMode() {
      // Check if we're on a teacher test route and if the user is a teacher
      if (this.$route.path.includes('/teacher/exercises/') && this.$route.path.includes('/test')) {
        // Look for user info in the store
        if (usersStore.users.length > 0) {
          const userType = usersStore.users[0].userType;
          return userType === 'TEACHER';
        }
      }
      return false;
    },
    // Feedback related computed properties
    feedbackItems() {
      return feedbackStore.feedback || [];
    },
    feedbackError() {
      return feedbackStore.error;
    },
    totalQuestions() {
      return feedbackStore.totalQuestions;
    },
    correctCount() {
      return feedbackStore.correctCount;
    },
    score() {
      return feedbackStore.score;
    },
    scoreOffset() {
      return 314 * (1 - this.score / 100);
    },
    scoreColor() {
      if (this.score >= 80) return '#4CAF50';
      if (this.score >= 60) return '#FFC107';
      return '#F44336';
    },
    scoreMessage() {
      if (this.score >= 90) return 'Excellent!';
      if (this.score >= 80) return 'Great job!';
      if (this.score >= 70) return 'Good work!';
      if (this.score >= 60) return 'Passed!';
      return 'Keep practicing!';
    }
  },
  created() {
    // Initialize status for all questions as not-attempted
    this.initializeQuestionStatus();

    // Get the exercise ID from route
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
      // check if exercise and questions exist
      if (!this.exercise || !this.exercise.questions) {
        console.error('initialize user answers failed: exercise or questions not exist');
        this.userAnswers = [];
        return;
      }
      
      // Initialize empty answers for each question based on questionType
      this.userAnswers = this.exercise.questions.map(question => {
        if (!question) {
          console.error('initialize user answers failed: invalid question object');
          return null;
        }
        
        if (question.questionType === 'MULTIPLE_CHOICE') {
          return new Set(); // for storing selected indices
        } else if (question.questionType === 'TRUE_FALSE') {
          return null; // true, false, or null (not answered)
        } else if (question.questionType === 'SHORT_ANSWER') {
          return ''; // empty string for short answer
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
    async fetchExerciseData() {
      try {
        this.exercise = await exerciseStore.fetchExercise(this.exerciseId);
        
        // verify exercise data
        if (!this.exercise) {
          console.error('fetch exercise failed: return data is empty');
          alert('cannot load exercise data, please refresh the page');
          return;
        }
        
        if (!this.exercise.questions || !Array.isArray(this.exercise.questions)) {
          console.error('fetch exercise failed: questions not exist or not an array', this.exercise);
          alert('exercise data format error, please contact admin');
          return;
        }
        
        console.log(this.exercise);
        this.initializeQuestionStatus();
        this.initializeUserAnswers();
      } catch (error) {
        console.error('fetch exercise failed:', error);
        alert('load exercise failed: ' + error.message);
      }
    },
    async submitAttempt() {
      try {
        // check if there are unattempted questions
        const hasUnattemptedQuestions = this.notAttemptedCount > 0;
        
        // If there are uncompleted questions, show a warning and ask if the user wants to continue
        if (hasUnattemptedQuestions) {
          const confirmSubmit = confirm(`You have ${this.notAttemptedCount} questions that have not been attempted. Do you want to submit anyway?`);
          if (!confirmSubmit) {
            return; // User cancels submission
          }
        }

        // Get current user info first
        const userData = await usersStore.checkLogin();
        if (!userData || !userData[0]) {
          console.error("User not logged in or userData is empty");
          alert("You must be logged in to submit an attempt.");
          return;
        }

        const userId = userData[0].id;
        const isTeacher = userData[0].userType === 'TEACHER';
        console.log("User ID for submission:", userId, "Is Teacher:", isTeacher);

        // For teachers in test mode, show detailed feedback without submitting to backend
        if (isTeacher && this.$route.path.includes('/teacher/exercises/')) {
          console.log("Teacher test mode - not submitting to backend");
          
          // Generate local feedback
          const feedback = this.generateMockFeedback();
          console.log("Local feedback:", feedback);
          
          // Calculate scores
          let correctCount = feedback.filter(item => item.isCorrect).length;
          let totalCount = feedback.length;
          
          // Set feedback data
          this.teacherFeedback = {
            correctCount,
            totalCount,
            items: feedback
          };
          
          // Show feedback view
          this.showTeacherFeedback = true;
          
          return;
        }

        // Prepare the attempt object
        const attempt = {
          userid: userId,
          exerciseid: this.exercise.id,
          answers: this.userAnswers.map((answer, index) => {
            // make sure questions and current index question exist
            if (!this.exercise.questions || !this.exercise.questions[index]) {
              console.error(`question index ${index} not exist or invalid`);
              return {
                questionType: 'ERROR',
                frontendValue: null
              };
            }
            
            const question = this.exercise.questions[index];

            // Format answer according to what backend expects
            let formattedAnswer;
            if (question.questionType === 'MULTIPLE_CHOICE' && answer) {
              formattedAnswer = Array.from(answer); // Convert Set to Array
            } else {
              formattedAnswer = answer;
            }

            return {
              questionType: question.questionType,
              frontendValue: formattedAnswer
            };
          }).filter(answer => answer.questionType !== 'ERROR') // filter out error answers
        };

        console.log("Submitting attempt:", attempt);

        // Show a loading indicator or message
        this.submitting = true;

        try {
          console.log("Sending request to: http://localhost:8080/attempts");

          // Submit the attempt
          const response = await fetch('http://localhost:8080/attempts', {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json',
              'Accept': 'application/json',
              'Origin': 'http://localhost:3000'
            },
            credentials: 'include',
            mode: 'cors',
            body: JSON.stringify(attempt)
          });

          console.log("Response status:", response.status);

          if (!response.ok) {
            let errorMessage = `HTTP error! status: ${response.status}`;

            try {
              const errorText = await response.text();
              console.error('Error response content:', errorText);
              errorMessage += ` - ${errorText}`;
            } catch (textErr) {
              console.error('Could not read error response:', textErr);
            }

            throw new Error(errorMessage);
          }

          try {
            const responseData = await response.json();
            console.log("Attempt submitted successfully. Response:", responseData);

            if (responseData && responseData.id) {
              // Store the attempt ID 
              this.attemptId = responseData.id;
              localStorage.setItem('lastAttemptId', responseData.id);
              console.log("Stored attempt ID:", responseData.id);
              
              // Show feedback directly instead of redirecting
              await this.showFeedback(responseData.id);
            }
          } catch (parseErr) {
            console.warn("Could not parse response as JSON:", parseErr);
            alert("Your attempt was submitted, but we couldn't load the feedback. Please check the exercises page for your results.");
            this.$router.push(`/exercises`);
          }
        } catch (fetchError) {
          console.error("API error during submission:", fetchError);
          alert("Your attempt was submitted, but we couldn't get confirmation from the server. Please check the exercises page for your results.");
          this.$router.push(`/exercises`);
        }

      } catch (error) {
        console.error("Error during attempt submission:", error);
        alert("Error submitting attempt: " + (error.message || "Unknown error"));
      } finally {
        // Hide loading indicator
        this.submitting = false;
      }
    },

    // New method to show feedback
    async showFeedback(attemptId) {
      this.loadingFeedback = true;
      try {
        await feedbackStore.fetchFeedback(attemptId);
        this.showStudentFeedback = true;
      } catch (error) {
        console.error("Error loading feedback:", error);
        alert("Error loading feedback: " + error.message);
        this.$router.push(`/exercises`);
      } finally {
        this.loadingFeedback = false;
      }
    },
    
    // Go to exercises list
    goToExercisesList() {
      this.$router.push('/exercises');
    },
    
    // Format user answer for feedback display
    formatFeedbackUserAnswer(item, index) {
      if (item.questionType === 'MULTIPLE_CHOICE') {
        const frontend = item.frontendValue;
        const question = this.exercise.questions[index];
        if (!question || !Array.isArray(question.options)) return 'Unknown';

        if (Array.isArray(frontend)) {
          return frontend.map(i => question.options[i]).join(', ');
        } else if (typeof frontend === 'number') {
          return question.options[frontend];
        } else {
          return 'Invalid Answer';
        }
      }
      
      if (item.questionType === 'TRUE_FALSE') {
        return item.frontendValue ? 'True' : 'False';
      }

      return JSON.stringify(item.frontendValue);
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
      if (!question) return false;

      if (question.questionType === 'MULTIPLE_CHOICE') {
        const userAnswerArray = Array.from(userAnswer);
        if (!question.correctAnswerValue) {
          console.error('question missing correctAnswerValue property', question);
          return false;
        }
        if (userAnswerArray.length !== question.correctAnswerValue.length) return false;
        return question.correctAnswerValue.every(ans => userAnswerArray.includes(ans));
      } else if (question.questionType === 'TRUE_FALSE') {
        const correctValue = question.correctAnswerValue !== undefined ? question.correctAnswerValue : question.correctAnswer;
        return userAnswer === correctValue;
      } else if (question.questionType === 'SHORT_ANSWER') {
        const userAnswerLower = userAnswer.toLowerCase().trim();
        if (!Array.isArray(question.correctAnswerValue)) {
          console.error('SHORT_ANSWER question missing correctAnswerValue property', question);
          return false;
        }
        return question.correctAnswerValue.some(ans =>
          ans && userAnswerLower.includes(ans.toLowerCase())
        );
      }

      return false;
    },

    // Helper method to format the correct answer
    formatCorrectAnswer(question) {
      if (!question || !question.questionType) return '';
      
      if (question.questionType === 'MULTIPLE_CHOICE') {
        if (!Array.isArray(question.correctAnswerValue) || !Array.isArray(question.options)) {
          return 'answer format error';
        }
        return question.correctAnswerValue
          .filter(index => index >= 0 && index < question.options.length)
          .map(index => question.options[index])
          .join(', ');
      } else if (question.questionType === 'TRUE_FALSE') {
        const correctValue = question.correctAnswerValue !== undefined ? question.correctAnswerValue : question.correctAnswer;
        return correctValue ? 'True' : 'False';
      } else if (question.questionType === 'SHORT_ANSWER') {
        if (!Array.isArray(question.correctAnswerValue) || question.correctAnswerValue.length === 0) {
          return 'answer format error';
        }
        return question.correctAnswerValue[0];
      }
      return '';
    },

    // Format user answer for display in feedback
    formatUserAnswer(item) {
      if (item.userAnswer === null || item.userAnswer === undefined) {
        return 'not answered';
      }
      
      if (Array.isArray(item.userAnswer)) {
        // Multiple choice
        return item.userAnswer.map(index => this.getOptionText(item.questionId, index)).join(', ');
      } else if (typeof item.userAnswer === 'boolean') {
        // True/False
        return item.userAnswer ? 'True' : 'False';
      } else {
        // Short answer
        return item.userAnswer;
      }
    },
    
    // Get option text for multiple choice question
    getOptionText(questionId, optionIndex) {
      const question = this.exercise.questions.find(q => q.id === questionId);
      if (question && question.options && question.options.length > optionIndex) {
        return question.options[optionIndex];
      }
      return `option ${optionIndex}`;
    },
    
    // Format correct answer for display in feedback
    formatCorrectAnswerForDisplay(item) {
      return item.correctAnswer;
    },
    
    // Close teacher feedback and return to test
    closeTeacherFeedback() {
      this.showTeacherFeedback = false;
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
  position: relative;
}

.test-mode-indicator {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  background-color: #ffcc00;
  color: #333;
  text-align: center;
  padding: 8px;
  font-weight: bold;
  z-index: 100;
}

/* Teacher Test Feedback styles */
.teacher-feedback-container {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #f5f5f5;
  z-index: 50;
  padding: 50px 20px 20px;
  overflow-y: auto;
}

.feedback-header {
  text-align: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ddd;
}

.feedback-header h2 {
  font-size: 24px;
  margin-bottom: 10px;
  color: #333;
}

.feedback-header .summary {
  font-size: 18px;
}

.feedback-header .score {
  font-weight: bold;
  color: #4361ee;
}

.feedback-list {
  max-width: 800px;
  margin: 0 auto;
}

.feedback-item {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
}

.feedback-item.correct {
  border-left: 5px solid #4caf50;
}

.feedback-item.incorrect {
  border-left: 5px solid #f44336;
}

.question-number {
  font-weight: bold;
  color: #666;
  margin-bottom: 5px;
}

.question-text {
  font-size: 18px;
  margin-bottom: 15px;
  padding-right: 30px;
}

.result-icon {
  position: absolute;
  top: 20px;
  right: 20px;
  font-size: 24px;
  font-weight: bold;
}

.feedback-item.correct .result-icon {
  color: #4caf50;
}

.feedback-item.incorrect .result-icon {
  color: #f44336;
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
  padding-top: 15px;
  border-top: 1px dashed #ddd;
  color: #666;
}

.feedback-actions {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  margin-bottom: 30px;
}

.back-to-test-btn {
  background-color: #4361ee;
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.back-to-test-btn:hover {
  background-color: #3a0ca3;
  transform: translateY(-2px);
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
  width: 100%;
  padding: 15px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: bold;
  margin-top: 20px;
  transition: background-color 0.3s;
}

.submit-btn:hover {
  background-color: #3e8e41;
}

.submit-btn:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.submit-btn.warning {
  background-color: #ff3b30;
}

.submit-btn.warning:hover {
  background-color: #e62e28;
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

.submit-btn:hover:not(:disabled) {
  background-color: #3e9142;
}

.submit-btn:disabled {
  background-color: #a5d6a7;
  cursor: not-allowed;
}

/* Add styles for student feedback view */
.student-feedback-container {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #f5f5f5;
  z-index: 50;
  padding: 50px 20px 20px;
  overflow-y: auto;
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
  max-width: 800px;
  margin: 0 auto;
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

.question-status {
  font-weight: bold;
}

.question-status.correct {
  color: #4CAF50;
}

.question-status.incorrect {
  color: #F44336;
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

.action-button {
  padding: 12px 20px;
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