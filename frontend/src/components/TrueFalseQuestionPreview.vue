<template>
  <div class="true-false-question">
    <p>{{ question.text }}</p>
    <p :class="question.correctAnswerValue ? 'true-answer' : 'false-answer'">
      {{ question.correctAnswerValue ? 'True' : 'False' }}
    </p>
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

.true-answer {
  color: green;
  font-weight: bold;
}

.false-answer {
  color: red;
  font-weight: bold;
}
</style>