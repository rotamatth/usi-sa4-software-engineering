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
                            <button
                                class="action-button refresh-button"
                                @click="refreshData"
                                title="Refresh Data"
                            >
                                <i class="pi pi-refresh"></i>
                            </button>
                            <button
                                class="action-button add-button"
                                @click="openAddMaterialModal"
                            >
                                <i class="pi pi-plus"></i> Add Material
                            </button>
                        </div>
                    </div>

                    <div v-if="loadingTopics" class="loading-container">
                        <div class="loading-spinner"></div>
                        <p>Loading topics...</p>
                    </div>

                    <div
                        v-else-if="materialsStore.hasError"
                        class="error-container"
                    >
                        <i class="pi pi-exclamation-triangle"></i>
                        <p>{{ materialsStore.errorMessage }}</p>
                        <button class="retry-button" @click="retryFetch">
                            Retry
                        </button>
                    </div>

                    <div v-else class="sections-container">
                        <section
                            v-for="topic in topicsStore.topics"
                            :key="topic.id"
                            class="material-section"
                        >
                            <h2 class="section-title">{{ topic.name }}</h2>
                            <div
                                class="material-cards-container"
                                v-if="getMaterialsByTopic(topic.id).length > 0"
                            >
                                <div
                                    class="material-card"
                                    v-for="material in getMaterialsByTopic(
                                        topic.id
                                    )"
                                    :key="material.id"
                                >
                                    <div class="card-header">
                                        <i
                                            :class="
                                                getResourceIcon(
                                                    material.contentType
                                                )
                                            "
                                        ></i>
                                        <h3 class="material-title">
                                            {{ material.title }}
                                        </h3>
                                    </div>
                                    <div class="material-description">
                                        {{
                                            material.description ||
                                            "No description"
                                        }}
                                    </div>
                                    <div class="card-actions">
                                        <button
                                            class="action-icon view-button"
                                            @click="viewMaterial(material)"
                                            title="View"
                                        >
                                            <i class="pi pi-eye"></i>
                                        </button>
                                        <button
                                            class="action-icon edit-button"
                                            @click="openEditMaterialModal(material)"
                                            title="Edit"
                                        >
                                            <i class="pi pi-pencil"></i>
                                        </button>
                                        <button
                                            class="action-icon delete-button"
                                            @click="confirmDelete(material, topic.id)"
                                            title="Delete"
                                        >
                                            <i class="pi pi-trash"></i>
                                        </button>
                                        <button
                                            v-if="material.contentType === 'md'"
                                            class="action-icon ai-history-button"
                                            @click="viewAIHistory(material)"
                                            title="View AI History"
                                        >
                                            <i class="pi pi-history"></i>
                                        </button>
                                    </div>
                                </div>
                            </div>
                            <div
                                v-else
                                class="empty-message"
                            >
                                No materials in this topic yet.
                            </div>
                        </section>
                    </div>

                </div>
            </div>
        </main>

        <!-- Add/Edit Material Modal -->
        <MaterialModal
            :show="showMaterialModal"
            :isEditing="isEditingMaterial"
            :material="currentMaterial"
            :isMaterialPage="true"
            :topics="topicsStore.topics"
            :isLoading="materialsStore.isLoading"
            @close="closeMaterialModal"
            @submit="submitMaterial"
        />

        <!-- Delete Confirmation Modal -->
        <div v-if="showDeleteModal" class="modal-overlay">
            <div class="modal-content">
                <div class="modal-header">
                    <h2>Confirm Delete</h2>
                    <button class="close-button" @click="closeDeleteModal">
                        <i class="pi pi-times"></i>
                    </button>
                </div>
                <div class="modal-body">
                    <div class="delete-warning">
                        <i class="pi pi-exclamation-triangle warning-icon"></i>
                        <p class="delete-message">
                            Are you sure you want to delete this material?
                            <span class="delete-emphasis">
                                This action cannot be undone!
                            </span>
                        </p>
                    </div>
                    <div
                        class="form-group material-info"
                        v-if="materialToDelete"
                    >
                        <label>Title</label>
                        <div class="info-value">
                            {{ materialToDelete.title }}
                        </div>
                    </div>
                    <div
                        class="form-group material-info"
                        v-if="materialToDelete"
                    >
                        <label>Description</label>
                        <div class="info-value">
                            {{
                                materialToDelete.description || "No description"
                            }}
                        </div>
                    </div>
                    <div class="form-actions">
                        <button class="cancel-button" @click="closeDeleteModal">
                            Cancel
                        </button>
                        <button
                            class="submit-button delete-confirm-button"
                            @click="deleteExistingMaterial"
                        >
                            Delete
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- Success Toast -->
        <div v-if="showSuccessToast" class="toast-notification success-toast">
            <div class="toast-icon">
                <i class="pi pi-check-circle"></i>
            </div>
            <div class="toast-content">
                <div class="toast-title">Success!</div>
                <div class="toast-message">{{ successMessage }}</div>
            </div>
            <button class="toast-close" @click="closeSuccessToast">
                <i class="pi pi-times"></i>
            </button>
        </div>

        <!-- Error Toast -->
        <div v-if="showErrorToast" class="toast-notification error-toast">
            <div class="toast-icon">
                <i class="pi pi-exclamation-circle"></i>
            </div>
            <div class="toast-content">
                <div class="toast-title">Error!</div>
                <div class="toast-message">{{ errorMessage }}</div>
            </div>
            <button class="toast-close" @click="closeErrorToast">
                <i class="pi pi-times"></i>
            </button>
        </div>

        <!-- Warning Toast -->
        <div v-if="showWarningToast" class="toast-notification warning-toast">
            <div class="toast-icon">
                <i class="pi pi-exclamation-triangle"></i>
            </div>
            <div class="toast-content">
                <div class="toast-title">Warning!</div>
                <div class="toast-message">{{ warningMessage }}</div>
            </div>
            <button class="toast-close" @click="closeWarningToast">
                <i class="pi pi-times"></i>
            </button>
        </div>
    </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from "vue";
