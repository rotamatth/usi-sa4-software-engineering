<template>
  <div class="variants-manager">
    <h3>Question Variants</h3>
    <p class="variant-info">
      Variants let you create alternative versions of this question.
      When a student attempts the exercise, the system will randomly select one variant.
    </p>

    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>Loading variants...</p>
    </div>

    <div v-else>
      <!-- List of existing variants -->
      <div v-if="variants.length > 1" class="variants-list">
        <h4>Existing Variants ({{ variants.length }} variants)</h4>
        <div
          v-for="(variant, index) in variants"
          :key="index"
          class="variant-item"
          :class="{ 'original-variant': variant.isOriginal }"
        >
          <div class="variant-header">
            <span class="variant-badge" v-if="variant.isOriginal">Original</span>
            <span class="variant-badge" v-else>Variant {{ index }}</span>
            <button
              v-if="!variant.isOriginal"
              @click="deleteVariant(index - 1)"
              class="delete-button"
              type="button"
            >
              Delete
            </button>
          </div>
          <div class="variant-content">
            <p><strong>Text:</strong> {{ variant.text }}</p>
            
            <!-- Multiple Choice Variant -->
            <div v-if="variant.questionType === 'MULTIPLE_CHOICE'">
              <p><strong>Options:</strong></p>
              <ul>
                <li
                  v-for="(option, optIndex) in variant.options"
                  :key="optIndex"
                  :class="{ 'correct-option': variant.correctAnswerValue.includes(optIndex) }"
                >
                  {{ option }}
                  <span v-if="variant.correctAnswerValue.includes(optIndex)">(Correct)</span>
                </li>
              </ul>
            </div>
            
            <!-- True/False Variant -->
            <div v-if="variant.questionType === 'TRUE_FALSE'">
              <p><strong>Correct Answer:</strong> {{ variant.correctAnswerValue ? 'True' : 'False' }}</p>
            </div>
            
            <!-- Short Answer Variant -->
            <div v-if="variant.questionType === 'SHORT_ANSWER'">
              <p><strong>Required Keywords:</strong></p>
              <ul>
                <li v-for="(keyword, kIndex) in variant.correctAnswerValue" :key="kIndex">
                  {{ keyword }}
                </li>
              </ul>
            </div>
          </div>
        </div>
      </div>
      <p v-else>This question has no variants yet.</p>

      <!-- Add new variant section -->
      <div class="add-variant-form">
        <h4>Add New Variant</h4>
        
        <div class="form-group">
          <label for="variantText">Question Text:</label>
          <input type="text" id="variantText" v-model="newVariant.text" />
        </div>
        
        <!-- Multiple Choice Question Form -->
        <div v-if="questionType === 'MULTIPLE_CHOICE'" class="question-specific-form">
          <label>Options:</label>
          <div v-for="(option, index) in newVariant.options" :key="index" class="option-item">
            <div class="option-input">
              <input 
                type="checkbox" 
                :id="'option-' + index" 
                :value="index" 
                v-model="newVariant.correctOptions"
              />
              <input 
                type="text" 
                v-model="newVariant.options[index]"
                :placeholder="'Option ' + (index + 1)"
              />
            </div>
            <button type="button" class="remove-button" @click="removeOption(index)">X</button>
          </div>
          <button type="button" class="add-option-button" @click="addOption">+ Add Option</button>
        </div>
        
        <!-- True/False Question Form -->
        <div v-if="questionType === 'TRUE_FALSE'" class="question-specific-form">
          <label for="correctAnswerValue">Correct Answer:</label>
          <select v-model="newVariant.correctAnswerValue" id="correctAnswerValue">
            <option :value="true">True</option>
            <option :value="false">False</option>
          </select>
        </div>
        
        <!-- Short Answer Question Form -->
        <div v-if="questionType === 'SHORT_ANSWER'" class="question-specific-form">
          <label>Keywords:</label>
          <div v-for="(keyword, index) in newVariant.requiredKeywords" :key="index" class="keyword-item">
            <span>{{ keyword }}</span>
            <button type="button" class="remove-button" @click="removeKeyword(index)">X</button>
          </div>
          
          <div class="keyword-input">
            <input 
              type="text" 
              v-model="keywordInput" 
              placeholder="Enter keyword"
              @keyup.enter="addKeyword"
            />
            <button type="button" class="add-keyword-button" @click="addKeyword">+ Add Keyword</button>
          </div>
        </div>
        
        <div class="form-actions">
          <button 
            type="button" 
            class="save-button" 
            @click="saveVariant"
            :disabled="!isVariantValid"
          >
            Add Variant
          </button>
        </div>
      </div>
    </div>
    
    <div v-if="error" class="error-message">
      {{ error }}
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue';
import { useExerciseStore } from '../stores/exercise';

