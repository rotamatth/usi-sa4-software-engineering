<template>
  <div class="teacher-materials-page">
    <main class="main-content">
      <div class="content-wrapper">
        <div class="materials-container">
          <div class="header-section">
            <h1 class="page-title">
              <i class="pi pi-book"></i>
              Material Management
            </h1>
            <div class="header-actions">
              <button class="action-button add-button" @click="openAddMaterialModal">
                <i class="pi pi-plus"></i> Add Material
              </button>
            </div>
          </div>

          <div v-if="materialsStore.isLoading" class="loading-container">
            <div class="loading-spinner"></div>
            <p>Loading...</p>
          </div>

          <div v-else-if="materialsStore.hasError" class="error-container">
            <i class="pi pi-exclamation-triangle"></i>
            <p>{{ materialsStore.errorMessage }}</p>
            <button class="retry-button" @click="retryFetch">Retry</button>
          </div>

          <div v-else class="sections-container">
            <section class="material-section">
              <h2 class="section-title">All Materials</h2>
              <div class="material-table">
                <table>
                  <thead>
                    <tr>
                      <th>Name</th>
                      <th>Description</th>
                      <th>Type</th>
                      <th>Content</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="material in materialsStore.materials" :key="material.id">
                      <td class="material-name">
                        <i :class="getResourceIcon(material.type)"></i>
                        {{ material.title }}
                      </td>
                      <td>{{ material.description }}</td>
                      <td>{{ getMaterialTypeName(material.type) }}</td>
                      <td>{{ material.content }}</td>
                      <td class="actions">
                        <button 
                          class="action-icon edit-button"
                          @click="openEditMaterial(material)"
                          title="Edit"
                        >
                          <i class="pi pi-pencil"></i>
                        </button>
                        <button 
                          class="action-icon delete-button"
                          @click="confirmDelete(material)"
                          title="Delete"
                        >
                          <i class="pi pi-trash"></i>
                        </button>
                      </td>
                    </tr>
                    <tr v-if="materialsStore.materials.length === 0">
                      <td colspan="5" class="empty-message">
                        No materials available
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

    <!-- Add Material Modal -->
    <div v-if="showAddMaterialModal" class="modal-overlay">
      <div class="modal-content">
        <div class="modal-header">
          <h2>Add New Material</h2>
          <button class="close-button" @click="closeAddMaterialModal">
            <i class="pi pi-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="submitNewMaterial">
            <div class="form-group">
              <label for="title">Title</label>
              <input 
                id="title" 
                v-model="newMaterial.title" 
                type="text" 
                required
                placeholder="Enter material title"
              >
            </div>
            <div class="form-group">
              <label for="description">Description</label>
              <textarea 
                id="description" 
                v-model="newMaterial.description" 
                rows="3"
                placeholder="Enter material description"
              ></textarea>
            </div>
            <div class="form-group">
              <label for="content">Content</label>
              <input 
                id="content" 
                v-model="newMaterial.content" 
                type="text" 
                required
                placeholder="Enter material content or URL"
              >
            </div>
            <div class="form-actions">
              <button type="button" class="cancel-button" @click="closeAddMaterialModal">Cancel</button>
              <button type="submit" class="submit-button" :disabled="materialsStore.isLoading">
                {{ materialsStore.isLoading ? 'Adding...' : 'Add' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Edit Material Modal -->
    <div v-if="showEditModal" class="modal-overlay">
      <div class="modal-content">
        <div class="modal-header">
          <h2>Edit Material</h2>
          <button class="close-button" @click="closeEditModal">
            <i class="pi pi-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="submitEditMaterial">
            <input type="hidden" v-model="editingMaterial.id">
            <div class="form-group">
              <label for="edit-title">Title</label>
              <input 
                id="edit-title" 
                v-model="editingMaterial.title" 
                type="text" 
                required
                placeholder="Enter material title"
              >
            </div>
            <div class="form-group">
              <label for="edit-description">Description</label>
              <textarea 
                id="edit-description" 
                v-model="editingMaterial.description" 
                rows="3"
                placeholder="Enter material description"
              ></textarea>
            </div>
            <div class="form-group">
              <label for="edit-content">Content</label>
              <input 
                id="edit-content" 
                v-model="editingMaterial.content" 
                type="text" 
                required
                placeholder="Enter material content or URL"
              >
            </div>
            <div class="form-actions">
              <button type="button" class="cancel-button" @click="closeEditModal">Cancel</button>
              <button type="submit" class="submit-button" :disabled="materialsStore.isLoading">
                {{ materialsStore.isLoading ? 'Saving...' : 'Save Changes' }}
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
          <p>Are you sure you want to delete "{{ materialToDelete?.title }}"? This action cannot be undone.</p>
          <div class="form-actions">
            <button class="cancel-button" @click="closeDeleteModal">Cancel</button>
            <button class="delete-button" @click="deleteMaterial" :disabled="materialsStore.isLoading">
              {{ materialsStore.isLoading ? 'Deleting...' : 'Delete' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useMaterialsStore } from '@/stores/materials'
import { useTopicsStore } from '@/stores/topics'
import { useRouter } from 'vue-router'

export default {
  name: 'TeacherMaterialPage',
  setup() {
    const materialsStore = useMaterialsStore()
    const topicsStore = useTopicsStore()
    const router = useRouter()

    // State variables
    const showAddMaterialModal = ref(false)
    const showDeleteModal = ref(false)
    const showEditModal = ref(false)
    const materialToDelete = ref(null)
    const editingMaterial = reactive({
      id: '',
      title: '',
      description: '',
      content: '',
      type: 'Document'
    })
    
    // Form data
    const newMaterial = reactive({
      title: '',
      description: '',
      content: ''
    })

    // Lifecycle hooks
    onMounted(async () => {
      await fetchData()
    })

    // Methods
    const fetchData = async () => {
      try {
        await Promise.all([
          materialsStore.fetchMaterials(),
          topicsStore.fetchTopics()
        ])
        console.log('Fetched materials:', materialsStore.materials)
      } catch (error) {
        console.error('Failed to fetch data:', error)
      }
    }

    const retryFetch = () => {
      fetchData()
    }

    const getResourceIcon = (type) => {
      const icons = {
        PDF: 'pi-file-pdf',
        Video: 'pi-video',
        Interactive: 'pi-desktop',
        Document: 'pi-file',
        default: 'pi-file'
      }
      return `pi ${icons[type] || icons.default}`
    }

    const getMaterialTypeName = (type) => {
      const types = {
        PDF: 'PDF Document',
        Video: 'Video',
        Interactive: 'Interactive Content',
        Document: 'Document',
        default: 'Unknown Type'
      }
      return types[type] || types.default
    }

    // Modal operations
    const openAddMaterialModal = () => {
      showAddMaterialModal.value = true
    }

    const closeAddMaterialModal = () => {
      showAddMaterialModal.value = false
      // Reset form
      newMaterial.title = ''
      newMaterial.description = ''
      newMaterial.content = ''
    }

    const confirmDelete = (material) => {
      materialToDelete.value = material
      showDeleteModal.value = true
    }

    const closeDeleteModal = () => {
      showDeleteModal.value = false
      materialToDelete.value = null
    }

    const openEditMaterial = (material) => {
      console.log('Opening edit modal for material:', material)
      if (!material || (!material.id && !material._id)) {
        console.error('Invalid material object:', material)
        return
      }
      editingMaterial.id = material.id || material._id
      editingMaterial.title = material.title || ''
      editingMaterial.description = material.description || ''
      editingMaterial.content = material.content || ''
      editingMaterial.type = material.type || 'Document'
      console.log('Set editing material:', editingMaterial)
      showEditModal.value = true
    }

    const closeEditModal = () => {
      showEditModal.value = false
      // Reset form
      editingMaterial.id = ''
      editingMaterial.title = ''
      editingMaterial.description = ''
      editingMaterial.content = ''
    }

    const submitEditMaterial = async () => {
      console.log('Submitting edit for material:', editingMaterial)
      if (!editingMaterial.id) {
        console.error('No material ID found for editing')
        return
      }
      try {
        await materialsStore.updateMaterial(
          editingMaterial.id,
          editingMaterial
        )
        showEditModal.value = false
        await materialsStore.fetchMaterials()
      } catch (error) {
        console.error('Error updating material:', error)
      }
    }

    // Material operations
    const deleteMaterial = async () => {
      if (!materialToDelete.value) return;
      
      try {
        await materialsStore.deleteMaterial(materialToDelete.value.id);
        closeDeleteModal();
        // Refresh materials list
        await materialsStore.fetchMaterials();
      } catch (error) {
        console.error('Failed to delete material:', error);
      }
    }

    const submitNewMaterial = async () => {
      try {
        await materialsStore.addMaterial(newMaterial)
        closeAddMaterialModal()
        // Refresh materials list
        await materialsStore.fetchMaterials()
      } catch (error) {
        console.error('Failed to add material:', error)
      }
    }

    return {
      materialsStore,
      topics: topicsStore.topics,
      showAddMaterialModal,
      showDeleteModal,
      showEditModal,
      materialToDelete,
      editingMaterial,
      newMaterial,
      getResourceIcon,
      getMaterialTypeName,
      openAddMaterialModal,
      closeAddMaterialModal,
      confirmDelete,
      closeDeleteModal,
      openEditMaterial,
      closeEditModal,
      submitEditMaterial,
      submitNewMaterial,
      deleteMaterial,
      retryFetch
    }
  }
}
</script>

<style scoped>
.teacher-materials-page {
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
  gap: 15px;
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

.add-button {
  background-color: #0066cc;
  color: white;
}

.add-button:hover {
  background-color: #0055aa;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 102, 204, 0.2);
}

.upload-button {
  background-color: #28a745;
  color: white;
}

.upload-button:hover {
  background-color: #218838;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(40, 167, 69, 0.2);
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px;
  color: #6c757d;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid rgba(0, 102, 204, 0.1);
  border-radius: 50%;
  border-top-color: #0066cc;
  animation: spin 1s ease-in-out infinite;
  margin-bottom: 15px;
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

.material-section {
  background-color: white;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.material-section:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 22px;
  padding: 24px 30px;
  margin: 0;
  color: #2c3e50;
  border-bottom: 1px solid #e0e0e0;
  background: linear-gradient(to right, #f8f9fa, white);
  font-weight: 600;
}

.material-table {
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

.material-name {
  display: flex;
  align-items: center;
  gap: 12px;
  font-weight: 500;
  color: #0066cc;
}

.material-name i {
  color: #0066cc;
  font-size: 20px;
  width: 32px;
  height: 32px;
  background-color: rgba(0, 102, 204, 0.1);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.material-name:hover i {
  background-color: #0066cc;
  color: white;
  transform: scale(1.1);
}

.actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.action-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 16px;
  color: white;
}

.edit-button {
  background-color: #ffc107;
  box-shadow: 0 2px 6px rgba(255, 193, 7, 0.2);
}

.edit-button:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(255, 193, 7, 0.3);
}

.delete-button {
  background-color: #dc3545;
  box-shadow: 0 2px 6px rgba(220, 53, 69, 0.2);
}

.delete-button:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(220, 53, 69, 0.3);
}

.empty-message {
  text-align: center;
  color: #6c757d;
  font-style: italic;
  padding: 30px !important;
}

/* 模态框样式 */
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

.file-hint {
  display: block;
  margin-top: 8px;
  color: #6c757d;
  font-size: 14px;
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

  .header-actions {
    width: 100%;
    justify-content: space-between;
  }

  .action-button {
    padding: 8px 15px;
    font-size: 14px;
  }

  .section-title {
    font-size: 20px;
    padding: 20px;
  }

  .material-table {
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

  .action-button {
    padding: 8px 12px;
    font-size: 13px;
  }

  th, td {
    padding: 12px;
    font-size: 13px;
  }

  .material-name {
    gap: 8px;
  }

  .material-name i {
    width: 28px;
    height: 28px;
    font-size: 16px;
  }

  .action-icon {
    width: 32px;
    height: 32px;
    font-size: 14px;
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
</style>