import { useRouter } from "vue-router";
import { useTeacherMaterialStore } from "../stores/teacherMaterial";
import { useTopicsStore } from "../stores/topics";
import MaterialModal from "@/components/MaterialModal.vue";

export default {
    name: "TeacherMaterialPage",
    components: {
        MaterialModal,
    },
    setup() {
        const materialsStore = useTeacherMaterialStore();
        const topicsStore = useTopicsStore();
        const router = useRouter();
        const loading = ref(false);
        const error = ref(null);

        // Toast notification states
        const showSuccessToast = ref(false);
        const showErrorToast = ref(false);
        const showWarningToast = ref(false);
        const successMessage = ref('');
        const errorMessage = ref('');
        const warningMessage = ref('');

        // State variables
        const showMaterialModal = ref(false);
        const isEditingMaterial = ref(false);
        const showDeleteModal = ref(false);
        const materialToDelete = ref(null);
        const currentMaterial = reactive({
            id: "",
            title: "",
            description: "",
            file: null,
            url: null,
            topicId: "",
        });

        // Lifecycle hooks
        onMounted(async () => {
            await loadInitialData();
            console.log("Topics:", topicsStore.topics);
            console.log("Materials:", materialsStore.materialsByTopic);
        });

        // Methods
        const loadInitialData = async () => {
            try {
                await topicsStore.fetchTopics();
                const topics = topicsStore.topics;

                if (!topics || topics.length === 0) {
                    console.log("No topics found");
                    return;
                }

                await materialsStore.fetchAllMaterialsByTopics(topics);
                
            } catch (error) {
                console.error("Failed to load initial data:", error);
            }
        };

        const getMaterialsByTopic = (topicId) => {
            return materialsStore.getMaterialsByTopicId(topicId) || [];
        };

        const getResourceIcon = (type) => {
            const icons = {
                pdf: "pi-file-pdf",
                video: "pi-video",
                document: "pi-file",
                default: "pi-file",
            };
            return `pi ${icons[type] || icons.default}`;
        };

        const openAddMaterialModal = () => {
            isEditingMaterial.value = false;
            resetMaterialForm();
            showMaterialModal.value = true;
        };

        const openEditMaterialModal = (material) => {
            isEditingMaterial.value = true;
            Object.assign(currentMaterial, material);
            showMaterialModal.value = true;
        };

        const closeMaterialModal = () => {
            console.log("Closing modal...");
            showMaterialModal.value = false;
            resetMaterialForm();
        };

        const resetMaterialForm = () => {
            Object.keys(currentMaterial).forEach((key) => {
                currentMaterial[key] = "";
            });
        };

        const submitMaterial = async (material) => {
            try {
                loading.value = true;
                error.value = null;

                if (isEditingMaterial.value) {
                    // Use the store's updateMaterial function for editing
                    await materialsStore.updateMaterial(material.id, {
                        title: material.title,
                        description: material.description,
                        content: material.content,
                        file: material.file,
                        url: material.url,
                        topicId: material.topicId,
                    });

                    // Show success notification for update
                    showSuccessNotification(`Material "${material.title}" updated successfully!`);
                } else {
                    // Use the store's addMaterial function for new materials
                    await materialsStore.addMaterial(
                        material.topicId,
                        material
                    );

                    // Show success notification for addition
                    showSuccessNotification(`Material "${material.title}" added successfully!`);
                }

                // Reload the materials after successful submission
                await loadInitialData();
                closeMaterialModal();
            } catch (err) {
                console.error("Failed to submit material:", err);
                const errorMsg = `Failed to ${isEditingMaterial.value ? 'update' : 'add'} material: ${err.message}`;
                error.value = errorMsg;
                showErrorNotification(errorMsg);
            } finally {
                loading.value = false;
            }
        };

        const confirmDelete = (material, topicId) => {
            materialToDelete.value = material;
            showDeleteModal.value = true;
        };

        const closeDeleteModal = () => {
            showDeleteModal.value = false;
            materialToDelete.value = null;
        };

        const deleteExistingMaterial = async () => {
            if (!materialToDelete.value) return;

            const materialId = materialToDelete.value.id;
            const topicId = materialToDelete.value.topicId;
            const materialTitle = materialToDelete.value.title;

            try {
                await materialsStore.deleteMaterial(topicId, materialId);

                // Show success notification
                showSuccessNotification(`Material "${materialTitle}" deleted successfully!`);

                closeDeleteModal();

                // Reload materials to reflect the deletion
                await loadInitialData();
            } catch (error) {
                console.error("Failed to delete material:", error);
                showErrorNotification(`Failed to delete material "${materialTitle}". Please try again.`);
            }
        };

        const viewMaterial = (material) => {
            router.push({
                name: "MaterialDetailView",
                params: {
                    materialId: material.id,
                    contentType: material.contentType,
                    content: material.content,
                },
            });
        };

        const retryFetch = async () => {
            await loadInitialData();
        };

        const viewAIHistory = async (material) => {
        try {
            loading.value = true;
            
            // if material has fileId, fetch material with fileId, otherwise fetch material by id
            const materialWithFileId = material.fileId 
                ? material 
                : await materialsStore.fetchMaterialById(material.id);
            
            if (!materialWithFileId.fileId) {
                alert('This material has no associated file ID');
                return;
            }
            
            router.push({
                name: 'AIHistoryView',
                params: { fileId: materialWithFileId.fileId }
            });
        } catch (error) {
            console.error('Failed to view AI history:', error);
            alert('Failed to load material details: ' + error.message);
        } finally {
            loading.value = false;
        }
        };

        // Toast notification functions
        const showSuccessNotification = (message) => {
            successMessage.value = message;
            showSuccessToast.value = true;
            setTimeout(() => {
                showSuccessToast.value = false;
                successMessage.value = '';
            }, 3000);
        };

        const showErrorNotification = (message) => {
            errorMessage.value = message;
            showErrorToast.value = true;
            setTimeout(() => {
                showErrorToast.value = false;
                errorMessage.value = '';
            }, 4000);
        };

        const showWarningNotification = (message) => {
            warningMessage.value = message;
            showWarningToast.value = true;
            setTimeout(() => {
                showWarningToast.value = false;
                warningMessage.value = '';
            }, 4000);
        };

        // Close toast functions
        const closeSuccessToast = () => {
            showSuccessToast.value = false;
            successMessage.value = '';
        };

        const closeErrorToast = () => {
            showErrorToast.value = false;
            errorMessage.value = '';
        };

        const closeWarningToast = () => {
            showWarningToast.value = false;
            warningMessage.value = '';
        };

        return {
            materialsStore,
            topicsStore,
            showMaterialModal,
            isEditingMaterial,
            showDeleteModal,
            currentMaterial,
            materialToDelete,
            getMaterialsByTopic,
            getResourceIcon,
            openAddMaterialModal,
            openEditMaterialModal,
            closeMaterialModal,
            submitMaterial,
            confirmDelete,
            closeDeleteModal,
            deleteExistingMaterial,
            retryFetch,
            viewMaterial,
            viewAIHistory,

            // Toast notification properties
            showSuccessToast,
            showErrorToast,
            showWarningToast,
            successMessage,
            errorMessage,
            warningMessage,
            closeSuccessToast,
            closeErrorToast,
            closeWarningToast
        };
    },
};
</script>