export default {
  name: 'QuestionVariantsManager',
  props: {
    exerciseId: {
      type: String,
      required: true
    },
    questionIndex: {
      type: Number,
      required: true
    },
    questionType: {
      type: String,
      required: true
    }
  },
  setup(props) {
    const exerciseStore = useExerciseStore();
    const variants = ref([]);
    const loading = ref(true);
    const error = ref('');
    const keywordInput = ref('');
    
    // Form models for different question types
    const newVariant = ref({
      text: '',
      // Multiple Choice
      options: [],
      correctOptions: [],
      // True/False
      correctAnswerValue: true,
      // Short Answer
      requiredKeywords: []
    });
    
    // Compute if the new variant form is valid
    const isVariantValid = computed(() => {
      if (!newVariant.value.text) return false;
      
      if (props.questionType === 'MULTIPLE_CHOICE') {
        return newVariant.value.options.length > 0 && 
               newVariant.value.correctOptions.length > 0 &&
               !newVariant.value.options.some(opt => !opt.trim());
      } else if (props.questionType === 'SHORT_ANSWER') {
        return newVariant.value.requiredKeywords.length > 0;
      }
      
      return true; // TRUE_FALSE is always valid if text is present
    });
    
    // Fetch all variants for this question
    const fetchVariants = async () => {
      try {
        loading.value = true;
        error.value = '';
        variants.value = await exerciseStore.getQuestionVariants(props.exerciseId, props.questionIndex);
      } catch (err) {
        error.value = 'Failed to load variants: ' + (err.message || 'Unknown error');
      } finally {
        loading.value = false;
      }
    };
    
    // Add a new option for multiple choice questions
    const addOption = () => {
      newVariant.value.options.push('');
    };
    
    // Remove an option
    const removeOption = (index) => {
      newVariant.value.options.splice(index, 1);
      // Update correct options indices
      newVariant.value.correctOptions = newVariant.value.correctOptions
        .filter(i => i !== index)
        .map(i => (i > index ? i - 1 : i));
    };
    
    // Add a keyword for short answer questions
    const addKeyword = () => {
      const keyword = keywordInput.value.trim();
      if (!keyword) return;
      
      if (!newVariant.value.requiredKeywords.includes(keyword)) {
        newVariant.value.requiredKeywords.push(keyword);
        keywordInput.value = '';
      }
    };
    
    // Remove a keyword
    const removeKeyword = (index) => {
      newVariant.value.requiredKeywords.splice(index, 1);
    };
    
    // Save the new variant
    const saveVariant = async () => {
      try {
        error.value = '';
        let response;
        
        if (props.questionType === 'MULTIPLE_CHOICE') {
          response = await exerciseStore.addMultipleChoiceVariant(
            props.exerciseId,
            props.questionIndex,
            {
              text: newVariant.value.text,
              options: newVariant.value.options,
              correctOptions: newVariant.value.correctOptions
            }
          );
        } else if (props.questionType === 'TRUE_FALSE') {
          response = await exerciseStore.addTrueFalseVariant(
            props.exerciseId,
            props.questionIndex,
            {
              text: newVariant.value.text,
              correctAnswerValue: newVariant.value.correctAnswerValue
            }
          );
        } else if (props.questionType === 'SHORT_ANSWER') {
          response = await exerciseStore.addShortAnswerVariant(
            props.exerciseId,
            props.questionIndex,
            {
              text: newVariant.value.text,
              requiredKeywords: newVariant.value.requiredKeywords
            }
          );
        }
        
        // Reset form
        resetForm();
        
        // Refresh variants list
        await fetchVariants();
      } catch (err) {
        error.value = 'Failed to save variant: ' + (err.message || 'Unknown error');
      }
    };
    
    // Delete a variant
    const deleteVariant = async (variantIndex) => {
      try {
        error.value = '';
        await exerciseStore.deleteQuestionVariant(
          props.exerciseId,
          props.questionIndex,
          variantIndex
        );
        
        // Refresh variants list
        await fetchVariants();
      } catch (err) {
        error.value = 'Failed to delete variant: ' + (err.message || 'Unknown error');
      }
    };
    
    // Reset the form
    const resetForm = () => {
      newVariant.value = {
        text: '',
        options: [],
        correctOptions: [],
        correctAnswerValue: true,
        requiredKeywords: []
      };
      keywordInput.value = '';
      
      // Initialize default values based on question type
      if (props.questionType === 'MULTIPLE_CHOICE') {
        addOption();
        addOption();
      }
    };
    
    // Initialize component
    onMounted(() => {
      fetchVariants();
      resetForm();
    });
    
    return {
      variants,
      loading,
      error,
      newVariant,
      keywordInput,
      isVariantValid,
      addOption,
      removeOption,
      addKeyword,
      removeKeyword,
      saveVariant,
      deleteVariant
    };
  }
};
</script>

