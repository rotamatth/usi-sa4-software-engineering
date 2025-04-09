<template>
  <div class="teacher-exercises-page">
    <main class="main-content">
      <div class="content-wrapper">
        <div class="exercises-container">
    <div class="header-section">
            <h1 class="page-title">
              <i class="pi pi-book"></i>
              Exercise Management
            </h1>
            <div class="header-actions">
              <button class="action-button refresh-button" @click="refreshData" title="Refresh Data">
                <i class="pi pi-refresh"></i>
              </button>
              <button class="action-button add-button" @click="openAddExerciseModal" title="Add Exercise">
                <i class="pi pi-plus"></i> Add Exercise
              </button>
              <button class="action-button add-button" @click="openAddQuestionModal" title="Add Question">
                <i class="pi pi-plus-circle"></i> Add Question
      </button>
            </div>
    </div>

          <div v-if="loadingExercises" class="loading-container">
      <div class="loading-spinner"></div>
            <p>Loading exercises...</p>
    </div>

          <div v-else-if="teacherTopicStore.hasError" class="error-container">
            <i class="pi pi-exclamation-triangle"></i>
            <p>{{ teacherTopicStore.errorMessage }}</p>
            <button class="retry-button" @click="retryFetch">Retry</button>
    </div>

          <div v-else class="sections-container">
            <section v-for="exercise in exercises" :key="exercise.id" class="exercise-section">
              <h2 class="section-title">
                {{ exercise.title }}
                <span v-if="exercise.draft" class="draft-badge">Draft</span>
                <div class="exercise-actions">
                  <button 
                    v-if="exercise.draft" 
                    class="close-draft-button"
                    @click="closeDraftMode(exercise.id)"
                    title="Close Draft Mode"
                  >
                    <i class="pi pi-lock"></i>
                  </button>
                  <button 
                    class="edit-exercise-button"
                    @click="openEditExercise(exercise.id)"
                    title="Edit Exercise"
                  >
                    <i class="pi pi-pencil"></i>
                  </button>
                </div>
              </h2>
              <div class="exercise-table">
        <table>
          <thead>
            <tr>
                      <th>Question</th>
                      <th>Type</th>
                      <th>Stats</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
                    <tr v-for="(question, index) in exercise.questions" :key="index">
                      <td class="question-content">
                        {{ question.text }}
              </td>
                      <td>{{ formatQuestionType(question) }}</td>
                      <td>
                        <div v-if="getExerciseStats(exercise.id)">
                          <span class="stat-item">
                            <i class="pi pi-check"></i>
                            {{ getExerciseStats(exercise.id).completed || 0 }}
                </span>
                          <span class="stat-item">
                            <i class="pi pi-times"></i>
                            {{ getExerciseStats(exercise.id).failed || 0 }}
                          </span>
                        </div>
                        <div v-else class="no-stats">
                          No stats available
                        </div>
              </td>
                      <td class="actions">
                <button 
                          class="action-icon move-up-button"
                          @click="swapQuestions(exercise.id, index, index - 1)"
                          :disabled="index === 0 || !exercise.draft"
                          title="Move Up"
                        >
                          <i class="pi pi-arrow-up"></i>
                </button>
                <button 
                          class="action-icon move-down-button"
                          @click="swapQuestions(exercise.id, index, index + 1)"
                          :disabled="index === exercise.questions.length - 1 || !exercise.draft"
                          title="Move Down"
                        >
                          <i class="pi pi-arrow-down"></i>
                </button>
                <button 
                          class="action-icon edit-button"
                          @click="openEditQuestion(question, exercise.id)"
                          :disabled="!exercise.draft"
                          title="Edit"
                        >
                          <i class="pi pi-pencil"></i>
                        </button>
                        <button 
                          class="action-icon delete-button"
                          @click="confirmDelete(question, exercise.id)"
                          :disabled="!exercise.draft"
                          title="Delete"
                        >
                          <i class="pi pi-trash"></i>
                </button>
              </td>
            </tr>
                    <tr v-if="!exercise.questions || exercise.questions.length === 0">
                      <td colspan="4" class="empty-message">
                        No questions in this exercise
                      </td>
                    </tr>
          </tbody>
        </table>
      </div>
            </section>
    </div>
        </div>
      </div>
    </main>

    <!-- Add Question Modal -->
    <div v-if="showAddQuestionModal" class="modal-overlay">
      <div class="modal-content">
        <div class="modal-header">
          <h2>Add New Question</h2>
          <button class="close-button" @click="closeAddQuestionModal">
            <i class="pi pi-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="submitNewQuestion">
            <div class="form-group">
              <label for="questionType">Question Type</label>
              <select 
                id="questionType" 
                v-model="newQuestion.type"
                required
                class="form-select"
              >
                <option value="" disabled>Select question type</option>
                <option value="trueFalse">True/False</option>
                <option value="shortAnswer">Short Answer</option>
                <option value="multipleChoice">Multiple Choice</option>
              </select>
            </div>
            <div class="form-group">
              <label for="questionText">Question Text</label>
              <textarea 
                id="questionText" 
                v-model="newQuestion.text" 
                rows="3"
                required
                placeholder="Enter question text"
              ></textarea>
            </div>
            <!-- Additional fields based on question type -->
            <div v-if="newQuestion.type === 'trueFalse'" class="form-group">
              <label>Correct Answer</label>
              <div class="radio-group">
                <label>
                  <input type="radio" v-model="newQuestion.correctAnswer" value="true">
                  True
                </label>
                <label>
                  <input type="radio" v-model="newQuestion.correctAnswer" value="false">
                  False
                </label>
              </div>
            </div>
            <div v-if="newQuestion.type === 'multipleChoice'" class="form-group">
              <label>Options</label>
              <div v-for="(option, index) in newQuestion.options" :key="index" class="option-input">
                <input 
                  type="text" 
                  v-model="newQuestion.options[index]"
                  :placeholder="'Option ' + (index + 1)"
                  required
                >
                <button 
                  type="button" 
                  class="remove-option-button"
                  @click="removeOption(index)"
                  v-if="newQuestion.options.length > 2"
                >
                  <i class="pi pi-times"></i>
                </button>
              </div>
              <button 
                type="button" 
                class="add-option-button"
                @click="addOption"
                v-if="newQuestion.options.length < 6"
              >
                Add Option
              </button>
              <div class="form-group">
                <label>Correct Option</label>
                <select v-model="newQuestion.correctOption" required>
                  <option v-for="(option, index) in newQuestion.options" 
                          :key="index" 
                          :value="index">
                    Option {{ index + 1 }}
                  </option>
                </select>
              </div>
            </div>
            <div class="form-actions">
              <button type="button" class="cancel-button" @click="closeAddQuestionModal">Cancel</button>
              <button 
                type="submit" 
                class="submit-button" 
                :disabled="!newQuestion.type || teacherTopicStore.isLoading"
              >
                {{ teacherTopicStore.isLoading ? 'Adding...' : 'Add' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Edit Question Modal -->
    <div v-if="showEditModal" class="modal-overlay">
      <div class="modal-content">
        <div class="modal-header">
          <h2>Edit Question</h2>
          <button class="close-button" @click="closeEditModal">
            <i class="pi pi-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="submitEditQuestion">
            <div class="form-group">
              <label for="edit-questionText">Question Text</label>
              <textarea 
                id="edit-questionText" 
                v-model="editingQuestion.text" 
                rows="3"
                required
                placeholder="Enter question text"
              ></textarea>
            </div>
            <!-- Additional fields based on question type -->
            <div v-if="editingQuestion.type === 'trueFalse'" class="form-group">
              <label>Correct Answer</label>
              <div class="radio-group">
                <label>
                  <input type="radio" v-model="editingQuestion.correctAnswer" value="true">
                  True
                </label>
                <label>
                  <input type="radio" v-model="editingQuestion.correctAnswer" value="false">
                  False
                </label>
              </div>
            </div>
            <div v-if="editingQuestion.type === 'multipleChoice'" class="form-group">
              <label>Options</label>
              <div v-for="(option, index) in editingQuestion.options" :key="index" class="option-input">
                <input 
                  type="text" 
                  v-model="editingQuestion.options[index]"
                  :placeholder="'Option ' + (index + 1)"
                  required
                >
                <button 
                  type="button" 
                  class="remove-option-button"
                  @click="removeOption(index)"
                  v-if="editingQuestion.options.length > 2"
                >
                  <i class="pi pi-times"></i>
                </button>
              </div>
              <button 
                type="button" 
                class="add-option-button"
                @click="addOption"
                v-if="editingQuestion.options.length < 6"
              >
                Add Option
              </button>
              <div class="form-group">
                <label>Correct Option</label>
                <select v-model="editingQuestion.correctOption" required>
                  <option v-for="(option, index) in editingQuestion.options" 
                          :key="index" 
                          :value="index">
                    Option {{ index + 1 }}
                  </option>
                </select>
              </div>
            </div>
            <div class="form-actions">
              <button type="button" class="cancel-button" @click="closeEditModal">Cancel</button>
              <button type="submit" class="submit-button" :disabled="teacherTopicStore.isLoading">
                {{ teacherTopicStore.isLoading ? 'Saving...' : 'Save Changes' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Delete Confirmation Modal -->
    <div v-if="showDeleteModal" class="modal-overlay">
      <div class="modal-content delete-modal">
        <div class="modal-header">
          <h2>Confirm Delete</h2>
          <button class="close-button" @click="closeDeleteModal">
            <i class="pi pi-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <p>Are you sure you want to delete this question? This action cannot be undone.</p>
          <div class="form-actions">
            <button class="cancel-button" @click="closeDeleteModal">Cancel</button>
            <button class="delete-button" @click="deleteQuestion" :disabled="teacherTopicStore.isLoading">
              {{ teacherTopicStore.isLoading ? 'Deleting...' : 'Delete' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Add Exercise Modal -->
    <div v-if="showAddExerciseModal" class="modal-overlay">
      <div class="modal-content">
        <div class="modal-header">
          <h2>Create New Exercise</h2>
          <button class="close-button" @click="closeAddExerciseModal">
            <i class="pi pi-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="submitNewExercise">
            <div class="form-group">
              <label for="exerciseTitle">Exercise Title</label>
              <input 
                type="text" 
                id="exerciseTitle" 
                v-model="newExercise.title" 
                required
                placeholder="Enter exercise title"
              />
            </div>
            <div class="form-group">
              <label for="exerciseDescription">Description (Optional)</label>
              <textarea 
                id="exerciseDescription" 
                v-model="newExercise.description" 
                rows="3"
                placeholder="Enter description"
              ></textarea>
            </div>
            <div class="form-group">
              <label for="topicSelect">Topic</label>
              <select 
                id="topicSelect" 
                v-model="newExercise.topicId"
                required
                class="form-select"
              >
                <option value="" disabled>Select a topic</option>
                <option v-for="topic in topics" :key="topic.id" :value="topic.id">
                  {{ topic.name }}
                </option>
              </select>
            </div>
            <div class="form-actions">
              <button type="button" class="cancel-button" @click="closeAddExerciseModal">Cancel</button>
              <button 
                type="submit" 
                class="submit-button" 
                :disabled="!newExercise.title || !newExercise.topicId"
              >
                Create Exercise
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { useTeacherTopicStore } from '@/stores/TeacherTopic'
import { useRouter } from 'vue-router'
import { useTopicsStore } from '@/stores/topics'

export default {
  name: 'TeacherExercisePageView',
  setup() {
    const teacherTopicStore = useTeacherTopicStore()
    const topicsStore = useTopicsStore()
    const router = useRouter()

    // State variables
    const showAddQuestionModal = ref(false)
    const showAddExerciseModal = ref(false)
    const showDeleteModal = ref(false)
    const showEditModal = ref(false)
    const questionToDelete = ref(null)
    const editingQuestion = reactive({
      id: '',
      text: '',
      type: '',
      correctAnswer: '',
      options: [],
      correctOption: 0
    })
    
    // Form data
    const newQuestion = reactive({
      text: '',
      type: '',
      correctAnswer: '',
      options: ['', ''],
      correctOption: 0
    })

    // New exercise form data
    const newExercise = reactive({
      title: '',
      description: '',
      topicId: ''
    })

    // Loading state
    const loadingExercises = ref(false)
    const loadingTopics = ref(false)

    // Lifecycle hooks
    onMounted(async () => {
      await loadInitialData()
    })

    // Methods
    const loadInitialData = async () => {
      loadingExercises.value = true
      loadingTopics.value = true

      try {
        // Load topics first
        await topicsStore.fetchTopics()
        
        // Then load exercises
        await teacherTopicStore.fetchExercises()
      } catch (error) {
        console.error('Failed to load data:', error)
      } finally {
        loadingExercises.value = false
        loadingTopics.value = false
      }
    }

    // 获取练习统计信息
    const getExerciseStats = (exerciseId) => {
      if (!exerciseId) return { completed: 0, failed: 0 }
      return teacherTopicStore.getExerciseStats(exerciseId)
    }

    // 添加问题的方法
    const addQuestion = async (exerciseId, questionType, questionData) => {
      if (!exerciseId) {
        throw new Error('Exercise ID is undefined')
      }
      
      try {
        let response
        if (questionType === 'trueFalse') {
          response = await fetch(`http://localhost:8080/exercises/${exerciseId}/addTrueFalseQuestion`, {
          method: 'POST',
          headers: {
              'Content-Type': 'application/json',
              'Accept': 'application/json',
              'Origin': 'http://localhost:3000'
            },
            credentials: 'include',
            mode: 'cors',
            body: JSON.stringify(questionData)
          })
        } else if (questionType === 'shortAnswer') {
          response = await fetch(`http://localhost:8080/exercises/${exerciseId}/addShortAnswerQuestion`, {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json',
              'Accept': 'application/json',
              'Origin': 'http://localhost:3000'
            },
            credentials: 'include',
            mode: 'cors',
            body: JSON.stringify(questionData)
          })
        } else {
          response = await fetch(`http://localhost:8080/exercises/${exerciseId}/addMultipleChoiceQuestion`, {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json',
              'Accept': 'application/json',
              'Origin': 'http://localhost:3000'
            },
            credentials: 'include',
            mode: 'cors',
            body: JSON.stringify(questionData)
          })
        }

        if (!response.ok) {
          if (response.status === 401 || response.status === 403) {
            window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id'
            return null
          }
          throw new Error(`HTTP error! status: ${response.status}`)
        }

        const result = await response.json()
        return result
      } catch (error) {
        console.error('Failed to add question:', error)
        throw error
      }
    }

    // 删除问题的方法
    const deleteQuestion = async () => {
      if (!questionToDelete.value) {
        console.error('No question selected for deletion')
        return
      }
      
      const exerciseId = teacherTopicStore.currentExerciseId
      if (!exerciseId) {
        console.error('No exercise selected')
        return
      }
      
      // Find the index of the question in the exercise
      const exercise = teacherTopicStore.getExerciseById(exerciseId)
      if (!exercise || !exercise.questions) {
        console.error('Exercise or questions not found')
        return
      }
      
      const questionIndex = exercise.questions.findIndex(q => 
        q.text === questionToDelete.value.text && 
        q.type === questionToDelete.value.type
      )
      
      if (questionIndex === -1) {
        console.error('Question not found in exercise')
        return
      }
      
      try {
        await teacherTopicStore.deleteQuestion(exerciseId, questionIndex)
        // Refresh the exercise data
        await teacherTopicStore.fetchExercises()
        closeDeleteModal()
      } catch (error) {
        console.error('Failed to delete question:', error)
        alert(`Failed to delete question: ${error.message}`)
      }
    }

    // 关闭草稿模式的方法
    const closeDraftMode = async (exerciseId) => {
      if (!exerciseId) {
        console.error('Exercise ID is undefined')
        return
      }
      
      try {
        await teacherTopicStore.closeDraftMode(exerciseId)
        // Refresh the exercise data
        await teacherTopicStore.fetchExercises()
      } catch (error) {
        console.error('Failed to close draft mode:', error)
        alert(`Failed to close draft mode: ${error.message}`)
      }
    }

    // 交换问题顺序的方法
    const swapQuestions = async (exerciseId, firstIndex, secondIndex) => {
      if (!exerciseId) {
        console.error('Exercise ID is undefined')
        return
      }
      
      if (firstIndex < 0 || secondIndex < 0) {
        console.error('Invalid question indices')
        return
      }
      
      try {
        await teacherTopicStore.swapQuestions(exerciseId, firstIndex, secondIndex)
        // Refresh the exercise data
        await teacherTopicStore.fetchExercises()
      } catch (error) {
        console.error('Failed to swap questions:', error)
        alert(`Failed to swap questions: ${error.message}`)
      }
    }

    // 添加刷新按钮的处理函数
    const refreshData = async () => {
      teacherTopicStore.clearCache()
      await loadInitialData()
    }

    // Modal operations
    const openAddQuestionModal = () => {
      // Check if there's at least one exercise
      if (teacherTopicStore.exercises && teacherTopicStore.exercises.length > 0) {
        // Set the current exercise ID to the first exercise by default
        teacherTopicStore.setCurrentExerciseId(teacherTopicStore.exercises[0].id)
        showAddQuestionModal.value = true
      } else {
        alert('No exercises available. Please add an exercise first.')
      }
    }

    const closeAddQuestionModal = () => {
      showAddQuestionModal.value = false
      // Reset form
      newQuestion.text = ''
      newQuestion.type = ''
      newQuestion.correctAnswer = ''
      newQuestion.options = ['', '']
      newQuestion.correctOption = 0
    }

    const confirmDelete = (question, exerciseId) => {
      questionToDelete.value = question
      teacherTopicStore.setCurrentExerciseId(exerciseId)
      showDeleteModal.value = true
    }

    const closeDeleteModal = () => {
      showDeleteModal.value = false
      questionToDelete.value = null
    }

    const openEditQuestion = (question, exerciseId) => {
      teacherTopicStore.setCurrentExerciseId(exerciseId)
      
      editingQuestion.id = question.id
      editingQuestion.text = question.text
      editingQuestion.type = question.type
      
      if (question.type === 'trueFalse') {
        editingQuestion.correctAnswer = question.correctAnswer ? 'true' : 'false'
        editingQuestion.options = []
      } else if (question.type === 'shortAnswer') {
        editingQuestion.correctAnswer = Array.isArray(question.correctAnswer) && question.correctAnswer.length > 0 
          ? question.correctAnswer[0] 
          : ''
        editingQuestion.options = []
      } else if (question.type === 'multipleChoice') {
        editingQuestion.options = [...(question.options || [])]
        editingQuestion.correctOption = Array.isArray(question.correctOption) && question.correctOption.length > 0
          ? question.correctOption[0]
          : 0
      }
      
      showEditModal.value = true
    }

    const closeEditModal = () => {
      showEditModal.value = false
      // Reset form
      editingQuestion.id = ''
      editingQuestion.text = ''
      editingQuestion.type = ''
      editingQuestion.correctAnswer = ''
      editingQuestion.options = []
      editingQuestion.correctOption = 0
    }

    // Form operations
    const addOption = () => {
      newQuestion.options.push('')
    }

    const removeOption = (index) => {
      newQuestion.options.splice(index, 1)
      if (newQuestion.correctOption >= newQuestion.options.length) {
        newQuestion.correctOption = newQuestion.options.length - 1
      }
    }

    const submitNewQuestion = async () => {
      if (!teacherTopicStore.currentExerciseId) {
        alert('Please select an exercise first')
        return
      }
      
      try {
        // Format questionData based on the question type
        let questionData
        
        if (newQuestion.type === 'trueFalse') {
          questionData = {
            text: newQuestion.text,
            correctAnswerValue: newQuestion.correctAnswer === 'true'
          }
        } else if (newQuestion.type === 'shortAnswer') {
          questionData = {
            text: newQuestion.text,
            requiredKeywords: [newQuestion.correctAnswer]
          }
        } else if (newQuestion.type === 'multipleChoice') {
          // Filter out empty options
          const filteredOptions = newQuestion.options.filter(option => option.trim() !== '')
          
          if (filteredOptions.length < 2) {
            alert('Please provide at least 2 options')
            return
          }
          
          if (newQuestion.correctOption >= filteredOptions.length) {
            alert('Invalid correct option selected')
            return
          }
          
          questionData = {
            text: newQuestion.text,
            options: filteredOptions,
            correctOptions: [parseInt(newQuestion.correctOption)]
          }
        } else {
          alert('Please select a question type')
          return
        }
        
        const result = await addQuestion(teacherTopicStore.currentExerciseId, newQuestion.type, questionData)
        if (result) {
          // Refresh the exercise data
          await teacherTopicStore.fetchExercises()
          closeAddQuestionModal()
        }
      } catch (error) {
        console.error('Failed to submit new question:', error)
        alert(`Failed to add question: ${error.message}`)
      }
    }

    const submitEditQuestion = async () => {
      if (!teacherTopicStore.currentExerciseId) {
        alert('Please select an exercise first')
        return
      }
      
      try {
        // Format questionData based on the question type
        let questionData
        
        if (editingQuestion.type === 'trueFalse') {
          questionData = {
            text: editingQuestion.text,
            correctAnswerValue: editingQuestion.correctAnswer === 'true'
          }
        } else if (editingQuestion.type === 'shortAnswer') {
          questionData = {
            text: editingQuestion.text,
            requiredKeywords: [editingQuestion.correctAnswer]
          }
        } else if (editingQuestion.type === 'multipleChoice') {
          // Filter out empty options
          const filteredOptions = editingQuestion.options.filter(option => option.trim() !== '')
          
          if (filteredOptions.length < 2) {
            alert('Please provide at least 2 options')
            return
          }
          
          if (editingQuestion.correctOption >= filteredOptions.length) {
            alert('Invalid correct option selected')
            return
          }
          
          questionData = {
            text: editingQuestion.text,
            options: filteredOptions,
            correctOptions: [parseInt(editingQuestion.correctOption)]
          }
        } else {
          alert('Invalid question type')
          return
        }
        
        const result = await addQuestion(teacherTopicStore.currentExerciseId, editingQuestion.type, questionData)
        if (result) {
          // Refresh the exercise data
          await teacherTopicStore.fetchExercises()
          closeEditModal()
        }
      } catch (error) {
        console.error('Failed to submit edited question:', error)
        alert(`Failed to update question: ${error.message}`)
      }
    }

    // Format question type for display
    const formatQuestionType = (question) => {
      if (!question || !question.type) return 'Unknown'
      
      // Check the question structure to determine its type
      if (question.type === 'trueFalse') {
        return 'True/False'
      } else if (question.type === 'shortAnswer') {
        return 'Short Answer'
      } else if (question.type === 'multipleChoice') {
        return 'Multiple Choice'
      } else {
        return question.type
      }
    }

    // Add exercise modal
    const openAddExerciseModal = () => {
      if (topics.value.length === 0) {
        alert('Please create a topic first before adding an exercise.')
        return
      }
      showAddExerciseModal.value = true
    }

    const closeAddExerciseModal = () => {
      showAddExerciseModal.value = false
      // Reset form
      newExercise.title = ''
      newExercise.description = ''
      newExercise.topicId = ''
    }

    const submitNewExercise = async () => {
      try {
        const createdExercise = await createEmptyExercise(newExercise.topicId)
        if (createdExercise) {
          // Refresh exercise list
          await teacherTopicStore.fetchExercises()
          closeAddExerciseModal()
        }
      } catch (error) {
        console.error('Failed to create new exercise:', error)
        alert(`Failed to create exercise: ${error.message}`)
      }
    }

    // Create a new empty exercise
    const createEmptyExercise = async (topicId) => {
      try {
        const response = await fetch(`http://localhost:8080/topics/${topicId}/createEmptyExercise`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            'Origin': 'http://localhost:3000'
          },
          credentials: 'include',
          mode: 'cors'
        })

        if (!response.ok) {
          if (response.status === 401 || response.status === 403) {
            window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id'
            return null
          }
          throw new Error(`HTTP error! status: ${response.status}`)
        }

        return await response.json()
      } catch (error) {
        console.error('Failed to create exercise:', error)
        throw error
      }
    }

    const openEditExercise = (exerciseId) => {
      router.push(`/teacher/exercises/edit/${exerciseId}`)
    }

    return {
      teacherTopicStore,
      exercises: computed(() => teacherTopicStore.exercises),
      exerciseStats: computed(() => teacherTopicStore.exerciseStats),
      getExerciseStats,
      showAddQuestionModal,
      showDeleteModal,
      showEditModal,
      questionToDelete,
      editingQuestion,
      newQuestion,
      openAddQuestionModal,
      closeAddQuestionModal,
      confirmDelete,
      closeDeleteModal,
      openEditQuestion,
      closeEditModal,
      submitEditQuestion,
      submitNewQuestion,
      deleteQuestion,
      retryFetch: loadInitialData,
      loadingExercises,
      refreshData,
      addQuestion,
      closeDraftMode,
      swapQuestions,
      addOption,
      removeOption,
      formatQuestionType,
      showAddExerciseModal,
      openAddExerciseModal,
      closeAddExerciseModal,
      submitNewExercise,
      newExercise,
      topics: computed(() => topicsStore.topics),
      loadingTopics,
      openEditExercise
    }
  }
}
</script>

<style scoped>
.teacher-exercises-page {
  display: flex;
  min-height: 100vh;
  background-color: #f8f9fa;
  background-image: linear-gradient(to bottom right, #f8f9fa, #e9ecef);
  font-family: 'Helvetica Neue', Arial, sans-serif;
}

.main-content {
  flex: 1;
  height: calc(100vh - 80px);
  overflow-y: auto;
  position: relative;
  padding: 20px 0;
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 40px;
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 40px;
}

.page-title {
  font-size: 36px;
  margin: 0;
  color: #2c3e50;
  font-weight: 700;
  letter-spacing: 0.5px;
  display: flex;
  align-items: center;
  gap: 15px;
}

.page-title i {
  color: #0066cc;
  font-size: 32px;
}

.header-actions {
  display: flex;
  justify-content: flex-end;
}

.action-button {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 8px;
  border: none;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 15px;
}

.refresh-button {
  background-color: #6c757d;
  color: white;
  margin-right: 10px;
}

.refresh-button:hover {
  background-color: #5a6268;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(108, 117, 125, 0.2);
}

.refresh-button i {
  font-size: 16px;
}

.add-button {
  background-color: #0066cc;
  color: white;
}

.add-button:hover {
  background-color: #0055aa;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 102, 204, 0.2);
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  min-height: 100px;
}

.loading-spinner {
  width: 30px;
  height: 30px;
  border: 3px solid rgba(0, 102, 204, 0.1);
  border-radius: 50%;
  border-top-color: #0066cc;
  animation: spin 1s ease-in-out infinite;
  margin-bottom: 10px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px;
  color: #dc3545;
  text-align: center;
}

.error-container i {
  font-size: 48px;
  margin-bottom: 15px;
}

.retry-button {
  margin-top: 15px;
  padding: 8px 20px;
  background-color: #dc3545;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.retry-button:hover {
  background-color: #c82333;
}

.sections-container {
  display: flex;
  flex-direction: column;
  gap: 40px;
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.exercise-section {
  background-color: white;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  margin-bottom: 30px;
}

.exercise-section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 22px;
  padding: 24px 30px;
  margin: 0;
  color: #2c3e50;
  border-bottom: 1px solid #e0e0e0;
  background: linear-gradient(to right, #f8f9fa, white);
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.draft-badge {
  background-color: #ffc107;
  color: #2c3e50;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 14px;
  margin-left: 10px;
}

.close-draft-button {
  background-color: #28a745;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 6px 12px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.close-draft-button:hover {
  background-color: #218838;
}

.exercise-table {
  width: 100%;
  overflow-x: auto;
  padding: 10px;
}

table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0;
}

th {
  text-align: left;
  padding: 20px;
  font-weight: 600;
  color: #2c3e50;
  background-color: #f8f9fa;
  border-bottom: 2px solid #e0e0e0;
  font-size: 15px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

td {
  padding: 20px;
  border-bottom: 1px solid #e0e0e0;
  color: #2c3e50;
  transition: background-color 0.2s ease;
}

tr:hover td {
  background-color: #f8f9fa;
}

.question-content {
  font-weight: 500;
  color: #0066cc;
}

.stat-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-right: 15px;
  font-size: 14px;
}

.stat-item i {
  font-size: 16px;
}

.stat-item:first-child i {
  color: #28a745;
}

.stat-item:last-child i {
  color: #dc3545;
}

.actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.action-icon {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  color: white;
}

.move-up-button {
  background-color: #6c757d;
}

.move-up-button:hover {
  background-color: #5a6268;
  transform: translateY(-2px);
}

.move-down-button {
  background-color: #6c757d;
}

.move-down-button:hover {
  background-color: #5a6268;
  transform: translateY(2px);
}

.edit-button {
  background-color: #ffc107;
}

.edit-button:hover {
  background-color: #e0a800;
  transform: scale(1.1);
}

.delete-button {
  background-color: #dc3545;
}

.delete-button:hover {
  background-color: #c82333;
  transform: scale(1.1);
}

.empty-message {
  text-align: center;
  color: #6c757d;
  font-style: italic;
  padding: 30px !important;
}

/* Modal styles */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.3s ease-out;
}

.modal-content {
  background-color: white;
  border-radius: 16px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from {
    transform: translateY(-20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 30px;
  border-bottom: 1px solid #e0e0e0;
}

.modal-header h2 {
  margin: 0;
  font-size: 24px;
  color: #2c3e50;
}

.close-button {
  background: none;
  border: none;
  font-size: 20px;
  color: #6c757d;
  cursor: pointer;
  transition: color 0.3s;
}

.close-button:hover {
  color: #dc3545;
}

.modal-body {
  padding: 30px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #2c3e50;
}

.form-group input,
.form-group textarea,
.form-group select {
  width: 100%;
  padding: 12px;
  border: 1px solid #ced4da;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.form-group input:focus,
.form-group textarea:focus,
.form-group select:focus {
  border-color: #0066cc;
  outline: none;
  box-shadow: 0 0 0 3px rgba(0, 102, 204, 0.1);
}

.radio-group {
  display: flex;
  gap: 20px;
  margin-top: 8px;
}

.radio-group label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.option-input {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.option-input input {
  flex: 1;
}

.remove-option-button {
  background: none;
  border: none;
  color: #dc3545;
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.remove-option-button:hover {
  background-color: rgba(220, 53, 69, 0.1);
}

.add-option-button {
  background-color: #28a745;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  margin-top: 10px;
}

.add-option-button:hover {
  background-color: #218838;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 30px;
}

.cancel-button {
  padding: 10px 20px;
  background-color: #6c757d;
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.3s;
}

.cancel-button:hover {
  background-color: #5a6268;
}

.submit-button {
  padding: 10px 20px;
  background-color: #0066cc;
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.3s;
}

.submit-button:hover {
  background-color: #0055aa;
}

.submit-button:disabled {
  background-color: #a0c4ff;
  cursor: not-allowed;
}

.delete-modal .modal-body {
  text-align: center;
}

.delete-modal p {
  margin-bottom: 30px;
  font-size: 18px;
  color: #2c3e50;
}

.delete-modal .delete-button {
  background-color: #dc3545;
  color: white;
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.3s;
}

.delete-modal .delete-button:hover {
  background-color: #c82333;
}

.delete-modal .delete-button:disabled {
  background-color: #e4606d;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .content-wrapper {
    padding: 20px;
  }

  .header-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 20px;
  }

  .page-title {
    font-size: 28px;
  }

  .section-title {
    font-size: 20px;
    padding: 20px;
  }

  .exercise-table {
    overflow-x: auto;
  }

  th, td {
    padding: 15px;
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  .content-wrapper {
    padding: 15px;
  }

  .sections-container {
    gap: 20px;
  }

  .page-title {
    font-size: 24px;
  }

  th, td {
    padding: 12px;
    font-size: 13px;
  }

  .question-content {
    gap: 8px;
  }

  .action-icon {
    width: 28px;
    height: 28px;
    font-size: 12px;
  }

  .modal-content {
    width: 95%;
  }

  .modal-header h2 {
    font-size: 20px;
  }

  .form-group input,
  .form-group textarea,
  .form-group select {
    padding: 10px;
    font-size: 14px;
  }
}

.exercise-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.edit-exercise-button {
  background-color: #ffc107;
  color: #2c3e50;
  border: none;
  border-radius: 4px;
  padding: 6px 12px;
  cursor: pointer;
  transition: background-color 0.3s;
  display: flex;
  align-items: center;
  gap: 5px;
}

.edit-exercise-button:hover {
  background-color: #e0a800;
  transform: scale(1.05);
}

.edit-exercise-button i {
  font-size: 14px;
}
</style> 