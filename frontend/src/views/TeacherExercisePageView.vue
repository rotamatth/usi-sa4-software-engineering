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
              </h2>
              <div class="exercise-table">
                <table>
                  <thead>
                    <tr>
                      <th>Number</th>
                      <th>Question</th>
                      <th>Type</th>
                      <th>Statistics</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="(question, index) in exercise.questions" :key="index">
                      <td class="question-number">
                        {{ index + 1 }}
                      </td>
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
                          No statistics available
                        </div>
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
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useTeacherTopicStore } from '@/stores/TeacherTopic'
import { useTopicsStore } from '@/stores/topics'

export default {
  name: 'TeacherExercisePageView',
  setup() {
    const teacherTopicStore = useTeacherTopicStore()
    const topicsStore = useTopicsStore()

    // Loading state
    const loadingExercises = ref(false)

    // Lifecycle hooks
    onMounted(async () => {
      await loadInitialData()
    })

    // Methods
    const loadInitialData = async () => {
      loadingExercises.value = true

      try {
        // Load topics first
        await topicsStore.fetchTopics()
        
        // Then load exercises
        await teacherTopicStore.fetchExercises()
      } catch (error) {
        console.error('Failed to load data:', error)
      } finally {
        loadingExercises.value = false
      }
    }

    // Get exercise statistics
    const getExerciseStats = (exerciseId) => {
      if (!exerciseId) return { completed: 0, failed: 0 }
      return teacherTopicStore.getExerciseStats(exerciseId)
    }

    // Refresh button handler
    const refreshData = async () => {
      teacherTopicStore.clearCache()
      await loadInitialData()
    }
    
    // Format question type display
    const formatQuestionType = (question) => {
      if (!question || !question.type) return 'Unknown'
      
      // Check question structure to determine its type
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

    return {
      teacherTopicStore,
      exercises: computed(() => teacherTopicStore.exercises),
      getExerciseStats,
      retryFetch: loadInitialData,
      loadingExercises,
      refreshData,
      formatQuestionType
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
  gap: 10px;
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
  display: flex;
  align-items: center;
  gap: 5px;
}

.close-draft-button:hover {
  background-color: #218838;
}

.preview-button {
  background-color: #17a2b8;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 6px 12px;
  cursor: pointer;
  transition: background-color 0.3s;
  display: flex;
  align-items: center;
  gap: 5px;
  margin-right: 8px;
}

.preview-button:hover {
  background-color: #138496;
}

.stats-button {
  background-color: #6f42c1;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 6px 12px;
  cursor: pointer;
  transition: background-color 0.3s;
  display: flex;
  align-items: center;
  gap: 5px;
}

.stats-button:hover {
  background-color: #5e35b1;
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

.question-number {
  font-weight: 600;
  text-align: center;
  width: 50px;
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

.modal-content.stats-modal,
.modal-content.preview-modal {
  max-width: 800px;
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

.delete-modal .delete-button,
.publish-modal .publish-button {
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

.publish-modal .publish-button {
  background-color: #28a745;
}

.publish-modal .publish-button:hover {
  background-color: #218838;
}

.delete-modal .delete-button:disabled,
.publish-modal .publish-button:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* 统计样式 */
.stats-content {
  animation: fadeIn 0.5s ease-out;
}

.stats-summary {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  flex: 1;
  background-color: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-card h3 {
  font-size: 16px;
  color: #6c757d;
  margin-top: 0;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #2c3e50;
}

.question-stats {
  margin-top: 20px;
}

.question-stats h3 {
  margin-bottom: 15px;
  color: #2c3e50;
}

.stats-table {
  width: 100%;
  border-collapse: collapse;
}

.stats-table th,
.stats-table td {
  padding: 12px 15px;
  border-bottom: 1px solid #e0e0e0;
  text-align: left;
}

.stats-table th {
  background-color: #f8f9fa;
  font-weight: 600;
  color: #2c3e50;
}

.empty-stats {
  text-align: center;
  padding: 30px;
  color: #6c757d;
  font-style: italic;
}

/* 预览样式 */
.preview-content {
  animation: fadeIn 0.5s ease-out;
}

.preview-title {
  font-size: 24px;
  color: #2c3e50;
  margin-top: 0;
  margin-bottom: 10px;
}

.preview-description {
  color: #6c757d;
  margin-bottom: 30px;
}

.preview-questions {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.preview-question {
  background-color: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.question-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.question-number {
  font-weight: 700;
  color: #2c3e50;
}

.question-type-badge {
  background-color: #0066cc;
  color: white;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.question-text {
  font-size: 18px;
  margin-bottom: 20px;
  color: #2c3e50;
}

.question-answer-area {
  margin-top: 15px;
}

.preview-answer-input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ced4da;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.preview-options {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.preview-option label {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 10px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.preview-option label:hover {
  background-color: #e9ecef;
}

.preview-actions {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

.preview-submit-button {
  background-color: #0066cc;
  color: white;
  border: none;
  padding: 12px 30px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.3s;
}

.preview-submit-button:hover {
  background-color: #0055aa;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 102, 204, 0.2);
}

.preview-result {
  margin-top: 30px;
  padding: 20px;
  background-color: #e9ecef;
  border-radius: 8px;
  animation: fadeIn 0.5s ease-out;
}

.preview-result h3 {
  margin-top: 0;
  color: #2c3e50;
  margin-bottom: 15px;
}

.result-summary {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
}

.result-summary p {
  margin: 10px 0;
  font-size: 16px;
  color: #2c3e50;
}

.empty-preview {
  text-align: center;
  padding: 30px;
  color: #6c757d;
  font-style: italic;
}

.exercise-actions {
  display: flex;
}

/* 移动设备样式适配 */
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
    flex-wrap: wrap;
  }

  .exercise-table {
    overflow-x: auto;
  }

  th, td {
    padding: 15px;
    font-size: 14px;
  }
  
  .stats-summary {
    flex-direction: column;
    gap: 15px;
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
  
  .exercise-actions {
    margin-top: 10px;
  }
}

/* 加载状态的toast提示 */
.loading-toast {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background-color: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 12px 20px;
  border-radius: 8px;
  font-size: 16px;
  z-index: 9999;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 180px;
}

.loading-toast::before {
  content: '';
  display: inline-block;
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  border-top-color: white;
  animation: spin 1s linear infinite;
  margin-right: 10px;
}

/* 箭头按钮的加载状态 */
.action-icon.loading {
  opacity: 0.7;
  pointer-events: none;
}

.action-icon.loading i {
  animation: spin 1s linear infinite;
}
</style> 