<style scoped>
.teacher-materials-page {
    display: flex;
    min-height: 100vh;
    background-color: #f8f9fa;
    background-image: linear-gradient(to bottom right, #f8f9fa, #e9ecef);
    font-family: "Helvetica Neue", Arial, sans-serif;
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
    to {
        transform: rotate(360deg);
    }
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
    margin-bottom: 30px;
}

.material-section:last-child {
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

.material-cards-container {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 30px;
    padding: 10px;
}

.material-card {
    background-color: white;
    border-radius: 12px;
    box-shadow: 0 6px 18px rgba(0, 0, 0, 0.08);
    padding: 20px;
    display: flex;
    flex-direction: column;
    transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.material-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 10px 24px rgba(0, 0, 0, 0.12);
}

.card-header {
    display: flex;
    align-items: center;
    gap: 15px;
    margin-bottom: 15px;
}

.card-header i {
    font-size: 24px;
    color: #0066cc;
    width: 40px;
    height: 40px;
    background-color: rgba(0, 102, 204, 0.1);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
}

.material-title {
    font-size: 18px;
    font-weight: 600;
    color: #2c3e50;
    margin: 0;
    flex-grow: 1;
}

.material-description {
    font-size: 15px;
    color: #6c757d;
    margin-bottom: 20px;
    flex-grow: 1;
}

.card-actions {
    display: flex;
    gap: 10px;
    justify-content: flex-end;
    margin-top: auto;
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

.view-button {
    background-color: #0066cc;
    box-shadow: 0 2px 6px rgba(0, 102, 204, 0.2);
}

.view-button:hover {
    transform: scale(1.1);
    box-shadow: 0 4px 12px rgba(0, 102, 204, 0.3);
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
    padding: 30px;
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
    padding: 0;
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
    margin: 0;
    box-sizing: border-box;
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

.delete-confirm-button {
    background-color: #dc3545;
}

.delete-confirm-button:hover {
    background-color: #c82333;
}

.info-value {
    padding: 12px;
    background-color: #f8f9fa;
    border: 1px solid #e0e0e0;
    border-radius: 8px;
    color: #2c3e50;
}

.ai-history-button {
    background-color: #9c27b0;
    box-shadow: 0 2px 6px rgba(156, 39, 176, 0.2);
}
.ai-history-button:hover {
    transform: scale(1.1);
    box-shadow: 0 4px 12px rgba(156, 39, 176, 0.3);
}

@media (max-width: 1200px) {
    .content-wrapper {
        padding: 30px;
    }

    .material-cards-container {
        grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
        gap: 25px;
    }
}

@media (max-width: 992px) {
  .content-wrapper {
    padding: 25px;
  }

  .page-title {
    font-size: 30px;
  }

  .page-title i {
    font-size: 28px;
  }

  .section-title {
    font-size: 20px;
    padding: 20px 25px;
  }

  .material-cards-container {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: 20px;
  }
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
        gap: 10px;
    }

    .page-title i {
      font-size: 24px;
    }

    .header-actions {
        width: 100%;
        justify-content: flex-start;
        flex-wrap: wrap;
        gap: 10px;
    }

    .action-button {
        width: auto;
        flex-grow: 1;
        justify-content: center;
    }

    .refresh-button {
      margin-right: 0;
    }

    .section-title {
        font-size: 20px;
        padding: 20px;
    }

    .material-cards-container {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
        gap: 30px;
        padding: 10px;
    }

    .material-card {
        background-color: white;
        border-radius: 12px;
        box-shadow: 0 6px 18px rgba(0, 0, 0, 0.08);
        padding: 20px;
        display: flex;
        flex-direction: column;
        transition: transform 0.3s ease, box-shadow 0.3s ease;
    }

    .material-card:hover {
        transform: translateY(-5px);
        box-shadow: 0 10px 24px rgba(0, 0, 0, 0.12);
    }

    .card-header {
        display: flex;
        align-items: center;
        gap: 15px;
        margin-bottom: 15px;
    }

    .card-header i {
        font-size: 24px;
        color: #0066cc;
        width: 40px;
        height: 40px;
        background-color: rgba(0, 102, 204, 0.1);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
    }

    .material-title {
        font-size: 18px;
        font-weight: 600;
        color: #2c3e50;
        margin: 0;
        flex-grow: 1;
    }

    .material-description {
        font-size: 15px;
        color: #6c757d;
        margin-bottom: 20px;
        flex-grow: 1;
    }

    .card-actions {
        display: flex;
        gap: 10px;
        justify-content: flex-end;
        margin-top: auto;
    }

    .empty-message {
        text-align: center;
        color: #6c757d;
        font-style: italic;
        padding: 30px;
    }

    .modal-content {
        width: 95%;
        max-width: none;
    }

    .modal-header,
    .modal-body {
        padding: 20px;
    }

    .form-actions {
        flex-direction: column;
        gap: 10px;
    }

    .form-actions button {
        width: 100%;
        justify-content: center;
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

     .page-title i {
      font-size: 20px;
    }

    .header-section {
       gap: 15px;
    }

    .header-actions {
      gap: 8px;
    }

    .material-cards-container {
        grid-template-columns: 1fr;
        gap: 20px;
        padding: 5px;
    }

    .material-card {
        padding: 15px;
    }

    .card-header {
        gap: 10px;
        margin-bottom: 10px;
    }

    .card-header i {
        font-size: 20px;
        width: 36px;
        height: 36px;
    }

    .material-title {
        font-size: 16px;
    }

    .material-description {
        font-size: 14px;
        margin-bottom: 15px;
    }

    .card-actions {
      gap: 8px;
    }

    .action-icon {
        width: 32px;
        height: 32px;
        font-size: 14px;
    }

    .empty-message {
        padding: 20px;
        font-size: 14px;
    }

    .modal-content {
        width: 95%;
    }

    .modal-header h2 {
        font-size: 20px;
    }

    .modal-header, .modal-body {
        padding: 15px;
    }

    .form-group input,
    .form-group textarea,
    .form-group select {
        padding: 10px;
        font-size: 14px;
    }
}

.form-select {
    width: 100%;
    padding: 12px;
    border: 1px solid #ced4da;
    border-radius: 8px;
    font-size: 16px;
    background-color: white;
    transition: border-color 0.3s, box-shadow 0.3s;
}

.form-select:focus {
    border-color: #0066cc;
    outline: none;
    box-shadow: 0 0 0 3px rgba(0, 102, 204, 0.1);
}

.form-select option {
    padding: 8px;
}

.form-select option:first-child {
    color: #6c757d;
}

.delete-warning {
    display: flex;
    align-items: center;
    margin-bottom: 20px;
    padding: 15px;
    background-color: rgba(220, 53, 69, 0.1);
    border-left: 4px solid #dc3545;
    border-radius: 8px;
}

.warning-icon {
    font-size: 24px;
    color: #dc3545;
    margin-right: 15px;
}

.delete-message {
    margin: 0;
    color: #2c3e50;
    font-size: 16px;
    line-height: 1.5;
}

.delete-emphasis {
    font-weight: 700;
    color: #dc3545;
}

/* Reading Mode Styles */
.reading-mode {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-color: #ffffff;
    z-index: 1000;
    display: flex;
    flex-direction: column;
    animation: fadeIn 0.3s ease-out;
}

.reading-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px 40px;
    background-color: #ffffff;
    border-bottom: 1px solid #e0e0e0;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-left {
    display: flex;
    align-items: center;
    gap: 20px;
}

.back-button {
    background: none;
    border: none;
    font-size: 20px;
    color: #2c3e50;
    cursor: pointer;
    padding: 8px;
    border-radius: 50%;
    transition: all 0.3s ease;
}

.back-button:hover {
    background-color: #f8f9fa;
    transform: translateX(-2px);
}

.reading-title {
    margin: 0;
    font-size: 24px;
    color: #2c3e50;
    font-weight: 600;
}

.header-right {
    display: flex;
    align-items: center;
}

.close-button {
    background: none;
    border: none;
    font-size: 20px;
    color: #6c757d;
    cursor: pointer;
    padding: 8px;
    border-radius: 50%;
    transition: all 0.3s ease;
}

.close-button:hover {
    background-color: #f8f9fa;
    color: #dc3545;
}

.reading-content {
    flex: 1;
    overflow-y: auto;
    padding: 40px 0;
    background-color: #f8f9fa;
}

.reading-content .content-wrapper {
    max-width: 800px;
    margin: 0 auto;
    padding: 0 40px;
}

.material-description {
    font-size: 18px;
    color: #6c757d;
    margin-bottom: 30px;
    line-height: 1.6;
}

.material-content {
    font-size: 16px;
    line-height: 1.8;
    color: #2c3e50;
    white-space: pre-wrap;
    word-break: break-word;
}

.content-link {
    color: #0066cc;
    text-decoration: none;
    border-bottom: 1px solid rgba(0, 102, 204, 0.2);
    transition: all 0.3s ease;
}

.content-link:hover {
    color: #0055aa;
    border-bottom-color: #0055aa;
}

@media (max-width: 768px) {
    .reading-header {
        padding: 15px 20px;
    }

    .reading-title {
        font-size: 20px;
    }

    .reading-content .content-wrapper {
        padding: 0 20px;
    }

    .material-description {
        font-size: 16px;
    }

    .material-content {
        font-size: 15px;
    }

    .content-link {
        padding: 2px 0;
    }
}

/* Toast Notifications */
.toast-notification {
    position: fixed;
    top: 20px;
    right: 20px;
    background-color: white;
    border-radius: 12px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
    border: 1px solid #e1e5e9;
    z-index: 1001;
    animation: slideInRight 0.3s ease-out;
    max-width: 400px;
    min-width: 320px;
    display: flex;
    align-items: flex-start;
    padding: 16px;
    gap: 12px;
}

.success-toast {
    border-left: 4px solid #10b981;
    animation: slideInRight 0.3s ease-out, fadeOutRight 0.3s ease-out 2.7s;
}

.error-toast {
    border-left: 4px solid #ef4444;
}

.warning-toast {
    border-left: 4px solid #f59e0b;
}

.toast-icon {
    flex-shrink: 0;
    width: 24px;
    height: 24px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    margin-top: 2px;
}

.success-toast .toast-icon {
    background-color: #dcfce7;
    color: #16a34a;
}

.error-toast .toast-icon {
    background-color: #fef2f2;
    color: #dc2626;
}

.warning-toast .toast-icon {
    background-color: #fef3c7;
    color: #d97706;
}

.toast-content {
    flex: 1;
    min-width: 0;
}

.toast-title {
    font-weight: 600;
    font-size: 14px;
    color: #111827;
    margin-bottom: 4px;
    line-height: 1.2;
}

.toast-message {
    font-size: 13px;
    color: #6b7280;
    line-height: 1.4;
    word-wrap: break-word;
}

.toast-close {
    flex-shrink: 0;
    background: none;
    border: none;
    color: #9ca3af;
    cursor: pointer;
    padding: 4px;
    border-radius: 4px;
    font-size: 12px;
    line-height: 1;
    transition: all 0.2s ease;
    margin-top: -2px;
}

.toast-close:hover {
    background-color: #f3f4f6;
    color: #6b7280;
}

@keyframes slideInRight {
    from {
        opacity: 0;
        transform: translateX(100%);
    }
    to {
        opacity: 1;
        transform: translateX(0);
    }
}

@keyframes fadeOutRight {
    from {
        opacity: 1;
        transform: translateX(0);
    }
    to {
        opacity: 0;
        transform: translateX(100%);
    }
}

/* Mobile responsiveness for toasts */
@media (max-width: 768px) {
    .toast-notification {
        top: 20px;
        left: 50%;
        right: auto;
        transform: translateX(-50%);
        max-width: 90%;
        min-width: 280px;
        width: auto;
        padding: 14px 16px;
        gap: 12px;
    }

    .toast-icon {
        width: 24px;
        height: 24px;
        font-size: 14px;
        margin-top: 1px;
    }

    .toast-title {
        font-size: 15px;
        margin-bottom: 4px;
    }

    .toast-message {
        font-size: 14px;
        line-height: 1.4;
    }

    .toast-close {
        padding: 6px;
        font-size: 12px;
        margin-top: -1px;
        min-width: 28px;
        min-height: 28px;
        display: flex;
        align-items: center;
        justify-content: center;
    }
}

@media (max-width: 480px) {
    .toast-notification {
        top: 15px;
        max-width: 95%;
        min-width: 260px;
        padding: 12px 14px;
    }

    .toast-icon {
        width: 22px;
        height: 22px;
        font-size: 13px;
    }

    .toast-title {
        font-size: 14px;
    }

    .toast-message {
        font-size: 13px;
    }

    .toast-close {
        min-width: 26px;
        min-height: 26px;
        padding: 5px;
        font-size: 11px;
    }
}
</style>
