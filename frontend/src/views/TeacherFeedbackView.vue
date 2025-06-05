<template>
  <div class="exercise-page-container" v-if="!exercise.draft">
    <!-- Teacher Test Feedback View -->
    <div class="teacher-feedback-container" v-if="teacherFeedback.items.length > 0">
      <div class="feedback-header">
        <h2>Exercise Test Result</h2>
      </div>
      
      <div class="feedback-list">
        <div v-for="(item, index) in teacherFeedback.items" :key="index" class="feedback-item" 
             :class="{ 'correct': item.isCorrect && item.questionType !== 'SHORT_ANSWER', 
                     'incorrect': !item.isCorrect && item.questionType !== 'SHORT_ANSWER', 
                     'neutral': item.questionType === 'SHORT_ANSWER' }">
          <div class="question-number">{{ extractQuestionNumber(item.questionText) }}</div>
          <div class="question-text">{{ item.questionText }}</div>
          <div class="result-icon" v-if="item.questionType !== 'SHORT_ANSWER'">{{ item.isCorrect ? '✓' : '✗' }}</div>
          <div class="answer-details">
            <div class="user-answer">
              <strong>Your Answer:</strong> {{ formatUserAnswer(item) }}
            </div>
            <div v-if="!item.isCorrect && item.questionType !== 'SHORT_ANSWER'" class="correct-answer">
              <strong>Correct Answer:</strong> {{ formatCorrectAnswerForDisplay(item) }}
            </div>
            <div v-if="item.questionType === 'SHORT_ANSWER'" class="short-answer-comparison">
              <strong>Teacher's Answer (Reference):</strong> {{ item.correctAnswerSentence }}
              <p class="note">Note: Short answers are evaluated by AI in the backend. In teacher test mode, the teacher's answer is shown for reference only.</p>
            </div>
            <div class="explanation" v-if="item.questionType !== 'SHORT_ANSWER'">{{ item.explanation }}</div>
          </div>
        </div>
      </div>
      
      <div class="feedback-actions">
        <button @click="closeTeacherFeedback" class="back-to-test-btn">Back to Exercise</button>
      </div>
    </div>

    <!-- Regular Exercise View - IDENTICAL TO STUDENT VIEW -->
    <template v-if="!teacherFeedback.items.length">
      <!-- Exercise Header - full width -->
      <div class="exercise-header">
        <h1>{{ exercise.title }} (Teacher Test Mode)</h1>
        <div class="exercise-time-info" v-if="exercise.startTime || exercise.endTime">
          <p v-if="exercise.startTime">Start Time: {{ formatDate(exercise.startTime) }}</p>
          <p v-if="exercise.endTime">End Time: {{ formatDate(exercise.endTime) }}</p>
        </div>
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

      <!-- Loading symbol full screen center -->
      <div v-if="submitting" class="fullscreen-loading">
        <div class="loading-center">
          <div class="loading-spinner"></div>
          <p>Generating feedback...</p>
        </div>
      </div>

      <!-- Main question area - 80% -->
      <div class="question-container">
        <div class="question-header">
          <h2>Question {{ currentQuestionIndex + 1 }}</h2>
          <button @click="toggleBookmark" class="bookmark-btn">
            <span v-if="isCurrentQuestionBookmarked">🔖</span>
            <span v-else>🔖</span>
            <span class="bookmark-text">{{ isCurrentQuestionBookmarked ? 'Bookmarked' : 'Bookmark' }}</span>
          </button>
        </div>
        <div v-if="currentQuestion" class="question-content">
          <!-- Common text -->
          <p v-if="currentQuestion.commonText" class="common-text">
            {{ currentQuestion.commonText }}
          </p>
          <p class="question-text">{{ currentQuestion.text }}</p>

          <!-- Dynamic component based on question questionType -->
          <component :is="getQuestionComponent(currentQuestionType)" :question="currentQuestion"
            :answer="userAnswers[currentQuestionIndex]" @update-answer="updateAnswer" />

          <!-- Show variants section for teacher testing -->
          <div v-if="hasVariants" class="variants-section">
            <h3>All Question Variants (Teacher View)</h3>
            <div v-for="(variant, variantIndex) in currentQuestionVariants" :key="variantIndex" class="variant-item">
              <div class="variant-header">
                Variant {{ variantIndex + 2 }}
                <span v-if="variantIndex === 0" class="current-variant">(Additional Variant)</span>
              </div>
              <div class="variant-text">{{ variant.text }}</div>
              <div v-if="variant.options && variant.options.length > 0" class="variant-options">
                <div v-for="(option, optionIndex) in variant.options" :key="optionIndex" class="variant-option">
                  <span class="option-indicator">{{ String.fromCharCode(65 + optionIndex) }}.</span>
                  <span>{{ option }}</span>
                  <span v-if="variant.correctOptions && variant.correctOptions.includes(optionIndex)" class="correct-indicator">✓</span>
                </div>
              </div>
              <div v-else-if="variant.questionType === 'TRUE_FALSE'" class="variant-options">
                <div class="variant-option">
                  <span class="option-indicator">Correct Answer:</span>
                  <span>{{ variant.correctAnswerValue ? 'True' : 'False' }}</span>
                  <span class="correct-indicator">✓</span>
                </div>
              </div>
              <div v-else-if="variant.questionType === 'SHORT_ANSWER'" class="variant-options">
                <div class="variant-option">
                  <span class="option-indicator">Sample Answer:</span>
                  <span>{{ variant.correctAnswerSentence }}</span>
                </div>
              </div>
            </div>

            <!-- Show the current variant being tested -->
            <div class="current-variant-section">
              <h4>Current Variant Being Tested (Variant 1)</h4>
              <div class="variant-item current-testing">
                <div class="variant-text">{{ currentQuestion.text }}</div>
                <div v-if="currentQuestion.options && currentQuestion.options.length > 0" class="variant-options">
                  <div v-for="(option, optionIndex) in currentQuestion.options" :key="optionIndex" class="variant-option">
                    <span class="option-indicator">{{ String.fromCharCode(65 + optionIndex) }}.</span>
                    <span>{{ option }}</span>
                    <span v-if="currentQuestion.correctOptions && currentQuestion.correctOptions.includes(optionIndex)" class="correct-indicator">✓</span>
                  </div>
                </div>
                <div v-else-if="currentQuestion.questionType === 'TRUE_FALSE'" class="variant-options">
                  <div class="variant-option">
                    <span class="option-indicator">Correct Answer:</span>
                    <span>{{ currentQuestion.correctAnswerValue ? 'True' : 'False' }}</span>
                    <span class="correct-indicator">✓</span>
                  </div>
                </div>
                <div v-else-if="currentQuestion.questionType === 'SHORT_ANSWER'" class="variant-options">
                  <div class="variant-option">
                    <span class="option-indicator">Sample Answer:</span>
                    <span>{{ currentQuestion.correctAnswerSentence }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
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

        <!-- Submit button - only visible on mobile, moved here for better mobile layout -->
        <div class="mobile-submit-container show-on-mobile">
          <button @click="generateFeedback" class="submit-btn mobile-submit-btn"
            :class="{ 'warning': notAttemptedCount > 0 }">
            Submit entire exercise
          </button>
        </div>
      </div>

      <!-- Right sidebar with progress - 20% -->
      <div class="sidebar right-sidebar">
        <div class="status-indicator">
          <div class="checklist-icon"></div>
        </div>

        <div class="progress-summary">
          <!-- Progress circle - always visible on desktop, hidden on mobile -->
          <div class="progress-circle hide-on-mobile">
            <svg width="60" height="60" viewBox="0 0 60 60">
              <circle cx="30" cy="30" r="25" fill="transparent" stroke="#e6e6e6" stroke-width="5" />
              <circle cx="30" cy="30" r="25" fill="transparent" stroke="#b3d9ff" stroke-width="5" stroke-dasharray="157"
                :stroke-dashoffset="progressOffset" transform="rotate(-90 30 30)" />
              <text x="30" y="35" text-anchor="middle" fill="#333">{{ completionPercentage }}%</text>
            </svg>
          </div>

          <!-- Compact progress bar - only visible on mobile -->
          <div class="mobile-progress-container show-on-mobile">
            <div class="mobile-progress-bar" :style="{ width: completionPercentage + '%' }">
              <span class="mobile-progress-text">{{ completionPercentage }}%</span>
            </div>
          </div>

          <!-- Status boxes - always visible on desktop, hidden on mobile -->
          <div class="status-legend hide-on-mobile">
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

          <!-- Compact status boxes - only visible on mobile -->
          <div class="mobile-status-boxes show-on-mobile">
            <div class="mobile-status-box completed">
              <span class="mobile-status-count">{{ completedCount }}</span>
              <span class="mobile-status-label">Completed</span>
            </div>
            <div class="mobile-status-box not-attempted">
              <span class="mobile-status-count">{{ notAttemptedCount }}</span>
              <span class="mobile-status-label">Incomplete</span>
            </div>
            <div class="mobile-status-box bookmarked">
              <span class="mobile-status-count">{{ bookmarkedCount }}</span>
              <span class="mobile-status-label">Bookmarked</span>
            </div>
          </div>

          <button @click="generateFeedback" class="submit-btn hide-on-mobile"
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
          const feedbackItem = this.createFeedbackItem(question, questionVariant, userAnswer, isCorrect, 'Origin');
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
                  `Question${index + 1}  variant#${variantIndex + 1}`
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
      if (!this.variantAnswers[questionIndex] || this.variantAnswers[questionIndex][variantIndex] === undefined) {
        if (this.exercise.questions[questionIndex]?.questionType === 'MULTIPLE_CHOICE') {
          return new Set();
        } else if (this.exercise.questions[questionIndex]?.questionType === 'TRUE_FALSE') {
          return null;
        } else if (this.exercise.questions[questionIndex]?.questionType === 'SHORT_ANSWER') {
          return '';
        }
        return null;
      }
      
      const answer = this.variantAnswers[questionIndex][variantIndex];
      return answer;
    },
    updateVariantAnswer(questionIndex, variantIndex, answer) {
      // Initialize the variant answer object for the question (if it doesn't exist)
      if (!this.variantAnswers[questionIndex]) {
        this.variantAnswers[questionIndex] = {};
      }
      
      // Save the variant answer
      this.variantAnswers[questionIndex][variantIndex] = answer;
      
      // Force update to ensure UI reflects changes
      this.$forceUpdate();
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
        // For short answer questions, we don't evaluate correctness in frontend
        // The actual evaluation is done by AI in the backend
        // In teacher test mode, we just show the answers without judging
        return true; // Always mark as correct in teacher mode
      }
      
      return isCorrect;
    },
    // Helper method to create feedback items
    createFeedbackItem(question, questionVariant, userAnswer, isCorrect, questionLabel) {
      // Create feedback item, ensuring all required fields exist
      const feedbackItem = {
        questionText: `${questionLabel}: ${questionVariant.text || 'Question text not found'}`,
        originalQuestionIndex: this.exercise.questions.indexOf(question), // 存储原始问题索引
        isVariant: questionLabel !== 'Origin', // 判断是否为变体题目
        variantInfo: null, // 存储变体信息
        questionType: question.questionType,
        isCorrect: isCorrect,
        aiGradedScore: isCorrect ? 1 : 0,
        aiReasoning: "No AI grading in teacher self-test mode.",
        explanation: "This is teacher self-test mode. You can compare your answers with the correct answers."
      };
      
      // 如果是变体题，解析变体信息
      if (questionLabel !== 'Origin') {
        const variantMatch = questionLabel.match(/Question(\d+)variant#(\d+)/);
        if (variantMatch && variantMatch.length >= 3) {
          feedbackItem.variantInfo = {
            questionNumber: parseInt(variantMatch[1]),
            variantNumber: parseInt(variantMatch[2])
          };
        }
      }
      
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
        
        // Simple explanation without analysis for short answer questions
        feedbackItem.explanation = "Short answers are evaluated by AI in the backend. In teacher test mode, answers are shown for reference only.";
      }
      
      return feedbackItem;
    },
    // 新增方法来提取问题编号
    extractQuestionNumber(questionText) {
      if (!questionText) return "Question";
      
      // 直接从反馈项的originalQuestionIndex和variantInfo属性中获取问题编号
      const item = this.teacherFeedback.items.find(item => item.questionText === questionText);
      if (!item) return "Question";
      
      const questionNumber = item.originalQuestionIndex + 1;
      
      if (item.isVariant && item.variantInfo) {
        return `Question ${questionNumber} (Variant ${item.variantInfo.variantNumber})`;
      } else {
        return `Question ${questionNumber}`;
      }
    },
    
    // 辅助方法，从问题文本中找到对应的问题索引
    getQuestionIndexFromText(questionText) {
      // 遍历所有问题，找到匹配的问题文本
      for (let i = 0; i < this.exercise.questions.length; i++) {
        const question = this.exercise.questions[i];
        if (question.variants && question.variants.length > 0) {
          const variant = question.variants[0];
          if (questionText.includes(variant.text)) {
            return i;
          }
        }
      }
      return -1;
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

  /* Mobile responsive adjustments */
  @media (max-width: 768px) {
    grid-template-columns: 1fr;
    grid-template-rows: auto auto 1fr;
    height: auto;
    min-height: 100vh;
  }
}

