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

                    <!-- Search and Filter Bar -->
                    <div class="search-bar">
                        <input
                            v-model="searchQuery"
                            type="text"
                            placeholder="Search materials..."
                            class="search-input"
                            @keyup.enter="handleSearch"
                            @input="handleSearch"
                        />
                        <div class="filter-container">
                            <div class="custom-dropdown" :class="{ 'open': dropdownOpen }">
                                <div class="dropdown-trigger" @click="toggleDropdown">
                                    <span class="dropdown-text">
                                        {{ selectedTopic || 'All Topics' }}
                                    </span>
                                    <i class="pi pi-chevron-down dropdown-arrow"></i>
                                </div>
                                <div v-if="dropdownOpen" class="dropdown-menu">
                                    <div
                                        class="dropdown-item"
                                        @click="selectTopic('')"
                                        :class="{ 'selected': selectedTopic === '' }"
                                    >
                                        All Topics
                                    </div>
                                    <div
                                        v-for="topic in uniqueTopics"
                                        :key="topic"
                                        class="dropdown-item"
                                        @click="selectTopic(topic)"
                                        :class="{ 'selected': selectedTopic === topic }"
                                    >
                                        {{ topic }}
                                    </div>
                                </div>
                            </div>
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

                    <div v-else>
                        <!-- Desktop Table View -->
                        <div class="materials-table desktop-view">
                            <table>
                                <thead>
                                    <tr>
                                        <th>Material</th>
                                        <th>Topic</th>
                                        <th>Description</th>
                                        <th>Type</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr v-for="material in filteredMaterials" :key="material.id">
                                        <td data-label="Material">
                                            <div class="material-name">
                                                <i :class="getResourceIcon(material.contentType)"></i>
                                                {{ material.title }}
                                            </div>
                                        </td>
                                        <td data-label="Topic">{{ material.topicName }}</td>
                                        <td data-label="Description">{{ material.description || 'No description' }}</td>
                                        <td data-label="Type">
                                            <span class="type-badge">{{ material.contentType || 'document' }}</span>
                                        </td>
                                        <td data-label="Actions" class="actions-cell">
                                            <div class="action-buttons-container">
                                                <button
                                                    class="action-button view"
                                                    @click="viewMaterial(material)"
                                                    title="View"
                                                >
                                                    <i class="pi pi-eye"></i>
                                                </button>
                                                <button
                                                    class="action-button edit"
                                                    @click="openEditMaterialModal(material)"
                                                    title="Edit"
                                                >
                                                    <i class="pi pi-pencil"></i>
                                                </button>
                                                <button
                                                    class="action-button delete"
                                                    @click="confirmDelete(material)"
                                                    title="Delete"
                                                >
                                                    <i class="pi pi-trash"></i>
                                                </button>
                                                <button
                                                    v-if="material.contentType === 'md'"
                                                    class="action-button ai-history"
                                                    @click="viewAIHistory(material)"
                                                    title="View AI History"
                                                >
                                                    <i class="pi pi-history"></i>
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>

                        <!-- Mobile Card View -->
                        <div class="sections-container mobile-view">
                            <div
                                v-for="topic in groupedMaterials"
                                :key="topic.name"
                                class="material-section"
                            >
                                <div
                                    class="section-title"
                                    @click="toggleTopicExpansion(topic.name)"
                                    :class="{ 'expanded': expandedTopic === topic.name }"
                                >
                                    <div class="topic-info">
                                        <h3 class="topic-title">{{ topic.name }}</h3>
                                        <span class="material-count">{{ topic.materials.length }} material{{ topic.materials.length !== 1 ? 's' : '' }}</span>
                                    </div>
                                    <div class="topic-expand-icon">
                                        <i class="pi" :class="expandedTopic === topic.name ? 'pi-chevron-up' : 'pi-chevron-down'"></i>
                                    </div>
                                </div>
                                <div
                                    v-if="expandedTopic === topic.name"
                                    class="material-cards-container"
                                >
                                    <div
                                        v-if="topic.materials.length > 0"
                                        class="material-cards-grid"
                                    >
                                        <div
                                            class="material-card"
                                            v-for="material in topic.materials"
                                            :key="material.id"
                                        >
                                            <div class="card-header">
                                                <div class="material-main-info">
                                                    <h3 class="material-title">
                                                        {{ material.title }}
                                                    </h3>
                                                    <p class="material-topic">
                                                        {{ material.topicName }}
                                                    </p>
                                                </div>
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
                                                    @click="confirmDelete(material)"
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
                                </div>
                            </div>
                        </div>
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
import { ref, reactive, onMounted, computed, onUnmounted } from "vue";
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
        const loadingTopics = ref(false);
        const error = ref(null);

        // Search and filter states
        const searchQuery = ref('');
        const selectedTopic = ref('');
        const dropdownOpen = ref(false);
        const expandedTopic = ref('');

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

        // Computed properties
        const allMaterials = computed(() => {
            const materials = [];
            topicsStore.topics.forEach(topic => {
                const topicMaterials = getMaterialsByTopic(topic.id);
                topicMaterials.forEach(material => {
                    materials.push({
                        ...material,
                        topicName: topic.name,
                        topicId: topic.id
                    });
                });
            });
            return materials;
        });

        const uniqueTopics = computed(() => {
            return [...new Set(allMaterials.value.map(m => m.topicName))].sort();
        });

        const filteredMaterials = computed(() => {
            let result = allMaterials.value;

            if (searchQuery.value) {
                const query = searchQuery.value.toLowerCase();
                result = result.filter(material =>
                    material.title.toLowerCase().includes(query) ||
                    material.topicName.toLowerCase().includes(query) ||
                    (material.description && material.description.toLowerCase().includes(query))
                );
            }

            if (selectedTopic.value) {
                result = result.filter(material =>
                    material.topicName === selectedTopic.value
                );
            }

            return result;
        });

        const groupedMaterials = computed(() => {
            const groups = {};
            filteredMaterials.value.forEach(material => {
                if (!groups[material.topicName]) {
                    groups[material.topicName] = {
                        name: material.topicName,
                        materials: []
                    };
                }
                groups[material.topicName].materials.push(material);
            });
            return Object.values(groups).sort((a, b) => a.name.localeCompare(b.name));
        });

        // Lifecycle hooks
        onMounted(async () => {
            await loadInitialData();
            console.log("Topics:", topicsStore.topics);
            console.log("Materials:", materialsStore.materialsByTopic);
            document.addEventListener('click', closeDropdownOnClickOutside);
        });

        onUnmounted(() => {
            document.removeEventListener('click', closeDropdownOnClickOutside);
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

        const confirmDelete = (material) => {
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

        // Dropdown functions
        const toggleDropdown = () => {
            dropdownOpen.value = !dropdownOpen.value;
        };

        const selectTopic = (topic) => {
            selectedTopic.value = topic;
            dropdownOpen.value = false;
        };

        const closeDropdownOnClickOutside = (event) => {
            const dropdown = event.target.closest('.custom-dropdown');
            if (!dropdown) {
                dropdownOpen.value = false;
            }
        };

        const toggleTopicExpansion = (topicName) => {
            expandedTopic.value = expandedTopic.value === topicName ? '' : topicName;
        };

        const refreshData = async () => {
            await loadInitialData();
        };

        const handleSearch = () => {
            // The search is already reactive through the computed property
            // This method can be used for additional search logic if needed
            console.log('Search triggered:', searchQuery.value);
        };

        return {
            materialsStore,
            topicsStore,
            loading,
            loadingTopics,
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
            refreshData,
            handleSearch,

            // Search and filter properties
            searchQuery,
            selectedTopic,
            dropdownOpen,
            expandedTopic,
            uniqueTopics,
            filteredMaterials,
            groupedMaterials,
            toggleDropdown,
            selectTopic,
            toggleTopicExpansion,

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
    padding: 50px 30px;
    background-color: #f8f9fa;
    background-image: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
    min-height: 100vh;
    width: 100%;
    max-width: 100vw;
    margin: 0 auto;
    padding-left: 70px;
    padding-right: 70px;
    box-shadow: 0 0 20px rgba(0, 0, 0, 0.05);
    border-radius: 0;
    overflow-x: hidden;
    box-sizing: border-box;
}

.main-content {
    width: 100%;
}

.content-wrapper {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0;
}

.materials-container {
    width: 100%;
}

.header-section {
    margin-bottom: 40px;
    display: flex;
    justify-content: flex-end;
    align-items: center;
    padding: 0;
    max-width: 1200px;
    margin-left: auto;
    margin-right: auto;
    position: relative;
}

.page-title {
    font-size: 3.5rem;
    color: #2b2d42;
    font-weight: 700;
    margin: 0;
    position: absolute;
    left: 50%;
    transform: translateX(-50%);
    letter-spacing: 1px;
    text-align: center;
    white-space: nowrap;
    z-index: 1;
}

.page-title::after {
    content: '';
    position: absolute;
    bottom: -8px;
    left: 50%;
    transform: translateX(-50%);
    width: 80px;
    height: 4px;
    background: linear-gradient(135deg, #4361ee 0%, #3a0ca3 100%);
    border-radius: 2px;
}

.page-title i {
    color: #4361ee;
    font-size: 3.2rem;
    margin-right: 18px;
}

.header-actions {
    display: flex;
    justify-content: flex-end;
    position: relative;
    z-index: 2;
}

/* Search and Filter Bar */
.search-bar {
    display: flex;
    gap: 20px;
    margin-bottom: 30px;
    align-items: center;
}

.search-input {
    flex: 1;
    padding: 12px 16px;
    border: 2px solid #e1e5e9;
    border-radius: 8px;
    font-size: 16px;
    background: white;
    transition: all 0.3s ease;
}

.search-input:focus {
    outline: none;
    border-color: #4361ee;
    box-shadow: 0 0 0 3px rgba(67, 97, 238, 0.1);
}

.filter-container {
    min-width: 200px;
}

/* Custom Dropdown */
.custom-dropdown {
    position: relative;
    width: 100%;
}

.dropdown-trigger {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    background: white;
    border: 2px solid #e1e5e9;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
    font-size: 16px;
}

.dropdown-trigger:hover {
    border-color: #4361ee;
}

.dropdown-trigger.open {
    border-color: #4361ee;
    border-bottom-left-radius: 0;
    border-bottom-right-radius: 0;
}

.dropdown-text {
    color: #2b2d42;
    font-weight: 500;
}

.dropdown-arrow {
    color: #6c757d;
    transition: transform 0.3s ease;
    font-size: 0.8rem;
}

.custom-dropdown.open .dropdown-arrow {
    transform: rotate(180deg);
}

.dropdown-menu {
    position: absolute;
    top: 100%;
    left: 0;
    right: 0;
    background: white;
    border: 2px solid #4361ee;
    border-top: none;
    border-radius: 0 0 8px 8px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    z-index: 100;
    max-height: 200px;
    overflow-y: auto;
}

.dropdown-item {
    padding: 12px 16px;
    cursor: pointer;
    transition: background-color 0.2s ease;
    font-size: 16px;
    color: #2b2d42;
}

.dropdown-item:hover {
    background-color: #f8f9fa;
}

.dropdown-item.selected {
    background-color: #4361ee;
    color: white;
}

/* Desktop/Mobile View Toggle */
.desktop-view {
    display: block;
}

.mobile-view {
    display: none;
}

/* Table Styles */
.materials-table {
    background-color: white;
    border-radius: 12px;
    box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
    overflow: hidden;
    margin-bottom: 30px;
}

table {
    width: 100%;
    border-collapse: collapse;
}

th, td {
    padding: 16px 20px;
    text-align: left;
    border-bottom: 1px solid #f1f3f4;
}

th {
    background-color: #f8f9fa;
    font-weight: 600;
    color: #2b2d42;
    font-size: 14px;
    text-transform: uppercase;
    letter-spacing: 0.5px;
}

td {
    color: #495057;
    font-size: 15px;
}

tr:hover {
    background-color: #f8f9fa;
}

.material-name {
    display: flex;
    align-items: center;
    gap: 12px;
    font-weight: 600;
    color: #2b2d42;
}

.material-name i {
    font-size: 18px;
    color: #4361ee;
    width: 24px;
    text-align: center;
}

.type-badge {
    display: inline-block;
    padding: 4px 8px;
    background-color: #e3f2fd;
    color: #1976d2;
    border-radius: 4px;
    font-size: 12px;
    font-weight: 600;
    text-transform: uppercase;
}

.actions-cell {
    white-space: nowrap;
}

.action-buttons-container {
    display: flex;
    gap: 8px;
    align-items: center;
}

.action-button {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 8px 12px;
    border-radius: 6px;
    border: none;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s ease;
    font-size: 13px;
    color: white;
}

.action-button.view {
    background-color: #4361ee;
}

.action-button.view:hover {
    background-color: #3a0ca3;
    transform: translateY(-1px);
}

.action-button.edit {
    background-color: #16a085;
}

.action-button.edit:hover {
    background-color: #138d75;
    transform: translateY(-1px);
}

.action-button.delete {
    background-color: #e74c3c;
}

.action-button.delete:hover {
    background-color: #c0392b;
    transform: translateY(-1px);
}

.action-button.ai-history {
    background-color: #9c27b0;
}

.action-button.ai-history:hover {
    background-color: #7b1fa2;
    transform: translateY(-1px);
}

.refresh-button {
    background: linear-gradient(135deg, #6c757d 0%, #5a6268 100%);
    color: white;
    margin-right: 10px;
    padding: 12px 20px;
    border-radius: 12px;
    border: none;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s ease;
    box-shadow: 0 4px 12px rgba(108, 117, 125, 0.2);
    display: flex;
    align-items: center;
    gap: 8px;
}

.refresh-button:hover {
    background: linear-gradient(135deg, #5a6268 0%, #495057 100%);
    transform: translateY(-2px);
    box-shadow: 0 6px 16px rgba(108, 117, 125, 0.3);
}

.refresh-button i {
    font-size: 16px;
}

.add-button {
    background: linear-gradient(135deg, #4361ee 0%, #3a0ca3 100%);
    color: white;
    padding: 12px 24px;
    border-radius: 12px;
    border: none;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s ease;
    box-shadow: 0 4px 12px rgba(67, 97, 238, 0.2);
    display: flex;
    align-items: center;
    gap: 8px;
    margin-left: auto;
}

.add-button:hover {
    background: linear-gradient(135deg, #3a0ca3 0%, #2d0a87 100%);
    transform: translateY(-2px);
    box-shadow: 0 6px 16px rgba(67, 97, 238, 0.3);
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
    flex-direction: column;
    gap: 20px;
    width: 100%;
    max-width: 100%;
    overflow-x: hidden;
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

@keyframes slideDown {
    from {
        opacity: 0;
        transform: translateY(-10px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

.material-section {
    background-color: white;
    border-radius: 20px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
    overflow: hidden;
    border: 1px solid rgba(67, 97, 238, 0.1);
    width: 100%;
    max-width: 100%;
    box-sizing: border-box;
}

.section-title {
    padding: 24px 28px;
    background: linear-gradient(135deg, #4361ee 0%, #3a0ca3 100%);
    color: white;
    cursor: pointer;
    display: flex;
    justify-content: space-between;
    align-items: center;
    transition: all 0.3s ease;
    position: relative;
    margin: 0;
    font-size: 1.3rem;
    font-weight: 700;
    letter-spacing: 0.5px;
}

.section-title::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%);
    opacity: 0;
    transition: opacity 0.3s ease;
}

.section-title:hover::before {
    opacity: 1;
}

.section-title.expanded {
    background: linear-gradient(135deg, #3a0ca3 0%, #2d0a87 100%);
}

.topic-info {
    flex: 1;
}

.topic-title {
    font-size: 1.3rem;
    font-weight: 700;
    margin: 0 0 6px 0;
    color: white;
    letter-spacing: 0.5px;
}

.material-count {
    font-size: 0.95rem;
    opacity: 0.9;
    color: rgba(255, 255, 255, 0.85);
    font-weight: 500;
}

.topic-expand-icon {
    color: white;
    font-size: 1.4rem;
    transition: transform 0.3s ease;
    opacity: 0.9;
}

.section-title.expanded .topic-expand-icon {
    transform: rotate(180deg);
}

.material-cards-container {
    padding: 24px;
    background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
    animation: slideDown 0.3s ease-out;
}

.material-cards-grid {
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.material-card {
    background-color: white;
    border-radius: 16px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    overflow: hidden;
    transition: all 0.3s ease;
    margin-bottom: 16px;
    border: 1px solid #f1f3f4;
}

.material-card:last-child {
    margin-bottom: 0;
}

.material-card:hover {
    box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12);
    border-color: rgba(67, 97, 238, 0.2);
}

.card-header {
    padding: 20px 24px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    cursor: pointer;
    transition: all 0.3s ease;
    background: white;
}

.card-header:hover {
    background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
}

.material-main-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.material-title {
    font-size: 1.1rem;
    font-weight: 600;
    color: #2b2d42;
    margin: 0;
    line-height: 1.3;
}

.material-topic {
    font-size: 0.9rem;
    color: #6c757d;
    margin: 0;
}

.material-description {
    font-size: 15px;
    color: #6c757d;
    margin-bottom: 20px;
    flex-grow: 1;
    padding: 0 24px 24px 24px;
    border-top: 1px solid #f1f3f4;
    animation: slideDown 0.3s ease-out;
    background: linear-gradient(135deg, #fafbfc 0%, #ffffff 100%);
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

/* Responsive Breakpoint - Switch to mobile view */
@media (max-width: 1300px) {
    .teacher-materials-page {
        padding: 25px 16px;
        background: #f5f7fa;
        padding-left: 16px;
        padding-right: 16px;
        max-width: 100vw;
        overflow-x: hidden;
    }

    .header-section {
        flex-direction: column;
        align-items: stretch;
        gap: 25px;
        margin-bottom: 35px;
        position: static;
    }

    .page-title {
        font-size: 3.2rem;
        text-align: center;
        margin-bottom: 10px;
        position: static;
        transform: none;
        left: auto;
        order: 1;
    }

    .page-title i {
        font-size: 2.8rem;
        margin-right: 15px;
    }

    .header-actions {
        order: 2;
        justify-content: center;
    }

    .page-title::after {
        left: 50%;
        transform: translateX(-50%);
        width: 60px;
    }

    .add-button {
        margin-left: 0;
        width: 100%;
        justify-content: center;
        padding: 18px 24px;
        font-size: 1.1rem;
        min-height: 56px;
        border-radius: 14px;
        font-weight: 600;
        box-shadow: 0 4px 12px rgba(67, 97, 238, 0.3);
    }

    .search-bar {
        flex-direction: column;
        gap: 18px;
        margin-bottom: 25px;
    }

    .search-input {
        padding: 16px 20px;
        font-size: 16px;
        border-radius: 12px;
        border: 2px solid #e1e5e9;
        background: white;
    }

    .filter-container {
        min-width: auto;
        width: 100%;
    }

    /* Custom dropdown mobile styles */
    .dropdown-trigger {
        padding: 16px 20px;
        font-size: 16px;
        border-radius: 12px;
        border: 2px solid #e1e5e9;
        min-height: 52px;
    }

    .dropdown-text {
        font-size: 16px;
    }

    .dropdown-arrow {
        font-size: 0.9rem;
    }

    .dropdown-menu {
        border-radius: 0 0 12px 12px;
        max-height: 180px;
    }

    .dropdown-item {
        padding: 14px 20px;
        font-size: 16px;
    }

    /* Switch to mobile view on tablets and smaller */
    .desktop-view {
        display: none;
    }

    .mobile-view {
        display: block;
    }

    /* Mobile view spacing */
    .sections-container {
        display: flex;
        gap: 25px;
    }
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
    .teacher-materials-page {
        padding: 20px 12px;
        background: #f5f7fa;
        padding-left: 12px;
        padding-right: 12px;
        max-width: 100vw;
        overflow-x: hidden;
    }

    .header-section {
        gap: 20px;
        margin-bottom: 30px;
    }

    .page-title {
        font-size: 2.8rem;
        position: static;
        transform: none;
        left: auto;
    }

    .page-title i {
        font-size: 2.4rem;
        margin-right: 12px;
    }

    .page-title::after {
        width: 50px;
    }

    .add-button {
        padding: 20px 24px;
        font-size: 1.15rem;
        min-height: 60px;
        border-radius: 16px;
        font-weight: 700;
        box-shadow: 0 6px 16px rgba(67, 97, 238, 0.4);
    }

    .search-bar {
        gap: 20px;
        margin-bottom: 30px;
    }

    .search-input {
        padding: 18px 20px;
        font-size: 16px;
        border-radius: 14px;
        border: 2px solid #e1e5e9;
    }

    /* Custom dropdown small mobile styles */
    .dropdown-trigger {
        padding: 18px 20px;
        font-size: 16px;
        border-radius: 14px;
        border: 2px solid #e1e5e9;
        min-height: 56px;
    }

    .dropdown-text {
        font-size: 16px;
        font-weight: 500;
    }

    .dropdown-arrow {
        font-size: 1rem;
    }

    .dropdown-menu {
        border-radius: 0 0 14px 14px;
        max-height: 160px;
    }

    .dropdown-item {
        padding: 16px 20px;
        font-size: 16px;
    }

    /* Mobile view spacing */
    .sections-container {
        gap: 30px;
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
