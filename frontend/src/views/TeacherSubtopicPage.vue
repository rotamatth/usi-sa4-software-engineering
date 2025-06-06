<template>
    <div class="topic-page">
        <main class="main-content">
            <div class="content-wrapper">
                <div class="subtopics-container">
                    <div class="header-section">
                        <h1 class="topic-title">
                            <i class="pi pi-book"></i> {{ topicTitle }}
                        </h1>
                        <div class="header-actions">
                            <button
                                class="action-button refresh-button"
                                @click="loadResources"
                                title="Refresh"
                            >
                                <i class="pi pi-refresh"></i>
                            </button>
                            <button
                                class="action-button add-button"
                                @click="openAddMaterialModal"
                            >
                                <i class="pi pi-plus"></i> Add Material
                            </button>
                            <button
                                class="action-button add-exercise-button"
                                @click="openAddExerciseModal"
                            >
                                <i class="pi pi-plus"></i> Add Exercise
                            </button>
                            <button
                                class="action-button delete-topic-button"
                                @click="openDeleteTopicModal"
                            >
                                <i class="pi pi-trash"></i> Delete This Topic
                            </button>
                        </div>
                    </div>

                    <div v-if="loading" class="loading-message">
                        <div class="loading-spinner"></div>
                        <p>Loading...</p>
                    </div>

                    <div v-else-if="error" class="error-message">
                        <p>{{ error }}</p>
                        <button @click="loadResources" class="retry-button">
                            Retry
                        </button>
                    </div>

                    <div v-else class="subtopics-list">
                        <TeacherSubtopic
                            v-for="item in items"
                            :key="item.id"
                            :id="item.id"
                            :title="item.title"
                            :type="item.type"
                            :category="item.category"
                            :progress="item.progress"
                            :draft="item.draft"
                            :description="item.description"
                            :content="item.content"
                            :topicId="topicId"
                            :contentType="item.contentType"
                            @delete="handleDeleteItem"
                        />
                    </div>

                    <div
                        v-if="!loading && !error && items.length === 0"
                        class="no-results"
                    >
                        <i class="pi pi-search"></i>
                        <p>
                            No content in this topic yet. Please add materials
                            or exercises.
                        </p>
                    </div>
                </div>
            </div>
        </main>

        <!-- Add Material Modal -->
        <div v-if="showAddMaterialModal" class="modal-overlay">
            <MaterialModal
                :show="showAddMaterialModal"
                :isEditing="isEditingMaterial"
                :material="currentMaterial"
                :isMaterialPage="false"
                :isLoading="false"
                @close="closeAddMaterialModal"
                @submit="submitNewMaterial"
            />
        </div>

        <!-- Add Exercise Modal -->
        <div v-if="showAddExerciseModal" class="modal-overlay">
            <div class="modal-content">
                <div class="modal-header">
                    <h2>Add Exercise</h2>
                    <button class="close-button" @click="closeAddExerciseModal">
                        <i class="pi pi-times"></i>
                    </button>
                </div>
                <div class="modal-body">
                    <form
                        @submit.prevent="submitNewMaterial"
                        enctype="multipart/form-data"
                    >
                        <div class="form-group">
                            <label for="exercise-title">Exercise Title</label>
                            <input
                                id="exercise-title"
                                v-model="newMaterial.title"
                                type="text"
                                required
                                placeholder="Enter exercise title"
                            />
                        </div>

                        <div class="form-group">
                            <label for="exercise-description"
                                >Exercise Description</label
                            >
                            <textarea
                                id="exercise-description"
                                v-model="newMaterial.description"
                                rows="3"
                                placeholder="Enter exercise description"
                            ></textarea>
                        </div>

                        <!-- Optional: content field (deprecated) -->
                        <input type="hidden" v-model="newMaterial.content" />

                        <div class="form-group">
                            <label for="file">Upload File</label>
                            <input
                                id="file"
                                type="file"
                                @change="
                                    (e) =>
                                        (newMaterial.file = e.target.files[0])
                                "
                            />
                        </div>

                        <div class="form-group">
                            <label for="url">...or provide a URL instead</label>
                            <input
                                id="url"
                                v-model="newMaterial.url"
                                type="url"
                                placeholder="https://example.com/resource"
                            />
                        </div>

                        <div class="form-actions">
                            <button
                                type="button"
                                class="cancel-button"
                                @click="closeAddExerciseModal"
                            >
                                Cancel
                            </button>
                            <button
                                type="submit"
                                class="submit-button"
                                :disabled="!newMaterial.title || loading"
                            >
                                {{
                                    loading ? "Creating..." : "Create and Edit"
                                }}
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <!-- Delete confirmation dialog -->
        <div v-if="showDeleteConfirmation" class="modal-overlay">
            <div class="modal-content delete-confirmation">
                <div class="modal-header">
                    <h2>Confirm Deletion</h2>
                    <button class="close-button" @click="cancelDelete">
                        <i class="pi pi-times"></i>
                    </button>
                </div>
                <div class="modal-body">
                    <p>
                        Are you sure you want to delete this item? This action
                        cannot be undone.
                    </p>
                    <div class="form-actions">
                        <button class="cancel-button" @click="cancelDelete">
                            Cancel
                        </button>
                        <button
                            class="delete-confirm-button"
                            @click="confirmDelete"
                        >
                            {{ loading ? "Deleting..." : "Confirm Delete" }}
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- Delete Topic Confirmation Modal -->
        <div v-if="showDeleteTopicModal" class="modal-overlay">
            <div class="modal-content delete-confirmation scary-border">
                <div class="modal-header">
                    <h2>⚠️ Confirm Topic Deletion</h2>
                    <button class="close-button" @click="cancelDeleteTopic">
                        <i class="pi pi-times"></i>
                    </button>
                </div>
                <div class="modal-body">
                    <p>
                        Are you absolutely sure you want to delete this topic? This
                        action <strong class="red-text">cannot</strong> be undone.
                    </p>
                    <p>
                        Please type <strong class="red-text">{{ topicTitle }}</strong> to confirm.
                    </p>
                    <input
                        v-model="deleteConfirmationInput"
                        type="text"
                        placeholder="Type topic name to confirm"
                        class="confirmation-input"
                    />
                    <div class="form-actions">
                        <button class="cancel-button" @click="cancelDeleteTopic">
                            Cancel
                        </button>
                        <button
                            class="delete-confirm-button"
                            :disabled="deleteConfirmationInput !== topicTitle"
                            :class="{ disabled: deleteConfirmationInput !== topicTitle }"
                            @click="confirmDeleteTopic"
                        >
                            {{ loading ? "Deleting..." : "Confirm Delete" }}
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
                <div class="toast-message">{{ error }}</div>
            </div>
            <button class="toast-close" @click="closeErrorToast">
                <i class="pi pi-times"></i>
            </button>
        </div>

        <!-- Fullscreen Reading Mode -->
        <div v-if="showViewModal" class="reading-mode">
            <div class="reading-header">
                <div class="header-left">
                    <button class="back-button" @click="closeViewModal">
                        <i class="pi pi-arrow-left"></i>
                    </button>
                    <h1 class="reading-title">{{ selectedItem?.title }}</h1>
                </div>
                <div class="header-right">
                    <button class="close-button" @click="closeViewModal">
                        <i class="pi pi-times"></i>
                    </button>
                </div>
            </div>
            <div class="reading-content">
                <div class="content-wrapper">
                    <div class="material-description">
                        {{ selectedItem?.description }}
                    </div>
                    <div
                        class="material-content"
                        v-html="formatContent(selectedItem?.content)"
                    ></div>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
