<template>
  <div class="public-ai-history-view">
    <main class="main-content">
      <div class="content-wrapper">
        <div class="history-container">
          <div class="header-section">
            <h1 class="page-title">
              <i class="pi pi-history"></i>
              Public Answers
            </h1>
            <button class="action-button back-button" @click="$router.go(-1)">
              <i class="pi pi-arrow-left"></i> Back
            </button>
          </div>

          <div v-if="loading" class="loading-container">
            <div class="loading-spinner"></div>
            <p>Loading public answers...</p>
          </div>

          <div v-else-if="error" class="error-container">
            <i class="pi pi-exclamation-triangle"></i>
            <p>{{ error }}</p>
          </div>

          <div v-else class="history-content">
            <div v-if="history.length === 0" class="empty-message">
              No public answers found for this file.
            </div>

            <div v-else>
              <div class="history-items">
                <div v-for="item in sortedHistory" :key="item.id" class="history-card">
                  <div class="card-body">
                    <div class="card-header">
                      <div class="publish-status published">
                        Public
                      </div>
                    </div>
                    <div class="question-section" v-if="item.userPrompt">
                      <h3>Question:</h3>
                      <p>{{ item.userPrompt }}</p>
                    </div>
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
                        👍 {{ item.likes || 0 }}
                      </button>
                      <button 
                        class="rating-button dislikes"
                        @click="handleThumbsDown(item)"
                        :disabled="loading"
                      >
                        👎 {{ item.dislikes || 0 }}
                      </button>
                    </div>
                    <div class="comment-section" v-if="item.comment && item.comment.length > 0">
                      <div class="section-header" @click="toggleComments(item.id)">
                        <h3>Comments ({{ item.comment.length }})</h3>
                        <i class="pi" :class="collapsedComments[item.id] ? 'pi-chevron-down' : 'pi-chevron-up'"></i>
                      </div>
                      <div v-show="!collapsedComments[item.id]" class="comments-list">
                        <div v-for="(comment, index) in item.comment" :key="index" class="comment-item">
                          <div class="comment-bubble">
                            <p class="comment-text">{{ comment }}</p>
                          </div>
                        </div>
                      </div>
                    </div>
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
import { ref, onMounted, computed } from 'vue';
import { useRoute } from 'vue-router';
import { useMaterialsStore } from '@/stores/materials';
import { useUsersStore } from '@/stores/users';

const route = useRoute();
const materialsStore = useMaterialsStore();
const usersStore = useUsersStore();
const fileId = route.params.fileId;

const history = ref([]);
const loading = ref(false);
const error = ref('');
const currentUserId = ref('');
const collapsedComments = ref({});

// Get current user id
const getCurrentUserId = async () => {
    try {
        const userResponse = await usersStore.getCurrentUser();
        console.log('User response from usersStore.getCurrentUser():', userResponse);

        let user = null;
        if (Array.isArray(userResponse) && userResponse.length > 0) {
            user = userResponse[0]; // Get the first user object from the array
            console.log('Extracted user object from array:', user);
        } else if (userResponse && typeof userResponse === 'object' && !Array.isArray(userResponse)) {
            // Handle case where it might sometimes return a single object (being robust)
            user = userResponse;
            console.log('Received single user object:', user);
        }

        if (user && user.id) {
            currentUserId.value = user.id;
            console.log('Current User ID set to:', currentUserId.value);
            return user.id;
        }
        console.warn('getCurrentUserId: User object or user.id not found. Processed user:', user);
        return null;
    } catch (err) {
        console.error('Error in publicResponseView > getCurrentUserId processing:', err);
        return null;
    }
};

// Sort responses by votes (likes - dislikes)
const sortedHistory = computed(() => {
    return [...history.value].sort((a, b) => {
        const aVotes = (a.likes || 0) - (a.dislikes || 0);
        const bVotes = (b.likes || 0) - (b.dislikes || 0);
        return bVotes - aVotes;
    });
});

// Handle thumbs up
const handleThumbsUp = async (item) => {
    console.log('Attempting thumbs up for item:', item, 'Current User ID:', currentUserId.value);
    if (!currentUserId.value) {
        console.error('User ID is not available. Cannot give thumbs up.');
        error.value = 'User information not available. Please log in again.';
        return;
    }
    if (!item || !item.id) {
        console.error('Item ID is not available. Cannot give thumbs up.');
        error.value = 'Cannot rate this item: Item ID missing.';
        return;
    }
    try {
        loading.value = true;
        const updatedResponse = await materialsStore.thumbsUp(item.id, currentUserId.value);
        console.log('Response from thumbsUp store action:', updatedResponse);
        const index = history.value.findIndex(h => h.id === item.id);
        if (index !== -1) {
            history.value[index] = updatedResponse;
            console.log('Updated history item:', history.value[index]);
        } else {
            console.warn('Item not found in history after thumbsUp, id:', item.id);
        }
    } catch (err) {
        console.error('Error giving thumbs up:', err);
        error.value = err.message || 'Failed to give thumbs up.';
    } finally {
        loading.value = false;
    }
};

// Handle thumbs down
const handleThumbsDown = async (item) => {
    console.log('Attempting thumbs down for item:', item, 'Current User ID:', currentUserId.value);
    if (!currentUserId.value) {
        console.error('User ID is not available. Cannot give thumbs down.');
        error.value = 'User information not available. Please log in again.';
        return;
    }
    if (!item || !item.id) {
        console.error('Item ID is not available. Cannot give thumbs down.');
        error.value = 'Cannot rate this item: Item ID missing.';
        return;
    }
    try {
        loading.value = true;
        const updatedResponse = await materialsStore.thumbsDown(item.id, currentUserId.value);
        console.log('Response from thumbsDown store action:', updatedResponse);
        const index = history.value.findIndex(h => h.id === item.id);
        if (index !== -1) {
            history.value[index] = updatedResponse;
            console.log('Updated history item:', history.value[index]);
        } else {
            console.warn('Item not found in history after thumbsDown, id:', item.id);
        }
    } catch (err) {
        console.error('Error giving thumbs down:', err);
        error.value = err.message || 'Failed to give thumbs down.';
    } finally {
        loading.value = false;
    }
};

const loadPublicHistory = async () => {
    try {
        loading.value = true;
        error.value = '';
        if (!fileId) {
            error.value = 'Invalid file ID';
            return;
        }
        const data = await materialsStore.fetchPublicAIHistory(fileId);
        history.value = data;
    } catch (err) {
        error.value = 'Failed to load public answers: ' + err.message;
        console.error('Error loading public answers:', err);
    } finally {
        loading.value = false;
    }
};

const toggleComments = (itemId) => {
  collapsedComments.value[itemId] = !collapsedComments.value[itemId];
};

onMounted(async () => {
    await getCurrentUserId();
    await loadPublicHistory();
});
</script>

<style scoped>
.public-ai-history-view {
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
.history-container {
  width: 100%;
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
  background-color: #28a745;
  color: white;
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

/* 新增的评论样式 */
.comment-section {
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #e9ecef;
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
  
  .comment-bubble {
    max-width: 90%;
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
  
  .comment-bubble {
    max-width: 100%;
  }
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

.comments-list {
  padding: 15px 0;
  transition: all 0.3s ease;
}
</style>