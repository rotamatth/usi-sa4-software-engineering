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

            <!-- Teacher Override for Short Answer -->
            <div v-if="item.questionType === 'SHORT_ANSWER'" class="teacher-override">
              <div v-if="item.teacherOverride === undefined">
                <p><strong>Final Grade:</strong> {{ item.isCorrect ? 'Correct' : 'Incorrect' }}</p>
                <button @click="initiateOverride(index)">Override Grade</button>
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
          
          <!-- Variant questions section -->
          <div v-if="hasVariants" class="variants-section">
            <h3>Variant Questions</h3>
            <div v-for="(variant, variantIndex) in currentQuestionVariants" :key="variantIndex" class="variant-item">
              <div class="variant-header">Variant #{{ variantIndex + 1 }}</div>
              <p class="variant-text">{{ variant.text }}</p>
              
              <!-- 为变体题添加回答组件 -->
              <component :is="getQuestionComponent(currentQuestionType)" 
                :question="variant"
                :answer="getVariantAnswer(currentQuestionIndex, variantIndex + 1)"
                @update-answer="(answer) => updateVariantAnswer(currentQuestionIndex, variantIndex + 1, answer)" />
            </div>
          </div>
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
      variantAnswers: {}, // Store variant answers, format: {questionIndex: {variantIndex: answer}}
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
      const currentQuestion = this.exercise?.questions?.[this.currentQuestionIndex];
      if (!currentQuestion) return null;
      
      // If we need to display variant questions, get the variant from the variants array
      if (currentQuestion.variants && currentQuestion.variants.length > 0) {
        return currentQuestion.variants[0]; // Get the first variant
      }
      
      // If there are no variants, use the prototype question
      return currentQuestion;
    },
    currentQuestionType() {
      const currentQuestion = this.exercise?.questions?.[this.currentQuestionIndex];
      if (!currentQuestion) return null;
      
      // Ensure the type matches the currently displayed question
      return currentQuestion.questionType;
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
    hasVariants() {
      const currentQuestion = this.exercise?.questions?.[this.currentQuestionIndex];
      return currentQuestion && 
             currentQuestion.variants && 
             currentQuestion.variants.length > 1; // Only show variant area if there's more than 1 variant
    },
    currentQuestionVariants() {
      const currentQuestion = this.exercise?.questions?.[this.currentQuestionIndex];
      if (!currentQuestion || !currentQuestion.variants || currentQuestion.variants.length <= 1) {
        return [];
      }
      
      // Return all variants except the first one (since the first variant is already displayed as the main question)
      return currentQuestion.variants.slice(1);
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
        
              // Check if each question has a variants array
      this.exercise.questions.forEach((question, index) => {
        console.log(`Question ${index} type:`, question.questionType);
        console.log(`Question ${index} has variants:`, !!question.variants);
        
        // If there's no variants array or it's empty, create a variant containing the current question properties
        if (!question.variants || question.variants.length === 0) {
          console.log(`Creating synthetic variant for question ${index}`);
          
          // Create a deep copy of the variant, ensuring all necessary properties are copied
          const variant = { 
            // Copy all properties of the question
            ...question,
            // Ensure these key fields are correctly copied
            text: question.text || '(No question text)',
            options: question.options ? [...question.options] : [],
            correctOptions: question.correctOptions ? [...question.correctOptions] : [],
            correctAnswerValue: question.correctAnswerValue,
            // Add an identifier indicating this is a variant created from the prototype question
            isGeneratedVariant: true
          };
          
          // Add the variant to the question's variants array
          question.variants = [variant];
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
        
        let allFeedbackItems = [];
        
        // Process answers for prototype questions
        this.exercise.questions.forEach((question, index) => {
          // Get current user answer
          const userAnswer = this.userAnswers[index];
          
          // Get the question variant (if it exists) or use the original question
          const questionVariant = question.variants && question.variants.length > 0 
            ? question.variants[0] 
            : question;
          
          // Determine if the answer is correct
          let isCorrect = this.evaluateAnswer(question.questionType, userAnswer, questionVariant);
          
          // Create feedback item
          const feedbackItem = this.createFeedbackItem(question, questionVariant, userAnswer, isCorrect, '原型题');
          allFeedbackItems.push(feedbackItem);
          
          // Process variant question answers
          if (question.variants && question.variants.length > 1 && this.variantAnswers[index]) {
            // Start from index 1, because index 0 is the prototype question
            question.variants.slice(1).forEach((variant, variantIndex) => {
              const variantAnswer = this.getVariantAnswer(index, variantIndex + 1);
              
              // Only add to feedback if the user answered the variant question
              if (this.hasValidAnswer(variantAnswer)) {
                const variantIsCorrect = this.evaluateAnswer(question.questionType, variantAnswer, variant);
                const variantFeedbackItem = this.createFeedbackItem(
                  question, 
                  variant, 
                  variantAnswer, 
                  variantIsCorrect, 
                  `问题${index + 1}的变体#${variantIndex + 1}`
                );
                allFeedbackItems.push(variantFeedbackItem);
              }
            });
          }
        });

        this.teacherFeedback = {
          correctCount: allFeedbackItems.filter(item => item.isCorrect).length,
          totalCount: allFeedbackItems.length,
          items: allFeedbackItems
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
    },
    getVariantAnswer(questionIndex, variantIndex) {
      // Get the answer for a specific variant, return default value if it doesn't exist
      if (!this.variantAnswers[questionIndex] || !this.variantAnswers[questionIndex][variantIndex]) {
        const questionType = this.exercise.questions[questionIndex].questionType;
        
        if (questionType === 'MULTIPLE_CHOICE') {
          return new Set();
        } else if (questionType === 'TRUE_FALSE') {
          return null;
        } else if (questionType === 'SHORT_ANSWER') {
          return '';
        }
        return null;
      }
      
      return this.variantAnswers[questionIndex][variantIndex];
    },
    updateVariantAnswer(questionIndex, variantIndex, answer) {
      // Initialize the variant answer object for the question (if it doesn't exist)
      if (!this.variantAnswers[questionIndex]) {
        this.variantAnswers[questionIndex] = {};
      }
      
      // Save the variant answer
      this.variantAnswers[questionIndex][variantIndex] = answer;
      
      console.log(`Updated variant answer: Question ${questionIndex}, Variant ${variantIndex}`, answer);
    },
    // Helper method to evaluate if an answer is correct
    evaluateAnswer(questionType, userAnswer, questionVariant) {
      let isCorrect = false;
      
      if (questionType === 'MULTIPLE_CHOICE') {
        // Multiple choice question
        const selectedOptions = Array.from(userAnswer || new Set());
        const correctOptions = questionVariant.correctAnswerValue || [];
        
        isCorrect = 
          selectedOptions.length === correctOptions.length && 
          selectedOptions.every(option => correctOptions.includes(option));
      } 
      else if (questionType === 'TRUE_FALSE') {
        // True/False question
        isCorrect = userAnswer === questionVariant.correctAnswerValue;
      }
      else if (questionType === 'SHORT_ANSWER') {
        // Short answer question - in teacher self-evaluation mode, default to marking as correct
        isCorrect = true;
      }
      
      return isCorrect;
    },
    // Helper method to create feedback items
    createFeedbackItem(question, questionVariant, userAnswer, isCorrect, questionLabel) {
      // Create feedback item, ensuring all required fields exist
      const feedbackItem = {
        questionText: `${questionLabel}: ${questionVariant.text || 'Question text not found'}`,
        questionType: question.questionType,
        isCorrect: isCorrect,
        aiGradedScore: isCorrect ? 1 : 0,
        aiReasoning: "No AI grading in teacher self-test mode.",
        explanation: "This is teacher self-test mode. You can compare your answers with the correct answers."
      };
      
      // Add specific fields based on question type
      if (question.questionType === 'MULTIPLE_CHOICE') {
        // Save original options array for display lookup
        feedbackItem.options = questionVariant.options || [];
        
        // Save user's selected index set
        feedbackItem.userAnswer = Array.from(userAnswer || new Set());
        
        // Save correct answer index set
        feedbackItem.correctOptions = questionVariant.correctAnswerValue || [];
      } else if (question.questionType === 'TRUE_FALSE') {
        feedbackItem.userAnswer = userAnswer;
        feedbackItem.correctAnswerValue = questionVariant.correctAnswerValue;
      } else if (question.questionType === 'SHORT_ANSWER') {
        feedbackItem.userAnswer = userAnswer || '';
        feedbackItem.correctAnswerSentence = questionVariant.correctAnswerValue || 'No standard answer set';
      }
      
      return feedbackItem;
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

/* Variant questions area styles */
.variants-section {
  margin-top: 30px;
  border-top: 1px dashed #ccc;
  padding-top: 20px;
}

.variants-section h3 {
  font-size: 1.2rem;
  margin-bottom: 15px;
  color: #555;
}

.variant-item {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f5f5;
  border-radius: 6px;
  border-left: 4px solid #4a90e2;
}

.variant-header {
  font-weight: bold;
  margin-bottom: 10px;
  color: #4a90e2;
}

.variant-text {
  margin-bottom: 15px;
}

.variant-options {
  margin-left: 15px;
}

.variant-option {
  margin-bottom: 8px;
  display: flex;
  align-items: flex-start;
}

.option-indicator {
  margin-right: 8px;
  font-weight: bold;
}

.correct-indicator {
  margin-left: 8px;
  color: #4caf50;
  font-weight: bold;
}
</style>