/* Teacher feedback container */
.teacher-feedback-container {
  grid-column: 1 / span 2;
  grid-row: 1 / span 2;
  padding: 30px;
  background-color: #fff;
  overflow-y: auto;
}

@media (max-width: 768px) {
  .teacher-feedback-container {
    grid-column: 1;
    padding: 20px 16px;
  }
}

.feedback-header {
  text-align: center;
  margin-bottom: 30px;
}

.feedback-header h2 {
  font-size: 1.8rem;
  margin-bottom: 10px;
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

@media (max-width: 768px) {
  .feedback-item {
    margin-bottom: 20px;
    padding: 16px;
    border-radius: 12px;
  }
}

.feedback-item.correct {
  background-color: #f0f9f0;
  border-left: 5px solid #4CAF50;
}

.feedback-item.incorrect {
  background-color: #fff9f9;
  border-left: 5px solid #F44336;
}

/* 短答题的中性样式 */
.feedback-item.neutral {
  background-color: #f9f9f9;
  border-left: 5px solid #9E9E9E;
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

@media (max-width: 768px) {
  .result-icon {
    top: 12px;
    right: 12px;
    font-size: 1.8rem;
  }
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

@media (max-width: 768px) {
  .answer-details {
    padding: 12px;
    border-radius: 8px;
  }
}

.user-answer, .correct-answer {
  margin-bottom: 10px;
}

.explanation {
  margin-top: 15px;
  font-style: italic;
  color: #555;
}

.short-answer-comparison {
  background-color: #f9f9f9;
  padding: 15px;
  border-left: 3px solid #4a90e2;
  margin: 10px 0;
}

.short-answer-comparison .note {
  font-size: 0.9rem;
  color: #666;
  font-style: italic;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #ccc;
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

@media (max-width: 768px) {
  .back-to-test-btn {
    padding: 16px 32px;
    font-size: 18px;
    border-radius: 8px;
    min-height: 56px;
    width: 100%;
    max-width: 300px;
  }
}

/* Exercise header - spans full width */
.exercise-header {
  grid-column: 1 / span 2;
  grid-row: 1;
  padding: 20px;
  text-align: center;
  border-bottom: 1px solid #e0e0e0;

  @media (max-width: 768px) {
    grid-column: 1;
    padding: 15px 10px;
  }
  background-color: #f8f8f8;
}

.exercise-header h1 {
  margin: 0;
  font-size: 1.5rem;

  @media (max-width: 768px) {
    font-size: 1.2rem;
  }
  color: #333;
}

.exercise-time-info {
  margin-top: 10px;
  font-size: 0.9em;
  color: #666;
}

.exercise-time-info p {
  margin: 5px 0;
}

/* Main question area */
.question-container {
  grid-column: 1;
  grid-row: 2;
  padding: 30px;
  overflow-y: auto;

  @media (max-width: 768px) {
    padding: 15px;
    grid-row: 3;
  }
}

.question-content {
  margin-bottom: 40px;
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

  @media (max-width: 480px) {
    margin-top: 20px;
  }
}

.nav-button {
  padding: 10px 20px;
  background-color: #4a90e2;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;

  @media (max-width: 768px) {
    padding: 16px 24px;
    font-size: 1.1rem;
    font-weight: 600;
    border-radius: 8px;
    min-width: 120px;
  }

  @media (max-width: 480px) {
    padding: 14px 20px;
    font-size: 1rem;
    min-width: 100px;
  }
}

.nav-button:disabled {
  background-color: #a0a0a0;
  cursor: not-allowed;
}

.nav-button:hover:not(:disabled) {
  background-color: #3a7bc8;
}

/* Right sidebar with progress */
.right-sidebar {
  grid-column: 2;
  grid-row: 2;
  padding: 20px;
  border-left: 1px solid #e0e0e0;
  background-color: #f9f9f9;

  @media (max-width: 768px) {
    grid-column: 1;
    grid-row: 2;
    border-left: none;
    border-bottom: 1px solid #e0e0e0;
    padding: 15px;
    display: flex;
    flex-direction: column;
    align-items: center;
  }
}

/* Question navigation dots */
.question-dots {
  display: flex;
  justify-content: center;
  gap: 10px;
  flex-wrap: wrap;
  margin: 20px 0;

  @media (max-width: 768px) {
    margin: 15px 0 10px 0;
    gap: 8px;
  }

  @media (max-width: 480px) {
    margin: 10px 0 8px 0;
    gap: 8px;
  }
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

  @media (max-width: 768px) {
    width: 48px;
    height: 48px;
    font-size: 1.1rem;
    font-weight: 600;
  }

  @media (max-width: 480px) {
    width: 44px;
    height: 44px;
    font-size: 1rem;
  }
}

.question-dot.current {
  border-color: #333;
  box-shadow: 0 0 0 2px rgba(0, 0, 0, 0.2);
}

/* Question header and bookmark button */
.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e0e0e0;

  @media (max-width: 480px) {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
}

.question-header h2 {
  margin: 0;
  font-size: 1.3rem;

  @media (max-width: 480px) {
    font-size: 1.1rem;
  }
}

.bookmark-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  font-size: 1rem;
  background-color: #f8f8f8;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;

  @media (max-width: 480px) {
    align-self: flex-end;
  }
}

.bookmark-btn:hover {
  background-color: #f0f0f0;
}

.bookmark-text {
  font-size: 0.9rem;

  @media (max-width: 480px) {
    font-size: 0.8rem;
  }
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
  transition: all 0.3s ease;
  box-shadow: 0 2px 5px rgba(0,0,0,0.1);

  @media (max-width: 768px) {
    padding: 16px 20px;
    font-size: 1.1rem;
    margin-top: 10px;
    border-radius: 8px;
  }
}

.submit-btn:hover {
  background-color: #3e9142;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.15);
}

.submit-btn:disabled {
  background-color: #a5d6a7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.submit-btn.warning {
  background-color: #ff9800;
}

.submit-btn.warning:hover {
  background-color: #e68a00;
}

.common-text {
  background-color: #f5f5f5;
  padding: 15px;
  border-left: 4px solid #4a90e2;
  margin-bottom: 20px;
  font-style: italic;
  border-radius: 4px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);

  @media (max-width: 480px) {
    padding: 12px;
    margin-bottom: 15px;
    font-size: 0.95rem;
  }
}

/* Mobile/desktop visibility classes */
.show-on-mobile {
  display: none !important;
}

@media (max-width: 768px) {
  .hide-on-mobile {
    display: none !important;
  }

  .show-on-mobile {
    display: block !important;
  }
}

/* Mobile progress bar */
.mobile-progress-container {
  width: 100%;
  height: 20px;
  background-color: #e6e6e6;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 15px;
  display: none;
}

@media (max-width: 768px) {
  .mobile-progress-container {
    display: block;
    margin-bottom: 8px;
  }
}

.mobile-progress-bar {
  height: 100%;
  background-color: #b3d9ff;
  border-radius: 10px;
  display: flex;
  justify-content: center;
  align-items: center;
  transition: width 0.3s ease;
  min-width: 30px;
}

.mobile-progress-text {
  font-size: 0.8rem;
  color: #333;
  font-weight: bold;
}

/* Mobile status boxes */
.mobile-status-boxes {
  width: 100%;
  display: none;
  margin-bottom: 15px;
}

@media (max-width: 768px) {
  .mobile-status-boxes {
    display: flex !important;
    gap: 6px;
    justify-content: space-between;
    margin-bottom: 5px;
  }
}

.mobile-status-box {
  flex: 1;
  padding: 12px 8px;
  border-radius: 8px;
  text-align: center;

  @media (max-width: 768px) {
    padding: 14px 10px;
    border-radius: 10px;
  }
}

.mobile-status-box.completed {
  background-color: rgba(160, 228, 160, 0.2);
  border: 1px solid #a0e4a0;
}

.mobile-status-box.bookmarked {
  background-color: rgba(255, 224, 102, 0.2);
  border: 1px solid #ffe066;
}

.mobile-status-box.not-attempted {
  background-color: rgba(255, 153, 153, 0.2);
  border: 1px solid #ff9999;
}

.mobile-status-count {
  display: block;
  font-size: 1.2rem;
  font-weight: bold;
  margin-bottom: 4px;
}

.mobile-status-label {
  font-size: 0.8rem;
  color: #666;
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

/* Question navigation dots */
.progress-indicator {
  margin-top: 15px;
}

/* Variants section styling */
.variants-section {
  margin-top: 30px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e9ecef;
}

.variants-section h3 {
  color: #495057;
  margin-bottom: 20px;
  font-size: 1.2rem;
  border-bottom: 2px solid #007bff;
  padding-bottom: 8px;
}

.variants-section h4 {
  color: #28a745;
  margin: 25px 0 15px 0;
  font-size: 1.1rem;
}

.variant-item {
  background-color: white;
  border: 1px solid #dee2e6;
  border-radius: 6px;
  padding: 15px;
  margin-bottom: 15px;
}

.variant-item.current-testing {
  border-color: #28a745;
  background-color: #f8fff9;
}

.variant-header {
  font-weight: bold;
  color: #495057;
  margin-bottom: 10px;
  font-size: 1rem;
}

.current-variant {
  color: #28a745;
  font-weight: normal;
  font-style: italic;
}

.variant-text {
  margin-bottom: 12px;
  font-size: 1rem;
  line-height: 1.4;
}

.variant-options {
  margin-top: 10px;
}

.variant-option {
  display: flex;
  align-items: center;
  margin-bottom: 6px;
  padding: 4px 0;
}

.option-indicator {
  font-weight: bold;
  margin-right: 8px;
  min-width: 20px;
  color: #6c757d;
}

.correct-indicator {
  color: #28a745;
  font-weight: bold;
  margin-left: 8px;
}

@media (max-width: 768px) {
  .variants-section {
    margin-top: 20px;
    padding: 15px;
  }

  .variants-section h3 {
    font-size: 1.1rem;
  }

  .variant-item {
    padding: 12px;
  }

  .variant-text {
    font-size: 0.95rem;
  }
}



.common-text-display {
  margin-bottom: 15px; /* Or any other styling you prefer */
  padding: 10px;
  background-color: #f0f0f0; /* Light grey background as an example */
  border-left: 3px solid #007bff; /* Blue left border as an example */
  border-radius: 4px;
}

/* Fullscreen loading screen */
.fullscreen-loading {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(255, 255, 255, 0.8);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.loading-center {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 5px solid rgba(0, 102, 204, 0.1);
  border-radius: 50%;
  border-top-color: #0066cc;
  animation: spin 1s linear infinite;
  margin-bottom: 20px;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* Additional mobile improvements */
@media (max-width: 480px) {
  .exercise-page-container {
    font-size: 16px;
  }

  .teacher-feedback-container {
    padding: 16px 12px;
  }

  .feedback-header h2 {
    font-size: 1.5rem;
  }

  .feedback-item {
    padding: 14px;
    margin-bottom: 16px;
  }

  .question-number {
    font-size: 1rem;
  }

  .question-text {
    font-size: 1rem;
  }

  .answer-details {
    padding: 10px;
  }

  .question-container {
    padding: 16px 12px;
  }

  .right-sidebar {
    padding: 12px;
  }

  .question-dots {
    gap: 6px;
    margin: 12px 0;
  }

  .question-dot {
    width: 40px;
    height: 40px;
    font-size: 14px;
  }

  .nav-button {
    padding: 12px 20px;
    font-size: 14px;
    min-height: 44px;
  }

  .submit-btn {
    padding: 14px 20px;
    font-size: 16px;
    min-height: 48px;
  }

  .back-to-test-btn {
    padding: 14px 28px;
    font-size: 16px;
    min-height: 48px;
  }
}
</style>