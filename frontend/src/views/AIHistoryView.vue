<template>
    <div class="ai-history-view">
        <main class="main-content">
            <div class="content-wrapper">
                <div class="history-container">
                    <div class="header-section">
                        <h1 class="page-title">
                            <i class="pi pi-history"></i>
                            AI Answers
                        </h1>
                        <button class="action-button back-button" @click="$router.go(-1)">
                            <i class="pi pi-arrow-left"></i> Back to Materials
                        </button>
                    </div>

                    <div v-if="loading" class="loading-container">
                        <div class="loading-spinner"></div>
                        <p>Loading history...</p>
                    </div>

                    <div v-else-if="error" class="error-container">
                        <i class="pi pi-exclamation-triangle"></i>
                        <p>{{ error }}</p>
                        <button class="retry-button" @click="loadHistory">Retry</button>
                    </div>

                    <div v-else class="history-content">
                        <div v-if="history.length === 0" class="empty-message">
                            No AI interaction history found
                        </div>

                        <div v-else>
                            <div class="history-items">
                                <div v-for="item in paginatedHistory" :key="item.id" class="history-card">
                                    <div class="card-body">
                                        <div class="card-header">
                                            <div class="header-content">
                                                <div class="publish-status" :class="{ 'published': item.published }">
                                                    {{ item.published ? 'Published' : 'Unpublished' }}
                                                </div>
                                                <button 
                                                    class="publish-button" 
                                                    :class="{ 'published': item.published }"
                                                    @click="handlePublish(item)"
                                                    :disabled="publishing === item.id"
                                                >
                                                    <i class="pi" :class="item.published ? 'pi-check' : 'pi-send'"></i>
                                                    {{ item.published ? 'Unpublish' : 'Publish' }}
                                                    <span v-if="publishing === item.id" class="loading-spinner"></span>
                                                </button>
                                            </div>
                                        </div>

                                        <!-- Always visible sections -->
                                        <div class="selected-text-section" v-if="item.selectedText">
                                            <h3>Selected Text:</h3>
                                            <p>{{ item.selectedText }}</p>
                                        </div>
                                        <div class="question-section" v-if="item.userPrompt">
                                            <h3>Question:</h3>
                                            <p>{{ item.userPrompt }}</p>
                                        </div>

                                        <!-- Collapsible response and comments section -->
                                        <div class="collapsible-section">
                                            <div class="section-header" @click="toggleCard(item.id)">
                                                <h3>Response and Comments</h3>
                                                <i class="pi" :class="collapsedCards[item.id] ? 'pi-chevron-down' : 'pi-chevron-up'"></i>
                                            </div>
                                            
                                            <div class="section-content" v-show="!collapsedCards[item.id]">
                                                <div class="response-section">
                                                    <h3>Response:</h3>
                                                    <div class="response-content" v-html="item.response"></div>
                                                </div>
                                                
                                                <div class="rating-section">
                                                    <button 
                                                        class="rating-button likes" 
                                                        @click="handleThumbsUp(item)"
                                                        :disabled="loading"
                                                    >
                                                        👍 {{ item.likes }}
                                                    </button>
                                                    <button 
                                                        class="rating-button dislikes"
                                                        @click="handleThumbsDown(item)"
                                                        :disabled="loading"
                                                    >
                                                        👎 {{ item.dislikes }}
                                                    </button>
                                                </div>
                                                
                                                <!-- Comments Section -->
                                                <div class="comment-section" v-if="item.published">
                                                    <h3>Comments ({{ item.comment.length }})</h3>
                                                    
                                                    <!-- Display existing comments -->
                                                    <div v-if="item.comment && item.comment.length > 0" class="comments-list">
                                                        <div v-for="(comment, index) in item.comment" :key="index" class="comment-item">
                                                            <div class="comment-bubble">
                                                                <p class="comment-text">{{ comment }}</p>
                                                                <div class="comment-actions">
                                                                    <button 
                                                                        class="edit-comment-button"
                                                                        @click="startEditComment(item, index)"
                                                                    >
                                                                        <i class="pi pi-pencil"></i> Edit
                                                                    </button>
                                                                </div>
                                                            </div>
                                                        </div>
                                                    </div>
                                                    
                                                    <!-- Add comment button - always visible -->
                                                    <div class="add-comment">
                                                        <button 
                                                            class="add-comment-button"
                                                            @click="startAddComment(item)"
                                                        >
                                                            <i class="pi pi-comment"></i> Add Comment
                                                        </button>
                                                    </div>
                                                    
                                                    <!-- Comment edit box -->
                                                    <div v-if="editingComment === item.id" class="comment-editor">
                                                        <textarea
                                                            v-model="commentText"
                                                            class="comment-input"
                                                            :placeholder="editingCommentIndex === -1 ? 'Enter new comment...' : 'Edit comment...'"
                                                            rows="3"
                                                        ></textarea>
                                                        <div class="comment-actions">
                                                            <button 
                                                                class="confirm-button"
                                                                @click="submitComment(item)"
                                                            >
                                                                Confirm
                                                            </button>
                                                            <button 
                                                                class="cancel-button"
                                                                @click="cancelComment"
                                                            >
                                                                Cancel
                                                            </button>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <div class="pagination-controls">
                                <button 
                                    class="pagination-button" 
                                    :disabled="currentPage === 1"
                                    @click="changePage(currentPage - 1)"
                                >
                                    <i class="pi pi-chevron-left"></i> Previous
                                </button>
                                
                                <span class="page-info">
                                    Page {{ currentPage }} of {{ totalPages }}
                                </span>
                                
                                <button 
                                    class="pagination-button" 
                                    :disabled="currentPage === totalPages"
                                    @click="changePage(currentPage + 1)"
                                >
                                    Next <i class="pi pi-chevron-right"></i>
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRoute } from 'vue-router';
import { useTeacherMaterialStore } from '../stores/teacherMaterial';
import { useUsersStore } from '../stores/users';

