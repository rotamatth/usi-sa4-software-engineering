<template>
  <div class="multiple-choice-question">
    <p>{{ question.text }}</p>
    <ul>
      <li v-for="(option, index) in question.options" :key="index">
        {{ option }} <span v-if="question.correctAnswerValue.includes(index)">✔️</span>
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

span {
  color: green;
  font-weight: bold;
}
</style>