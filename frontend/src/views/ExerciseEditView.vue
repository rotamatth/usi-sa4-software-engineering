<template>
  <div class="exercise-edit-container" v-if="exercise && exercise.questions">
    <h1>Edit Exercise (drag to reorder questions)</h1>
    <div
        v-for="(question, index) in exercise.questions"
        :key="index"
        class="question-item"
        draggable="true"
        @dragstart="onDragStart($event, index)"
        @dragover="onDragOver($event)"
        @drop="onDrop($event, index)"
    >
      <div class="question-header">
        <h3>Question {{ index + 1 }} ({{ getQuestionTypeLabel(question.questionType) }})</h3>
        <button type="button" class="nav-button" @click="removeQuestion(index)">Remove</button>
      </div>
      <div class="question-body">
        <component :is="getQuestionComponent(question.questionType)" :question="question"></component>
      </div>
    </div>
  </div>
</template>

<script>
import MultipleChoiceQuestionPreview from '../components/MultipleChoiceQuestionPreview.vue';
import TrueFalseQuestionPreview from '../components/TrueFalseQuestionPreview.vue';
import ShortAnswerQuestionPreview from '../components/ShortAnswerQuestionPreview.vue';

export default {
  name: "ExerciseEditView",
  components: {
    MultipleChoiceQuestionPreview,
    TrueFalseQuestionPreview,
    ShortAnswerQuestionPreview
  },
  data() {
    return {
      exercise: null,
      draggedIndex: null
    };
  },
  created() {
    this.fetchExercise();
  },
  methods: {
    fetchExercise() {
      const exerciseId = this.$route.params.id;
      fetch(`http://localhost:8080/exercises/${exerciseId}`)
          .then(response => response.json())
          .then(data => {
            console.log('Fetched exercise:', data);
            this.exercise = data;
          })
          .catch(error => {
            console.error('Error fetching exercise:', error);
          });
    },
    removeQuestion(index) {
      fetch(`http://localhost:8080/exercises/${this.exercise.id}/questions/${index}`, {
        method: 'DELETE'
      })
          .then(response => {
            if (!response.ok) {
              throw new Error('Network response was not ok');
            }
            this.exercise.questions.splice(index, 1);
          })
          .catch(error => {
            console.error('Error removing question:', error);
          });
    },
    onDragStart(event, index) {
      this.draggedIndex = index;
      event.dataTransfer.effectAllowed = 'move';
    },
    onDragOver(event) {
      event.preventDefault();
      event.dataTransfer.dropEffect = 'move';
    },
    onDrop(event, index) {
      event.preventDefault();
      this.swapQuestions(this.draggedIndex, index);
      this.draggedIndex = null;
    },
    swapQuestions(firstIndex, secondIndex) {
      fetch(`http://localhost:8080/exercises/${this.exercise.id}/swapQuestions`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({first: firstIndex, second: secondIndex})
      })
          .then(response => {
            if (!response.ok) {
              throw new Error('Network response was not ok');
            }
            // Swap the questions in the local array
            const temp = this.exercise.questions[firstIndex];
            this.exercise.questions[firstIndex] = this.exercise.questions[secondIndex];
            this.exercise.questions[secondIndex] = temp;
          })
          .catch(error => {
            console.error('Error swapping questions:', error);
          });
    },
    getQuestionComponent(type) {
      switch (type) {
        case 'MULTIPLE_CHOICE':
          return 'MultipleChoiceQuestionPreview';
        case 'TRUE_FALSE':
          return 'TrueFalseQuestionPreview';
        case 'SHORT_ANSWER':
          return 'ShortAnswerQuestionPreview';
        default:
          return null;
      }
    },
    getQuestionTypeLabel(type) {
      switch (type) {
        case 'MULTIPLE_CHOICE':
          return 'Multiple Choice';
        case 'TRUE_FALSE':
          return 'True/False';
        case 'SHORT_ANSWER':
          return 'Short Answer';
        default:
          return 'Unknown';
      }
    }
  }
};
</script>

<style scoped>
.exercise-edit-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px; /* Reduced padding */
  border: 1px solid #ccc;
  border-radius: 8px;
  overflow-y: auto;
}

.question-item {
  margin-bottom: 20px; /* Reduced margin */
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.question-body {
  margin-top: 5px; /* Reduced margin */
}

.nav-button {
  padding: 8px 16px; /* Reduced padding */
  background-color: #4a90e2;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.nav-button:hover:not(:disabled) {
  background-color: #3a7bc8;
}

.nav-button:disabled {
  background-color: #a0a0a0;
  cursor: not-allowed;
}
</style>