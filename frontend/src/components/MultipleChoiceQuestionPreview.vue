<template>
  <div class="multiple-choice-question" v-if="actualQuestion">
    <p>{{ actualQuestion.text }}</p>
    <ul>
      <li
          v-for="(option, index) in actualQuestion.options"
          :key="index" :class="{ 'correct-option': isCorrectOption(index), 'incorrect-option': !isCorrectOption(index) }"
      >
        {{ option }}
        <span v-if="isCorrectOption(index)" class="correct-mark">✓</span>
        <span v-else class="incorrect-mark">✗</span>
      </li>
    </ul>
  </div>
</template>

<script>
export default {
  name: 'MultipleChoiceQuestionPreview',
  props: {
    question: { // This is VariableQuestionDTO
      type: Object,
      required: true
    }
  },
  computed: {
    actualQuestion() {
      // The actual question data is in the first variant
      if (this.question && this.question.variants && this.question.variants.length > 0) {
        // 输出调试信息
        const firstVariant = this.question.variants[0];
        console.log('多选题结构:', JSON.stringify(firstVariant));
        console.log('正确答案字段:', firstVariant.correctAnswerValue);
        return firstVariant; // 返回第一个变体作为实际问题
      }
      return null;
    }
  },
  methods: {
    isCorrectOption(index) {
      if (!this.actualQuestion) {
        console.warn('actualQuestion does not exist');
        return false;
      }
      
      // get correct answers
      const correctAnswers = this.actualQuestion.correctAnswerValue;
      console.log('Right answers:', correctAnswers);
      
      if (!correctAnswers) {
        console.warn('correctAnswerValue does not exist');
        return false;
      }
      
      // check if the index is in the correct answers
      const isCorrect = Array.isArray(correctAnswers) 
        ? correctAnswers.includes(index)
        : typeof correctAnswers === 'object' && correctAnswers.has(index);
      
      console.log(`Option ${index} is correct:`, isCorrect);
      return isCorrect;
    }
  }
};
</script>

<style scoped>
.multiple-choice-question {
  margin-top: 20px;
}

ul {
  list-style-type: none;
  padding: 0;
}

li {
  padding: 8px 0;
}

.correct-option {
  font-weight: bold;
}

.correct-mark {
  color: green;
  margin-left: 5px;
}

.incorrect-mark {
  color: red;
  margin-left: 5px;
}
</style>