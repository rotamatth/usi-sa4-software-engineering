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
            <div v-if="!item.isCorrect && item.questionType !== 'SHORT_ANSWER'" class="correct-answer">
              <strong>Correct Answer:</strong> {{ formatCorrectAnswerForDisplay(item) }}
            </div>
            <div v-if="item.questionType === 'SHORT_ANSWER' && !item.isCorrect" class="correct-answer">
              <strong>Teacher's Correct Answer:</strong> {{ item.correctAnswerSentence }}
            </div>
            <div class="explanation" v-if="item.questionType !== 'SHORT_ANSWER'">{{ item.explanation }}</div>

            <!-- AI Grading for Short Answer -->
            <div v-if="item.questionType === 'SHORT_ANSWER'" class="ai-grading-details">
              <h4>AI Assessment</h4>
              <p><strong>AI Grade:</strong> {{ item.aiGradedScore === 1 ? 'Correct' : 'Incorrect' }}</p>
              <p><strong>AI Reasoning:</strong> {{ item.aiReasoning }}</p>
              
              <div v-if="item.teacherOverride === undefined">
                <p><strong>Final Grade:</strong> {{ item.isCorrect ? 'Correct' : 'Incorrect' }}</p>
                <button @click="initiateOverride(index)">Override AI Grade</button>
              </div>
              <div v-else class="teacher-override">
                <h4>Teacher Override</h4>
                <label>
                  <input type="checkbox" v-model="item.teacherOverriddenCorrect" @change="updateTeacherConfirmedGrade(index)"> Mark as Correct
                </label>
                <textarea v-model="item.teacherOverriddenReasoning" placeholder="Reason for override (optional)"></textarea>
                <p><strong>Final Grade:</strong> {{ item.isCorrect ? 'Correct' : 'Incorrect' }}</p>
                <button @click="confirmOverride(index)">Confirm Override</button>
                <button @click="cancelOverride(index)">Cancel Override</button>
              </div>
            </div>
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
          
          <!-- Debug info, can be removed after fixing -->
          <div class="debug-info" style="background: #f0f0f0; padding: 8px; margin: 10px 0; border-radius: 4px; font-size: 12px; display: none;">
            <p><strong>Debug:</strong> Question Type: {{ currentQuestionType }}</p>
            <pre>{{ JSON.stringify(currentQuestion, null, 2) }}</pre>
          </div>

          <!-- Dynamic component based on question questionType -->
          <component :is="getQuestionComponent(currentQuestionType)" :question="currentQuestion"
            :answer="userAnswers[currentQuestionIndex]" @update-answer="updateAnswer" />
        </div>
        <div v-else class="no-question">
          No questions available
          
          <!-- Debug info, can be removed after fixing -->
          <div class="debug-info" style="background: #f0f0f0; padding: 8px; margin: 10px 0; border-radius: 4px; font-size: 12px; display: none;">
            <p><strong>Debug:</strong> Current Question Index: {{ currentQuestionIndex }}</p>
            <p>Exercise Questions Count: {{ exercise?.questions?.length || 0 }}</p>
            <p>Exercise Questions Structure:</p>
            <pre>{{ JSON.stringify(exercise?.questions, null, 2) }}</pre>
          </div>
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
import { useUsersStore } from "@/stores/users.js";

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
      if (
        this.exercise &&
        this.exercise.questions &&
        this.exercise.questions.length > this.currentQuestionIndex &&
        this.exercise.questions[this.currentQuestionIndex] &&
        this.exercise.questions[this.currentQuestionIndex].variants &&
        this.exercise.questions[this.currentQuestionIndex].variants.length > 0
      ) {
        // return the first variant of the current question
        return this.exercise.questions[this.currentQuestionIndex].variants[0];
      }
      // if no variant is found or any item in the path is empty, return the entire question object to try compatibility handling
      return this.exercise.questions[this.currentQuestionIndex] || null;
    },
    currentQuestionType() {
      if (
        this.exercise &&
        this.exercise.questions &&
        this.exercise.questions.length > this.currentQuestionIndex &&
        this.exercise.questions[this.currentQuestionIndex]
      ) {
        return this.exercise.questions[this.currentQuestionIndex].questionType;
      }
      return null;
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
        console.log('Questions array:', this.exercise.questions);
        
        // check if each question has a variants array
        this.exercise.questions.forEach((question, index) => {
          console.log(`Question ${index} type:`, question.questionType);
          console.log(`Question ${index} has variants:`, !!question.variants);
          
          // if there is no variants array or the array is empty, create an array with the current question as the only variant
          if (!question.variants || question.variants.length === 0) {
            console.log(`Creating synthetic variant for question ${index}`);
            question.variants = [{ 
              ...question,
              // keep necessary fields as variant properties
              text: question.text || '(No question text)',
              options: question.options || [],
              correctOptions: question.correctOptions || [],
              correctAnswerValue: question.correctAnswerValue
            }];
          }
        });
        
        this.initializeQuestionStatus();
        this.initializeUserAnswers();
      } catch (error) {
        console.error('fetch exercise failed:', error);
        alert('load exercise failed: ' + error.message);
      }
    },
    async generateFeedback() {
      if (this.submitting) return;
      this.submitting = true;

      try {
        // Teacher does not need to actually submit an attempt, generate feedback locally
        console.log('Generating teacher self-test feedback');
        
        // Build feedback items
        const feedbackItems = this.exercise.questions.map((question, index) => {
          // Get current user answer
          const userAnswer = this.userAnswers[index];
          const questionVariant = question.variants && question.variants.length > 0 ? question.variants[0] : {};
          
          // Determine if answer is correct - using local validation
          let isCorrect = false;
          
          if (question.questionType === 'MULTIPLE_CHOICE') {
            // For multiple choice questions, check if selected options match correct options
            const selectedOptions = Array.from(userAnswer || new Set());
            // Backend's correctAnswerValue stores option indices
            const correctOptions = questionVariant.correctAnswerValue || [];
            
            console.log('Multiple choice info:', {
              selectedOptions,
              correctOptions,
              options: questionVariant.options
            });
            
            isCorrect = 
              selectedOptions.length === correctOptions.length && 
              selectedOptions.every(option => correctOptions.includes(option));
          } 
          else if (question.questionType === 'TRUE_FALSE') {
            // For true/false questions, check if it matches the correct answer
            isCorrect = userAnswer === questionVariant.correctAnswerValue;
          }
          else if (question.questionType === 'SHORT_ANSWER') {
            // For short answer questions, teacher needs to judge themselves
            // Without AI grading, temporarily mark as correct for teacher review
            isCorrect = true;
          }
          
          // Create feedback item, ensure all required fields exist
          const feedbackItem = {
            questionText: questionVariant.text || 'No question text found',
            questionType: question.questionType,
            isCorrect: isCorrect,
            aiGradedScore: isCorrect ? 1 : 0,
            aiReasoning: "No AI grading in teacher self-test mode.",
            explanation: "This is teacher self-test mode. You can compare your answers with the correct ones."
          };
          
          // Add specific fields based on question type
          if (question.questionType === 'MULTIPLE_CHOICE') {
            // Save original options array for display lookup
            feedbackItem.options = questionVariant.options || [];
            
            // Save user selected indices set
            feedbackItem.userAnswer = Array.from(userAnswer || new Set());
            
            // Save correct answer indices set - backend's correctAnswerValue is the indices set
            feedbackItem.correctOptions = questionVariant.correctAnswerValue || [];
            
            console.log('feedbackItem multiple choice:', {
              userAnswer: feedbackItem.userAnswer,
              correctOptions: feedbackItem.correctOptions,
              options: feedbackItem.options
            });
          } else if (question.questionType === 'TRUE_FALSE') {
            feedbackItem.userAnswer = userAnswer;
            feedbackItem.correctAnswerValue = questionVariant.correctAnswerValue;
          } else if (question.questionType === 'SHORT_ANSWER') {
            feedbackItem.userAnswer = userAnswer || '';
            feedbackItem.correctAnswerSentence = questionVariant.correctAnswerValue || 'No standard answer set';
          }
          
          return feedbackItem;
        });

        this.teacherFeedback = {
          correctCount: feedbackItems.filter(item => item.isCorrect).length,
          totalCount: this.exercise.questions.length,
          items: feedbackItems
        };
        
        console.log('Generated feedback:', this.teacherFeedback);
      } catch (error) {
        console.error('Error generating feedback:', error);
        alert(`Error: ${error.message || 'Could not generate feedback'}`);
      } finally {
        this.submitting = false;
      }
    },
    initiateOverride(index) {
      const item = this.teacherFeedback.items[index];
      item.teacherOverride = true;
      item.teacherOverriddenCorrect = item.isCorrect; // Pre-fill with current status
      item.teacherOverriddenReasoning = item.explanation || ''; // Pre-fill with current explanation or AI reasoning if preferred
      // Vue.set(this.teacherFeedback.items, index, item); // Ensure reactivity if needed, though direct mutation often works
      this.$forceUpdate(); // Force update if Vue doesn't pick up nested changes
    },
    updateTeacherConfirmedGrade(index) {
        const item = this.teacherFeedback.items[index];
        // This method is primarily for when the checkbox changes the teacherOverriddenCorrect
        // The actual confirmation of the override happens in confirmOverride
        // We can update the live isCorrect based on the checkbox for immediate feedback
        if (item.teacherOverride !== undefined) {
             item.isCorrect = item.teacherOverriddenCorrect;
        }
        this.$forceUpdate(); 
    },
    confirmOverride(index) {
      const item = this.teacherFeedback.items[index];
      item.isCorrect = item.teacherOverriddenCorrect;
      item.explanation = item.teacherOverriddenReasoning; // Teacher's reasoning becomes the main explanation
      // item.teacherConfirmedGrade = item.isCorrect ? 1 : 0;
      delete item.teacherOverride; // Remove override state
      delete item.teacherOverriddenCorrect;
      delete item.teacherOverriddenReasoning;
      // Vue.set(this.teacherFeedback.items, index, item);
      this.$forceUpdate(); 
    },
    cancelOverride(index) {
      const item = this.teacherFeedback.items[index];
      // Revert to AI's grade and reasoning before override was initiated
      item.isCorrect = item.aiGradedScore === 1;
      item.explanation = item.aiReasoning; // Or keep original explanation if there was one
      // item.teacherConfirmedGrade = item.aiGradedScore;
      delete item.teacherOverride;
      delete item.teacherOverriddenCorrect;
      delete item.teacherOverriddenReasoning;
      // Vue.set(this.teacherFeedback.items, index, item);
      this.$forceUpdate(); 
    },
    formatUserAnswer(item) {
      if (!item || !item.questionType) {
        return 'No answer';
      }

      if (item.questionType === 'MULTIPLE_CHOICE') {
        // Check if userAnswer and options exist
        if (Array.isArray(item.userAnswer) && item.userAnswer.length > 0 && Array.isArray(item.options)) {
          // Convert option indices to option text
          return item.userAnswer
            .map(index => {
              // Safely check index range
              if (typeof index === 'number' && index >= 0 && index < item.options.length) {
                return item.options[index];
              }
              return `Option ${index}`; // Fallback display for invalid index
            })
            .join(', ');
        }
        return 'No answer';
      } else if (item.questionType === 'TRUE_FALSE') {
        return item.userAnswer === true ? 'True' : item.userAnswer === false ? 'False' : 'No answer';
      }
      
      // SHORT_ANSWER or other types
      return item.userAnswer || 'No answer';
    },
    formatCorrectAnswerForDisplay(item) {
      if (!item || !item.questionType) {
        return 'N/A';
      }

      if (item.questionType === 'MULTIPLE_CHOICE') {
        // Check if correctOptions and options exist
        if (Array.isArray(item.correctOptions) && item.correctOptions.length > 0 && Array.isArray(item.options)) {
          // Convert correct option indices to option text
          return item.correctOptions
            .map(index => {
              // Safely check index range
              if (typeof index === 'number' && index >= 0 && index < item.options.length) {
                return item.options[index];
              }
              return `Option ${index}`; // Fallback display for invalid index
            })
            .join(', ');
        }
        return 'N/A (Cannot display correct options)';
      } else if (item.questionType === 'TRUE_FALSE') {
        return item.correctAnswerValue === true ? 'True' : 'False';
      } else if (item.questionType === 'SHORT_ANSWER') {
        return item.correctAnswerSentence || 'N/A'; 
      }
      return 'N/A';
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