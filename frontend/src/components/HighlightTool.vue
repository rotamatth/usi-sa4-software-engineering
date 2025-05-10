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
  import { askQuestionAboutMaterial } from '@/services/AIService';
  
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
      const isProcessingEvent = ref(false); // Event processing flag
      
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
        // Skip if already processing an event
        if (isProcessingEvent.value) {
          isProcessingEvent.value = false;
          return;
        }
        
        const selection = window.getSelection();
        const selectedStr = selection.toString().trim();
        
        // Add debug logs
        console.log('Text selection event triggered:', {
          hasSelection: !!selection,
          selectedText: selectedStr,
          selectionLength: selectedStr.length,
          rangeCount: selection.rangeCount
        });
        
        if (selection && selectedStr && selection.rangeCount > 0 && isInContainer(selection)) {
          selectedText.value = selectedStr;
          selectedRange.value = selection.getRangeAt(0);
          
          // Check if selected text is already highlighted
          const node = selection.anchorNode;
          const parentElement = node.parentElement || node.parentNode;
          isHighlightedText.value = parentElement && parentElement.classList && 
                                    parentElement.classList.contains('highlight');
          
          // If it's highlighted text, save reference for later operations
          if (isHighlightedText.value) {
            highlightedElement.value = parentElement;
          }
          
          // Calculate floating toolbar position
          const range = selection.getRangeAt(0);
          let rect;
          
          // Handle multi-line text selection
          try {
            // First try to get the bounding rectangle of the entire selection
            rect = range.getBoundingClientRect();
            
            // If rectangle width is 0 but height is not 0, it might be a multi-line selection
            // In this case, we use all client rectangles in the selection to determine position
            if (rect.width === 0 && rect.height > 0) {
              console.log('Detected possible multi-line selection');
              const rects = range.getClientRects();
              if (rects.length > 0) {
                // Use the last rectangle (usually the bottom of the selection)
                const lastRect = rects[rects.length - 1];
                rect = {
                  bottom: lastRect.bottom,
                  left: lastRect.left,
                  width: lastRect.width,
                  height: lastRect.height,
                  right: lastRect.right,
                  top: lastRect.top
                };
                console.log('Using last rectangle of multi-line selection:', rect);
              }
            }
          } catch (e) {
            console.error('Error getting selection rectangle:', e);
            // If error, use a default rectangle
            rect = { width: 0, height: 0, top: 0, left: 0, bottom: 0, right: 0 };
          }
          
          console.log('Selection rectangle info:', {
            width: rect.width,
            height: rect.height,
            top: rect.top,
            left: rect.left,
            bottom: rect.bottom,
            right: rect.right
          });
          
          // Check if rect is valid
          if (rect.width === 0 && rect.height === 0) {
            // For special cases, use mouse position
            const mouseX = window.lastMouseX || window.innerWidth / 2;
            const mouseY = window.lastMouseY || window.innerHeight / 2;
            
            console.log('Using mouse position:', { mouseX, mouseY });
            
            floatingToolbarStyle.value = {
              top: `${mouseY + 10}px`,
              left: `${mouseX - 100}px`, // Center display
            };
          } else {
            // Normal case, display below the selection center
            const centerX = rect.left + (rect.width / 2);
            
            floatingToolbarStyle.value = {
              top: `${window.scrollY + rect.bottom + 10}px`,
              left: `${window.scrollX + centerX - 100}px`, // Center display
            };
            
            console.log('Using selection position:', { centerX, bottom: rect.bottom });
          }
          
          // Show floating toolbar
          showFloatingToolbar.value = true;
          // Hide question button
          showQuestionButton.value = false;
          
          console.log('Show floating toolbar:', floatingToolbarStyle.value, 'Is highlighted text:', isHighlightedText.value);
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
      const highlightText = () => {
        if (!selectedRange.value) return;
        
        const range = selectedRange.value;
        
        // Create highlight element
        const span = document.createElement('span');
        span.className = 'highlight highlight-yellow';
        span.setAttribute('title', 'Hover to ask questions');
        
        try {
          range.surroundContents(span);
          hideToolbar();
        } catch (e) {
          console.error('Highlight failed:', e);
          error.value = 'Cannot highlight selected text, it may span multiple elements';
        }
      };
      
      // Remove highlight
      const removeHighlight = () => {
        if (!highlightedElement.value) return;
        
        try {
          // Get parent node of the highlight element
          const parent = highlightedElement.value.parentNode;
          
          // Create document fragment, move highlight element's content to the fragment
          const fragment = document.createDocumentFragment();
          while (highlightedElement.value.firstChild) {
            fragment.appendChild(highlightedElement.value.firstChild);
          }
          
          // Replace highlight element with fragment
          parent.replaceChild(fragment, highlightedElement.value);
          
          // Hide toolbar
          hideToolbar();
          
          console.log('Highlight removed');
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
      onMounted(() => {
        document.addEventListener('mouseup', handleTextSelection);
        document.addEventListener('mousemove', trackMousePosition);
        document.addEventListener('mouseover', trackHighlightHover);
        document.addEventListener('click', handleHighlightClick);
        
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
        startDrag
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