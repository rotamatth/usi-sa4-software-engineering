<template>
  <div class="true-false-question">
    <p>{{ question.text }}</p>
    <p>Answer: {{ question.correctAnswerValue ? 'True' : 'False' }}</p>
  </div>
</template>

<script>
export default {
  name: 'TrueFalseQuestionPreview',
  props: {
    question: {
      type: Object,
      required: true
    }
  }
};
</script>

<style scoped>
.true-false-question {
  margin-top: 20px;
}
</style>