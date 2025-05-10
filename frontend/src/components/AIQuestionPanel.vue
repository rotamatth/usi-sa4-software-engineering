<template>
  <div class="ai-question-panel">
    <div class="panel-header">
      <h3>Ask AI</h3>
      <p class="panel-description">Select text and ask a question, AI will help answer your questions</p>
    </div>

    <div class="selected-text-container" v-if="selectedText">
      <h4>Selected Text:</h4>
      <div class="selected-text">{{ selectedText }}</div>
    </div>

    <div class="input-container">
      <textarea
        v-model="question"
        class="question-input"
        placeholder="Enter your question..."
        :disabled="loading || !selectedText"
      ></textarea>
      <button 
        @click="submitQuestion" 
        class="submit-button" 
        :disabled="loading || !question || !selectedText"
      >
        <i class="pi pi-send" v-if="!loading"></i>
        <i class="pi pi-spinner pi-spin" v-else></i>
        {{ loading ? 'Submitting...' : 'Submit Question' }}
      </button>
    </div>

    <div v-if="error" class="error-message">
      <i class="pi pi-exclamation-triangle"></i>
      {{ error }}
    </div>

    <div v-if="aiResponse" class="response-container">
      <h4>AI Response:</h4>
      <div class="ai-response">{{ aiResponse }}</div>
      <div class="response-actions">
        <button @click="publishResponse" class="action-button" :disabled="isPublished">
          <i class="pi pi-globe"></i> {{ isPublished ? 'Published' : 'Make Public' }}
        </button>
        <div class="rating-buttons">
          <button @click="rateResponse('like')" class="rating-button like">
            <i class="pi pi-thumbs-up"></i>
          </button>
          <button @click="rateResponse('dislike')" class="rating-button dislike">
            <i class="pi pi-thumbs-down"></i>
          </button>
        </div>
      </div>
    </div>

    <div v-if="showPublicResponses && publicResponses.length > 0" class="public-responses">
      <h4>Public Q&A:</h4>
      <div v-for="(response, index) in publicResponses" :key="index" class="public-response-item">
        <div class="question-text">Question: {{ response.userPrompt }}</div>
        <div class="response-text">Answer: {{ response.response }}</div>
        <div class="rating-info">
          <span class="likes"><i class="pi pi-thumbs-up"></i> {{ response.rating?.likes || 0 }}</span>
          <span class="dislikes"><i class="pi pi-thumbs-down"></i> {{ response.rating?.dislikes || 0 }}</span>
        </div>
      </div>
    </div>

    <button @click="togglePublicResponses" class="toggle-responses-button">
      {{ showPublicResponses ? 'Hide Public Q&A' : 'View Public Q&A' }}
    </button>
  </div>
</template>

<script>
import { ref, onMounted, watch, onBeforeUnmount } from 'vue';
import { 
  askQuestionAboutMaterial, 
  getPublicResponses, 
  publishResponse as publishAIResponse,
  likeResponse,
  dislikeResponse
} from '@/services/AIService';

export default {
  name: 'AIQuestionPanel',
  props: {
    fileId: {
      type: String,
      required: true
    }
  },
  setup(props) {
    const selectedText = ref('');
    const question = ref('');
    const aiResponse = ref('');
    const loading = ref(false);
    const error = ref('');
    const responseId = ref('');
    const isPublished = ref(false);
    const publicResponses = ref([]);
    const showPublicResponses = ref(false);

    // Listen for text selection events
    const handleTextSelection = () => {
      const selection = window.getSelection();
      if (selection && selection.toString().trim()) {
        selectedText.value = selection.toString().trim();
      }
    };

    // Submit question to backend
    const submitQuestion = async () => {
      if (!selectedText.value || !question.value) {
        error.value = 'Please select text and enter a question';
        return;
      }

      loading.value = true;
      error.value = '';

      try {
        const data = {
          fileId: props.fileId,
          selectedText: selectedText.value,
          prompt: question.value
        };
        
        const response = await askQuestionAboutMaterial(data);
        aiResponse.value = response.response;
        responseId.value = response.id;
        isPublished.value = false;
      } catch (err) {
        error.value = `Error: ${err.message}`;
        console.error('Error submitting question:', err);
      } finally {
        loading.value = false;
      }
    };

    // Make response public
    const publishResponse = async () => {
      if (!responseId.value) {
        error.value = 'No response to publish';
        return;
      }
      
      loading.value = true;
      try {
        await publishAIResponse(responseId.value);
        isPublished.value = true;
      } catch (err) {
        error.value = `Error publishing response: ${err.message}`;
        console.error('Error publishing response:', err);
      } finally {
        loading.value = false;
      }
    };

    // Rating functionality
    const rateResponse = async (type) => {
      if (!responseId.value) {
        error.value = 'No response to rate';
        return;
      }
      
      try {
        if (type === 'like') {
          await likeResponse(responseId.value);
        } else {
          await dislikeResponse(responseId.value);
        }
        // Can update local rating display here
      } catch (err) {
        console.error(`Error ${type} rating:`, err);
      }
    };

    // Get public responses
    const fetchPublicResponses = async () => {
      try {
        publicResponses.value = await getPublicResponses(props.fileId);
      } catch (err) {
        console.error('Error fetching public responses:', err);
      }
    };

    // Toggle showing public responses
    const togglePublicResponses = async () => {
      showPublicResponses.value = !showPublicResponses.value;
      if (showPublicResponses.value) {
        await fetchPublicResponses();
      }
    };

    // Add event listeners when component is mounted
    onMounted(() => {
      document.addEventListener('mouseup', handleTextSelection);
      document.addEventListener('touchend', handleTextSelection);
    });

    // Remove event listeners when component is unmounted
    onBeforeUnmount(() => {
      document.removeEventListener('mouseup', handleTextSelection);
      document.removeEventListener('touchend', handleTextSelection);
    });

    return {
      selectedText,
      question,
      aiResponse,
      loading,
      error,
      isPublished,
      publicResponses,
      showPublicResponses,
      submitQuestion,
      publishResponse,
      rateResponse,
      togglePublicResponses
    };
  }
};
</script>