const route = useRoute();
const materialsStore = useTeacherMaterialStore();
const usersStore = useUsersStore();
const fileId = route.params.fileId;

const history = ref([]);
const loading = ref(false);
const error = ref('');
const currentUserId = ref('');
const publishing = ref(null);
const collapsedCards = ref({});

// pagination related
const currentPage = ref(1);
const pageSize = 10;
const totalPages = computed(() => Math.ceil(history.value.length / pageSize));

// calculate current page history
const paginatedHistory = computed(() => {
    const start = (currentPage.value - 1) * pageSize;
    const end = start + pageSize;
    // Sort history by votes (likes - dislikes) before pagination
    const sortedHistory = [...history.value].sort((a, b) => {
        const aVotes = (a.likes || 0) - (a.dislikes || 0);
        const bVotes = (b.likes || 0) - (b.dislikes || 0);
        return bVotes - aVotes;
    });
    return sortedHistory.slice(start, end);
});

// change page
const changePage = (page) => {
    if (page >= 1 && page <= totalPages.value) {
        currentPage.value = page;
    }
};

// get current user id
const getCurrentUserId = async () => {
    try {
        const user = await usersStore.getCurrentUser();
        if (user && user.id) {
            currentUserId.value = user.id;
            return user.id;
        }
        return null;
    } catch (err) {
        console.error('Error getting current user:', err);
        return null;
    }
};

// load history
const loadHistory = async () => {
    try {
        loading.value = true;
        error.value = '';
        
        if (!fileId) {
            error.value = "Invalid file ID";
            return;
        }
        
        const data = await materialsStore.fetchAIHistory(fileId);
        history.value = data.map(item => ({
            ...item,
            comment: Array.isArray(item.comment) ? item.comment : []
        }));
        
    } catch (err) {
        error.value = 'Failed to load AI history: ' + err.message;
        console.error('Error loading AI history:', err);
    } finally {
        loading.value = false;
    }
};

