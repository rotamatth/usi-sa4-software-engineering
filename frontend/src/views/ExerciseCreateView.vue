<template>
  <div class="exercise-create-container">
    <h1>Create New Exercise</h1>
    
    <div class="form-container">
      <div class="form-group">
        <label for="exerciseName">Exercise Name</label>
        <input 
          type="text" 
          id="exerciseName" 
          v-model="exercise.name" 
          placeholder="Enter exercise name"
          class="form-control"
        />
      </div>
      
      <div class="form-group">
        <label for="topicSelect">Topic</label>
        <select 
          id="topicSelect" 
          v-model="exercise.topicId" 
          class="form-control"
        >
          <option value="">Select a topic</option>
          <option 
            v-for="topic in topics" 
            :key="topic.id" 
            :value="topic.id"
          >
            {{ topic.name }}
          </option>
        </select>
      </div>
      
      <div class="form-group">
        <label for="exerciseDescription">Description</label>
        <textarea 
          id="exerciseDescription" 
          v-model="exercise.description" 
          placeholder="Enter exercise description"
          class="form-control"
          rows="4"
        ></textarea>
      </div>
      
      <!-- Question list -->
      <div class="questions-section">
        <h2>Question List</h2>
        
        <div v-if="exercise.questions.length === 0" class="no-questions">
          No questions yet. Please add a new question.
        </div>
        
        <div v-else class="question-list">
          <div 
            v-for="(question, index) in exercise.questions" 
            :key="index"
            class="question-item"
          >
            <div class="question-header">
              <h3>Question {{ index + 1 }}: {{ getQuestionTypeLabel(question.type) }}</h3>
              <button @click="removeQuestion(index)" class="btn-icon">Delete</button>
            </div>
            <div class="question-content">
              <p>{{ question.text }}</p>
              
              <!-- Single/Multiple choice options -->
              <div v-if="question.type === 'SINGLE_CHOICE' || question.type === 'MULTIPLE_CHOICE'">
                <ul class="options-list">
                  <li v-for="(option, optIndex) in question.options" :key="optIndex">
                    <span class="option-marker">{{ String.fromCharCode(65 + optIndex) }}.</span>
                    {{ option }}
                    <span 
                      v-if="isOptionCorrect(question, optIndex)" 
                      class="correct-marker"
                    >✓</span>
                  </li>
                </ul>
              </div>
              
              <!-- True/False question -->
              <div v-else-if="question.type === 'TRUE_FALSE'">
                <p>Correct answer: {{ question.correctAnswer ? 'True' : 'False' }}</p>
              </div>
              
              <!-- Short answer question -->
              <div v-else-if="question.type === 'SHORT_ANSWER'">
                <p>Keywords: {{ question.keywords.join(', ') }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- Add new question -->
      <div class="add-question-section">
        <h2>Add New Question</h2>
        
        <div class="form-group">
          <label for="questionType">Question Type</label>
          <select 
            id="questionType" 
            v-model="newQuestion.type" 
            class="form-control"
          >
            <option value="SINGLE_CHOICE">Single Choice</option>
            <option value="MULTIPLE_CHOICE">Multiple Choice</option>
            <option value="TRUE_FALSE">True/False</option>
            <option value="SHORT_ANSWER">Short Answer</option>
          </select>
        </div>
        
        <div class="form-group">
          <label for="questionText">Question Text</label>
          <textarea 
            id="questionText" 
            v-model="newQuestion.text" 
            placeholder="Enter question text"
            class="form-control"
            rows="3"
          ></textarea>
        </div>
        
        <!-- Single/Multiple choice options -->
        <div v-if="newQuestion.type === 'SINGLE_CHOICE' || newQuestion.type === 'MULTIPLE_CHOICE'">
          <div class="form-group">
            <label>Options</label>
            <div 
              v-for="(option, index) in newQuestion.options" 
              :key="index"
              class="option-item"
            >
              <div class="option-input-group">
                <input 
                  type="text" 
                  v-model="newQuestion.options[index]" 
                  :placeholder="`Option ${String.fromCharCode(65 + index)}`"
                  class="form-control"
                />
                <div class="option-actions">
                  <label class="checkbox-label">
                    <input 
                      :type="newQuestion.type === 'SINGLE_CHOICE' ? 'radio' : 'checkbox'"
                      :name="newQuestion.type === 'SINGLE_CHOICE' ? 'correctOption' : ''"
                      :value="index"
                      v-model="newQuestion.correctOptions"
                    />
                    Correct answer
                  </label>
                  <button @click="removeOption(index)" class="btn-icon">Delete</button>
                </div>
              </div>
            </div>
            
            <button @click="addOption" class="btn-secondary btn-sm">
              Add Option
            </button>
          </div>
        </div>
        
        <!-- True/False question -->
        <div v-else-if="newQuestion.type === 'TRUE_FALSE'">
          <div class="form-group">
            <label>Correct Answer</label>
            <div class="radio-group">
              <label class="radio-label">
                <input type="radio" v-model="newQuestion.correctAnswer" :value="true" />
                True
              </label>
              <label class="radio-label">
                <input type="radio" v-model="newQuestion.correctAnswer" :value="false" />
                False
              </label>
            </div>
          </div>
        </div>
        
        <!-- Short answer question -->
        <div v-else-if="newQuestion.type === 'SHORT_ANSWER'">
          <div class="form-group">
            <label>Keywords</label>
            <div class="keywords-input">
              <input 
                type="text" 
                v-model="keywordInput" 
                placeholder="Enter keyword"
                class="form-control"
                @keyup.enter="addKeyword"
              />
              <button @click="addKeyword" class="btn-secondary btn-sm">Add</button>
            </div>
            
            <div class="keywords-list">
              <div 
                v-for="(keyword, index) in newQuestion.keywords" 
                :key="index"
                class="keyword-item"
              >
                <span>{{ keyword }}</span>
                <button @click="removeKeyword(index)" class="btn-icon">×</button>
              </div>
            </div>
          </div>
        </div>
        
        <button @click="addQuestion" class="btn-secondary" :disabled="!isQuestionValid">
          Add Question
        </button>
      </div>
      
      <div class="form-actions">
        <button 
          @click="createExercise" 
          class="btn-primary" 
          :disabled="!isFormValid || isSubmitting"
        >
          {{ isSubmitting ? 'Creating...' : 'Create Exercise' }}
        </button>
        <button @click="cancel" class="btn-secondary">Cancel</button>
      </div>
    </div>
    
    <div v-if="error" class="error-message">
      {{ error }}
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import { useTopicsStore } from '../stores/topics.js';

export default {
  name: 'ExerciseCreateView',
  setup() {
    const router = useRouter();
    const topicsStore = useTopicsStore();
    
    const exercise = ref({
      name: '',
      topicId: '',
      description: '',
      questions: []
    });
    
    const newQuestion = ref({
      type: 'SINGLE_CHOICE',
      text: '',
      options: ['', ''],
      correctOptions: [],
      correctAnswer: true,
      keywords: []
    });
    
    const keywordInput = ref('');
    const isSubmitting = ref(false);
    const error = ref(null);
    
    // Reset new question form
    const resetNewQuestion = () => {
      newQuestion.value = {
        type: 'SINGLE_CHOICE',
        text: '',
        options: ['', ''],
        correctOptions: [],
        correctAnswer: true,
        keywords: []
      };
      keywordInput.value = '';
    };
    
    // Watch for question type changes and reset related fields
    watch(() => newQuestion.value.type, (newType) => {
      if (newType === 'SINGLE_CHOICE' || newType === 'MULTIPLE_CHOICE') {
        newQuestion.value.options = ['', ''];
        newQuestion.value.correctOptions = [];
      } else if (newType === 'TRUE_FALSE') {
        newQuestion.value.correctAnswer = true;
      } else if (newType === 'SHORT_ANSWER') {
        newQuestion.value.keywords = [];
      }
    });
    
    // Fetch all topics
    onMounted(async () => {
      if (topicsStore.topics.length === 0) {
        await topicsStore.fetchTopics();
      }
    });
    
    const topics = computed(() => {
      return topicsStore.topics;
    });
    
    // Form validation
    const isFormValid = computed(() => {
      return exercise.value.name.trim() !== '' && 
             exercise.value.topicId !== '' &&
             exercise.value.questions.length > 0;
    });
    
    const isQuestionValid = computed(() => {
      const q = newQuestion.value;
      
      if (q.text.trim() === '') return false;
      
      if (q.type === 'SINGLE_CHOICE' || q.type === 'MULTIPLE_CHOICE') {
        // At least two options and all options are not empty
        if (q.options.length < 2) return false;
        if (q.options.some(opt => opt.trim() === '')) return false;
        
        // Single choice must have exactly one correct answer, multiple choice must have at least one
        if (q.type === 'SINGLE_CHOICE' && q.correctOptions.length !== 1) return false;
        if (q.type === 'MULTIPLE_CHOICE' && q.correctOptions.length === 0) return false;
      } else if (q.type === 'SHORT_ANSWER') {
        // Short answer must have at least one keyword
        if (q.keywords.length === 0) return false;
      }
      
      return true;
    });
    
    // Add option
    const addOption = () => {
      newQuestion.value.options.push('');
    };
    
    // Remove option
    const removeOption = (index) => {
      newQuestion.value.options.splice(index, 1);
      
      // Update correct options
      newQuestion.value.correctOptions = newQuestion.value.correctOptions
        .filter(i => i !== index)
        .map(i => i > index ? i - 1 : i);
    };
    
    // Add keyword
    const addKeyword = () => {
      const keyword = keywordInput.value.trim();
      if (keyword && !newQuestion.value.keywords.includes(keyword)) {
        newQuestion.value.keywords.push(keyword);
        keywordInput.value = '';
      }
    };
    
    // Remove keyword
    const removeKeyword = (index) => {
      newQuestion.value.keywords.splice(index, 1);
    };
    
    // Add question
    const addQuestion = () => {
      if (!isQuestionValid.value) return;
      
      const questionToAdd = { ...newQuestion.value };
      
      // Process data based on question type
      if (questionToAdd.type === 'SINGLE_CHOICE' || questionToAdd.type === 'MULTIPLE_CHOICE') {
        // Only keep non-empty options
        questionToAdd.options = questionToAdd.options.filter(opt => opt.trim() !== '');
      }
      
      exercise.value.questions.push(questionToAdd);
      resetNewQuestion();
    };
    
    // Remove question
    const removeQuestion = (index) => {
      exercise.value.questions.splice(index, 1);
    };
    
    // Get question type label
    const getQuestionTypeLabel = (type) => {
      switch (type) {
        case 'SINGLE_CHOICE': return 'Single Choice';
        case 'MULTIPLE_CHOICE': return 'Multiple Choice';
        case 'TRUE_FALSE': return 'True/False';
        case 'SHORT_ANSWER': return 'Short Answer';
        default: return 'Unknown Type';
      }
    };
    
    // Check if option is correct
    const isOptionCorrect = (question, optionIndex) => {
      return question.correctOptions.includes(optionIndex);
    };
    
    // Create exercise
    const createExercise = async () => {
      if (!isFormValid.value) return;
      
      isSubmitting.value = true;
      error.value = null;
      
      try {
        // Send request to create exercise
        const response = await fetch('http://localhost:8080/exercises', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(exercise.value)
        });
        
        if (!response.ok) {
          throw new Error('Failed to create exercise');
        }
        
        const newExercise = await response.json();
        
        // Redirect to exercise list after successful creation
        router.push('/exercises');
      } catch (err) {
        error.value = err.message || 'Error creating exercise';
        console.error('Exercise creation error:', err);
      } finally {
        isSubmitting.value = false;
      }
    };
    
    // Cancel creation
    const cancel = () => {
      router.push('/exercises');
    };
    
    return {
      exercise,
      newQuestion,
      keywordInput,
      topics,
      isFormValid,
      isQuestionValid,
      isSubmitting,
      error,
      addOption,
      removeOption,
      addKeyword,
      removeKeyword,
      addQuestion,
      removeQuestion,
      getQuestionTypeLabel,
      isOptionCorrect,
      createExercise,
      cancel
    };
  }
};
</script>

