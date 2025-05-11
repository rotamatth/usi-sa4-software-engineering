<template>
    <div class="ai-history-view">
        <main class="main-content">
            <div class="content-wrapper">
                <div class="history-container">
                    <div class="header-section">
                        <h1 class="page-title">
                            <i class="pi pi-history"></i>
                            AI Interaction History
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

                        <div v-else class="history-items">
                            <div v-for="item in history" :key="item.id" class="history-card">
                                <div class="card-body">
                                    <div class="selected-text-section" v-if="item.selectedText">
                                        <h3>Selected Text:</h3>
                                        <p>{{ item.selectedText }}</p>
                                    </div>
                                    <div class="question-section" v-if="item.userPrompt">
                                        <h3>Question:</h3>
                                        <p>{{ item.userPrompt }}</p>
                                    </div>
                                    <div class="response-section">
                                        <h3>Response:</h3>
                                        <div class="response-content" v-html="item.response"></div>
                                    </div>
                                    <div class="rating-section" v-if="item.likes || item.dislikes">
                                        <span class="likes">👍 {{ item.likes }}</span>
                                        <span class="dislikes">👎 {{ item.dislikes }}</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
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

const loadHistory = async () => {
    try {
        loading.value = true;
        error.value = '';
        
        // print current fileId
        console.log('Current fileId:', fileId);
        
        if (!fileId) {
            error.value = "Invalid file ID";
            console.error('Error: fileId is missing or invalid');
            return;
        }
        
        // ensure get user id
        const userId = currentUserId.value || await getCurrentUserId();
        
        // call API to get history data
        const response = await materialsStore.fetchAIHistory(fileId, userId);
        history.value = response;
        
        // print history data
        console.log('AI History data:', response);
        
    } catch (err) {
        error.value = 'Failed to load AI history: ' + err.message;
        console.error('Error loading AI history:', err);
    } finally {
        loading.value = false;
    }
};

const formatDate = (timestamp) => {
    return new Date(timestamp).toLocaleString();
};

onMounted(async () => {
    if (!fileId) {
        error.value = "Invalid file ID";
        return;
    }
    
    // first get current user id
    await getCurrentUserId();
    
    // then load history
    loadHistory();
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
</style>