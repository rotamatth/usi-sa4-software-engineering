<template>
    <div class="multiple-choice-question">
      <div 
        v-for="(option, index) in question.options" 
        :key="index"
        class="option-container"
        :class="{ selected: isSelected(index) }"
        @click="toggleOption(index)"
      >
        <div class="checkbox">
          <div v-if="isSelected(index)" class="checkbox-inner"></div>
        </div>
        <div class="option-text">{{ option }}</div>
      </div>
    </div>
  </template>
  
  <script>
  export default {
    name: 'MultipleChoiceQuestion',
    props: {
      question: {
        type: Object,
        required: true
      },
      answer: {
        type: Object, // Will be a Set of selected indices
        default: () => new Set()
      }
    },
    methods: {
      isSelected(index) {
        return this.answer.has(index);
      },
      toggleOption(index) {
        // Create a new Set based on the current answer
        const newAnswer = new Set(this.answer);
        
        // Toggle the selected state
        if (newAnswer.has(index)) {
          newAnswer.delete(index);
        } else {
          newAnswer.add(index);
        }
        
        // Emit the updated answer
        this.$emit('update-answer', newAnswer);
      }
    }
  };
  </script>
  
  <style scoped>
  .multiple-choice-question {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-top: 20px;
  }
  
  .option-container {
    display: flex;
    align-items: center;
    padding: 12px 16px;
    border: 1px solid #ddd;
    border-radius: 4px;
    cursor: pointer;
    transition: all 0.2s ease;
  }
  
  .option-container:hover {
    background-color: #f5f5f5;
  }
  
  .option-container.selected {
    background-color: #e6f7ff;
    border-color: #91d5ff;
  }
  
  .checkbox {
    width: 20px;
    height: 20px;
    border: 2px solid #999;
    border-radius: 4px;
    margin-right: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  
  .checkbox-inner {
    width: 12px;
    height: 12px;
    background-color: #1890ff;
    border-radius: 2px;
  }
  
  .option-text {
    flex: 1;
  }
  </style>