/**
 * Highlight Service - Provides operations related to highlights
 * 
 * This service uses localStorage to store highlight information
 * In a real project, this could be replaced with API calls to save to a backend
 */

const HIGHLIGHT_STORAGE_KEY = 'document_highlights';

/**
 * Save highlight information
 * @param {Object} highlight - Highlight information
 * @param {string} highlight.id - Highlight ID
 * @param {string} highlight.fileId - File ID
 * @param {string} highlight.color - Highlight color
 * @param {string} highlight.text - Highlighted text
 * @param {string} highlight.xpath - XPath of the highlighted element
 * @param {string} highlight.timestamp - Creation time
 * @returns {Promise<Object>} - Returns a Promise with the saved highlight information
 */
export const saveHighlight = async (highlight) => {
  try {
    // Get existing highlights
    const highlights = await getAllHighlights();
    
    // Add new highlight
    highlights.push(highlight);
    
    // Save to localStorage
    localStorage.setItem(HIGHLIGHT_STORAGE_KEY, JSON.stringify(highlights));
    
    return highlight;
  } catch (error) {
    console.error('Failed to save highlight:', error);
    throw error;
  }
};

/**
 * Get all highlights
 * @returns {Promise<Array>} - Returns all highlight information
 */
export const getAllHighlights = async () => {
  try {
    const highlightsJson = localStorage.getItem(HIGHLIGHT_STORAGE_KEY);
    return highlightsJson ? JSON.parse(highlightsJson) : [];
  } catch (error) {
    console.error('Failed to get all highlights:', error);
    return [];
  }
};

/**
 * Get highlights for a specific file
 * @param {string} fileId - File ID
 * @returns {Promise<Array>} - Returns highlight information for the specific file
 */
export const getHighlights = async (fileId) => {
  try {
    const highlights = await getAllHighlights();
    return highlights.filter(h => h.fileId === fileId);
  } catch (error) {
    console.error(`Failed to get highlights for file (${fileId}):`, error);
    return [];
  }
};

/**
 * Get highlight by ID
 * @param {string} id - Highlight ID
 * @returns {Promise<Object|null>} - Returns highlight information, or null if not found
 */
export const getHighlightById = async (id) => {
  try {
    const highlights = await getAllHighlights();
    return highlights.find(h => h.id === id) || null;
  } catch (error) {
    console.error(`Failed to get highlight (${id}):`, error);
    return null;
  }
};

/**
 * Update highlight information
 * @param {string} id - Highlight ID
 * @param {Object} updatedData - Updated data
 * @returns {Promise<Object|null>} - Returns updated highlight information, or null if not found
 */
export const updateHighlight = async (id, updatedData) => {
  try {
    const highlights = await getAllHighlights();
    const index = highlights.findIndex(h => h.id === id);
    
    if (index === -1) return null;
    
    // Update highlight
    highlights[index] = { ...highlights[index], ...updatedData };
    
    // Save to localStorage
    localStorage.setItem(HIGHLIGHT_STORAGE_KEY, JSON.stringify(highlights));
    
    return highlights[index];
  } catch (error) {
    console.error(`Failed to update highlight (${id}):`, error);
    throw error;
  }
};

/**
 * Remove highlight by ID
 * @param {string} id - Highlight ID
 * @returns {Promise<boolean>} - Returns whether the deletion was successful
 */
export const removeHighlightById = async (id) => {
  try {
    const highlights = await getAllHighlights();
    const filteredHighlights = highlights.filter(h => h.id !== id);
    
    // Save to localStorage
    localStorage.setItem(HIGHLIGHT_STORAGE_KEY, JSON.stringify(filteredHighlights));
    
    return true;
  } catch (error) {
    console.error(`Failed to delete highlight (${id}):`, error);
    return false;
  }
};

/**
 * Remove all highlights for a specific file
 * @param {string} fileId - File ID
 * @returns {Promise<boolean>} - Returns whether the deletion was successful
 */
export const removeHighlightsByFileId = async (fileId) => {
  try {
    const highlights = await getAllHighlights();
    const filteredHighlights = highlights.filter(h => h.fileId !== fileId);
    
    // Save to localStorage
    localStorage.setItem(HIGHLIGHT_STORAGE_KEY, JSON.stringify(filteredHighlights));
    
    return true;
  } catch (error) {
    console.error(`Failed to delete highlights for file (${fileId}):`, error);
    return false;
  }
};

/**
 * Clear all highlights
 * @returns {Promise<boolean>} - Returns whether the clearing was successful
 */
export const clearAllHighlights = async () => {
  try {
    localStorage.removeItem(HIGHLIGHT_STORAGE_KEY);
    return true;
  } catch (error) {
    console.error('Failed to clear all highlights:', error);
    return false;
  }
}; 