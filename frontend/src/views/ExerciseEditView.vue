<template>
  <div class="exercise-edit-container" v-if="exercise && exercise.questions">
    <div class="navigation-bar">
      <button type="button" class="nav-button back-button" @click="goBack">
        <i class="fas fa-arrow-left"></i> Back
      </button>
      <h1>Edit Exercise</h1>
    </div>
    
    <h2>Questions (drag to reorder)</h2>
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

    <h2>Add New Question</h2>
    <div class="new-question-form">
      <label for="questionType">Question Type:</label>
      <select v-model="newQuestion.questionType" id="questionType">
        <option value="MULTIPLE_CHOICE">Multiple Choice</option>
        <option value="TRUE_FALSE">True/False</option>
        <option value="SHORT_ANSWER">Short Answer</option>
      </select>

      <label for="questionText">Question Text:</label>
      <input type="text" v-model="newQuestion.text" id="questionText"/>

      <div v-if="newQuestion.questionType === 'MULTIPLE_CHOICE'">
        <label>Options:</label>
        <div v-for="(option, index) in newQuestion.options" :key="index" class="option-item">
          <input type="text" v-model="newQuestion.options[index]"/>
          <button type="button" @click="removeOption(index)">Remove</button>
          <label>
            <input type="checkbox" :value="index" v-model="newQuestion.correctOptions"/>
            Correct
          </label>
        </div>
        <button type="button" @click="addOption">Add Option</button>
      </div>

      <div v-if="newQuestion.questionType === 'TRUE_FALSE'">
        <label for="correctAnswerValue">Correct Answer:</label>
        <select v-model="newQuestion.correctAnswerValue" id="correctAnswerValue">
          <option :value="true">True</option>
          <option :value="false">False</option>
        </select>
      </div>

      <div v-if="newQuestion.questionType === 'SHORT_ANSWER'">
        <label for="keywordInput">Add Key Word:</label>
        <input type="text" v-model="keywordInput" id="keywordInput"/>
        <button type="button" @click="addKeyword">Add</button>
        <label>Key Words:</label>
        <ul v-if="newQuestion.requiredKeywords.length">
          <li v-for="(keyword, index) in newQuestion.requiredKeywords" :key="index">
            {{ keyword }}
            <button type="button" @click="removeKeyword(index)">Remove</button>
          </li>
        </ul>
        <p v-else style="color: lightgrey">No key words added yet.</p>
      </div>

      <button type="button" class="nav-button" @click="addQuestion">Add Question</button>
    </div>
    
    <div class="action-buttons">
      <button type="button" class="nav-button cancel-button" @click="goBack">Cancel</button>
      <button type="button" class="nav-button save-button" @click="saveExercise">Save</button>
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
      draggedIndex: null,
      newQuestion: {
        questionType: 'MULTIPLE_CHOICE',
        text: '',
        options: [],
        correctOptions: [],
        correctAnswerValue: true,
        requiredKeywords: []
      },
      keywordInput: '',
      isEditing: false,
      hasChanges: false
    };
  },
  created() {
    this.fetchExercise();
    this.$router.beforeRouteLeave = (to, from, next) => {
      if (this.hasChanges) {
        const confirmed = confirm('您有未保存的更改。确定要离开吗？');
        if (confirmed) {
          next();
        } else {
          next(false);
        }
      } else {
        next();
      }
    };
  },
  watch: {
    'newQuestion.questionType': function () {
      if (this.newQuestion.questionType === 'MULTIPLE_CHOICE') {
        this.newQuestion = {
          questionType: 'MULTIPLE_CHOICE',
          text: this.newQuestion.text,
          options: [],
          correctOptions: [],
          correctAnswerValue: true,
          requiredKeywords: []
        }
      } else if (this.newQuestion.questionType === 'TRUE_FALSE') {
        this.newQuestion = {
          questionType: 'TRUE_FALSE',
          text: this.newQuestion.text,
          options: [],
          correctOptions: [],
          correctAnswerValue: true,
          requiredKeywords: []
        }
      } else if (this.newQuestion.questionType === 'SHORT_ANSWER') {
        this.newQuestion = {
          questionType: 'SHORT_ANSWER',
          text: this.newQuestion.text,
          options: [],
          correctOptions: [],
          correctAnswerValue: true,
          requiredKeywords: []
        }
      }
    }
  },
  methods: {
    goBack() {
      localStorage.removeItem('cachedExercises');
      localStorage.removeItem('cachedExerciseStats');
      localStorage.removeItem('exercisesCacheTimestamp');
      
      this.$router.push('/teacher/exercises');
    },
    saveExercise() {
      this.hasChanges = false;
      
      const saveToast = document.createElement('div');
      saveToast.className = 'toast success-toast';
      saveToast.textContent = '练习已保存';
      document.body.appendChild(saveToast);
      
      setTimeout(() => {
        document.body.removeChild(saveToast);
        this.$router.push('/teacher/exercises');
      }, 2000);
    },
    fetchExercise() {
      const exerciseId = this.$route.params.id;
      this.isEditing = true;
      
      fetch(`http://localhost:8080/exercises/${exerciseId}`, {
        credentials: 'include'
      })
          .then(response => {
            if (!response.ok) {
              if (response.status === 401 || response.status === 403) {
                window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                return;
              }
              throw new Error('Network response was not ok');
            }
            return response.json();
          })
          .then(data => {
            if (data) {
              console.log('Fetched exercise:', data);
              this.exercise = data;
              this.isEditing = false;
            }
          })
          .catch(error => {
            console.error('Error fetching exercise:', error);
            this.isEditing = false;
            if (error.message === 'Failed to fetch') {
              window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
            }
          });
    },
    removeQuestion(index) {
      this.isEditing = true;
      
      fetch(`http://localhost:8080/exercises/${this.exercise.id}/deleteQuestion/${index}`, {
        method: 'DELETE',
        headers: {
          'Content-Type': 'application/json',
          'Accept': 'application/json',
          'Origin': 'http://localhost:3000'
        },
        credentials: 'include',
        mode: 'cors'
      })
      .then(response => {
        if (!response.ok) {
          if (response.status === 401 || response.status === 403) {
            window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
            return;
          }
          throw new Error(`HTTP error! status: ${response.status}`);
        }
        this.exercise.questions.splice(index, 1);
        this.hasChanges = true;
        this.isEditing = false;
      })
      .catch(error => {
        console.error('Error removing question:', error);
        this.isEditing = false;
        if (error.message === 'Failed to fetch') {
          window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
        }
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
      this.isEditing = true;
      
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
            this.hasChanges = true;
            this.isEditing = false;
          })
          .catch(error => {
            console.error('Error swapping questions:', error);
            this.isEditing = false;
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
    },
    addOption() {
      this.newQuestion.options.push('');
    },
    removeOption(index) {
      this.newQuestion.options.splice(index, 1);
      this.newQuestion.correctOptions = this.newQuestion.correctOptions
          .filter(i => i !== index)
          .map(i => (i > index ? i - 1 : i));
    },
    addKeyword() {
      if (this.keywordInput.trim() !== '') {
        this.newQuestion.requiredKeywords.push(this.keywordInput.trim());
        this.keywordInput = '';
      }
    },
    removeKeyword(index) {
      this.newQuestion.requiredKeywords.splice(index, 1);
    },
    addQuestion() {
      this.isEditing = true;
      
      const newQuestion = {...this.newQuestion};
      let url = '';
      switch (newQuestion.questionType) {
        case 'MULTIPLE_CHOICE':
          newQuestion.correctOptions = newQuestion.correctOptions.map(index => parseInt(index));
          url = `http://localhost:8080/exercises/${this.exercise.id}/addMultipleChoiceQuestion`;
          break;
        case 'TRUE_FALSE':
          url = `http://localhost:8080/exercises/${this.exercise.id}/addTrueFalseQuestion`;
          break;
        case 'SHORT_ANSWER':
          url = `http://localhost:8080/exercises/${this.exercise.id}/addShortAnswerQuestion`;
          break;
      }

      fetch(url, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        credentials: 'include',
        body: JSON.stringify(newQuestion)
      })
          .then(response => {
            if (!response.ok) {
              // Check if it's an authentication error
              if (response.status === 401 || response.status === 403) {
                window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                return;
              }
              throw new Error('Network response was not ok');
            }
            return response.json();
          })
          .then(body => {
            if (body) {
              this.exercise.questions.push(body.questions[body.questions.length - 1]);
              this.newQuestion = {
                questionType: 'MULTIPLE_CHOICE',
                text: '',
                options: [],
                correctOptions: [],
                correctAnswerValue: true,
                requiredKeywords: []
              };
              this.hasChanges = true;
              this.isEditing = false;
            }
          })
          .catch(error => {
            console.error('Error adding question:', error);
            this.isEditing = false;
            // If it's a network error, it might be due to CORS, try redirecting to login
            if (error.message === 'Failed to fetch') {
              window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
            }
          });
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

.navigation-bar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.navigation-bar h1 {
  margin: 0;
  flex-grow: 1;
  text-align: center;
  font-size: 1.8rem;
  color: #333;
}

.back-button {
  background-color: #6c757d;
  color: white;
  display: flex;
  align-items: center;
  gap: 5px;
}

.back-button i {
  font-size: 0.9rem;
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.cancel-button {
  background-color: #6c757d;
  color: white;
}

.save-button {
  background-color: #28a745;
  color: white;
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

.new-question-form {
  margin-top: 20px;
}

.new-question-form label {
  display: block;
  margin-top: 10px;
}

.new-question-form input,
.new-question-form select {
  width: 100%;
  padding: 8px;
  margin-top: 5px;
  box-sizing: border-box;
}

.new-question-form button {
  margin-top: 10px;
}

.option-item {
  display: flex;
  align-items: center;
  margin-top: 5px;
}

.option-item input[type="text"] {
  flex: 1;
  margin-right: 10px;
}

.option-item button {
  margin-right: 10px;
}

.toast {
  position: fixed;
  top: 20px;
  right: 20px;
  padding: 10px 20px;
  border-radius: 4px;
  color: white;
  font-weight: 500;
  z-index: 1000;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
  animation: fadeIn 0.3s, fadeOut 0.3s 1.7s;
}

.success-toast {
  background-color: #28a745;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-20px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes fadeOut {
  from { opacity: 1; transform: translateY(0); }
  to { opacity: 0; transform: translateY(-20px); }
}
</style>