<style scoped>
.ai-question-panel {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  padding: 20px;
  margin: 20px 0;
  max-width: 100%;
}

.panel-header {
  margin-bottom: 15px;
}

.panel-header h3 {
  font-size: 1.5rem;
  margin-bottom: 5px;
  color: #2c3e50;
}

.panel-description {
  color: #7f8c8d;
  font-size: 0.9rem;
}

.selected-text-container {
  background-color: #f8f9fa;
  border-radius: 6px;
  padding: 10px;
  margin-bottom: 15px;
  border-left: 4px solid #3498db;
}

.selected-text-container h4 {
  font-size: 0.9rem;
  color: #7f8c8d;
  margin-bottom: 5px;
}

.selected-text {
  font-size: 0.95rem;
  color: #2c3e50;
  line-height: 1.5;
  max-height: 100px;
  overflow-y: auto;
}

.input-container {
  margin-bottom: 15px;
}

.question-input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  resize: vertical;
  min-height: 80px;
  font-family: inherit;
  margin-bottom: 10px;
  transition: border-color 0.3s;
}

.question-input:focus {
  outline: none;
  border-color: #3498db;
}

.submit-button {
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 6px;
  padding: 10px 15px;
  font-size: 0.9rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: background-color 0.3s;
}

.submit-button:hover {
  background-color: #2980b9;
}

.submit-button:disabled {
  background-color: #bdc3c7;
  cursor: not-allowed;
}

.error-message {
  background-color: #ffebee;
  color: #e74c3c;
  padding: 10px;
  border-radius: 6px;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.response-container {
  background-color: #f0f7ff;
  border-radius: 6px;
  padding: 15px;
  margin-bottom: 15px;
}

.response-container h4 {
  font-size: 0.9rem;
  color: #7f8c8d;
  margin-bottom: 5px;
}

.ai-response {
  font-size: 1rem;
  color: #2c3e50;
  line-height: 1.6;
  margin-bottom: 15px;
}

.response-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid #e0e0e0;
  padding-top: 10px;
}

.action-button {
  background-color: #27ae60;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 8px 12px;
  font-size: 0.85rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
}

.action-button:disabled {
  background-color: #bdc3c7;
  cursor: not-allowed;
}

.rating-buttons {
  display: flex;
  gap: 10px;
}

.rating-button {
  background-color: #f8f9fa;
  border: 1px solid #ddd;
  border-radius: 4px;
  padding: 6px 10px;
  cursor: pointer;
}

.rating-button.like:hover {
  background-color: #e8f5e9;
  color: #27ae60;
}

.rating-button.dislike:hover {
  background-color: #ffebee;
  color: #e74c3c;
}

.public-responses {
  margin-top: 20px;
  border-top: 1px solid #e0e0e0;
  padding-top: 15px;
}

.public-responses h4 {
  font-size: 1rem;
  color: #2c3e50;
  margin-bottom: 10px;
}

.public-response-item {
  background-color: #f8f9fa;
  border-radius: 6px;
  padding: 12px;
  margin-bottom: 10px;
}

.question-text {
  font-weight: bold;
  margin-bottom: 5px;
  color: #2c3e50;
}

.response-text {
  margin-bottom: 8px;
  color: #34495e;
}

.rating-info {
  display: flex;
  gap: 15px;
  font-size: 0.85rem;
  color: #7f8c8d;
}

.toggle-responses-button {
  background-color: transparent;
  color: #3498db;
  border: 1px solid #3498db;
  border-radius: 4px;
  padding: 8px 12px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s;
}

.toggle-responses-button:hover {
  background-color: #3498db;
  color: white;
}
</style> 