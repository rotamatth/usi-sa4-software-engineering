<template>
  <div class="ask-ai-tool">
    <!-- Floating Toolbar -->
    <teleport to="body">
      <div v-if="showFloatingToolbar" class="floating-toolbar" :style="floatingToolbarStyle">
        <button @click="askAI" class="toolbar-button ask-button">
          <i class="pi pi-comments"></i> Ask AI
          <span v-if="hasExistingResponse" class="existing-badge">{{ existingQuestions.length }}</span>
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
          
          <!-- Existing Questions Section -->
          <div v-if="existingQuestions.length > 0" class="existing-questions-container">
            <h4>Previous Questions:</h4>
            <div class="existing-questions-list">
              <div 
                v-for="(item, index) in existingQuestions" 
                :key="index" 
                class="existing-question-item"
                @click="loadExistingResponse(item)"
              >
                <div class="question-preview">
                  <div class="question-title">
                    <i class="pi pi-question-circle"></i> {{ item.question }}
                  </div>
                  <div class="response-preview">
                    <i class="pi pi-comment"></i> {{ truncateText(item.response, 80) }}
                  </div>
                </div>
              </div>
            </div>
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
import { ref, onMounted, onBeforeUnmount, nextTick, watch } from 'vue';
import { askQuestionAboutMaterial, getSpecificUserResponses } from '@/services/AIService';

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
    },
    userId: {
      type: String,
      required: true
    },
    debug: {
      type: Boolean,
      default: false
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
    const cachedResponses = ref([]);
    const hasExistingResponse = ref(false);
    const existingQuestions = ref([]);
    
    // Dialog dragging variables
    const aiDialog = ref(null);
    const dialogPosition = ref({
      top: '50%',
      left: '50%',
      transform: 'translate(-50%, -50%)'
    });
    const isDragging = ref(false);
    const dragOffset = ref({ x: 0, y: 0 });
    
    // Load cached responses
    const loadCachedResponses = async () => {
      try {
        console.log('Loading cached responses for fileId:', props.fileId, 'userId:', props.userId);
        
        if (!props.fileId || !props.userId) {
          console.error('Missing fileId or userId for loading cached responses');
          return;
        }
        
        const responses = await getSpecificUserResponses(props.fileId, props.userId);
        console.log('API response for cached responses:', responses);
        
        if (!responses || !Array.isArray(responses)) {
          console.error('Invalid response format, expected array but got:', typeof responses);
          return;
        }
        
        cachedResponses.value = responses;
        console.log('Loaded user-specific cached responses:', responses.length, 'items');
        
        // Debug: Log the structure of the first response if available
        if (responses && responses.length > 0) {
          console.log('First response structure:', Object.keys(responses[0]));
          console.log('First response details:', responses[0]);
        } else {
          console.log('No cached responses found');
        }
      } catch (err) {
        console.error('Error loading user-specific cached responses:', err);
        error.value = `Failed to load previous questions: ${err.message}`;
      }
    };
    
    // Check for existing responses when selected text changes
    watch(selectedText, (newText) => {
      if (!newText) {
        hasExistingResponse.value = false;
        existingQuestions.value = [];
        return;
      }
      
      // Find responses that match the selected text (using similarity matching)
      const matchingResponses = cachedResponses.value.filter(response => {
        // strict match
        if (response.selectedText === newText) {
          return true;
        }
        
        // similarity matching
        // 1. length similarity check
        const lengthDiff = Math.abs(response.selectedText.length - newText.length);
        const lengthRatio = Math.min(response.selectedText.length, newText.length) / 
                           Math.max(response.selectedText.length, newText.length);
        
        // if the length difference is too large, directly exclude
        if (lengthRatio < 0.9) {
          return false;
        }
        
        // 2. content similarity check - use simple string similarity algorithm
        const similarity = calculateStringSimilarity(response.selectedText, newText);
        return similarity > 0.95; // 80% similarity is considered a match
      });
      
      if (matchingResponses.length > 0) {
        hasExistingResponse.value = true;
        existingQuestions.value = matchingResponses.map(r => ({
          question: r.userPrompt,
          response: r.response,
          id: r.id
        }));
        console.log('Found existing questions:', existingQuestions.value);
      } else {
        hasExistingResponse.value = false;
        existingQuestions.value = [];
      }
    });
    
    // calculate the similarity between two strings (0-1, 1 means completely the same)
    const calculateStringSimilarity = (str1, str2) => {
      // if the strings are the same, return 1
      if (str1 === str2) return 1.0;
      
      // if any of the strings are empty, return 0
      if (str1.length === 0 || str2.length === 0) return 0.0;
      
      // calculate the Levenshtein distance
      const levenshteinDistance = (s1, s2) => {
        const m = s1.length;
        const n = s2.length;
        
        // create the distance matrix
        const d = Array(m + 1).fill().map(() => Array(n + 1).fill(0));
        
        // initialize the first row and first column
        for (let i = 0; i <= m; i++) d[i][0] = i;
        for (let j = 0; j <= n; j++) d[0][j] = j;
        
        // fill the distance matrix
        for (let i = 1; i <= m; i++) {
          for (let j = 1; j <= n; j++) {
            const cost = s1[i - 1] === s2[j - 1] ? 0 : 1;
            d[i][j] = Math.min(
              d[i - 1][j] + 1,      // delete
              d[i][j - 1] + 1,      // insert
              d[i - 1][j - 1] + cost // replace
            );
          }
        }
        
        return d[m][n];
      };
      
      // calculate the distance
      const distance = levenshteinDistance(str1, str2);
      
      // calculate the similarity
      const maxLength = Math.max(str1.length, str2.length);
      return 1 - distance / maxLength;
    };
    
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
        let centerX = rect.left + (rect.width / 2);
        
        // check if in markdown container
        const markdownContainer = document.querySelector(props.container);
        const isMarkdown = markdownContainer && markdownContainer.contains(range.startContainer);
        
        if (props.debug) {
          console.log('Selection details:', {
            isMarkdown,
            originalRect: {
              left: rect.left,
              right: rect.right,
              top: rect.top,
              bottom: rect.bottom,
              width: rect.width,
              height: rect.height
            },
            centerX
          });
        }
        
        // get all client rects of the selection
        const rects = range.getClientRects();
        
        // Handle multi-line selection
        if (rect.width === 0 && rect.height > 0 && rects.length > 0) {
          if (isMarkdown && rects.length > 1) {
            // in markdown, for multi-line selection, calculate the center of the entire selection area
            // find the boundaries of the selection area
            let minLeft = Infinity;
            let maxRight = 0;
            let totalWidth = 0;
            
            // find the bottom position of the last line
            const lastRect = rects[rects.length - 1];
            const bottom = lastRect.bottom;
            
            // calculate the horizontal range of the entire selection area
            for (const r of rects) {
              if (r.left < minLeft) minLeft = r.left;
              if (r.right > maxRight) maxRight = r.right;
              totalWidth += r.width;
            }
            
            // calculate the center of the entire selection area
            centerX = minLeft + (maxRight - minLeft) / 2;
            
            // update the rect object
            rect = {
              bottom: bottom,
              left: minLeft,
              width: maxRight - minLeft,
              right: maxRight,
              // keep the original height and top position
              height: rect.height,
              top: rect.top
            };
            
            if (props.debug) {
              console.log('Markdown multi-line selection calculation:', {
                minLeft,
                maxRight,
                centerX,
                rectsCount: rects.length,
                adjustedRect: rect
              });
            }
          } else {
            // non-markdown or single-line selection
            const lastRect = rects[rects.length - 1];
            centerX = lastRect.left + (lastRect.width / 2);
            
            rect = {
              bottom: lastRect.bottom,
              left: lastRect.left,
              width: lastRect.width,
              height: lastRect.height,
              right: lastRect.right,
              top: lastRect.top
            };
            
            if (props.debug) {
              console.log('non-markdown or single-line selection:', {
                lastRect: {
                  left: lastRect.left,
                  right: lastRect.right,
                  width: lastRect.width
                },
                centerX
              });
            }
          }
        }
        
        // Position toolbar
        // set the vertical distance to 12px
        const verticalGap = 12;
        
        // calculate the horizontal position of the floating toolbar
        const toolbarWidth = 140; // the minimum width of the floating toolbar
        const screenWidth = window.innerWidth;
        
        // check if it will exceed the screen boundaries
        let horizontalPosition = centerX;
        let originalPosition = horizontalPosition;
        
        // if in markdown, ensure the floating toolbar is centered below the text
        if (isMarkdown) {
          // ensure the floating toolbar will not exceed the screen boundaries
          if (horizontalPosition - (toolbarWidth / 2) < 10) {
            // when close to the left boundary, adjust
            horizontalPosition = 10 + (toolbarWidth / 2);
          } else if (horizontalPosition + (toolbarWidth / 2) > screenWidth - 10) {
            // when close to the right boundary, adjust
            horizontalPosition = screenWidth - 10 - (toolbarWidth / 2);
          }
          
          // set the floating toolbar position - in markdown, centered below the text
          floatingToolbarStyle.value = {
            top: `${window.scrollY + rect.bottom + verticalGap}px`,
            left: `${window.scrollX + horizontalPosition - (toolbarWidth / 2)}px`,
          };
        } else {
          // non-markdown container's original logic
          if (horizontalPosition - (toolbarWidth / 2) < 10) {
            horizontalPosition = 10 + (toolbarWidth / 2);
          } else if (horizontalPosition + (toolbarWidth / 2) > screenWidth - 10) {
            horizontalPosition = screenWidth - 10 - (toolbarWidth / 2);
          }
          
          floatingToolbarStyle.value = {
            top: `${window.scrollY + rect.bottom + verticalGap}px`,
            left: `${window.scrollX + horizontalPosition - (toolbarWidth / 2)}px`,
          };
        }
        
        if (props.debug) {
          console.log('final floating toolbar position calculation:', {
            originalPosition,
            adjustedPosition: horizontalPosition,
            boundaryCheck: {
              leftBoundary: horizontalPosition - (toolbarWidth / 2) < 10,
              rightBoundary: horizontalPosition + (toolbarWidth / 2) > screenWidth - 10
            },
            finalStyle: floatingToolbarStyle.value
          });
        }
        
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
      
      // check if selected text has existing questions
      if (selectedText.value) {
        console.log('Checking existing responses for selected text:', selectedText.value);
        
        // use similarity matching instead of strict matching
        const matchingResponses = cachedResponses.value.filter(response => {
          // strict matching
          if (response.selectedText === selectedText.value) {
            return true;
          }
          
          // similarity matching
          const lengthRatio = Math.min(response.selectedText.length, selectedText.value.length) / 
                             Math.max(response.selectedText.length, selectedText.value.length);
          
          // if the length difference is too large, directly exclude
          if (lengthRatio < 0.8) {
            return false;
          }
          
          // content similarity check
          const similarity = calculateStringSimilarity(response.selectedText, selectedText.value);
          return similarity > 0.95; // 80% similarity is considered a match
        });
        
        if (matchingResponses.length > 0) {
          hasExistingResponse.value = true;
          existingQuestions.value = matchingResponses.map(r => ({
            question: r.userPrompt,
            response: r.response,
            id: r.id
          }));
          console.log('Found existing questions when opening dialog:', existingQuestions.value);
        }
      }
      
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
    
    // Load existing response
    const loadExistingResponse = (existingQuestion) => {
      question.value = existingQuestion.question;
      aiResponse.value = existingQuestion.response;
    };
    
    // Submit question to AI
    const submitQuestion = async () => {
      if (!selectedText.value || !question.value) {
        error.value = 'Please select text and enter a question';
        return;
      }
      
      // Check if we already have a cached response for this exact text and question
      const existingResponse = cachedResponses.value.find(r => {
        // strict matching
        if (r.selectedText === selectedText.value && r.userPrompt === question.value) {
          return true;
        }
        
        // similarity matching + same question
        if (r.userPrompt === question.value) {
          const similarity = calculateStringSimilarity(r.selectedText, selectedText.value);
          return similarity > 0.9; // for existing questions, require higher similarity (90%)
        }
        
        return false;
      });
      
      if (existingResponse) {
        console.log('Using existing response:', existingResponse);
        aiResponse.value = existingResponse.response;
        return;
      }
      
      loading.value = true;
      error.value = '';
      
      try {
        const data = {
          fileId: props.fileId,
          selectedText: selectedText.value,
          prompt: question.value,
          ownerUserId: props.userId
        };
        
        console.log('Submitting question with data:', data);
        
        const response = await askQuestionAboutMaterial(data);
        console.log('Received AI response:', response);
        
        aiResponse.value = response.response;
        
        // Add to cached responses
        const newCachedResponse = {
          id: response.id,
          selectedText: selectedText.value,
          userPrompt: question.value,
          response: response.response,
          ownerUserId: props.userId
        };
        
        cachedResponses.value.push(newCachedResponse);
        console.log('Added new response to cache:', newCachedResponse);
        
        // Update existing questions list
        existingQuestions.value.push({
          question: question.value,
          response: response.response,
          id: response.id
        });
        
        hasExistingResponse.value = true;
        console.log('Updated existing questions list:', existingQuestions.value);
        
        // Reload cached responses
        await loadCachedResponses();
      } catch (err) {
        error.value = `Error: ${err.message}`;
        console.error('Error submitting question:', err);
      } finally {
        loading.value = false;
      }
    };
    
    // Truncate text helper function
    const truncateText = (text, maxLength) => {
      if (text.length <= maxLength) return text;
      return text.substring(0, maxLength) + '...';
    };
    
    // Add event listeners when component is mounted
    onMounted(async () => {
      document.addEventListener('mouseup', handleTextSelection);
      document.addEventListener('mousemove', trackMousePosition);
      
      // Load cached responses when component is mounted
      await loadCachedResponses();
    });
    
    // Remove event listeners when component is unmounted
    onBeforeUnmount(() => {
      document.removeEventListener('mouseup', handleTextSelection);
      document.removeEventListener('mousemove', trackMousePosition);
      
      // Clean up drag event listeners if they exist
      document.removeEventListener('mousemove', handleDrag);
      document.removeEventListener('mouseup', stopDrag);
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
      hasExistingResponse,
      existingQuestions,
      loadExistingResponse,
      truncateText,
      calculateStringSimilarity
    };
  }
};
</script>

