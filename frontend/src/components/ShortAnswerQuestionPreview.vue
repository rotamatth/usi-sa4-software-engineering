<template>
  <div class="short-answer-question">
    <p>{{ question.text }}</p>
    <p>
      Required keywords:
      <span v-if="question.correctAnswerValue.length > 0">
        {{ question.correctAnswerValue.join(', ') }}
      </span>
      <span v-else class="no-keywords">None</span>
    </p>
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

.no-keywords {
  color: grey;
  font-style: italic;
}
</style>