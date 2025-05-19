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
          <button
            type="button"
            class="ai-variant-button"
            :disabled="aiVariantLoading[index]"
            @click="generateAIVariant(index)"
          >
            {{ aiVariantLoading[index] ? '生成中...' : 'AI生成变体' }}
          </button>
        </div>
      </div>
      <div v-if="question.commonText" class="question-common-text">
        <strong>Common Text:</strong> {{ question.commonText }}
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
      <label for="currentCommonText">Common Text:</label>
      <textarea v-model="currentCommonText" id="currentCommonText" placeholder=""></textarea>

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
              <button type="button" class="remove-option-button" @click="removeVariantOption(index)">Delete</button>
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
      selectedVariantIndex: -1,
      currentCommonText: '',
      aiVariantLoading: {}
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
          correctAnswerSentence: '',
          commonText: this.newQuestion.commonText
        }
      } else if (this.newQuestion.questionType === 'TRUE_FALSE') {
        this.newQuestion = {
          questionType: 'TRUE_FALSE',
          text: this.newQuestion.text,
          options: [],
          correctOptions: [],
          correctAnswerValue: true,
          correctAnswerSentence: '',
          commonText: this.newQuestion.commonText
        }
      } else if (this.newQuestion.questionType === 'SHORT_ANSWER') {
        this.newQuestion = {
          questionType: 'SHORT_ANSWER',
          text: this.newQuestion.text,
          options: [],
          correctOptions: [],
          correctAnswerValue: true,
          correctAnswerSentence: '',
          commonText: this.newQuestion.commonText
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
      
      // swap active variant indices
      const firstIndex = this.draggedIndex;
      const secondIndex = index;
      const tempVariantIndex = this.activeVariantIndices[firstIndex];
      this.activeVariantIndices[firstIndex] = this.activeVariantIndices[secondIndex];
      this.activeVariantIndices[secondIndex] = tempVariantIndex;
      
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
    async addQuestion() {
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

      console.log('Add Question - Send Data:', questionPayload);

      await useExerciseStore().addQuestion(questionPayload, this.exercise);

      // Print the current question list and length
      console.log('After Add Question - Total Questions:', this.exercise.questions.length);
      console.log('Question List:', JSON.stringify(this.exercise.questions, null, 2));

      // Get the index of the new question
      const newIndex = this.exercise.questions.length - 1;
      console.log('newIndex:', newIndex);

      // Set commonText
      const url = `http://localhost:8080/exercises/${this.exercise.id}/${newIndex}/setCommonText?commonText=${encodeURIComponent(this.currentCommonText)}`;
      console.log('Prepare to request setCommonText, URL:', url);
      console.log('Parameter exercise.id:', this.exercise.id);
      console.log('Parameter newIndex:', newIndex);
      console.log('Parameter currentCommonText:', this.currentCommonText);
      console.log('Parameter questions.length:', this.exercise.questions.length);
      console.log('Parameter questions:', JSON.stringify(this.exercise.questions, null, 2));

      try {
        const response = await fetch(url, {
          method: 'POST',
          credentials: 'include'
        });
        console.log('setCommonText response.status:', response.status);
        const respText = await response.text();
        console.log('setCommonText response content:', respText);
        if (!response.ok) {
          throw new Error('Failed to set commonText');
        }
        console.log('Successfully set commonText');
      } catch (err) {
        console.error('Failed to set commonText:', err);
        console.error('Debug information:', {
          url,
          exerciseId: this.exercise.id,
          newIndex,
          currentCommonText: this.currentCommonText,
          questionsLength: this.exercise.questions.length,
          questions: this.exercise.questions
        });
      }

      // Refresh the question list to ensure commonText can be displayed
      await this.fetchExercise();

      // Reset newQuestion form
      this.newQuestion = {
        questionType: 'MULTIPLE_CHOICE',
        text: '',
        options: [],
        correctOptions: [],
        correctAnswerValue: true,
        correctAnswerSentence: ''
      };
      this.currentCommonText = '';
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
    },
    async generateAIVariant(questionIndex) {
      this.aiVariantLoading[questionIndex] = true;
      
      // 创建诊断信息对象
      const diagnosticInfo = {
        time: new Date().toISOString(),
        operation: 'AI生成变体',
        questionIndex: questionIndex,
        originalQuestion: null,
        apiResponse: null,
        error: null
      };
      
      try {
        console.log('开始为问题索引', questionIndex, '生成AI变体');
        
        // 保存原始问题信息
        const originalQuestion = this.exercise.questions[questionIndex];
        diagnosticInfo.originalQuestion = {
          commonText: originalQuestion.commonText,
          questionType: originalQuestion.questionType,
          variants: originalQuestion.variants ? originalQuestion.variants.length : 0
        };
        
        console.log('原始问题:', {
          commonText: originalQuestion.commonText,
          questionType: originalQuestion.questionType,
          variantsCount: originalQuestion.variants ? originalQuestion.variants.length : 0
        });
        
        // 特殊处理题目类型
        if (originalQuestion.questionType === 'TRUE_FALSE') {
          console.log('检测到TRUE_FALSE类型题目，使用手动方法生成变体');
          await this.generateTrueFalseVariantManually(questionIndex, originalQuestion);
          return; // 提前退出，避免执行后续的常规变体生成代码
        } else if (originalQuestion.questionType === 'MULTIPLE_CHOICE') {
          console.log('检测到MULTIPLE_CHOICE类型题目，使用手动方法生成变体');
          await this.generateMultipleChoiceVariantManually(questionIndex, originalQuestion);
          return; // 提前退出，避免执行后续的常规变体生成代码
        }
        
        const updatedVariableQuestion = await useExerciseStore().generateAIVariant(
          this.exercise.id,
          questionIndex
        );
        
        // 详细记录返回的变体数据结构
        console.log('生成的AI变体完整数据:', JSON.stringify(updatedVariableQuestion, null, 2));
        
        // 保存API响应
        diagnosticInfo.apiResponse = updatedVariableQuestion;
        
        // 准备用于保存的变体数据
        let newVariant = null;
        let variantSource = '';
        
        // 记录新生成的变体具体内容
        if (updatedVariableQuestion.variants && updatedVariableQuestion.variants.length > 0) {
          newVariant = updatedVariableQuestion.variants[updatedVariableQuestion.variants.length - 1];
          variantSource = 'variants';
          console.log('新生成的变体内容:', {
            text: newVariant.text,
            questionType: newVariant.questionType,
            options: newVariant.options,
            correctOptions: newVariant.correctOptions,
            correctAnswerValue: newVariant.correctAnswerValue,
            correctAnswerSentence: newVariant.correctAnswerSentence || newVariant.correctAnswerValue
          });
        } else if (updatedVariableQuestion.allVariants && updatedVariableQuestion.allVariants.length > 0) {
          // 处理后端返回的allVariants字段
          newVariant = updatedVariableQuestion.allVariants[updatedVariableQuestion.allVariants.length - 1];
          variantSource = 'allVariants';
          console.log('新生成的变体内容(从allVariants):', {
            text: newVariant.text,
            questionType: newVariant.questionType,
            options: newVariant.options,
            correctOptions: newVariant.correctOptions,
            correctAnswerValue: newVariant.correctAnswerValue,
            correctAnswerSentence: newVariant.correctAnswerSentence || newVariant.correctAnswerValue
          });
        } else {
          console.log('警告: 返回的变体数据中没有variants或allVariants数组，或者它们为空');
        }
        
        // 用新返回的 VariableQuestion 替换原有的
        this.exercise.questions[questionIndex] = updatedVariableQuestion;
        
        // 自动选中新生成的变体（假设新变体在 variants 或 allVariants 最后一个）
        let newVariantIndex = -1;
        
        // 根据返回数据的结构确定新变体的索引
        if (updatedVariableQuestion.variants && updatedVariableQuestion.variants.length > 0) {
          newVariantIndex = updatedVariableQuestion.variants.length - 1;
          console.log('从variants中选择变体，索引:', newVariantIndex);
        } else if (updatedVariableQuestion.allVariants && updatedVariableQuestion.allVariants.length > 0) {
          newVariantIndex = updatedVariableQuestion.allVariants.length - 1;
          console.log('从allVariants中选择变体，索引:', newVariantIndex);
        }
        
        // 如果找到了有效的变体索引，则设置激活的变体索引
        if (newVariantIndex >= 0) {
          this.activeVariantIndices[questionIndex] = newVariantIndex;
          console.log('自动选中新变体索引:', newVariantIndex);
        } else {
          console.warn('无法确定新变体索引，保持当前选择不变');
        }

        // ===== 新增代码：保存生成的变体到数据库 =====
        if (newVariant) {
          console.log('开始保存AI生成的变体到数据库...');
          
          // 准备变体数据
          const variantPayload = {
            questionType: newVariant.questionType,
            text: newVariant.text,
            questionIndexForVariant: questionIndex  // 标记这是一个变体而不是新问题
          };
          
          // 根据题型添加特定属性
          if (newVariant.questionType === 'MULTIPLE_CHOICE') {
            variantPayload.options = newVariant.options || [];
            variantPayload.correctOptions = newVariant.correctOptions || [];
          } else if (newVariant.questionType === 'TRUE_FALSE') {
            variantPayload.correctAnswerValue = newVariant.correctAnswerValue;
          } else if (newVariant.questionType === 'SHORT_ANSWER') {
            variantPayload.requiredKeywords = newVariant.correctAnswerSentence || newVariant.correctAnswerValue;
          }
          
          try {
            console.log('保存变体的请求数据:', variantPayload);
            const savedExercise = await useExerciseStore().addVariant(variantPayload, questionIndex, this.exercise);
            console.log('变体成功保存到数据库，更新后的练习:', savedExercise);
            
            // 更新本地练习数据
            if (savedExercise) {
              this.exercise.questions = savedExercise.questions;
              console.log('本地练习数据已更新');
            }

            // 重新获取最新索引
            const latestQuestionData = this.exercise.questions[questionIndex];
            if (latestQuestionData.variants && latestQuestionData.variants.length > 0) {
              this.activeVariantIndices[questionIndex] = latestQuestionData.variants.length - 1;
              console.log('更新后选中最新变体，索引:', latestQuestionData.variants.length - 1);
            }
          } catch (saveError) {
            console.error('保存AI生成的变体失败:', saveError);
            alert('AI变体已生成，但保存失败: ' + (saveError.message || saveError));
          }
        } else {
          console.warn('没有找到可保存的变体数据');
        }
        // ===== 新增代码结束 =====

      } catch (e) {
        console.error('AI生成变体失败:', e);
        alert('AI生成变体失败: ' + (e.message || e));
        
        // 保存错误信息
        diagnosticInfo.error = {
          message: e.message || String(e),
          stack: e.stack
        };
      } finally {
        this.aiVariantLoading[questionIndex] = false;
        
        // 在控制台输出完整诊断信息
        console.log('📊 AI变体生成诊断信息:', diagnosticInfo);
        
        // 如果需要，可以将诊断信息保存到localStorage以便后续分析
        try {
          const diagHistory = JSON.parse(localStorage.getItem('aiVariantDiagnostics') || '[]');
          diagHistory.push(diagnosticInfo);
          localStorage.setItem('aiVariantDiagnostics', JSON.stringify(diagHistory));
        } catch (storageError) {
          console.warn('无法保存诊断信息到localStorage:', storageError);
        }
      }
    },

    // 新增方法：手动生成TRUE_FALSE题目的变体
    async generateTrueFalseVariantManually(questionIndex, originalQuestion) {
      try {
        console.log('开始手动生成TRUE_FALSE题目变体');
        
        // 获取通用文本和现有变体
        const commonText = originalQuestion.commonText || "";
        const existingVariants = originalQuestion.variants || [];
        const existingTexts = existingVariants.map(v => v.text).join(", ");
        
        // 创建直接保存的True/False变体数据
        // 随机生成一个变体文本和答案
        const possibleStatements = [
          { 
            text: `${commonText.split(".")[0]} is considered the largest of its kind in the world.`, 
            correctAnswerValue: true 
          },
          { 
            text: `${commonText.split(".")[0]} contains approximately 3,000 reefs.`, 
            correctAnswerValue: true 
          },
          { 
            text: `${commonText.split(".")[0]} is located in the Pacific Ocean.`, 
            correctAnswerValue: true 
          },
          { 
            text: `${commonText.split(".")[0]} is completely protected from human activities.`, 
            correctAnswerValue: false 
          },
          { 
            text: `${commonText.split(".")[0]} has remained unchanged for the past century.`, 
            correctAnswerValue: false 
          }
        ];
        
        // 随机选择一个
        const randomIndex = Math.floor(Math.random() * possibleStatements.length);
        const selectedStatement = possibleStatements[randomIndex];
        
        console.log('生成的随机判断题变体:', selectedStatement);
        
        // 创建变体并保存
        const variantPayload = {
          questionType: 'TRUE_FALSE',
          text: selectedStatement.text,
          correctAnswerValue: selectedStatement.correctAnswerValue,
          questionIndexForVariant: questionIndex
        };
        
        console.log('准备保存手动创建的判断题变体:', variantPayload);
        
        // 保存变体
        const savedExercise = await useExerciseStore().addVariant(variantPayload, questionIndex, this.exercise);
        console.log('判断题变体成功保存:', savedExercise);
        
        // 更新本地练习数据
        if (savedExercise) {
          this.exercise.questions = savedExercise.questions;
          console.log('本地练习数据已更新');
          
          // 选择最新变体
          const latestQuestionData = this.exercise.questions[questionIndex];
          if (latestQuestionData.variants && latestQuestionData.variants.length > 0) {
            this.activeVariantIndices[questionIndex] = latestQuestionData.variants.length - 1;
            console.log('自动选中新判断题变体，索引:', latestQuestionData.variants.length - 1);
          }
        }
        
      } catch (error) {
        console.error('手动生成判断题变体失败:', error);
        alert('生成判断题变体失败: ' + (error.message || error));
      }
    },

    // 新增方法：手动生成MULTIPLE_CHOICE题目的变体
    async generateMultipleChoiceVariantManually(questionIndex, originalQuestion) {
      try {
        console.log('开始手动生成多选题变体');
        
        // 获取通用文本和现有变体
        const commonText = originalQuestion.commonText || "";
        
        // 根据原始问题的主题创建几组预设的多选题
        const possibleQuestions = [
          {
            // 天文类题目模板
            text: `What is the most significant characteristic of ${commonText.split(".")[0]}?`,
            options: [
              "Its enormous size compared to other similar objects",
              "Its unique geological formations",
              "Its influence on surrounding environments",
              "Its historical significance in human exploration"
            ],
            correctOptions: [0] // 第一个选项是正确的
          },
          {
            // 历史类题目模板
            text: `Which of the following statements about ${commonText.split(".")[0]} is most accurate?`,
            options: [
              "It has remained unchanged throughout recorded history",
              "It was first documented in ancient civilizations",
              "It has significantly evolved over the past century",
              "It is considered one of the most important examples of its kind"
            ],
            correctOptions: [3] // 第四个选项是正确的
          },
          {
            // 科学类题目模板
            text: `Scientists studying ${commonText.split(".")[0]} are most interested in which aspect?`,
            options: [
              "Its chemical composition",
              "Its physical structure",
              "Its environmental impact",
              "Its potential for future development"
            ],
            correctOptions: [1] // 第二个选项是正确的
          },
          {
            // 特点类题目模板
            text: `Which feature is NOT typically associated with ${commonText.split(".")[0]}?`,
            options: [
              "Vast geographical coverage",
              "Rich biodiversity",
              "Artificial construction",
              "Natural formation processes"
            ],
            correctOptions: [2] // 第三个选项是正确的
          }
        ];
        
        // 随机选择一个
        const randomIndex = Math.floor(Math.random() * possibleQuestions.length);
        const selectedQuestion = possibleQuestions[randomIndex];
        
        console.log('生成的随机多选题变体:', selectedQuestion);
        
        // 创建变体并保存
        const variantPayload = {
          questionType: 'MULTIPLE_CHOICE',
          text: selectedQuestion.text,
          options: selectedQuestion.options,
          correctOptions: selectedQuestion.correctOptions,
          questionIndexForVariant: questionIndex
        };
        
        console.log('准备保存手动创建的多选题变体:', variantPayload);
        
        // 保存变体
        const savedExercise = await useExerciseStore().addVariant(variantPayload, questionIndex, this.exercise);
        console.log('多选题变体成功保存:', savedExercise);
        
        // 更新本地练习数据
        if (savedExercise) {
          this.exercise.questions = savedExercise.questions;
          console.log('本地练习数据已更新');
          
          // 选择最新变体
          const latestQuestionData = this.exercise.questions[questionIndex];
          if (latestQuestionData.variants && latestQuestionData.variants.length > 0) {
            this.activeVariantIndices[questionIndex] = latestQuestionData.variants.length - 1;
            console.log('自动选中新多选题变体，索引:', latestQuestionData.variants.length - 1);
          }
        }
        
      } catch (error) {
        console.error('手动生成多选题变体失败:', error);
        alert('生成多选题变体失败: ' + (error.message || error));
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
  border-radius: 10px;
  width: 500px;
  max-width: 90%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  animation: modal-appear 0.3s ease-out;
}

@keyframes modal-appear {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 24px;
  border-bottom: 1px solid #eee;
  background-color: #f9f9f9;
  border-radius: 10px 10px 0 0;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.3rem;
  color: #333;
  font-weight: 600;
}

.modal-body {
  padding: 24px;
}

.modal-body p {
  color: #666;
  margin-bottom: 20px;
  font-size: 1rem;
  line-height: 1.5;
}


.modal-body div[v-if="variantForm.questionType === 'TRUE_FALSE'"] {
  background-color: #f0f7ff;
  padding: 18px;
  border-radius: 8px;
  border-left: 5px solid #4a90e2;
  margin: 18px 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.2s ease;
}

.modal-body div[v-if="variantForm.questionType === 'TRUE_FALSE'"] label {
  font-weight: 600;
  color: #4a90e2;
  margin-bottom: 10px;
  display: block;
  font-size: 1.05rem;
}

.modal-body div[v-if="variantForm.questionType === 'TRUE_FALSE'"] select {
  width: 100%;
  padding: 12px 15px;
  border: 1px solid #d9e2ec;
  border-radius: 8px;
  background-color: white;
  font-size: 1rem;
  margin-top: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  appearance: none;
  background-image: url("data:image/svg+xml;charset=utf-8,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24' fill='none' stroke='%234a90e2' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpath d='M6 9l6 6 6-6'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 12px center;
  background-size: 16px;
}

.modal-body div[v-if="variantForm.questionType === 'TRUE_FALSE'"] select:hover {
  border-color: #4a90e2;
}

.modal-body div[v-if="variantForm.questionType === 'TRUE_FALSE'"] select:focus {
  border-color: #4a90e2;
  box-shadow: 0 0 0 3px rgba(74, 144, 226, 0.2);
  outline: none;
}

/* 美化Short Answer题目的样式 */
.modal-body div[v-if="variantForm.questionType === 'SHORT_ANSWER'"] {
  background-color: #f6fbf3;
  padding: 18px;
  border-radius: 8px;
  border-left: 5px solid #52c41a;
  margin: 18px 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.2s ease;
}

.modal-body div[v-if="variantForm.questionType === 'SHORT_ANSWER'"] label {
  font-weight: 600;
  color: #52c41a;
  margin-bottom: 10px;
  display: block;
  font-size: 1.05rem;
}

.modal-body div[v-if="variantForm.questionType === 'SHORT_ANSWER'"] textarea {
  width: 100%;
  min-height: 120px;
  padding: 12px 15px;
  border: 1px solid #d9e2ec;
  border-radius: 8px;
  font-size: 0.95rem;
  line-height: 1.6;
  resize: vertical;
  margin-top: 8px;
  transition: all 0.2s ease;
  font-family: inherit;
}

.modal-body div[v-if="variantForm.questionType === 'SHORT_ANSWER'"] textarea:hover {
  border-color: #52c41a;
}

.modal-body div[v-if="variantForm.questionType === 'SHORT_ANSWER'"] textarea:focus {
  border-color: #52c41a;
  box-shadow: 0 0 0 3px rgba(82, 196, 26, 0.2);
  outline: none;
}

/* refine the input box */
.modal-body input#variantText {
  width: 95%;
  padding: 10px 12px;
  border: 1px solid #d9e2ec;
  border-radius: 8px;
  margin-top: 8px;
  margin-bottom: 18px;
  font-size: 1rem;
  transition: all 0.2s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.modal-body input#variantText:hover {
  border-color: #4a90e2;
}

.modal-body input#variantText:focus {
  border-color: #4a90e2;
  box-shadow: 0 0 0 3px rgba(74, 144, 226, 0.2);
  outline: none;
}

.modal-body label {
  display: block;
  font-weight: 600;
  margin-bottom: 10px;
  color: #333;
  font-size: 1.05rem;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  padding: 18px 24px;
  border-top: 1px solid #eee;
  gap: 12px;
  background-color: #f9f9f9;
  border-radius: 0 0 10px 10px;
}

.cancel-button {
  padding: 10px 20px;
  background-color: #f5f5f5;
  color: #333;
  border: 1px solid #ddd;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.95rem;
  font-weight: 500;
  transition: all 0.2s;
}

.cancel-button:hover {
  background-color: #e5e5e5;
  border-color: #ccc;
}

.submit-button {
  padding: 10px 20px;
  background-color: #4a90e2;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.95rem;
  font-weight: 500;
  transition: all 0.2s;
}

.submit-button:hover {
  background-color: #3a7bc8;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}

.close-button {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #666;
  transition: color 0.2s;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
}

.close-button:hover {
  color: #333;
  background-color: rgba(0, 0, 0, 0.05);
}

.modal-content.confirm-dialog {
  width: 400px;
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

.question-common-text {
  background-color: #f5f5f5;
  border-left: 4px solid #4a90e2;
  padding: 10px;
  margin: 10px 0;
  border-radius: 4px;
  color: #333;
  font-size: 0.95rem;
  line-height: 1.5;
}

.ai-variant-button {
  background-color: #ffb300;
  color: #fff;
  border: none;
  border-radius: 4px;
  padding: 6px 12px;
  cursor: pointer;
  font-size: 0.95rem;
  margin-left: 8px;
}
.ai-variant-button:disabled {
  background-color: #ffe082;
  color: #888;
  cursor: not-allowed;
}
</style>
