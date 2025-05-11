<template>
    <div class="ask-ai-tool">
      <!-- Floating Toolbar -->
      <teleport to="body">
        <div v-if="showFloatingToolbar" class="floating-toolbar" :style="floatingToolbarStyle">
          <button @click="askAI" class="toolbar-button ask-button">
            <i class="pi pi-comments"></i> Ask AI
          </button>
          <button @click="hideToolbar" class="close-toolbar-button">
            <i class="pi pi-times"></i>
          </button>
        </div>
      </teleport>
  
      <!-- AI Q&A Dialog -->
      <teleport to="body">
        <div v-if="showAIDialog" class="ai-dialog" :style="dialogPosition" ref="aiDialog">
          <div class="dialog-header" @mousedown="startDrag">
            <h3>Ask AI</h3>
            <button @click="closeAIDialog" class="close-button">
              <i class="pi pi-times"></i>
            </button>
          </div>
          <div class="dialog-body">
            <div class="selected-text-container">
              <h4>Selected Text:</h4>
              <div class="selected-text">{{ selectedText }}</div>
            </div>
            <div class="input-container">
              <textarea
                v-model="question"
                class="question-input"
                placeholder="Enter your question about this text..."
                :disabled="loading"
                ref="questionInput"
                @keydown.ctrl.enter="submitQuestion"
              ></textarea>
              <button 
                @click="submitQuestion" 
                class="submit-button" 
                :disabled="loading || !question"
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
            </div>
          </div>
        </div>
      </teleport>
    </div>
  </template>
  
  <script>
  import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue';
  import { askQuestionAboutMaterial } from '@/services/AIService';
  
  export default {
    name: 'AskAITool',
    props: {
      fileId: {
        type: String,
        required: true
      },
      container: {
        type: String,
        default: '.markdown-viewer'
      }
    },
    setup(props) {
      // State variables
      const showFloatingToolbar = ref(false);
      const showAIDialog = ref(false);
      const selectedText = ref('');
      const selectedRange = ref(null);
      const floatingToolbarStyle = ref({});
      const question = ref('');
      const aiResponse = ref('');
      const loading = ref(false);
      const error = ref('');
      const questionInput = ref(null);
      const isProcessingEvent = ref(false);
      
      // Dialog dragging variables
      const aiDialog = ref(null);
      const dialogPosition = ref({
        top: '50%',
        left: '50%',
        transform: 'translate(-50%, -50%)'
      });
      const isDragging = ref(false);
      const dragOffset = ref({ x: 0, y: 0 });
      
      // Start drag operation
      const startDrag = (event) => {
        if (!aiDialog.value) return;
        
        // Only allow dragging from the header
        if (!event.target.closest('.dialog-header')) return;
        
        // Prevent text selection during drag
        event.preventDefault();
        
        // Get dialog element's current position
        const rect = aiDialog.value.getBoundingClientRect();
        
        // Calculate the offset between mouse position and dialog position
        dragOffset.value = {
          x: event.clientX - rect.left,
          y: event.clientY - rect.top
        };
        
        // Set dragging flag
        isDragging.value = true;
        
        // Change cursor style
        document.body.style.cursor = 'move';
        
        // Add event listeners for drag operations
        document.addEventListener('mousemove', handleDrag);
        document.addEventListener('mouseup', stopDrag);
      };
      
      // Handle drag movement
      const handleDrag = (event) => {
        if (!isDragging.value) return;
        
        // Calculate new position
        const x = event.clientX - dragOffset.value.x;
        const y = event.clientY - dragOffset.value.y;
        
        // Update dialog position with absolute coordinates
        dialogPosition.value = {
          top: `${y}px`,
          left: `${x}px`,
          transform: 'none' // Remove the centering transform
        };
      };
      
      // Stop drag operation
      const stopDrag = () => {
        isDragging.value = false;
        document.body.style.cursor = '';
        
        // Remove event listeners
        document.removeEventListener('mousemove', handleDrag);
        document.removeEventListener('mouseup', stopDrag);
      };
      
      // Handle text selection
      const handleTextSelection = () => {
        if (isProcessingEvent.value) {
          isProcessingEvent.value = false;
          return;
        }
        
        const selection = window.getSelection();
        const selectedStr = selection.toString().trim();
        
        if (selection && selectedStr && selection.rangeCount > 0 && isInContainer(selection)) {
          selectedText.value = selectedStr;
          selectedRange.value = selection.getRangeAt(0);
          
          // Calculate toolbar position
          const range = selection.getRangeAt(0);
          let rect = range.getBoundingClientRect();
          
          // Handle multi-line selection
          if (rect.width === 0 && rect.height > 0) {
            const rects = range.getClientRects();
            if (rects.length > 0) {
              const lastRect = rects[rects.length - 1];
              rect = {
                bottom: lastRect.bottom,
                left: lastRect.left,
                width: lastRect.width,
                height: lastRect.height,
                right: lastRect.right,
                top: lastRect.top
              };
            }
          }
          
          // Position toolbar
          const centerX = rect.left + (rect.width / 2);
          floatingToolbarStyle.value = {
            top: `${window.scrollY + rect.bottom + 10}px`,
            left: `${window.scrollX + centerX - 100}px`,
          };
          
          showFloatingToolbar.value = true;
        } else if (!selectedStr) {
          hideToolbar();
        }
      };
      
      // Track mouse position
      const trackMousePosition = (e) => {
        window.lastMouseX = e.clientX;
        window.lastMouseY = e.clientY;
      };
      
      // Check if selection is in the specified container
      const isInContainer = (selection) => {
        if (!selection.rangeCount) return false;
        
        // Check if in Markdown container
        const markdownContainer = document.querySelector(props.container);
        
        // Check if in PDF container
        const pdfContainer = document.querySelector('.pdf-viewer');
        
        const range = selection.getRangeAt(0);
        
        // Get start and end nodes of the selection
        const startContainer = range.startContainer;
        const endContainer = range.endContainer;
        
        // Check if both start and end nodes are in the same container
        const startInMarkdown = markdownContainer && markdownContainer.contains(startContainer);
        const endInMarkdown = markdownContainer && markdownContainer.contains(endContainer);
        const startInPdf = pdfContainer && pdfContainer.contains(startContainer);
        const endInPdf = pdfContainer && pdfContainer.contains(endContainer);
        
        // If both start and end nodes are in the same container, return true
        return (startInMarkdown && endInMarkdown) || (startInPdf && endInPdf);
      };
      
      // Hide toolbar
      const hideToolbar = () => {
        showFloatingToolbar.value = false;
      };
      
      // Ask AI
      const askAI = () => {
        showAIDialog.value = true;
        hideToolbar();
        
        // Reset dialog position to center when opening
        dialogPosition.value = {
          top: '50%',
          left: '50%',
          transform: 'translate(-50%, -50%)'
        };
        
        // Focus on question input
        nextTick(() => {
          if (questionInput.value) {
            questionInput.value.focus();
          }
        });
      };
      
      // Close AI dialog
      const closeAIDialog = () => {
        showAIDialog.value = false;
        question.value = '';
        aiResponse.value = '';
        error.value = '';
      };
      
      // Submit question to AI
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
        } catch (err) {
          error.value = `Error: ${err.message}`;
          console.error('Error submitting question:', err);
        } finally {
          loading.value = false;
        }
      };
      
      // Add event listeners when component is mounted
      onMounted(() => {
        document.addEventListener('mouseup', handleTextSelection);
        document.addEventListener('mousemove', trackMousePosition);
      });
      
      // Remove event listeners when component is unmounted
      onBeforeUnmount(() => {
        document.removeEventListener('mouseup', handleTextSelection);
        document.removeEventListener('mousemove', trackMousePosition);
      });
      
      return {
        showFloatingToolbar,
        showAIDialog,
        selectedText,
        floatingToolbarStyle,
        dialogPosition,
        question,
        aiResponse,
        loading,
        error,
        questionInput,
        aiDialog,
        hideToolbar,
        askAI,
        closeAIDialog,
        submitQuestion,
        startDrag,
      };
    },
  };
  </script>
  
  <style scoped>
  .ask-ai-tool {
    position: relative;
  }
  
  /* Floating toolbar */
  .floating-toolbar {
    position: absolute;
    z-index: 1000;
    background-color: var(--surface-card);
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    padding: 8px;
    display: flex;
    align-items: center;
    gap: 8px;
    animation: fadeIn 0.2s ease-out;
  }
  
  .toolbar-button {
    display: flex;
    align-items: center;
    gap: 6px;
    background-color: var(--primary-color);
    color: white;
    border: none;
    border-radius: 4px;
    padding: 6px 12px;
    cursor: pointer;
    font-size: 0.9rem;
    transition: background-color 0.2s;
  }
  
  .toolbar-button:hover {
    background-color: var(--primary-600);
  }
  
  .close-toolbar-button {
    background: none;
    border: none;
    color: var(--text-color-secondary);
    cursor: pointer;
    padding: 4px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: background-color 0.2s;
  }
  
  .close-toolbar-button:hover {
    background-color: var(--surface-hover);
  }
  
  .toolbar-divider {
    width: 1px;
    height: 20px;
    background-color: var(--surface-border);
  }
  
  /* AI Dialog */
  .ai-dialog {
    position: fixed;
    z-index: 1001;
    width: 500px;
    max-width: 90vw;
    background-color: var(--surface-card);
    border-radius: 8px;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
    display: flex;
    flex-direction: column;
    animation: scaleIn 0.2s ease-out;
  }
  
  .dialog-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    border-bottom: 1px solid var(--surface-border);
    cursor: move;
  }
  
  .dialog-header h3 {
    margin: 0;
    font-size: 1.1rem;
    color: var(--text-color);
  }
  
  .close-button {
    background: none;
    border: none;
    color: var(--text-color-secondary);
    cursor: pointer;
    padding: 4px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: background-color 0.2s;
  }
  
  .close-button:hover {
    background-color: var(--surface-hover);
  }
  
  .dialog-body {
    padding: 16px;
    display: flex;
    flex-direction: column;
    gap: 16px;
    max-height: 70vh;
    overflow-y: auto;
  }
  
  .selected-text-container {
    background-color: var(--surface-ground);
    border-radius: 6px;
    padding: 12px;
  }
  
  .selected-text-container h4 {
    margin: 0 0 8px 0;
    font-size: 0.9rem;
    color: var(--text-color-secondary);
  }
  
  .selected-text {
    font-size: 0.95rem;
    line-height: 1.5;
    color: var(--text-color);
    white-space: pre-wrap;
    max-height: 150px;
    overflow-y: auto;
  }
  
  .input-container {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  
  .question-input {
    width: 100%;
    height: 80px;
    padding: 10px;
    border: 1px solid var(--surface-border);
    border-radius: 6px;
    resize: vertical;
    font-family: inherit;
    font-size: 0.95rem;
    background-color: var(--surface-section);
    color: var(--text-color);
  }
  
  .question-input:focus {
    outline: none;
    border-color: var(--primary-color);
    box-shadow: 0 0 0 1px var(--primary-200);
  }
  
  .submit-button {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    background-color: var(--primary-color);
    color: white;
    border: none;
    border-radius: 6px;
    padding: 10px;
    cursor: pointer;
    font-size: 0.95rem;
    transition: background-color 0.2s;
  }
  
  .submit-button:hover:not(:disabled) {
    background-color: var(--primary-600);
  }
  
  .submit-button:disabled {
    background-color: var(--surface-300);
    cursor: not-allowed;
  }
  
  .error-message {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 10px;
    background-color: var(--red-50);
    border: 1px solid var(--red-200);
    border-radius: 6px;
    color: var(--red-700);
    font-size: 0.9rem;
  }
  
  .response-container {
    background-color: var(--surface-ground);
    border-radius: 6px;
    padding: 12px;
  }
  
  .response-container h4 {
    margin: 0 0 8px 0;
    font-size: 0.9rem;
    color: var(--text-color-secondary);
  }
  
  .ai-response {
    font-size: 0.95rem;
    line-height: 1.6;
    color: var(--text-color);
    white-space: pre-wrap;
  }
  
  /* Animations */
  @keyframes fadeIn {
    from {
      opacity: 0;
      transform: translateY(10px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }
  
  @keyframes scaleIn {
    from {
      opacity: 0;
      transform: translate(-50%, -50%) scale(0.9);
    }
    to {
      opacity: 1;
      transform: translate(-50%, -50%) scale(1);
    }
  }
  </style> 