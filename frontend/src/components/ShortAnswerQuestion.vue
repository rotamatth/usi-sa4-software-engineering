<template>
    <div class="short-answer-question">
      <textarea
        v-model="localAnswer"
        @input="updateAnswer"
        class="answer-input"
        placeholder="Type your answer here..."
        rows="4"
      ></textarea>
    </div>
  </template>
  
  <script>
  export default {
    name: 'ShortAnswerQuestion',
    props: {
      question: {
        type: Object,
        required: true
      },
      answer: {
        type: String,
        default: ''
      }
    },
    data() {
      return {
        localAnswer: this.answer
      };
    },
    watch: {
      // Update local answer if prop changes
      answer(newValue) {
        this.localAnswer = newValue;
      }
    },
    methods: {
      updateAnswer() {
        this.$emit('update-answer', this.localAnswer);
      }
    }
  };
  </script>
  
  <style scoped>
  .short-answer-question {
    margin-top: 20px;
  }
  
  .answer-input {
    width: 100%;
    padding: 12px 16px;
    border: 1px solid #ddd;
    border-radius: 4px;
    font-family: inherit;
    font-size: 1rem;
    resize: vertical;
    transition: border-color 0.3s;
    box-sizing: border-box;

    @media (max-width: 768px) {
      padding: 12px 16px;
      font-size: 1.1rem;
      border-radius: 8px;
      min-height: 120px;
      line-height: 1.5;
      max-width: 100%;
    }

    @media (max-width: 480px) {
      padding: 10px 12px;
      font-size: 1rem;
      min-height: 100px;
      max-width: 100%;
    }
  }
  
  .answer-input:focus {
    outline: none;
    border-color: #1890ff;
    box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
  }
  
  .answer-input::placeholder {
    color: #bbb;
  }
  </style>