<style scoped>
.variants-manager {
  padding: 1rem;
  background-color: #f9f9f9;
  border-radius: 8px;
  margin-top: 1rem;
}

.variant-info {
  color: #666;
  font-style: italic;
  margin-bottom: 1rem;
}

.variants-list {
  margin-bottom: 2rem;
}

.variant-item {
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  padding: 1rem;
  margin-bottom: 1rem;
}

.original-variant {
  border-left: 4px solid #4CAF50;
}

.variant-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.variant-badge {
  background-color: #e0e0e0;
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  font-size: 0.8rem;
}

.original-variant .variant-badge {
  background-color: #4CAF50;
  color: white;
}

.variant-content {
  margin-top: 0.5rem;
}

.correct-option {
  color: #4CAF50;
  font-weight: bold;
}

.loading {
  text-align: center;
  padding: 2rem;
}

.spinner {
  width: 40px;
  height: 40px;
  margin: 0 auto 1rem;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.form-group {
  margin-bottom: 1rem;
}

label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: bold;
}

input[type="text"], select {
  width: 100%;
  padding: 0.5rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  margin-bottom: 0.5rem;
}

.option-item, .keyword-item {
  display: flex;
  align-items: center;
  margin-bottom: 0.5rem;
}

.option-input {
  display: flex;
  align-items: center;
  flex-grow: 1;
}

.remove-button {
  background-color: #f44336;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 0.25rem 0.5rem;
  margin-left: 0.5rem;
  cursor: pointer;
}

.add-option-button, .add-keyword-button {
  background-color: #2196F3;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 0.5rem;
  margin-top: 0.5rem;
  cursor: pointer;
}

.keyword-input {
  display: flex;
  margin-top: 0.5rem;
}

.keyword-input input {
  flex-grow: 1;
  margin-right: 0.5rem;
}

.form-actions {
  margin-top: 1rem;
}

.save-button {
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 0.5rem 1rem;
  cursor: pointer;
}

.save-button:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.delete-button {
  background-color: #f44336;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 0.25rem 0.5rem;
  cursor: pointer;
}

.error-message {
  color: #f44336;
  margin-top: 1rem;
  padding: 0.5rem;
  background-color: #ffebee;
  border-radius: 4px;
}

.question-specific-form {
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid #eee;
}
</style> 