import NavigationBar from "../components/NavigationBar.vue";
import TeacherSubtopic from "../components/TeacherSubtopic.vue";
import { useTopicsStore } from "../stores/topics";
import { useTeacherMaterialStore } from "@/stores/teacherMaterial";
import { useUsersStore } from "@/stores/users";
import { onMounted, ref, reactive, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import MaterialModal from "@/components/MaterialModal.vue";

export default {
    components: {
        NavigationBar,
        TeacherSubtopic,
        MaterialModal,
    },
    setup() {
        const route = useRoute();
        const router = useRouter();
        const topicId = route.params.topicId;
        const topicsStore = useTopicsStore();
        const materialsStore = useTeacherMaterialStore();
        const topicTitle = ref("");
        const items = ref([]);
        const loading = ref(true);
        const error = ref(null);
        const currentUserId = ref(null);
        const successMessage = ref(""); // Success message
        const showSuccessToast = ref(false);
        const showErrorToast = ref(false);

        // Modal states
        const showAddMaterialModal = ref(false);
        const showMaterialModal = ref(false);
        const showAddExerciseModal = ref(false);
        const showDeleteConfirmation = ref(false);
        const isEditingMaterial = ref(false); // Flag to check if editing
        const currentMaterial = reactive({
            id: "",
            title: "",
            description: "",
            content: "",
            file: null,
            url: "",
            topicId: topicId,
        });
        // Item to be deleted
        const itemToDelete = ref(null);

        // Form data
        const newMaterial = reactive({
            title: "",
            description: "",
            content: "", // optional
            file: null, // File object from input
            url: "", // Optional alternative to file
            valid: true,
        });

        const newExercise = reactive({
            title: "",
            description: "",
        });

        const handleFileUpload = (event) => {
            const file = event.target.files[0];
            currentMaterial.file = file;
            console.log("File uploaded:", file); // Check if the file is being set
        };

        const showViewModal = ref(false);
        const selectedItem = ref(null);

        const loadResources = async () => {
            try {
                loading.value = true;
                error.value = null;

                // 1. Fetch current user ID
                const userRes = await fetch(
                    `${import.meta.env.VITE_BACKEND_BASE_URL}/users/login`, {
                        credentials: "include",
                    }
                );
                if (!userRes.ok) throw new Error("Failed to fetch user data");
                const [userData] = await userRes.json();
                currentUserId.value = userData.id;

                // 2. Parallel fetching of topic metadata, materials, and exercises
                const [topicRes, materialsRes, exercisesRes] =
                    await Promise.all([
                        fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}`, {
                            credentials: "include",
                        }),
                        fetch(
                            `${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/materials`,
                            { credentials: "include" }
                        ),
                        fetch(
                            `${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/exercises`,
                            { credentials: "include" }
                        ),
                    ]);

                // 3. Handle topic metadata
                if (!topicRes.ok)
                    throw new Error("Failed to load topic details");
                const topicData = await topicRes.json();
                topicTitle.value = topicData.name;

                // 4. Process materials response
                const materials = materialsRes.ok
                    ? await materialsRes.json()
                    : [];

                // 5. Process exercises response
                const rawExercises = exercisesRes.ok
                    ? await exercisesRes.json()
                    : [];

                // 6. Fetch completed exercises
                const completedRes = await fetch(
                    `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/completed/${currentUserId.value}`,
                    { credentials: "include" }
                );
                const completedExercises = completedRes.ok
                    ? await completedRes.json()
                    : [];

                // 7. Transform and merge data
                items.value = [
                    ...materials.map((material) => ({
                        id: material.id,
                        title: material.title,
                        description: material.description,
                        type: "material",
                        progress: 0,
                        content: material.content,
                        contentType: material.contentType,
                    })),
                    ...rawExercises.map((exercise) => ({
                        id: exercise.id,
                        title: exercise.title,
                        description: exercise.description,
                        type: "exercise",
                        progress: completedExercises.some(
                            (ce) => ce.id === exercise.id
                        )
                            ? 100
                            : 0,
                    })),
                ];
            } catch (err) {
                error.value = `Loading failed: ${err.message}`;
                console.error("Data loading error:", err);
            } finally {
                loading.value = false;
            }
        };

        const formatContent = (content) => {
            if (!content) return "";

            // URL regex pattern to match http and https links
            const urlRegex = /(https?:\/\/[^\s]+)/g;

            // Convert links to HTML anchor tags
            return content.replace(urlRegex, (url) => {
                // Ensure URL starts with http or https
                const fullUrl = url.startsWith("http") ? url : `https://${url}`;
                return `<a href="${fullUrl}" target="_blank" rel="noopener noreferrer" class="content-link">${url}</a>`;
            });
        };

        const handleItemSelection = async (item) => {
            if (item.type === "material") {
                // For materials, show in reading mode
                router.push({
                    name: "MaterialDetailView",
                    params: {
                        materialId: item.id,
                        contentType: item.contentType,
                        content: item.content,
                    },
                });
            } else if (item.type === "exercise") {
                if (item.progress === 100) {
                    try {
                        const response = await fetch(
                            `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${currentUserId.value}/${item.id}/attempts`,
                            { credentials: "include" }
                        );

                        if (response.ok) {
                            const attempts = await response.json();
                            console.log("Fetched attempts:", attempts);

                            if (attempts && attempts.length > 0) {
                                router.push(`/exercises/${item.id}/attempts`);
                                return;
                            }
                        }

                        console.warn(
                            "Could not fetch attempt ID, going to exercise page instead"
                        );
                        router.push(`/exercise/${item.id}`);
                    } catch (error) {
                        console.error("Error fetching attempt ID:", error);
                        router.push(`/exercise/${item.id}`);
                    }
                } else {
                    router.push(`/exercise/${item.id}`);
                }
            }
        };

        // Handle deletion of an item
        const handleDeleteItem = (item) => {
            itemToDelete.value = item;
            deleteItem(item);
        };

        // Cancel deletion
        const cancelDelete = () => {
            showDeleteConfirmation.value = false;
            itemToDelete.value = null;
        };

        // Confirm deletion
        const confirmDelete = async () => {
            if (!itemToDelete.value) return;

            try {
                loading.value = true;

                const { topicId, id: itemId } = itemToDelete.value;

                const response = await fetch(
                    `${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/${itemId}`,
                    {
                        method: "DELETE",
                        headers: {
                            "Content-Type": "application/json",
                        },
                        credentials: "include",
                    }
                );

                if (!response.ok) {
                    if (response.status === 401 || response.status === 403) {
                        window.location.href =
                            `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return;
                    }
                    throw new Error("Deletion failed");
                }

                // Remove the item after success
                items.value = items.value.filter(
                    (item) => item.id !== itemToDelete.value.id
                );

                // Show success notification
                showSuccessNotification(`${itemToDelete.value.type === 'material' ? 'Material' : 'Exercise'} "${itemToDelete.value.title}" deleted successfully!`);
            } catch (err) {
                console.error("Delete error:", err);
                showErrorNotification(`Deletion failed: ${err.message || 'Unknown error'}`);
            } finally {
                loading.value = false;
                showDeleteConfirmation.value = false;
                itemToDelete.value = null;
            }
        };

        // Delete item directly without confirmation dialog
        const deleteItem = async (item) => {
            if (!item) return;

            try {
                loading.value = true;

                const { topicId, id: itemId } = item;

                console.log(
                    `Deleting item: topicId=${topicId}, itemId=${itemId}`
                );

                const response = await fetch(
                    `${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/${itemId}`,
                    {
                        method: "DELETE",
                        headers: {
                            "Content-Type": "application/json",
                        },
                        credentials: "include",
                    }
                );

                if (!response.ok) {
                    if (response.status === 401 || response.status === 403) {
                        window.location.href =
                            `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return;
                    }
                    throw new Error("Deletion failed");
                }

                // Remove the item after success
                items.value = items.value.filter((item) => item.id !== itemId);

                // Show success notification
                showSuccessNotification(`${item.type === 'material' ? 'Material' : 'Exercise'} "${item.title}" deleted successfully!`);
            } catch (err) {
                console.error("Delete error:", err);
                showErrorNotification(`Deletion failed: ${err.message || 'Unknown error'}`);
            } finally {
                loading.value = false;
            }
        };

        // Open add material modal
        const openAddMaterialModal = () => {
            showAddMaterialModal.value = true; // Use the correct variable name
        };

        // Close add material modal
        const closeAddMaterialModal = () => {
            showAddMaterialModal.value = false;
            resetMaterialForm();
        };

        const resetMaterialForm = () => {
            Object.keys(currentMaterial).forEach((key) => {
                currentMaterial[key] = "";
            });
        };

        // Submit new material
        const submitNewMaterial = async () => {
            console.log("submitNewMaterial triggered"); // Debugging log

            try {
                loading.value = true;

                const materialData = {
                    title: currentMaterial.title,
                    description: currentMaterial.description,
                    content: currentMaterial.content,
                    file: currentMaterial.file,
                    url: currentMaterial.url,
                };

                const materialsStore = useTeacherMaterialStore();
                await materialsStore.addMaterial(topicId, materialData);

                closeAddMaterialModal();
                await loadResources(); // Reload resources after successful submission
            } catch (err) {
                console.error("Failed to add material:", err);
                error.value = `Failed to add material: ${err.message}`;
            } finally {
                loading.value = false;
            }
        };

        // Add exercise method - show dialog
        const openAddExerciseModal = () => {
            // Show add exercise modal
            // currentMaterial.topicId = topicId;
            // resetMaterialForm();
            // showAddExerciseModal.value = true;
            window.location.href = `${import.meta.env.VITE_FRONTEND_BASE_URL}/teacher/exercises/create`;
        };

        // Close add exercise modal
        const closeAddExerciseModal = () => {
            showAddExerciseModal.value = false;
            // Reset form
            newExercise.title = "";
            newExercise.description = "";
        };

        // Create new exercise and navigate
        const createNewExercise = async () => {
            if (!newExercise.title) {
                return;
            }

            try {
                loading.value = true;
                error.value = null;

                // Create an empty exercise with user input title and description
                const response = await fetch(
                    `${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/createEmptyExercise`,
                    {
                        method: "POST",
                        headers: {
                            "Content-Type": "application/json",
                            Accept: "application/json",
                        },
                        credentials: "include",
                        body: JSON.stringify({
                            title: newExercise.title,
                            description: newExercise.description,
                            draft: true,
                        }),
                    }
                );

                if (!response.ok) {
                    // Handle authentication error
                    if (response.status === 401 || response.status === 403) {
                        window.location.href =
                            `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return;
                    }
                    throw new Error("Failed to create exercise");
                }

                const createdExercise = await response.json();

                // Navigate directly to exercise edit page
                if (createdExercise && createdExercise.id) {
                    router.push(
                        `/teacher/exercises/${createdExercise.id}/edit?source=subtopic`
                    );
                } else {
                    throw new Error(
                        "Failed to create exercise, no exercise ID returned"
                    );
                }
            } catch (err) {
                console.error("Failed to create exercise:", err);

                // Show error message
                error.value = `Failed to create exercise: ${err.message}`;
                setTimeout(() => {
                    error.value = null;
                }, 3000);
            } finally {
                loading.value = false;
            }
        };

        const closeViewModal = () => {
            showViewModal.value = false;
            selectedItem.value = null;
            document.body.style.overflow = "auto";
        };

        const showDeleteTopicModal = ref(false);
        const deleteConfirmationInput = ref("");

        const openDeleteTopicModal = () => {
            showDeleteTopicModal.value = true;
            deleteConfirmationInput.value = "";
        };

        const cancelDeleteTopic = () => {
            showDeleteTopicModal.value = false;
            deleteConfirmationInput.value = "";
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
            error.value = message;
            showErrorToast.value = true;
            setTimeout(() => {
                showErrorToast.value = false;
                error.value = null;
            }, 4000);
        };

        const closeSuccessToast = () => {
            showSuccessToast.value = false;
            successMessage.value = '';
        };

        const closeErrorToast = () => {
            showErrorToast.value = false;
            error.value = null;
        };

        const confirmDeleteTopic = async () => {
            try {
                loading.value = true;
                const topicName = topicTitle.value;
                const response = await fetch(
                    `${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}`,
                    {
                        method: "DELETE",
                        headers: {
                            "Content-Type": "application/json",
                        },
                        credentials: "include",
                    }
                );

                if (!response.ok) {
                    if (response.status === 401 || response.status === 403) {
                        window.location.href =
                            `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return;
                    }
                    throw new Error("Failed to delete topic");
                }

                // Show success notification before redirecting
                showSuccessNotification(`Topic "${topicName}" deleted successfully!`);

                // Delay redirect to show the toast
                setTimeout(() => {
                    router.push("/teacherTopics");
                }, 1500);
            } catch (err) {
                console.error("Error deleting topic:", err);
                showErrorNotification(`Failed to delete topic: ${err.message || 'Unknown error'}`);
            } finally {
                loading.value = false;
                showDeleteTopicModal.value = false;
            }
        };

        onMounted(loadResources);

        return {
            topicTitle,
            items,
            loading,
            error,
            topicId,
            successMessage,
            showSuccessToast,
            showErrorToast,
            closeSuccessToast,
            closeErrorToast,
            // Modal states
            showAddMaterialModal,
            showAddExerciseModal,
            showDeleteConfirmation,
            // Form data
            newMaterial,
            newExercise,
            // Methods
            loadResources,
            selectSubtopic: handleItemSelection,
            handleDeleteItem,
            cancelDelete,
            confirmDelete,
            openAddMaterialModal,
            closeAddMaterialModal,
            submitNewMaterial,
            openAddExerciseModal,
            closeAddExerciseModal,
            createNewExercise,
            showViewModal,
            selectedItem,
            closeViewModal,
            formatContent,
            handleFileUpload,
            isEditingMaterial,
            currentMaterial,
            showDeleteTopicModal,
            deleteConfirmationInput,
            openDeleteTopicModal,
            cancelDeleteTopic,
            confirmDeleteTopic,
        };
    },
};
</script>

<style scoped>
.topic-page {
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
    margin-bottom: 40px;
    text-align: center;
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
}

.topic-title {
    font-size: 36px;
    margin-bottom: 25px;
    color: #2c3e50;
    font-weight: 700;
    letter-spacing: 0.5px;
    position: relative;
    display: inline-block;
    padding-bottom: 15px;
}

.topic-title::after {
    content: "";
    position: absolute;
    bottom: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 60px;
    height: 4px;
    background: linear-gradient(to right, #0066cc, #0099ff);
    border-radius: 2px;
}

.header-actions {
    display: flex;
    justify-content: center;
    gap: 15px;
    margin-top: 10px;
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

.add-button {
    background-color: #0066cc;
    color: white;
}

.add-button:hover {
    background-color: #0055aa;
    transform: translateY(-2px);
    box-shadow: 0 4px 8px rgba(0, 102, 204, 0.2);
}

.add-exercise-button {
    background-color: #28a745;
    color: white;
}

.add-exercise-button:hover {
    background-color: #218838;
    transform: translateY(-2px);
    box-shadow: 0 4px 8px rgba(40, 167, 69, 0.2);
}

.delete-topic-button {
    background-color: #dc3545;
    color: white;
}

.delete-topic-button:hover {
    background-color: #c82333;
    transform: translateY(-2px);
    box-shadow: 0 4px 8px rgba(220, 53, 69, 0.2);
}

.subtopics-list {
    display: flex;
    flex-wrap: wrap;
    gap: 40px;
    margin-bottom: 50px;
    padding: 10px;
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

:deep(.subtopic-wrapper) {
    width: calc(33.333% - 30px);
    box-sizing: border-box;
}

:deep(.subtopic-card) {
    padding: 28px;
    border-radius: 16px;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
    transition: transform 0.3s ease, box-shadow 0.3s ease;
    background-color: white;
    height: 100%;
    display: flex;
    flex-direction: column;
}

/* Hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    :deep(.subtopic-card:hover) {
        transform: translateY(-5px);
        box-shadow: 0 12px 30px rgba(0, 0, 0, 0.1);
    }
}

:deep(.subtopic-title) {
    font-size: 18px;
    margin-bottom: 12px;
    font-weight: 600;
    color: #2c3e50;
}

:deep(.subtopic-type),
:deep(.subtopic-category) {
    margin-bottom: 10px;
    color: #6c757d;
    display: flex;
    align-items: center;
    gap: 8px;
}

:deep(.subtopic-progress) {
    margin-top: 15px;
}

.loading-message {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 60px;
    margin: 30px auto;
    max-width: 600px;
}

.loading-spinner {
    width: 60px;
    height: 60px;
    border: 5px solid rgba(0, 102, 204, 0.1);
    border-radius: 50%;
    border-top-color: #4361ee;
    animation: spin 1s linear infinite;
    margin-bottom: 30px;
}

@keyframes spin {
    to {
        transform: rotate(360deg);
    }
}

.error-message {
    background-color: rgba(255, 99, 71, 0.1);
    color: #e63946;
    padding: 30px;
    border-radius: 12px;
    margin: 30px auto;
    max-width: 600px;
    border: 1px solid rgba(230, 57, 70, 0.2);
}

.retry-button {
    background-color: #e63946;
    color: white;
    border: none;
    padding: 12px 24px;
    border-radius: 8px;
    margin-top: 20px;
    cursor: pointer;
    transition: all 0.3s ease;
    font-weight: 600;
    letter-spacing: 0.5px;
}

/* Retry button hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .retry-button:hover {
        background-color: #d00000;
        transform: translateY(-2px);
    }
}

.no-results {
    text-align: center;
    padding: 40px 0;
    color: #6c757d;
    animation: fadeIn 0.5s ease-out;
}

.no-results i {
    font-size: 48px;
    margin-bottom: 16px;
    opacity: 0.5;
}

/* Modal Styles */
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

/* Close button hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .close-button:hover {
        color: #dc3545;
    }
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

/* Cancel button hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .cancel-button:hover {
        background-color: #5a6268;
    }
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

/* Submit button hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .submit-button:hover {
        background-color: #0055aa;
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
    z-index: 1000;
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

/* Toast close button hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .toast-close:hover {
        background-color: #f3f4f6;
        color: #6b7280;
    }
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

/* Delete confirmation dialog styles */
.delete-confirmation {
    max-width: 400px;
}

.delete-confirm-button {
    background-color: #dc3545;
    color: white;
    border: none;
    padding: 10px 20px;
    border-radius: 4px;
    cursor: pointer;
    font-weight: 500;
    transition: all 0.3s ease;
}

/* Delete confirm button hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .delete-confirm-button:hover {
        background-color: #c82333;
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

/* Back button hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .back-button:hover {
        background-color: #f8f9fa;
        transform: translateX(-2px);
    }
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

/* Reading mode close button hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .reading-mode .close-button:hover {
        background-color: #f8f9fa;
        color: #dc3545;
    }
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

.confirmation-input {
    width: 100%;
    padding: 10px;
    margin-top: 15px;
    border: 1px solid #ced4da;
    border-radius: 8px;
    font-size: 16px;
    box-sizing: border-box;
}

.confirmation-input:focus {
    border-color: #dc3545;
    outline: none;
    box-shadow: 0 0 0 3px rgba(220, 53, 69, 0.1);
}

.scary-border {
    border: 3px solid #dc3545;
    box-shadow: 0 0 15px rgba(220, 53, 69, 0.5);
    animation: pulse 1s infinite;
}

@keyframes pulse {
    0%, 100% {
        box-shadow: 0 0 15px rgba(220, 53, 69, 0.5);
    }
    50% {
        box-shadow: 0 0 25px rgba(220, 53, 69, 0.8);
    }
}

.red-text {
    color: #dc3545;
    font-weight: bold;
}

.delete-confirm-button.disabled {
    background-color: #d6d6d6;
    color: #a1a1a1;
    cursor: not-allowed;
    box-shadow: none;
}

.delete-confirm-button.disabled:hover {
    background-color: #d6d6d6;
    color: #a1a1a1;
    transform: none;
}

@media (max-width: 768px) {
    .content-wrapper {
        padding: 20px;
    }

    .subtopics-list {
        gap: 25px;
        justify-content: center;
    }

    :deep(.subtopic-wrapper) {
        width: calc(50% - 12.5px);
    }

    .topic-title {
        font-size: 24px;
    }

    .header-actions {
        flex-direction: column;
        gap: 10px;
    }

    .action-button {
        width: 100%;
        justify-content: center;
    }

    .modal-content {
        width: 95%;
        max-width: none;
    }
}

@media (max-width: 480px) {
    .content-wrapper {
        padding: 15px;
    }

    .subtopics-list {
        gap: 20px;
    }

    :deep(.subtopic-wrapper) {
        width: 100%;
    }

    .topic-title {
        font-size: 20px;
    }

    .header-section {
        margin-bottom: 30px;
    }

    .action-button {
        font-size: 14px;
        padding: 10px 15px;
    }

    .modal-body {
        padding: 20px;
    }

    .form-group label {
        font-size: 14px;
    }

    .form-group input, .form-group textarea, .form-group select {
        font-size: 14px;
        padding: 10px;
    }

    .form-actions {
        flex-direction: column;
        gap: 10px;
    }

    .form-actions button {
        width: 100%;
        justify-content: center;
    }

    .modal-header h2 {
        font-size: 20px;
    }

    .reading-header {
        padding: 15px 20px;
    }

    .back-button, .close-button {
        font-size: 18px;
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
        font-size: 14px;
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
