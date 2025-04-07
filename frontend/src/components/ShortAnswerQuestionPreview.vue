<template>
  <div class="short-answer-question">
    <p>{{ question.text }}</p>
    <p>Required key words: {{ question.correctAnswerValue.join(', ') }}</p>
  </div>
</template>

<script>
export default {
  name: 'ShortAnswerQuestionPreview',
  props: {
    question: {
      type: Object,
      required: true
    }
  }
};
</script>

<style scoped>
.short-answer-question {
  margin-top: 20px;
}
</style>