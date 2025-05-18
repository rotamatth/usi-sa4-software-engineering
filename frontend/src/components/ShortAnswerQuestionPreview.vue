<template>
  <div class="short-answer-question" v-if="actualQuestion">
    <p>{{ actualQuestion.text }}</p>
    <p>
      Correct Answer Sentence:
      <!-- correctAnswerValue from backend for ShortQuestion should be a String -->
      <span v-if="actualQuestion.correctAnswerValue">
        {{ actualQuestion.correctAnswerValue }}
      </span>
      <span v-else class="no-answer-sentence">Not set</span>
    </p>
  </div>
</template>

<script>
export default {
  name: 'ShortAnswerQuestionPreview',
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
      return null;
    }
  }
};
</script>

<style scoped>
.short-answer-question {
  margin-top: 20px;
}

.no-answer-sentence {
  color: grey;
  font-style: italic;
}
</style>