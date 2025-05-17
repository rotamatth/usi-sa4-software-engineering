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
        return this.question.variants[0]; // This should be the MultipleChoiceQuestion model
      }
      return null;
    }
  },
  methods: {
    isCorrectOption(index) {
      if (this.actualQuestion && this.actualQuestion.correctOptions) {
        // correctOptions from MultipleChoiceQuestion model should be an array/set of indices
        return this.actualQuestion.correctOptions.includes(index);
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