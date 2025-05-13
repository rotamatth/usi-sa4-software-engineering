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
                        <button class="action-button back-button" @click="$router.push('/teacher/exercises')">
                            <i class="pi pi-arrow-left"></i> Back
                        </button>
                    </div>

                    <div v-if="loading" class="loading-container">
                        <div class="loading-spinner"></div>
                        <p>Loading all question feedbacks...</p>
                    </div>

                    <div v-else-if="error" class="error-container">
                        <i class="pi pi-exclamation-triangle"></i>
                        <p>{{ error }}</p>
                        <button class="retry-button" @click="loadResponses">Retry</button>
                    </div>

                    <div v-else class="history-content">
                        <div v-if="responses.length === 0" class="empty-message">
                            No AI feedbacks found
                        </div>

                        <div v-else>
                            <div class="history-items">
                                <div v-for="item in paginatedResponses" :key="item.id" class="history-card">
                                    <div class="card-body">
                                        <div class="card-header">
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
                                        <div class="question-section">
                                            <h3>Question:</h3>
                                            <p>{{ questionTexts[item.id] || 'Loading question...' }}</p>
                                        </div>
                                        <div class="response-section">
                                            <h3>Response:</h3>
                                            <div class="response-content" v-html="item.response"></div>
                                        </div>
                                        <div class="rating-section">
                                            <span class="likes">👍 {{ item.likes }}</span>
                                            <span class="dislikes">👎 {{ item.dislikes }}</span>
                                        </div>
                                        
                                        <!-- Comments Section -->
                                        <div class="comment-section" v-if="item.published" >
                                             <h3>Comment</h3>
                                            <div v-if="item.comment" class="existing-comment">
                                                <p class="comment-text">{{ item.comment }}</p>
                                                <button 
                                                    class="edit-comment-button"
                                                    @click="startEditComment(item)"
                                                >
                                                    <i class="pi pi-pencil"></i> Edit
                                                </button>
                                            </div>
                                            
                                            <div v-if="!item.comment && item.published" class="add-comment">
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
                                                    placeholder="Enter your comment..."
                                                    rows="3"
                                                ></textarea>
                                                <div class="comment-actions">
                                                    <button 
                                                        class="confirm-button"
                                                        @click="submitComment(item)"
                                                        :disabled="submittingComment === item.id"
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
import { ref, onMounted, computed, watch } from 'vue';
import { useRoute } from 'vue-router';
import { useFeedbackStore } from '../stores/feedback';
import { useExerciseStore } from '../stores/exercise';

const route = useRoute();
const feedbackStore = useFeedbackStore();
const exerciseStore = useExerciseStore();
const eid = route.params.eid;

const responses = ref([]);
const loading = ref(false);
const error = ref('');
const questionTexts = ref({});

// For set page
const currentPage = ref(1);
const pageSize = 10;
const totalPages = ref(1);

// Calculate the answers for this page
const paginatedResponses = computed(() => {
    const start = (currentPage.value - 1) * pageSize;
    const end = start + pageSize;
    return responses.value.slice(start, end);
});

// Calculate total number of pages
const calculateTotalPages = () => {
    totalPages.value = Math.ceil(responses.value.length / pageSize);
};

// Switch Page
const changePage = (page) => {
    if (page >= 1 && page <= totalPages.value) {
        currentPage.value = page;
    }
};

const publishing = ref(null); // Used to track answers being posted

const handlePublish = async (item) => {
    try {
        publishing.value = item.id;
        
        const newPublishedStatus = !item.published;
        
        const updatedResponse = await feedbackStore.togglePublish(item.id, newPublishedStatus);
        
        const index = responses.value.findIndex(r => r.id === item.id);
        if (index !== -1) {
            responses.value[index] = updatedResponse;
            console.log('Updated local data:', responses.value[index]);
        } else {
            console.warn('Could not find item to update:', item.id);
        }
    } catch (err) {
        console.error('Error toggling publish status:', err);
        error.value = 'Failed to toggle publish status: ' + err.message;
    } finally {
        publishing.value = null;
    }
};

const loadResponses = async () => {
    try {
        loading.value = true;
        error.value = '';
        
        responses.value = await exerciseStore.fetchAIAnswers(eid);
        console.log('AI Responses:', responses.value);
        
        // Calculate total number of pages
        calculateTotalPages();
        
        // Get the question text for the answer on the current page
        for (const response of paginatedResponses.value) {
            if (response.attemptId && response.index !== undefined) {
                questionTexts.value[response.id] = await feedbackStore.getQuestionText(response.attemptId, response.index);
            }
        }
        
    } catch (err) {
        error.value = 'Failed to load AI responses: ' + err.message;
        console.error('Error loading AI responses:', err);
    } finally {
        loading.value = false;
    }
};

// Monitor page changes and load the question text of the new page
watch(currentPage, async (newPage) => {
    loading.value = true;
    try {
        for (const response of paginatedResponses.value) {
            if (response.attemptId && response.index !== undefined && !questionTexts.value[response.id]) {
                questionTexts.value[response.id] = await feedbackStore.getQuestionText(response.attemptId, response.index);
            }
        }
    } catch (err) {
        console.error('Error loading question texts for new page:', err);
    } finally {
        loading.value = false;
    }
});

// Comment related status
const editingComment = ref(null);
const commentText = ref('');
const submittingComment = ref(null);

// Start adding comments
const startAddComment = (item) => {
    editingComment.value = item.id;
    commentText.value = '';
};

// Start editing a comment
const startEditComment = (item) => {
    editingComment.value = item.id;
    commentText.value = item.comment || '';
};

// Cancel Comment
const cancelComment = () => {
    editingComment.value = null;
    commentText.value = '';
};

// Submit a review
const submitComment = async (item) => {
    try {
        submittingComment.value = item.id;
        // console.log('Submitting comment for item:', item.id, 'with text:', commentText.value);
        
        const updatedResponse = await feedbackStore.addComment(item.id, commentText.value);
        // console.log('Received updated response:', updatedResponse);
        
        // Update local data
        const index = responses.value.findIndex(r => r.id === item.id);
        if (index !== -1) {
            responses.value[index] = updatedResponse;
            console.log('Updated local data:', responses.value[index]);
        } else {
            console.warn('Could not find item to update:', item.id);
        }
        
        // Reset state
        editingComment.value = null;
        commentText.value = '';
    } catch (err) {
        console.error('Error submitting comment:', err);
        error.value = 'Failed to submit comment: ' + err.message;
    } finally {
        submittingComment.value = null;
    }
};

onMounted(() => {
    loadResponses();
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
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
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

@keyframes spin {
    to {
        transform: rotate(360deg);
    }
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

.likes {
    color: #28a745;
}

.dislikes {
    color: #dc3545;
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

    .pagination-controls {
        flex-direction: column;
        gap: 15px;
    }
    
    .page-info {
        order: -1;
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
</style>