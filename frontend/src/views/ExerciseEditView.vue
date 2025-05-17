<template>
  <div class="exercise-edit-container" v-if="exercise && exercise.draft">
    <div class="header">
      <h1>Edit Exercise</h1>
      <button type="button" class="exit-button" @click="exit">Exit</button>
    </div>
    <div class="exercise-details">
      <h2>Title</h2>
      <div class="input-group">
        <input
            type="text"
            v-model="newTitle"
            placeholder="Enter exercise title"
        />
        <button type="button" class="revert-button" @click="revertTitle">↩</button>
      </div>
      <button type="button" class="nav-button" @click="saveTitle">Save Title</button>

      <h2>Description</h2>
      <div class="input-group">
        <textarea
            v-model="newDescription"
            placeholder="Enter exercise description"
        ></textarea>
        <button type="button" class="revert-button" @click="revertDescription">↩</button>
      </div>
      <button type="button" class="nav-button" @click="saveDescription">Save Description</button>
    </div>

    <h2>Questions (drag to reorder)</h2>
    <div
        v-if="exercise.questions.length > 0"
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
        <div class="question-actions">
          <VariantButton 
            :question-index="index"
            :variants="question.variants"
            :active-variant-index="activeVariantIndices[index] || 0"
            :question-type="question.questionType"
            @add-variant="openAddVariantModal"
            @delete-variant="confirmDeleteVariant"
            @select-variant="selectVariant"
          />
          <button type="button" class="remove-option-button" @click="removeQuestion(index)">Remove</button>
        </div>
      </div>
      <div class="question-body">
        <component 
          :is="getQuestionComponent(question.questionType)" 
          :question="getSelectedVariantQuestion(question, index)">
        </component>
      </div>
    </div>
    <p v-else style="color: lightgrey">No questions yet, add some question first.</p>

    <h2>Add New Question</h2>
    <div class="new-question-form">
      <label for="questionType">Question Type:</label>
      <select v-model="newQuestion.questionType" id="questionType">
        <option value="MULTIPLE_CHOICE">Multiple Choice</option>
        <option value="TRUE_FALSE">True/False</option>
        <option value="SHORT_ANSWER">Short Answer</option>
      </select>

      <label for="questionText">Question:</label>
      <input type="text" v-model="newQuestion.text" id="questionText" placeholder="Enter question"/>

      <div v-if="newQuestion.questionType === 'MULTIPLE_CHOICE'">
        <label>Options:</label>
        <div v-for="(option, index) in newQuestion.options" :key="index" class="option-item">
          <div class="custom-checkbox">
            <input type="checkbox" :value="index" v-model="newQuestion.correctOptions" />
            <span class="checkmark"></span>
          </div>
          <input type="text" v-model="newQuestion.options[index]"/>
          <button type="button" class="remove-option-button" @click="removeOption(index)">Remove</button>
        </div>
        <button type="button" class="add-button" @click="addOption">+</button>
      </div>

      <div v-if="newQuestion.questionType === 'TRUE_FALSE'">
        <label for="correctAnswerValue">Correct Answer:</label>
        <select v-model="newQuestion.correctAnswerValue" id="correctAnswerValue">
          <option :value="true">True</option>
          <option :value="false">False</option>
        </select>
      </div>

      <div v-if="newQuestion.questionType === 'SHORT_ANSWER'">
        <label for="correctAnswerSentence">Correct Answer Sentence:</label>
        <textarea
          v-model="newQuestion.correctAnswerSentence"
          id="correctAnswerSentence"
          placeholder="Enter the correct answer sentence"
        ></textarea>
      </div>

      <button type="button" class="nav-button" @click="addQuestion">Add Question</button>
    </div>
    
    <div v-if="showVariantModal" class="modal-overlay">
      <div class="modal-content">
        <div class="modal-header">
          <h3>Add Variant</h3>
          <button class="close-button" @click="closeVariantModal">×</button>
        </div>
        <div class="modal-body">
          <p>Add a new variant to question {{ selectedQuestionIndex + 1 }}</p>
          
          <label for="variantText">Question Text:</label>
          <input type="text" v-model="variantForm.text" id="variantText" placeholder="Enter the question variant text"/>
          
          <div v-if="variantForm.questionType === 'MULTIPLE_CHOICE'">
            <label>Options:</label>
            <div v-for="(option, index) in variantForm.options" :key="index" class="option-item">
              <div class="custom-checkbox">
                <input type="checkbox" :value="index" v-model="variantForm.correctOptions" />
                <span class="checkmark"></span>
              </div>
              <input type="text" v-model="variantForm.options[index]"/>
              <button type="button" class="remove-option-button" @click="removeVariantOption(index)">删除</button>
            </div>
            <button type="button" class="add-button" @click="addVariantOption">+</button>
          </div>

          <div v-if="variantForm.questionType === 'TRUE_FALSE'">
            <label for="variantCorrectAnswerValue">Correct Answer:</label>
            <select v-model="variantForm.correctAnswerValue" id="variantCorrectAnswerValue">
              <option :value="true">True</option>
              <option :value="false">False</option>
            </select>
          </div>

          <div v-if="variantForm.questionType === 'SHORT_ANSWER'">
            <label for="variantCorrectAnswerSentence">Correct Answer Sentence:</label>
            <textarea
              v-model="variantForm.correctAnswerSentence"
              id="variantCorrectAnswerSentence"
              placeholder="Enter the correct answer sentence"
            ></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-button" @click="closeVariantModal">Cancel</button>
          <button class="submit-button" @click="submitVariantForm">Add Variant</button>
        </div>
      </div>
    </div>
    
    <div v-if="showDeleteVariantConfirm" class="modal-overlay">
      <div class="modal-content confirm-dialog">
        <div class="modal-header">
          <h3>Confirm Delete</h3>
          <button class="close-button" @click="closeDeleteVariantConfirm">×</button>
        </div>
        <div class="modal-body">
          <p>Are you sure you want to delete the variant {{ selectedVariantIndex + 1 }} of question {{ selectedQuestionIndex + 1 }}?</p>
        </div>
        <div class="modal-footer">
          <button class="cancel-button" @click="closeDeleteVariantConfirm">Cancel</button>
          <button class="delete-button" @click="deleteVariant">Delete</button>
        </div>
      </div>
    </div>
  </div>
  <p v-else>Exercise cannot be edited.</p>