<style scoped>
.exercise-create-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 20px;
}

h1 {
  font-size: 2.2rem;
  color: #2b2d42;
  margin-bottom: 30px;
  text-align: center;
  position: relative;
}

h1::after {
  content: '';
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 80px;
  height: 4px;
  background: linear-gradient(90deg, #4361ee, #3a0ca3);
  border-radius: 4px;
}

h2 {
  font-size: 1.5rem;
  color: #2b2d42;
  margin: 30px 0 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #e9ecef;
}

.form-container {
  background-color: white;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.form-group {
  margin-bottom: 20px;
}

label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #333;
}

.form-control {
  width: 100%;
  padding: 12px;
  border: 2px solid #e9ecef;
  border-radius: 8px;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.form-control:focus {
  outline: none;
  border-color: #4361ee;
  box-shadow: 0 0 0 3px rgba(67, 97, 238, 0.1);
}

textarea.form-control {
  resize: vertical;
  min-height: 100px;
}

.no-questions {
  padding: 20px;
  text-align: center;
  background-color: #f8f9fa;
  border-radius: 8px;
  color: #6c757d;
}

.question-list {
  margin-bottom: 30px;
}

.question-item {
  margin-bottom: 15px;
  padding: 15px;
  border: 1px solid #e9ecef;
  border-radius: 8px;
  background-color: #f8f9fa;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.question-header h3 {
  margin: 0;
  font-size: 1.1rem;
}

.question-content p {
  margin-top: 0;
}

.options-list {
  list-style: none;
  padding: 0;
  margin: 10px 0;
}

.options-list li {
  padding: 5px 0;
  display: flex;
  align-items: center;
}

.option-marker {
  font-weight: bold;
  margin-right: 8px;
}

.correct-marker {
  margin-left: 8px;
  color: #0d9f6e;
  font-weight: bold;
}

.option-item {
  margin-bottom: 10px;
}

.option-input-group {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.option-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.checkbox-label, .radio-label {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
}

.radio-group {
  display: flex;
  gap: 20px;
}

.keywords-input {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.keywords-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
}

.keyword-item {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 5px 10px;
  background-color: #e9ecef;
  border-radius: 20px;
}

.btn-icon {
  background: none;
  border: none;
  color: #6c757d;
  cursor: pointer;
  font-size: 1rem;
  padding: 2px 5px;
  transition: color 0.3s;
}

.btn-icon:hover {
  color: #dc3545;
}

.btn-sm {
  padding: 8px 16px;
  font-size: 0.9rem;
}

.form-actions {
  display: flex;
  gap: 15px;
  margin-top: 30px;
}

.btn-primary {
  background-color: #4361ee;
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  flex: 1;
}

.btn-primary:hover:not(:disabled) {
  background-color: #3a0ca3;
  transform: translateY(-2px);
}

.btn-primary:disabled {
  background-color: #a0a0a0;
  cursor: not-allowed;
}

.btn-secondary {
  background-color: #e9ecef;
  color: #495057;
  border: none;
  padding: 12px 24px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-secondary:hover:not(:disabled) {
  background-color: #dee2e6;
}

.error-message {
  margin-top: 20px;
  padding: 15px;
  background-color: rgba(255, 99, 71, 0.1);
  color: #e63946;
  border-radius: 8px;
  border: 1px solid rgba(230, 57, 70, 0.2);
}
</style>