<template>
  <div class="exercise-edit-container" v-if="exercise && exercise.questions">
    <div class="header-actions">
      <h1>Questions (drag to reorder)</h1>
      <div class="action-buttons">
        <button type="button" class="save-button" @click="saveExercise">
          Save
        </button>
        <button type="button" class="cancel-button" @click="cancelEdit">
          Cancel
        </button>
      </div>
    </div>

    <div v-if="saveSuccess" class="success-message">
      Exercise saved successfully!
    </div>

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
        options: ['Option 1', 'Option 2', 'Option 3', 'Option 4'],  // Default 4 options in English
        correctOptions: [0],  // Default select first option as correct
        correctAnswerValue: true,
        requiredKeywords: []
      },
      keywordInput: '',
      savedState: null,
      saveSuccess: false,
      source: 'default'
    };
  },
  created() {
    this.fetchExercise();
    const queryParams = new URLSearchParams(window.location.search);
    if (queryParams.has('source')) {
      this.source = queryParams.get('source');
    }
  },
  watch: {
    'newQuestion.questionType': function () {
      if (this.newQuestion.questionType === 'MULTIPLE_CHOICE') {
        this.newQuestion = {
          questionType: 'MULTIPLE_CHOICE',
          text: this.newQuestion.text,
          options: ['Option 1', 'Option 2', 'Option 3', 'Option 4'],  // Default 4 options in English
          correctOptions: [0],  // Default select first option as correct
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
    fetchExercise() {
      const exerciseId = this.$route.params.id;
      console.log('Get exercise details, ID:', exerciseId);
      
      fetch(`http://localhost:8080/exercises/${exerciseId}`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
          'Accept': 'application/json',
          'Origin': 'http://localhost:3000'
        },
        credentials: 'include',
        mode: 'cors'
      })
      .then(response => {
        console.log('Get exercise response status:', response.status);
        if (!response.ok) {
          if (response.status === 401 || response.status === 403) {
            console.warn('Authentication failed, redirecting to login page');
            window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
            return;
          }
          throw new Error(`Failed to get exercise, status code: ${response.status}`);
        }
        return response.json();
      })
      .then(data => {
        if (data) {
          console.log('Successfully get exercise:', data);
          this.exercise = data;
          // Store initial state for cancel functionality
          this.savedState = JSON.stringify(data);
        }
      })
      .catch(error => {
        console.error('Failed to get exercise:', error);
        if (error.message === 'Failed to fetch') {
          console.warn('Network error');
          window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
        }
      });
    },
    removeQuestion(index) {
      console.log('Delete question, index:', index);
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
            console.log('Delete response status:', response.status);
            if (!response.ok) {
              // Authentication failed
              if (response.status === 401 || response.status === 403) {
                console.warn('Authentication failed, redirecting to login page');
                window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                return;
              }
              throw new Error(`Failed to delete, status code: ${response.status}`);
            }
            this.exercise.questions.splice(index, 1);
            console.log('Question deleted successfully');
          })
          .catch(error => {
            console.error('Failed to delete question:', error);
            // Handle network error
            if (error.message === 'Failed to fetch') {
              console.warn('Network error');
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
      console.log('Swap questions, indices:', firstIndex, secondIndex);
      fetch(`http://localhost:8080/exercises/${this.exercise.id}/swapQuestions`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Accept': 'application/json',
          'Origin': 'http://localhost:3000'
        },
        credentials: 'include',
        mode: 'cors',
        body: JSON.stringify({first: firstIndex, second: secondIndex})
      })
          .then(response => {
            console.log('Swap response status:', response.status);
            if (!response.ok) {
              // Authentication failed
              if (response.status === 401 || response.status === 403) {
                console.warn('Authentication failed, redirecting to login page');
                window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                return;
              }
              throw new Error(`Failed to swap, status code: ${response.status}`);
            }
            // Swap questions in local array
            const temp = this.exercise.questions[firstIndex];
            this.exercise.questions[firstIndex] = this.exercise.questions[secondIndex];
            this.exercise.questions[secondIndex] = temp;
            console.log('Question swapped successfully');
          })
          .catch(error => {
            console.error('Failed to swap questions:', error);
            // Handle network error
            if (error.message === 'Failed to fetch') {
              console.warn('Network error');
              window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
            }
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
      const newQuestion = {...this.newQuestion};
      
      // Add validation for multiple choice questions
      if (newQuestion.questionType === 'MULTIPLE_CHOICE') {
        if (newQuestion.correctOptions.length === 0) {
          alert('Please select at least one correct option');
          return;
        }
        if (newQuestion.options.length === 0) {
          alert('Please add at least one option');
          return;
        }
        newQuestion.correctOptions = newQuestion.correctOptions.map(index => parseInt(index));
      }
      
      let url = '';
      switch (newQuestion.questionType) {
        case 'MULTIPLE_CHOICE':
          url = `http://localhost:8080/exercises/${this.exercise.id}/addMultipleChoiceQuestion`;
          break;
        case 'TRUE_FALSE':
          url = `http://localhost:8080/exercises/${this.exercise.id}/addTrueFalseQuestion`;
          break;
        case 'SHORT_ANSWER':
          url = `http://localhost:8080/exercises/${this.exercise.id}/addShortAnswerQuestion`;
          break;
      }

      console.log('Send request to:', url);
      console.log('Request data:', newQuestion);

      fetch(url, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Accept': 'application/json',
          'Origin': 'http://localhost:3000'
        },
        credentials: 'include',
        mode: 'cors',
        body: JSON.stringify(newQuestion)
      })
          .then(response => {
            console.log('Receive response:', response.status);
            if (!response.ok) {
              // Authentication failed
              if (response.status === 401 || response.status === 403) {
                console.warn('Authentication failed, redirecting to login page');
                window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                return;
              }
              throw new Error(`Request failed, status code: ${response.status}`);
            }
            return response.json();
          })
          .then(body => {
            if (body) {
              console.log('Successfully added question, response data:', body);
              this.exercise.questions.push(body.questions[body.questions.length - 1]);
              this.newQuestion = {
                questionType: 'MULTIPLE_CHOICE',
                text: '',
                options: ['Option 1', 'Option 2', 'Option 3', 'Option 4'],  // Default 4 options in English
                correctOptions: [0],  // Default select first option as correct
                correctAnswerValue: true,
                requiredKeywords: []
              };
            }
          })
          .catch(error => {
            console.error('Failed to add question:', error);
            // Handle network error
            if (error.message === 'Failed to fetch') {
              console.warn('Network error');
              window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
            }
          });
    },
    saveExercise() {
      // The function to save the exercise is actually implemented through the various API calls
      // Here we display a success message and record the current state as a recovery point
      this.saveSuccess = true;
      this.savedState = JSON.stringify(this.exercise);
      
      // 3 seconds later, the success message will be hidden automatically
      setTimeout(() => {
        this.saveSuccess = false;
      }, 3000);
      
      // Determine the return path based on the source page
      if (this.source === 'subtopic') {
        // If coming from a subtopic page, return to the corresponding topic page
        if (this.exercise && this.exercise.topicid) {
          this.$router.push(`/teacherTopics/${this.exercise.topicid}`);
        } else {
          // If the topic ID cannot be determined, return to the default page
          this.$router.push('/teacher/exercises');
        }
      } else {
        // By default, return to the exercise list page
        this.$router.push('/teacher/exercises');
      }
    },
    cancelEdit() {
      // If there is a saved state, try to restore it, otherwise return to the previous page
      if (this.savedState) {
        try {
          this.exercise = JSON.parse(this.savedState);
        } catch (error) {
          console.error('Failed to restore saved state:', error);
        }
      }
      
      // Determine the return path based on the source page
      if (this.source === 'subtopic') {
        // If coming from a subtopic page, return to the corresponding topic page
        if (this.exercise && this.exercise.topicid) {
          this.$router.push(`/teacherTopics/${this.exercise.topicid}`);
        } else {
          // If the topic ID cannot be determined, return to the default page
          this.$router.push('/teacher/exercises');
        }
      } else {
        // By default, return to the exercise list page
        this.$router.push('/teacher/exercises');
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

.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.save-button, .cancel-button {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  font-weight: 500;
  cursor: pointer;
  min-width: 100px;
}

.save-button {
  background-color: #4CAF50;
  color: white;
}

.save-button:hover {
  background-color: #45a049;
}

.cancel-button {
  background-color: #f44336;
  color: white;
}

.cancel-button:hover {
  background-color: #da3c30;
}

.success-message {
  background-color: #dff0d8;
  color: #3c763d;
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 15px;
  text-align: center;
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
</style>