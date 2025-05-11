<template>
    <div class="highlight-tool">
      <!-- Floating Toolbar -->
      <teleport to="body">
        <div v-if="showFloatingToolbar" class="floating-toolbar" :style="floatingToolbarStyle">
          <button @click="highlightAndAsk" class="toolbar-button highlight-ask-button">
            <i class="pi pi-comments"></i> {{ isHighlightedText ? 'Ask' : 'Highlight & Ask' }}
          </button>
          <div class="toolbar-divider"></div>
          <button v-if="isHighlightedText" @click="removeHighlight" class="toolbar-button remove-highlight-button">
            <i class="pi pi-trash"></i> Remove Highlight
          </button>
          <button v-else @click="highlightText" class="toolbar-button highlight-button">
            <i class="pi pi-pencil"></i> Highlight
          </button>
          <button @click="hideToolbar" class="close-toolbar-button">
            <i class="pi pi-times"></i>
          </button>
        </div>
      </teleport>
  
      <!-- Question Button for Highlighted Text -->
      <teleport to="body">
        <div v-if="showQuestionButton" class="question-button" :style="questionButtonStyle" @click="askAboutHighlighted">
          <i class="pi pi-question-circle"></i>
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
  import { askQuestionAboutMaterial, getAIResponsesByFileId, deleteAIResponse } from '@/services/AIService';
  
  export default {
    name: 'HighlightTool',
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
      const showQuestionButton = ref(false);
      const selectedText = ref('');
      const selectedRange = ref(null);
      const highlightedElement = ref(null);
      const floatingToolbarStyle = ref({});
      const questionButtonStyle = ref({});
      const question = ref('');
      const aiResponse = ref('');
      const loading = ref(false);
      const error = ref('');
      const questionInput = ref(null);
      const isHighlightedText = ref(false);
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
          
          // Check if selected text is already highlighted
          const node = selection.anchorNode;
          const parentElement = node.parentElement || node.parentNode;
          isHighlightedText.value = parentElement?.classList?.contains('highlight');
          
          if (isHighlightedText.value) {
            highlightedElement.value = parentElement;
          }
          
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
          showQuestionButton.value = false;
        } else if (!selectedStr) {
          hideToolbar();
        }
      };
      
      // Track mouse position
      const trackMousePosition = (e) => {
        window.lastMouseX = e.clientX;
        window.lastMouseY = e.clientY;
      };
      
      // Track mouse hover on highlighted elements
      const trackHighlightHover = (e) => {
        // Check if target is a highlight element
        if (e.target && e.target.classList && e.target.classList.contains('highlight')) {
          highlightedElement.value = e.target;
          const rect = e.target.getBoundingClientRect();
          
          // Set question button position to the right of the highlight element
          questionButtonStyle.value = {
            top: `${window.scrollY + rect.top}px`,
            left: `${window.scrollX + rect.right + 5}px`,
          };
          
          // Save highlighted text
          selectedText.value = e.target.textContent;
          
          // Show question button
          showQuestionButton.value = true;
        } else if (e.target && !e.target.classList.contains('highlight') && 
                  !e.target.classList.contains('question-button') &&
                  !e.target.closest('.question-button')) {
          // If mouse is not on highlight element or question button, hide question button
          showQuestionButton.value = false;
        }
      };
      
      // Handle click on highlighted text
      const handleHighlightClick = (e) => {
        // Check if target is a highlight element
        if (e.target && e.target.classList && e.target.classList.contains('highlight')) {
          // Check if there is text selection, if so, let handleTextSelection handle it
          const selection = window.getSelection();
          if (selection && selection.toString().trim()) {
            return;
          }
          
          // Set event processing flag to prevent mouseup event from duplicate processing
          isProcessingEvent.value = true;
          
          // Save highlight element reference
          highlightedElement.value = e.target;
          
          // Save highlighted text
          selectedText.value = e.target.textContent;
          
          // Set as highlighted text
          isHighlightedText.value = true;
          
          // Get click position
          const rect = e.target.getBoundingClientRect();
          
          // Set floating toolbar position
          floatingToolbarStyle.value = {
            top: `${window.scrollY + rect.bottom + 10}px`,
            left: `${window.scrollX + rect.left + (rect.width / 2) - 110}px`, // Center display
          };
          
          // Show floating toolbar
          showFloatingToolbar.value = true;
          
          // Hide question button
          showQuestionButton.value = false;
          
          // Stop event propagation
          e.stopPropagation();
          
          console.log('Clicked on highlighted text:', selectedText.value);
        }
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
        
        console.log('Check if selection is in container:', {
          startInMarkdown,
          endInMarkdown,
          startInPdf,
          endInPdf
        });
        
        // If both start and end nodes are in the same container, return true
        return (startInMarkdown && endInMarkdown) || (startInPdf && endInPdf);
      };
      
      // Hide toolbar
      const hideToolbar = () => {
        showFloatingToolbar.value = false;
      };
      
      // Highlight text
      const highlightText = async () => {
        if (!selectedRange.value) return;
        
        const range = selectedRange.value;
        const span = document.createElement('span');
        span.className = 'highlight highlight-yellow';
        span.setAttribute('data-selected-text', selectedText.value);
        span.setAttribute('title', 'Hover to ask questions');
        
        try {
          // save the highlight information to AIFileResponse
          const data = {
            fileId: props.fileId,
            selectedText: selectedText.value,
            prompt: 'Highlighted text'
          };
          
          const response = await askQuestionAboutMaterial(data);
          
          // set the ID of the highlight element
          span.setAttribute('data-highlight-id', response.id);
          
          // apply the highlight
          range.surroundContents(span);
          hideToolbar();
          
          console.log('Highlight saved:', response);
        } catch (e) {
          console.error('Highlight failed:', e);
          error.value = 'Cannot highlight selected text, may span multiple elements';
        }
      };
      
      // Remove highlight
      const removeHighlight = async () => {
        if (!highlightedElement.value) return;
        
        try {
          const selectedText = highlightedElement.value.getAttribute('data-selected-text');
          
          // remove the highlight from the DOM
          const parent = highlightedElement.value.parentNode;
          const fragment = document.createDocumentFragment();
          while (highlightedElement.value.firstChild) {
            fragment.appendChild(highlightedElement.value.firstChild);
          }
          parent.replaceChild(fragment, highlightedElement.value);
          
          // delete the highlight information from AIFileResponse
          if (selectedText) {
            const responses = await getAIResponsesByFileId(props.fileId);
            const highlightResponse = responses.find(r => r.selectedText === selectedText);
            if (highlightResponse) {
              await deleteAIResponse(highlightResponse.id);
            }
          }
          
          hideToolbar();
        } catch (e) {
          console.error('Failed to remove highlight:', e);
          error.value = 'Cannot remove highlight, operation failed';
        }
      };
      
      // Highlight and ask
      const highlightAndAsk = () => {
        // If it's already highlighted text, open AI dialog directly
        if (isHighlightedText.value) {
          askAI();
        } else {
          // First highlight text
          highlightText();
          // Then open AI dialog
          askAI();
        }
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
      
      // Ask about highlighted text
      const askAboutHighlighted = () => {
        if (highlightedElement.value) {
          selectedText.value = highlightedElement.value.textContent;
          askAI();
        }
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
      onMounted(async () => {
        document.addEventListener('mouseup', handleTextSelection);
        document.addEventListener('mousemove', trackMousePosition);
        document.addEventListener('mouseover', trackHighlightHover);
        document.addEventListener('click', handleHighlightClick);
        
        // 等待 DOM 完全加载
        await nextTick();
        // 加载保存的高亮
        await loadSavedHighlights();
        
        console.log('HighlightTool component mounted, event listeners set up');
      });
      
      // Remove event listeners when component is unmounted
      onBeforeUnmount(() => {
        document.removeEventListener('mouseup', handleTextSelection);
        document.removeEventListener('mousemove', trackMousePosition);
        document.removeEventListener('mouseover', trackHighlightHover);
        document.removeEventListener('click', handleHighlightClick);
        
        // Clean up drag event listeners if they exist
        document.removeEventListener('mousemove', handleDrag);
        document.removeEventListener('mouseup', stopDrag);
      });
      
      // add to setup function
      const loadSavedHighlights = async () => {
        try {
          console.log('Loading saved highlights for file:', props.fileId);
          const responses = await getAIResponsesByFileId(props.fileId);
          console.log('Loaded responses:', responses);
          
          responses.forEach(response => {
            if (response.selectedText) {
              try {
                // find the element containing the selected text
                const elements = document.querySelectorAll(props.container + ' *');
                elements.forEach(element => {
                  if (element.textContent.includes(response.selectedText)) {
                    // get all text nodes
                    const walker = document.createTreeWalker(
                      element,
                      NodeFilter.SHOW_TEXT,
                      null,
                      false
                    );
                    
                    let node;
                    let found = false;
                    let startNode = null;
                    let startOffset = 0;
                    let endNode = null;
                    let endOffset = 0;
                    let currentOffset = 0;
                    
                    // traverse all text nodes
                    while ((node = walker.nextNode())) {
                      const nodeText = node.textContent;
                      const nodeLength = nodeText.length;
                      
                      // if not found the start position
                      if (!startNode) {
                        const startPos = nodeText.indexOf(response.selectedText);
                        if (startPos !== -1) {
                          startNode = node;
                          startOffset = startPos;
                          endNode = node;
                          endOffset = startPos + response.selectedText.length;
                          found = true;
                          break;
                        }
                      }
                      
                      currentOffset += nodeLength;
                    }
                    
                    if (found) {
                      const span = document.createElement('span');
                      span.className = 'highlight highlight-yellow';
                      span.setAttribute('data-selected-text', response.selectedText);
                      span.setAttribute('data-highlight-id', response.id);
                      span.setAttribute('title', 'Hover to ask questions');
                      
                      const range = document.createRange();
                      range.setStart(startNode, startOffset);
                      range.setEnd(endNode, endOffset);
                      
                      range.surroundContents(span);
                      console.log('Restored highlight:', response.selectedText);
                    }
                  }
                });
              } catch (e) {
                console.error('Failed to restore highlight:', e);
              }
            }
          });
        } catch (error) {
          console.error('Failed to load saved highlights:', error);
        }
      };
      
      return {
        showFloatingToolbar,
        showAIDialog,
        showQuestionButton,
        selectedText,
        floatingToolbarStyle,
        questionButtonStyle,
        question,
        aiResponse,
        loading,
        error,
        questionInput,
        isHighlightedText,
        highlightText,
        highlightAndAsk,
        askAI,
        askAboutHighlighted,
        closeAIDialog,
        submitQuestion,
        hideToolbar,
        removeHighlight,
        // Drag-related
        aiDialog,
        dialogPosition,
        startDrag,
        // add to setup function
        loadSavedHighlights
      };
    }
  };
  </script>
  
  <style scoped>
  .highlight-tool {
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
    min-width: 220px;
    height: 40px;
    transition: all 0.2s ease;
    border: 1px solid #eaeaea;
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
  
  .highlight-button:hover {
    color: #f39c12;
  }
  
  .highlight-ask-button:hover {
    color: #3498db;
  }
  
  .remove-highlight-button:hover {
    color: #e74c3c;
  }
  
  .toolbar-divider {
    width: 1px;
    height: 24px;
    background-color: #eaeaea;
  }
  
  /* Question button for highlighted text */
  .question-button {
    position: fixed;
    width: 24px;
    height: 24px;
    background-color: #3498db;
    color: white;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    z-index: 9998;
    box-shadow: 0 2px 5px rgba(0, 0, 0, 0.2);
    transition: all 0.2s;
  }
  
  .question-button:hover {
    transform: scale(1.1);
    background-color: #2980b9;
  }
  
  /* Highlight color styles */
  .highlight-yellow, :deep(.highlight-yellow) {
    background-color: rgba(255, 255, 0, 0.3);
    cursor: help;
    border-bottom: 1px dotted #f39c12;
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
  </style> 