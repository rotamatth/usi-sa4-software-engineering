<template>
    <div class="true-false-question">
      <div class="options-container">
        <div 
          class="option-btn"
          :class="{ selected: answer === true }"
          @click="selectAnswer(true)"
        >
          True
        </div>
        <div 
          class="option-btn"
          :class="{ selected: answer === false }"
          @click="selectAnswer(false)"
        >
          False
        </div>
      </div>
    </div>
  </template>
  
  <script>
  export default {
    name: 'TrueFalseQuestion',
    props: {
      question: {
        type: Object,
        required: true
      },
      answer: {
        type: Boolean,
        default: null
      }
    },
    methods: {
      selectAnswer(value) {
        // Only emit if the value is different
        if (this.answer !== value) {
          this.$emit('update-answer', value);
        }
      }
    }
  };
  </script>
  
  <style scoped>
  .true-false-question {
    margin-top: 20px;
  }
  
  .options-container {
    display: flex;
    gap: 20px;
    justify-content: center;
    margin-top: 10px;

    @media (max-width: 768px) {
      flex-direction: column;
      gap: 15px;
      align-items: center;
    }
  }
  
  .option-btn {
    padding: 12px 40px;
    border: 2px solid #ddd;
    border-radius: 4px;
    font-weight: bold;
    cursor: pointer;
    text-align: center;
    transition: all 0.2s ease;
    min-width: 100px;

    @media (max-width: 768px) {
      padding: 16px 20px;
      font-size: 1.1rem;
      min-width: 200px;
      border-radius: 8px;
    }
  }
  
  .option-btn:hover {
    background-color: #f5f5f5;
  }
  
  .option-btn.selected {
    background-color: #e6f7ff;
    border-color: #1890ff;
    color: #1890ff;
  }
  
  .option-btn.selected.true {
    background-color: #f6ffed;
    border-color: #b7eb8f;
    color: #52c41a;
  }
  
  .option-btn.selected.false {
    background-color: #fff2e8;
    border-color: #ffbb96;
    color: #fa8c16;
  }
  </style>