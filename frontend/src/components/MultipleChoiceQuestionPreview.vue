<template>
  <div class="multiple-choice-question">
    <p>{{ question.text }}</p>
    <ul>
      <li
          v-for="(option, index) in question.options"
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
    question: {
      type: Object,
      required: true
    }
  },
  methods: {
    isCorrectOption(index) {
      // Support different data structures
      if (Array.isArray(this.question.correctAnswerValue)) {
        return this.question.correctAnswerValue.includes(index);
      } else if (this.question.correctAnswerValue && typeof this.question.correctAnswerValue === 'object') {
        return index in this.question.correctAnswerValue || this.question.correctAnswerValue[index] === true;
      }
      return false;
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