<style scoped>
.ask-ai-tool {
  position: relative;
}

/* Floating toolbar styles */
.floating-toolbar {
  position: fixed;
  background-color: white;
  border-radius: 30px; /* Rounded borders */
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 6px 12px;
  z-index: 9999;
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 8px;
  min-width: 140px;
  height: 40px;
  transition: all 0.2s ease;
  border: 1px solid #eaeaea;
  animation: fadeInUp 0.3s ease-out;
  transform-origin: bottom center;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(8px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.toolbar-button {
  background-color: transparent;
  border: none;
  border-radius: 20px;
  padding: 6px 12px;
  font-size: 0.9rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.2s;
  color: #555;
  flex: 1;
  justify-content: center;
  position: relative;
}

.existing-badge {
  position: absolute;
  top: -5px;
  right: -5px;
  background-color: #e74c3c;
  color: white;
  border-radius: 50%;
  width: 18px;
  height: 18px;
  font-size: 0.7rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-toolbar-button {
  background-color: transparent;
  border: none;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #999;
  font-size: 0.8rem;
  transition: all 0.2s;
  margin-left: 4px;
}

.close-toolbar-button:hover {
  background-color: #f0f0f0;
  color: #333;
}

.toolbar-button:hover {
  background-color: #f5f5f5;
  color: #333;
}

.ask-button:hover {
  color: #3498db;
}

/* AI dialog styles */
.ai-dialog {
  position: fixed;
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  width: 90%;
  max-width: 600px;
  max-height: 80vh;
  z-index: 1100;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.dialog-header {
  padding: 16px;
  border-bottom: 1px solid #e0e0e0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: move; /* Indicate draggable */
  background-color: #f8f9fa;
  user-select: none; /* Prevent text selection during drag */
}

.dialog-header h3 {
  margin: 0;
  font-size: 1.25rem;
  color: #2c3e50;
}

.close-button {
  background: none;
  border: none;
  font-size: 1.25rem;
  cursor: pointer;
  color: #6c757d;
  padding: 4px;
}

.dialog-body {
  padding: 16px;
  overflow-y: auto;
  max-height: calc(80vh - 60px);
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
  margin-top: 0;
}

.selected-text {
  font-size: 0.95rem;
  color: #2c3e50;
  line-height: 1.5;
  max-height: 100px;
  overflow-y: auto;
}

/* Existing questions styles */
.existing-questions-container {
  background-color: #f8f9fa;
  border-radius: 6px;
  padding: 10px;
  margin-bottom: 15px;
}

.existing-questions-container h4 {
  font-size: 0.9rem;
  color: #7f8c8d;
  margin-bottom: 8px;
  margin-top: 0;
}

.existing-questions-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 200px;
  overflow-y: auto;
}

.existing-question-item {
  background-color: #edf2f7;
  border-radius: 4px;
  padding: 10px 12px;
  cursor: pointer;
  transition: background-color 0.2s;
  border-left: 3px solid #3498db;
}

.existing-question-item:hover {
  background-color: #e2e8f0;
}

.question-preview {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.question-title {
  font-size: 0.9rem;
  color: #2c3e50;
  font-weight: 500;
  display: flex;
  align-items: flex-start;
  gap: 6px;
}

.question-title i {
  color: #3498db;
  font-size: 0.8rem;
  margin-top: 3px;
}

.response-preview {
  font-size: 0.8rem;
  color: #7f8c8d;
  white-space: normal;
  line-height: 1.4;
  display: flex;
  align-items: flex-start;
  gap: 6px;
}

.response-preview i {
  color: #27ae60;
  font-size: 0.8rem;
  margin-top: 2px;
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
  margin-bottom: 5px;
  transition: border-color 0.3s;
  box-sizing: border-box; /* make sure padding is included in width */
}

.question-input:focus {
  outline: none;
  border-color: #3498db;
}

.input-tip {
  font-size: 0.8rem;
  color: #7f8c8d;
  margin-bottom: 10px;
  text-align: right;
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
  margin-top: 0;
}

.ai-response {
  font-size: 1rem;
  color: #2c3e50;
  line-height: 1.6;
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