// deal with thumbs up
const handleThumbsUp = async (item) => {
    try {
        loading.value = true;
        const updatedResponse = await materialsStore.thumbsUp(item.id, currentUserId.value);
        const index = history.value.findIndex(h => h.id === item.id);
        if (index !== -1) {
            history.value[index] = updatedResponse;
        }
    } catch (err) {
        console.error('Error giving thumbs up:', err);
        error.value = err.message;
    } finally {
        loading.value = false;
    }
};

// deal with thumbs down
const handleThumbsDown = async (item) => {
    try {
        loading.value = true;
        const updatedResponse = await materialsStore.thumbsDown(item.id, currentUserId.value);
        const index = history.value.findIndex(h => h.id === item.id);
        if (index !== -1) {
            history.value[index] = updatedResponse;
        }
    } catch (err) {
        console.error('Error giving thumbs down:', err);
        error.value = err.message;
    } finally {
        loading.value = false;
    }
};

// handle publish/unpublish
const handlePublish = async (item) => {
    try {
        publishing.value = item.id;
        const newPublishedStatus = !item.published;
        
        const updatedResponse = await materialsStore.togglePublish(item.id, newPublishedStatus);
        
        const index = history.value.findIndex(r => r.id === item.id);
        if (index !== -1) {
            history.value[index] = updatedResponse;
        }
    } catch (err) {
        console.error('Error toggling publish status:', err);
        error.value = 'Failed to toggle publish status: ' + err.message;
    } finally {
        publishing.value = null;
    }
};

// Comment related status
const editingComment = ref(null);
const editingCommentIndex = ref(-1); // -1 for new comment, >= 0 for editing existing comment
const commentText = ref('');
const submittingComment = ref(null);

// Start adding a new comment
const startAddComment = (item) => {
    editingComment.value = item.id;
    editingCommentIndex.value = -1;
    commentText.value = '';
};

// Start editing an existing comment
const startEditComment = (item, index) => {
    editingComment.value = item.id;
    editingCommentIndex.value = index;
    commentText.value = item.comment[index] || '';
};

// Cancel comment editing
const cancelComment = () => {
    editingComment.value = null;
    editingCommentIndex.value = -1;
    commentText.value = '';
};

// Submit a comment
const submitComment = async (item) => {
    if (!commentText.value.trim()) {
        error.value = 'Comment cannot be empty';
        return;
    }

    try {
        let updatedResponse;
        
        // If editing an existing comment
        if (editingCommentIndex.value >= 0) {
            updatedResponse = await materialsStore.updateComment(
                item.id, 
                commentText.value, 
                editingCommentIndex.value
            );
        } 
        // If adding a new comment
        else {
            updatedResponse = await materialsStore.addComment(
                item.id, 
                commentText.value
            );
        }

        // Update local state
        const index = history.value.findIndex(h => h.id === item.id);
        if (index !== -1) {
            history.value[index] = updatedResponse;
        }

        // Reset editing state
        editingComment.value = null;
        editingCommentIndex.value = -1;
        commentText.value = '';
    } catch (err) {
        error.value = 'Failed to submit comment: ' + err.message;
    }
};

// Add toggle function
const toggleCard = (itemId) => {
    collapsedCards.value[itemId] = !collapsedCards.value[itemId];
};

onMounted(async () => {
    if (!fileId) {
        error.value = "Invalid file ID";
        return;
    }
    
    await getCurrentUserId();
    await loadHistory();
});
</script>

