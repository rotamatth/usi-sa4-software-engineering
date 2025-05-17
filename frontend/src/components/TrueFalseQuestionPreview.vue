<template>
  <div class="true-false-question" v-if="actualQuestion">
    <p>{{ actualQuestion.text }}</p>
    <p :class="actualQuestion.correctAnswerValue ? 'true-answer' : 'false-answer'">
      {{ actualQuestion.correctAnswerValue ? 'True' : 'False' }}
    </p>
  </div>
</template>

<script>
export default {
  name: 'TrueFalseQuestionPreview',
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
        return this.question.variants[0];
      }
      return null; // Or a default question object structure
    }
  }
};
</script>

<style scoped>
.true-false-question {
  margin-top: 20px;
}

.true-answer {
  color: green;
  font-weight: bold;
}

.false-answer {
  color: red;
  font-weight: bold;
}
</style>