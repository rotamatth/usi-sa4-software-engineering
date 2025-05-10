<template>
  <div class="highlight-list">
    <div class="list-header">
      <h3>Document Highlights</h3>
      <div class="header-actions">
        <button @click="exportHighlights" class="action-button export-button">
          <i class="pi pi-download"></i> Export
        </button>
        <button @click="clearHighlights" class="action-button clear-button">
          <i class="pi pi-trash"></i> Clear
        </button>
      </div>
    </div>
    
    <div v-if="loading" class="loading-state">
      <i class="pi pi-spin pi-spinner"></i>
      <span>Loading...</span>
    </div>
    
    <div v-else-if="highlights.length === 0" class="empty-state">
      <i class="pi pi-info-circle"></i>
      <span>No highlights found</span>
    </div>
    
    <div v-else class="highlights-container">
      <div 
        v-for="highlight in highlights" 
        :key="highlight.id" 
        class="highlight-item"
        :class="`highlight-item-${highlight.color}`"
      >
        <div class="highlight-content">
          <div class="highlight-text">{{ highlight.text }}</div>
          <div class="highlight-info">
            <span class="highlight-timestamp">{{ formatDate(highlight.timestamp) }}</span>
          </div>
        </div>
        <div class="highlight-actions">
          <button @click="scrollToHighlight(highlight)" class="action-icon">
            <i class="pi pi-search"></i>
          </button>
          <button @click="removeHighlight(highlight.id)" class="action-icon remove">
            <i class="pi pi-times"></i>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, watch } from 'vue';
import { getHighlights, removeHighlightById, clearAllHighlights } from '@/services/HighlightService';