<style scoped>
.ai-history-view {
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
    color: #9c27b0;
    font-size: 32px;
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

.back-button {
    background-color: #6c757d;
    color: white;
}

.back-button:hover {
    background-color: #5a6268;
    transform: translateY(-2px);
    box-shadow: 0 4px 8px rgba(108, 117, 125, 0.2);
}

.loading-container {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 50px;
    min-height: 200px;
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

.history-content {
    background-color: white;
    border-radius: 16px;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
    padding: 30px;
}

.empty-message {
    text-align: center;
    color: #6c757d;
    font-style: italic;
    padding: 30px;
}

.history-items {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.history-card {
    background-color: white;
    border-radius: 12px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    overflow: hidden;
    transition: transform 0.3s ease;
}

.history-card:hover {
    transform: translateY(-5px);
}

.card-body {
    padding: 20px;
    transition: all 0.3s ease;
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    padding: 15px;
    background-color: #f8f9fa;
    border-radius: 8px;
    cursor: pointer;
    transition: background-color 0.3s ease;
}

.card-header:hover {
    background-color: #e9ecef;
}

.header-content {
    display: flex;
    align-items: center;
    gap: 15px;
}

.question-section h3,
.response-section h3 {
    color: #2c3e50;
    margin-top: 0;
    margin-bottom: 10px;
    font-size: 18px;
}

.question-section p {
    color: #495057;
    line-height: 1.6;
    margin-bottom: 20px;
}

.response-content {
    color: #2c3e50;
    line-height: 1.8;
    white-space: pre-wrap;
    word-break: break-word;
}

.selected-text-section {
    margin-bottom: 20px;
    padding: 15px;
    background-color: #f8f9fa;
    border-radius: 8px;
    border-left: 4px solid #6c757d;
}

.selected-text-section h3 {
    color: #2c3e50;
    margin-top: 0;
    margin-bottom: 10px;
    font-size: 18px;
}

.selected-text-section p {
    color: #495057;
    line-height: 1.6;
}

.rating-section {
    margin-top: 15px;
    display: flex;
    gap: 15px;
}

.rating-button {
    background: none;
    border: none;
    cursor: pointer;
    padding: 20px 30px;
    border-radius: 4px;
    transition: all 0.3s ease;
}

.rating-button:hover {
    background-color: #f8f9fa;
}

.rating-button:disabled {
    cursor: not-allowed;
    opacity: 0.6;
}

.publish-status {
    font-size: 14px;
    padding: 4px 8px;
    border-radius: 4px;
    background-color: #dc3545;
    color: white;
}

.publish-status.published {
    background-color: #28a745;
}

.pagination-controls {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 20px;
    margin-top: 30px;
    padding: 20px;
    background-color: white;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.pagination-button {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 16px;
    border: none;
    border-radius: 6px;
    background-color: #6c757d;
    color: white;
    cursor: pointer;
    transition: all 0.3s ease;
}

.pagination-button:disabled {
    background-color: #dee2e6;
    cursor: not-allowed;
}

.pagination-button:not(:disabled):hover {
    background-color: #5a6268;
    transform: translateY(-2px);
}

.page-info {
    font-size: 16px;
    color: #495057;
    font-weight: 500;
}

.publish-button {
    position: relative;
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 6px 12px;
    border: none;
    border-radius: 4px;
    background-color: #6c757d;
    color: white;
    cursor: pointer;
    transition: all 0.3s ease;
    font-size: 14px;
    min-width: 100px;
    justify-content: center;
}

.publish-button.published {
    background-color: #dc3545;
}

.publish-button .loading-spinner {
    width: 16px;
    height: 16px;
    border: 2px solid rgba(255, 255, 255, 0.3);
    border-radius: 50%;
    border-top-color: white;
    animation: spin 1s linear infinite;
    margin-left: 8px;
}

.publish-button:disabled {
    opacity: 0.7;
    cursor: not-allowed;
}

.publish-button:not(:disabled):hover {
    transform: translateY(-2px);
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.publish-button i {
    font-size: 12px;
}

.comment-section {
    margin-top: 20px;
    padding-top: 15px;
    border-top: 1px solid #e9ecef;
}

.existing-comment {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 15px;
    margin-bottom: 15px;
}

.comment-text {
    flex: 1;
    color: #495057;
    line-height: 1.6;
    margin: 0;
}

.edit-comment-button,
.add-comment-button {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 6px 12px;
    border: none;
    border-radius: 4px;
    background-color: #6c757d;
    color: white;
    cursor: pointer;
    transition: all 0.3s ease;
    font-size: 14px;
}

.edit-comment-button:hover,
.add-comment-button:hover {
    background-color: #5a6268;
    transform: translateY(-2px);
}

.comment-editor {
    margin-top: 15px;
}

.comment-input {
    width: 100%;
    padding: 10px;
    border: 1px solid #ced4da;
    border-radius: 4px;
    resize: vertical;
    font-family: inherit;
    font-size: 14px;
    line-height: 1.5;
    margin-bottom: 10px;
}

.comment-actions {
    display: flex;
    gap: 10px;
    justify-content: flex-end;
}

.confirm-button,
.cancel-button {
    padding: 6px 12px;
    border: none;
    border-radius: 4px;
    cursor: pointer;
    transition: all 0.3s ease;
    font-size: 14px;
}

.confirm-button {
    background-color: #28a745;
    color: white;
}

.confirm-button:hover:not(:disabled) {
    background-color: #218838;
    transform: translateY(-2px);
}

.cancel-button {
    background-color: #dc3545;
    color: white;
}

.cancel-button:hover {
    background-color: #c82333;
    transform: translateY(-2px);
}

.confirm-button:disabled {
    opacity: 0.7;
    cursor: not-allowed;
}

.comments-list {
    margin: 15px 0;
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.comment-item {
    display: flex;
    flex-direction: column;
}

.comment-bubble {
    background-color: #f0f2f5;
    border-radius: 18px;
    padding: 12px 16px;
    position: relative;
    max-width: 80%;
    align-self: flex-start;
}

.comment-bubble::before {
    content: '';
    position: absolute;
    left: -8px;
    top: 12px;
    width: 0;
    height: 0;
    border-top: 8px solid transparent;
    border-bottom: 8px solid transparent;
    border-right: 8px solid #f0f2f5;
}

.comment-text {
    color: #050505;
    line-height: 1.4;
    margin: 0;
    word-break: break-word;
}

.comment-actions {
    display: flex;
    justify-content: flex-end;
    margin-top: 8px;
}

.edit-comment-button {
    background: none;
    border: none;
    color: #65676B;
    cursor: pointer;
    font-size: 12px;
    padding: 4px 8px;
    border-radius: 4px;
    transition: all 0.2s;
}

.edit-comment-button:hover {
    background-color: #e4e6eb;
    color: #050505;
}

.edit-comment-button i {
    margin-right: 4px;
}

.add-comment-button {
    background-color: #e7f3ff;
    color: #1877f2;
    border: none;
    border-radius: 6px;
    padding: 8px 12px;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.2s;
    margin-top: 10px;
}

.add-comment-button:hover {
    background-color: #dbe7f2;
}

.add-comment-button i {
    margin-right: 6px;
}

@media (max-width: 768px) {
    .content-wrapper {
        padding: 20px;
    }
    
    .page-title {
        font-size: 28px;
    }
    
    .history-content {
        padding: 20px;
    }
}

@media (max-width: 480px) {
    .content-wrapper {
        padding: 15px;
    }
    
    .page-title {
        font-size: 24px;
    }
    
    .header-section {
        flex-direction: column;
        align-items: flex-start;
        gap: 20px;
    }
    
    .card-body {
        padding: 15px;
    }
}

.collapsible-section {
    margin-top: 20px;
    border-top: 1px solid #e9ecef;
    padding-top: 15px;
}

.section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px;
    background-color: #f8f9fa;
    border-radius: 8px;
    cursor: pointer;
    transition: background-color 0.3s ease;
}

.section-header:hover {
    background-color: #e9ecef;
}

.section-header h3 {
    margin: 0;
    color: #2c3e50;
    font-size: 16px;
}

.section-content {
    padding: 15px 0;
    transition: all 0.3s ease;
}
</style>