</template>

<script>
import MultipleChoiceQuestionPreview from '../components/MultipleChoiceQuestionPreview.vue';
import TrueFalseQuestionPreview from '../components/TrueFalseQuestionPreview.vue';
import ShortAnswerQuestionPreview from '../components/ShortAnswerQuestionPreview.vue';
import VariantButton from '../components/VariantButton.vue';
import {useExerciseStore} from "@/stores/exercise.js";

export default {
  name: "ExerciseEditView",
  components: {
    MultipleChoiceQuestionPreview,
    TrueFalseQuestionPreview,
    ShortAnswerQuestionPreview,
    VariantButton
  },
  data() {
    return {
      exercise: {
        title: "",
        description: "",
        draft: false,
        questions: []
      },
      newTitle: "",
      newDescription: "",
      draggedIndex: null,
      newQuestion: {
        questionType: 'MULTIPLE_CHOICE',
        text: '',
        options: [],
        correctOptions: [],
        correctAnswerValue: true,
        correctAnswerSentence: ''
      },
      showVariantModal: false,
      selectedQuestionIndex: -1,
      activeVariantIndices: {},
      variantForm: {
        questionType: '',
        text: '',
        options: [],
        correctOptions: [],
        correctAnswerValue: true,
        correctAnswerSentence: ''
      },
      showDeleteVariantConfirm: false,
      selectedVariantIndex: -1
    };
  },
  created() {
    this.fetchExercise();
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
          correctAnswerSentence: ''
        }
      } else if (this.newQuestion.questionType === 'TRUE_FALSE') {
        this.newQuestion = {
          questionType: 'TRUE_FALSE',
          text: this.newQuestion.text,
          options: [],
          correctOptions: [],
          correctAnswerValue: true,
          correctAnswerSentence: ''
        }
      } else if (this.newQuestion.questionType === 'SHORT_ANSWER') {
        this.newQuestion = {
          questionType: 'SHORT_ANSWER',
          text: this.newQuestion.text,
          options: [],
          correctOptions: [],
          correctAnswerValue: true,
          correctAnswerSentence: ''
        }
      }
    }
  },
  methods: {
    async fetchExercise() {
      const exerciseId = this.$route.params.id;
      this.exercise = await useExerciseStore().fetchExercise(exerciseId);
      this.newTitle = this.exercise.title;
      this.newDescription = this.exercise.description;
    },
    removeQuestion(index) {
      useExerciseStore().removeQuestion(index, this.exercise);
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
      useExerciseStore().swapQuestions(firstIndex, secondIndex, this.exercise);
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
    getSelectedVariantQuestion(question, index) {
      const selectedIndex = this.activeVariantIndices[index] || 0;
      if (question.variants && question.variants.length > selectedIndex) {
        return {
          ...question,
          variants: [question.variants[selectedIndex]]
        };
      }
      return question;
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
    addQuestion() {
      const questionPayload = {
        questionType: this.newQuestion.questionType,
        text: this.newQuestion.text,
      };

      if (this.newQuestion.questionType === 'MULTIPLE_CHOICE') {
        questionPayload.options = this.newQuestion.options;
        questionPayload.correctOptions = this.newQuestion.correctOptions;
      } else if (this.newQuestion.questionType === 'TRUE_FALSE') {
        questionPayload.correctAnswerValue = this.newQuestion.correctAnswerValue;
      } else if (this.newQuestion.questionType === 'SHORT_ANSWER') {
        questionPayload.requiredKeywords = this.newQuestion.correctAnswerSentence;
      }

      useExerciseStore().addQuestion(questionPayload, this.exercise);

      // Reset newQuestion form
      this.newQuestion = {
        questionType: 'MULTIPLE_CHOICE',
        text: '',
        options: [],
        correctOptions: [],
        correctAnswerValue: true,
        correctAnswerSentence: ''
      };
    },
    saveTitle() {
      useExerciseStore().updateExerciseTitle(this.newTitle, this.exercise);
    },
    saveDescription() {
      useExerciseStore().updateExerciseDescription(this.newDescription, this.exercise);
    },
    revertTitle() {
      this.newTitle = this.exercise.title;
    },
    revertDescription() {
      this.newDescription = this.exercise.description;
    },
    exit() {
      window.location.href = "http://localhost:3000/teacher/exercises";
    },
    selectVariant(questionIndex, variantIndex) {
      console.log(`Selecting variant ${variantIndex} for question ${questionIndex}`);
      this.activeVariantIndices = {
        ...this.activeVariantIndices,
        [questionIndex]: variantIndex
      };
    },
    openAddVariantModal(questionIndex) {
      this.selectedQuestionIndex = questionIndex;
      const question = this.exercise.questions[questionIndex];
      
      this.variantForm = {
        questionType: question.questionType,
        text: '',
        options: question.questionType === 'MULTIPLE_CHOICE' ? [] : undefined,
        correctOptions: question.questionType === 'MULTIPLE_CHOICE' ? [] : undefined,
        correctAnswerValue: question.questionType === 'TRUE_FALSE' ? true : undefined,
        correctAnswerSentence: question.questionType === 'SHORT_ANSWER' ? '' : undefined
      };
      
      this.showVariantModal = true;
    },
    closeVariantModal() {
      this.showVariantModal = false;
      this.selectedQuestionIndex = -1;
    },
    addVariantOption() {
      this.variantForm.options.push('');
    },
    removeVariantOption(index) {
      this.variantForm.options.splice(index, 1);
      this.variantForm.correctOptions = this.variantForm.correctOptions
          .filter(i => i !== index)
          .map(i => (i > index ? i - 1 : i));
    },
    async submitVariantForm() {
      const questionIndex = this.selectedQuestionIndex;
      const variantPayload = {
        questionType: this.variantForm.questionType,
        text: this.variantForm.text,
      };
      
      if (this.variantForm.questionType === 'MULTIPLE_CHOICE') {
        variantPayload.options = this.variantForm.options;
        variantPayload.correctOptions = this.variantForm.correctOptions;
      } else if (this.variantForm.questionType === 'TRUE_FALSE') {
        variantPayload.correctAnswerValue = this.variantForm.correctAnswerValue;
      } else if (this.variantForm.questionType === 'SHORT_ANSWER') {
        variantPayload.requiredKeywords = this.variantForm.correctAnswerSentence;
      }
      
      try {
        await useExerciseStore().addVariant(variantPayload, questionIndex, this.exercise);
        this.closeVariantModal();
      } catch (error) {
        console.error('Failed to add variant:', error);
        alert('Failed to add variant: ' + error.message);
      }
    },
    confirmDeleteVariant(questionIndex, variantIndex) {
      this.selectedQuestionIndex = questionIndex;
      this.selectedVariantIndex = variantIndex;
      this.showDeleteVariantConfirm = true;
    },
    closeDeleteVariantConfirm() {
      this.showDeleteVariantConfirm = false;
      this.selectedQuestionIndex = -1;
      this.selectedVariantIndex = -1;
    },
    async deleteVariant() {
      try {
        await useExerciseStore().deleteVariant(
          this.selectedQuestionIndex,
          this.selectedVariantIndex,
          this.exercise
        );
        this.closeDeleteVariantConfirm();
      } catch (error) {
        console.error('Failed to delete variant:', error);
        alert('Failed to delete variant: ' + error.message);
      }
    }
  }
};
</script>

<style scoped>
.exercise-edit-container {
  max-width: 800px;
  margin: 0 auto;
  overflow-y: auto;
  padding: 20px 20px 10vh;
}

.question-item {
  margin-bottom: 20px; /* Reduced margin */
  padding: 10px 20px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #f9f9f9;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.question-actions {
  display: flex;
  gap: 10px;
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
  margin-bottom: 5px;
}

.option-item {
  min-width: 300px;
  width: 50%;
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

.exercise-details {
  margin-bottom: 20px;
}

.exercise-details label {
  display: block;
  margin-top: 10px;
}

.exercise-details input,
.exercise-details textarea {
  width: 100%;
  padding: 8px;
  margin-top: 5px;
  box-sizing: border-box;
}

.exercise-details button {
  margin-top: 10px;
}

.input-group {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.input-group input,
.input-group textarea {
  flex: 1;
}

.revert-button {
  padding: 8px;
  background-color: #f5f5f5;
  border: 1px solid #ccc;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
}

.revert-button:hover {
  background-color: #e5e5e5;
}

.add-button {
  background-color: #4caf50;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 5px 10px;
  cursor: pointer;
  font-size: 0.9rem;
}

.add-button:hover {
  background-color: #45a049;
}

.remove-option-button {
  background-color: #f44336;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 5px 10px;
  cursor: pointer;
  font-size: 0.9rem;
}

.remove-option-button:hover {
  background-color: #d32f2f;
}

.exit-button {
  padding: 8px 16px;
  background-color: #f5f5f5;
  border: 1px solid #ccc;
  border-radius: 4px;
  cursor: pointer;
}

.exit-button:hover {
  background-color: #e5e5e5;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h1 {
  margin: 0;
}

.custom-checkbox {
  position: relative;
  height: 20px;
  width: 20px;
  margin-right: 10px;
}

.custom-checkbox input {
  position: absolute;
  opacity: 0;
  cursor: pointer;
  height: 20px;
  width: 20px;
  z-index: 2;
}

.checkmark {
  position: absolute;
  top: 0;
  left: 0;
  height: 20px;
  width: 20px;
  background-color: #eee;
  border-radius: 4px;
  z-index: 1;
}

.custom-checkbox:hover input ~ .checkmark {
  background-color: #ccc;
}

.custom-checkbox input:checked ~ .checkmark {
  background-color: #2196F3;
}

.checkmark:after {
  content: "";
  position: absolute;
  display: none;
}

.custom-checkbox input:checked ~ .checkmark:after {
  display: block;
}

.custom-checkbox .checkmark:after {
  left: 7px;
  top: 3px;
  width: 5px;
  height: 10px;
  border: solid white;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background-color: white;
  border-radius: 6px;
  width: 500px;
  max-width: 90%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.2rem;
}

.modal-body {
  padding: 20px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  padding: 15px 20px;
  border-top: 1px solid #eee;
  gap: 10px;
}

.modal-content.confirm-dialog {
  width: 400px;
}

.close-button {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #666;
}

.submit-button {
  padding: 8px 16px;
  background-color: #4a90e2;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.submit-button:hover {
  background-color: #3a7bc8;
}

.cancel-button {
  padding: 8px 16px;
  background-color: #f5f5f5;
  color: #333;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
}

.cancel-button:hover {
  background-color: #e5e5e5;
}

.delete-button {
  padding: 8px 16px;
  background-color: #f44336;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.delete-button:hover {
  background-color: #d32f2f;
}
</style>