export default {
  name: 'HighlightList',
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
    const highlights = ref([]);
    const loading = ref(true);
    
    // Load highlights
    const loadHighlights = async () => {
      loading.value = true;
      try {
        highlights.value = await getHighlights(props.fileId);
        // Sort by time, newest first
        highlights.value.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
      } catch (error) {
        console.error('Failed to load highlights:', error);
      } finally {
        loading.value = false;
      }
    };
    
    // Scroll to highlight position
    const scrollToHighlight = (highlight) => {
      try {
        // Find highlight element
        const highlightElement = document.querySelector(`[data-highlight-id="${highlight.id}"]`);
        
        if (highlightElement) {
          // Scroll to element position
          highlightElement.scrollIntoView({ behavior: 'smooth', block: 'center' });
          
          // Add flash effect
          highlightElement.classList.add('highlight-flash');
          setTimeout(() => {
            highlightElement.classList.remove('highlight-flash');
          }, 2000);
        } else {
          console.warn('Highlight element not found:', highlight.id);
        }
      } catch (error) {
        console.error('Failed to scroll to highlight:', error);
      }
    };
    
    // Remove highlight
    const removeHighlight = async (id) => {
      try {
        // Remove highlight from DOM
        const highlightElement = document.querySelector(`[data-highlight-id="${id}"]`);
        if (highlightElement) {
          const parent = highlightElement.parentNode;
          
          // Move highlight content's children to parent
          while (highlightElement.firstChild) {
            parent.insertBefore(highlightElement.firstChild, highlightElement);
          }
          
          // Remove highlight element
          parent.removeChild(highlightElement);
        }
        
        // Remove highlight from storage
        await removeHighlightById(id);
        
        // Reload highlight list
        await loadHighlights();
      } catch (error) {
        console.error('Failed to remove highlight:', error);
      }
    };
    
    // Clear all highlights
    const clearHighlights = async () => {
      if (!confirm('Are you sure you want to clear all highlights?')) return;
      
      try {
        // Remove all highlights from DOM
        const container = document.querySelector(props.container);
        if (container) {
          const highlightElements = container.querySelectorAll('.highlight');
          highlightElements.forEach(element => {
            const parent = element.parentNode;
            
            // Move highlight content's children to parent
            while (element.firstChild) {
              parent.insertBefore(element.firstChild, element);
            }
            
            // Remove highlight element
            parent.removeChild(element);
          });
        }
        
        // Clear all highlights from storage
        await clearAllHighlights();
        
        // Reload highlight list
        await loadHighlights();
      } catch (error) {
        console.error('Failed to clear highlights:', error);
      }
    };
    
    // Export highlights
    const exportHighlights = () => {
      try {
        // Create export data
        const exportData = {
          fileId: props.fileId,
          highlights: highlights.value,
          exportDate: new Date().toISOString()
        };
        
        // Convert to JSON
        const jsonData = JSON.stringify(exportData, null, 2);
        
        // Create download link
        const blob = new Blob([jsonData], { type: 'application/json' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `highlights-${props.fileId}-${new Date().toISOString().slice(0, 10)}.json`;
        
        // Trigger download
        document.body.appendChild(link);
        link.click();
        
        // Cleanup
        document.body.removeChild(link);
        URL.revokeObjectURL(url);
      } catch (error) {
        console.error('Failed to export highlights:', error);
      }
    };
    
    // Format date
    const formatDate = (dateString) => {
      try {
        const date = new Date(dateString);
        return date.toLocaleString();
      } catch (error) {
        return dateString;
      }
    };
    
    // Watch for fileId changes
    watch(() => props.fileId, () => {
      loadHighlights();
    });
    
    // Load highlights when component is mounted
    onMounted(() => {
      loadHighlights();
    });
    
    return {
      highlights,
      loading,
      scrollToHighlight,
      removeHighlight,
      clearHighlights,
      exportHighlights,
      formatDate
    };
  }
};
</script>

<style scoped>
.highlight-list {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  padding: 16px;
  margin: 20px 0;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.list-header h3 {
  margin: 0;
  font-size: 1.25rem;
  color: #2c3e50;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.action-button {
  background-color: #f8f9fa;
  border: 1px solid #ddd;
  border-radius: 4px;
  padding: 6px 10px;
  font-size: 0.85rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
  transition: all 0.2s;
}

.action-button:hover {
  background-color: #e9ecef;
}

.export-button {
  color: #3498db;
}

.clear-button {
  color: #e74c3c;
}

.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px 16px;
  color: #6c757d;
  gap: 12px;
}

.loading-state i,
.empty-state i {
  font-size: 24px;
}

.highlights-container {
  max-height: 400px;
  overflow-y: auto;
}

.highlight-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  border-radius: 6px;
  margin-bottom: 8px;
  transition: all 0.2s;
}

.highlight-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.highlight-item-yellow {
  background-color: rgba(255, 255, 0, 0.1);
  border-left: 4px solid rgba(255, 255, 0, 0.6);
}

.highlight-item-green {
  background-color: rgba(0, 255, 0, 0.1);
  border-left: 4px solid rgba(0, 255, 0, 0.6);
}

.highlight-item-blue {
  background-color: rgba(0, 191, 255, 0.1);
  border-left: 4px solid rgba(0, 191, 255, 0.6);
}

.highlight-content {
  flex: 1;
  overflow: hidden;
}

.highlight-text {
  font-size: 0.95rem;
  color: #2c3e50;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.highlight-info {
  font-size: 0.8rem;
  color: #7f8c8d;
}

.highlight-timestamp {
  font-style: italic;
}

.highlight-actions {
  display: flex;
  gap: 8px;
}

.action-icon {
  background: none;
  border: none;
  color: #6c757d;
  cursor: pointer;
  padding: 4px;
  font-size: 1rem;
  transition: color 0.2s;
}

.action-icon:hover {
  color: #3498db;
}

.action-icon.remove:hover {
  color: #e74c3c;
}

/* Flash effect */
:deep(.highlight-flash) {
  animation: highlight-flash-animation 2s;
}

@keyframes highlight-flash-animation {
  0% { box-shadow: 0 0 0 0 rgba(52, 152, 219, 0.7); }
  50% { box-shadow: 0 0 0 10px rgba(52, 152, 219, 0); }
  100% { box-shadow: 0 0 0 0 rgba(52, 152, 219, 0); }
}
</style> 