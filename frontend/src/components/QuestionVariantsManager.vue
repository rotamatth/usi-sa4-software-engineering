<template>
  <div class="variants-manager">
    <h3>
      <span v-if="variantMode === 'text'">Question Variants</span>
      <span v-else-if="variantMode === 'options'">Options Variants</span>
      <span v-else-if="variantMode === 'answer'">Answer Variants</span>
    </h3>
    <p class="variant-info">
      Variant function allows you to create alternative versions of the question.
      When a student attempts the exercise, the system randomly selects a variant.
    </p>

    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>Loading variants...</p>
    </div>

    <div v-else>
      <!-- List of existing variants -->
      <div v-if="filteredVariants.length > 1" class="variants-list">
        <h4>Existing Variants ({{ filteredVariants.length }} variants)</h4>
        <div
          v-for="(variant, index) in filteredVariants"
          :key="index"
          class="variant-item"
          :class="{ 'original-variant': variant.isOriginal }"
        >
          <div class="variant-header">
            <span class="variant-badge" v-if="variant.isOriginal">Original</span>
            <span class="variant-badge" v-else>Variant {{ index }}</span>
            <button
              v-if="!variant.isOriginal"
              @click="deleteVariant(getOriginalIndex(index))"
              class="delete-button"
              type="button"
            >
              Delete
            </button>
          </div>
          <div class="variant-content">
            <!-- Text Variant Content -->
            <p v-if="variantMode === 'text'"><strong>Question Text:</strong> {{ variant.text }}</p>
            
            <!-- Options Variant Content (Only for Multiple Choice) -->
            <div v-if="variantMode === 'options' && variant.questionType === 'MULTIPLE_CHOICE'">
              <p><strong>Options:</strong></p>
              <ul>
                <li
                  v-for="(option, optIndex) in variant.options"
                  :key="optIndex"
                >
                  {{ option }}
                </li>
              </ul>
            </div>
            
            <!-- Answer Variants Content -->
            <div v-if="variantMode === 'answer'">
              <!-- Multiple Choice Answer -->
              <div v-if="variant.questionType === 'MULTIPLE_CHOICE'">
                <p><strong>Correct Answer:</strong></p>
                <ul>
                  <li
                    v-for="correctIndex in variant.correctAnswerValue"
                    :key="correctIndex"
                  >
                    {{ variant.options[correctIndex] }}
                  </li>
                </ul>
              </div>
              
              <!-- True/False Answer -->
              <div v-if="variant.questionType === 'TRUE_FALSE'">
                <p><strong>Correct Answer:</strong> {{ variant.correctAnswerValue ? 'Correct' : 'Incorrect' }}</p>
              </div>
              
              <!-- Short Answer Answer -->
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
      </div>
      <p v-else>This question has no {{ variantModeLabel }} variants.</p>

      <!-- Add new variant section -->
      <div class="add-variant-form">
        <h4>Add New Variant</h4>
        
        <!-- Text Variant Form -->
        <div v-if="variantMode === 'text'" class="form-group">
          <label for="variantText">Question Text:</label>
          <input type="text" id="variantText" v-model="newVariant.text" />
        </div>
        
        <!-- Options Variant Form (Only for Multiple Choice) -->
        <div v-if="variantMode === 'options' && questionType === 'MULTIPLE_CHOICE'" class="question-specific-form">
          <label>Options:</label>
          <div v-for="(option, index) in newVariant.options" :key="index" class="option-item">
            <div class="option-input">
              <input 
                type="text" 
                v-model="newVariant.options[index]"
                :placeholder="'Option' + (index + 1)"
              />
            </div>
            <button type="button" class="remove-button" @click="removeOption(index)">X</button>
          </div>
          <button type="button" class="add-option-button" @click="addOption">+ Add Option</button>
        </div>
        
        <!-- Answer Variants Form -->
        <div v-if="variantMode === 'answer'" class="question-specific-form">
          <!-- Multiple Choice Answer Form -->
          <div v-if="questionType === 'MULTIPLE_CHOICE'">
            <label>Correct Answer:</label>
            <div v-for="(option, index) in originalQuestion.options" :key="index" class="option-item">
              <div class="option-input">
                <input 
                  type="checkbox" 
                  :id="'option-' + index" 
                  :value="index" 
                  v-model="newVariant.correctOptions"
                />
                <label :for="'option-' + index">{{ option }}</label>
              </div>
            </div>
          </div>
          
          <!-- True/False Answer Form -->
          <div v-if="questionType === 'TRUE_FALSE'">
            <label for="correctAnswerValue">Correct Answer:</label>
            <select v-model="newVariant.correctAnswerValue" id="correctAnswerValue">
              <option :value="true">Correct</option>
              <option :value="false">Incorrect</option>
            </select>
          </div>
          
          <!-- Short Answer Answer Form -->
          <div v-if="questionType === 'SHORT_ANSWER'">
            <label>Keywords:</label>
            <div v-for="(keyword, index) in newVariant.requiredKeywords" :key="index" class="keyword-item">
              <span>{{ keyword }}</span>
              <button type="button" class="remove-button" @click="removeKeyword(index)">X</button>
            </div>
            
            <div class="keyword-input">
              <input 
                type="text" 
                v-model="keywordInput" 
                placeholder="Enter Keywords"
                @keyup.enter="addKeyword"
              />
              <button type="button" class="add-keyword-button" @click="addKeyword">+ Add Keywords</button>
            </div>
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
import { ref, computed, onMounted, watch } from 'vue';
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
    },
    variantMode: {
      type: String,
      default: 'text',
      validator: (value) => ['text', 'options', 'answer'].includes(value)
    }
  },
  setup(props) {
    const exerciseStore = useExerciseStore();
    const variants = ref([]);
    const loading = ref(true);
    const error = ref('');
    const keywordInput = ref('');
    const originalQuestion = ref({});
    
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
    
    // Get variant mode label
    const variantModeLabel = computed(() => {
      switch (props.variantMode) {
        case 'text': return 'Question Text';
        case 'options': return 'Options';
        case 'answer': return 'Answer';
        default: return '';
      }
    });
    
    // Filter variants based on the current mode
    const filteredVariants = computed(() => {
      if (!variants.value.length) return [];
      
      // Always include the original variant
      let filtered = [variants.value[0]];
      
      // Add other variants based on the mode
      for (let i = 1; i < variants.value.length; i++) {
        const variant = variants.value[i];
        const original = variants.value[0];
        
        if (props.variantMode === 'text' && variant.text !== original.text) {
          filtered.push(variant);
        } else if (props.variantMode === 'options' && props.questionType === 'MULTIPLE_CHOICE') {
          // For options mode, check if options are different
          if (JSON.stringify(variant.options) !== JSON.stringify(original.options)) {
            filtered.push(variant);
          }
        } else if (props.variantMode === 'answer') {
          // For answer mode, check if correct answers are different
          let isDifferent = false;
          
          if (props.questionType === 'MULTIPLE_CHOICE') {
            isDifferent = JSON.stringify(variant.correctAnswerValue) !== JSON.stringify(original.correctAnswerValue);
          } else if (props.questionType === 'TRUE_FALSE') {
            isDifferent = variant.correctAnswerValue !== original.correctAnswerValue;
          } else if (props.questionType === 'SHORT_ANSWER') {
            isDifferent = JSON.stringify(variant.correctAnswerValue) !== JSON.stringify(original.correctAnswerValue);
          }
          
          if (isDifferent) {
            filtered.push(variant);
          }
        }
      }
      
      return filtered;
    });
    
    // Get the original index in variants array from filtered index
    const getOriginalIndex = (filteredIndex) => {
      if (filteredIndex <= 0) return 0;
      
      const targetVariant = filteredVariants.value[filteredIndex];
      return variants.value.findIndex(v => v === targetVariant) - 1;
    };
    
    // Compute if the new variant form is valid
    const isVariantValid = computed(() => {
      if (props.variantMode === 'text' && !newVariant.value.text) {
        return false;
      }
      
      if (props.variantMode === 'options' && props.questionType === 'MULTIPLE_CHOICE') {
        return newVariant.value.options.length > 0 && 
               !newVariant.value.options.some(opt => !opt.trim());
      }
      
      if (props.variantMode === 'answer') {
        if (props.questionType === 'MULTIPLE_CHOICE') {
          return newVariant.value.correctOptions.length > 0;
        } else if (props.questionType === 'SHORT_ANSWER') {
          return newVariant.value.requiredKeywords.length > 0;
        }
      }
      
      return true; // TRUE_FALSE is always valid if text is present
    });
    
    // Fetch all variants for this question
    const fetchVariants = async () => {
      try {
        loading.value = true;
        error.value = '';
        variants.value = await exerciseStore.getQuestionVariants(props.exerciseId, props.questionIndex);
        
        // Store the original question for reference
        if (variants.value.length > 0) {
          originalQuestion.value = variants.value[0];
        }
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
        let variantData = {};
        
        // Prepare variant data based on mode
        if (props.variantMode === 'text') {
          variantData.text = newVariant.value.text;
          
          // Use original values for other properties
          if (props.questionType === 'MULTIPLE_CHOICE') {
            variantData.options = originalQuestion.value.options;
            variantData.correctOptions = originalQuestion.value.correctAnswerValue;
          } else if (props.questionType === 'TRUE_FALSE') {
            variantData.correctAnswerValue = originalQuestion.value.correctAnswerValue;
          } else if (props.questionType === 'SHORT_ANSWER') {
            variantData.requiredKeywords = originalQuestion.value.correctAnswerValue;
          }
        } else if (props.variantMode === 'options' && props.questionType === 'MULTIPLE_CHOICE') {
          variantData.text = originalQuestion.value.text;
          variantData.options = newVariant.value.options;
          variantData.correctOptions = originalQuestion.value.correctAnswerValue;
        } else if (props.variantMode === 'answer') {
          variantData.text = originalQuestion.value.text;
          
          if (props.questionType === 'MULTIPLE_CHOICE') {
            variantData.options = originalQuestion.value.options;
            variantData.correctOptions = newVariant.value.correctOptions;
          } else if (props.questionType === 'TRUE_FALSE') {
            variantData.correctAnswerValue = newVariant.value.correctAnswerValue;
          } else if (props.questionType === 'SHORT_ANSWER') {
            variantData.requiredKeywords = newVariant.value.requiredKeywords;
          }
        }
        
        let response;
        if (props.questionType === 'MULTIPLE_CHOICE') {
          response = await exerciseStore.addMultipleChoiceVariant(
            props.exerciseId,
            props.questionIndex,
            variantData
          );
        } else if (props.questionType === 'TRUE_FALSE') {
          response = await exerciseStore.addTrueFalseVariant(
            props.exerciseId,
            props.questionIndex,
            variantData
          );
        } else if (props.questionType === 'SHORT_ANSWER') {
          response = await exerciseStore.addShortAnswerVariant(
            props.exerciseId,
            props.questionIndex,
            variantData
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
      
      // Initialize default values based on question type and mode
      if (props.variantMode === 'options' && props.questionType === 'MULTIPLE_CHOICE') {
        addOption();
        addOption();
      }
    };
    
    // Watch for changes to variantMode
    watch(() => props.variantMode, () => {
      resetForm();
    });
    
    // Initialize component
    onMounted(() => {
      fetchVariants();
      resetForm();
    });
    
    return {
      variants,
      filteredVariants,
      loading,
      error,
      newVariant,
      keywordInput,
      isVariantValid,
      originalQuestion,
      variantModeLabel,
      addOption,
      removeOption,
      addKeyword,
      removeKeyword,
      saveVariant,
      deleteVariant,
      getOriginalIndex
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