/**
 * Highlight Service - Provides highlight-related operations
 * 
 * This service manages highlighted text in documents and interacts with the backend API
 */

const API_BASE_URL = 'http://localhost:8080';

/**
 * Save highlight information
 * @param {Object} highlight - Highlight information
 * @param {string} highlight.fileId - File ID
 * @param {string} highlight.selectedText - Selected text
 * @param {string} highlight.color - Highlight color
 * @param {string} highlight.xpath - XPath of the highlighted element
 * @returns {Promise<Object>} - Returns the saved highlight information
 */
export const saveHighlight = async (highlight) => {
  try {
    const response = await fetch(`${API_BASE_URL}/highlights`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      credentials: 'include',
      body: JSON.stringify({
        fileId: highlight.fileId,
        selectedText: highlight.selectedText,
        color: highlight.color || 'yellow',
        xpath: highlight.xpath
      })
    });

    if (!response.ok) {
      throw new Error(`Failed to save highlight: ${response.statusText}`);
    }

    return await response.json();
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
    const response = await fetch(`${API_BASE_URL}/highlights`, {
      credentials: 'include'
    });

    if (!response.ok) {
      throw new Error(`Failed to get highlights: ${response.statusText}`);
    }

    return await response.json();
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
    const response = await fetch(`${API_BASE_URL}/highlights/file/${fileId}`, {
      credentials: 'include'
    });

    if (!response.ok) {
      throw new Error(`Failed to get file highlights: ${response.statusText}`);
    }

    return await response.json();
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
    const response = await fetch(`${API_BASE_URL}/highlights/${id}`, {
      credentials: 'include'
    });

    if (!response.ok) {
      if (response.status === 404) {
        return null;
      }
      throw new Error(`Failed to get highlight: ${response.statusText}`);
    }

    return await response.json();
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
    const response = await fetch(`${API_BASE_URL}/highlights/${id}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
      },
      credentials: 'include',
      body: JSON.stringify(updatedData)
    });

    if (!response.ok) {
      if (response.status === 404) {
        return null;
      }
      throw new Error(`Failed to update highlight: ${response.statusText}`);
    }

    return await response.json();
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
    const response = await fetch(`${API_BASE_URL}/highlights/${id}`, {
      method: 'DELETE',
      credentials: 'include'
    });

    if (!response.ok) {
      throw new Error(`Failed to delete highlight: ${response.statusText}`);
    }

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
    const response = await fetch(`${API_BASE_URL}/highlights/file/${fileId}`, {
      method: 'DELETE',
      credentials: 'include'
    });

    if (!response.ok) {
      throw new Error(`Failed to delete file highlights: ${response.statusText}`);
    }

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
    const response = await fetch(`${API_BASE_URL}/highlights`, {
      method: 'DELETE',
      credentials: 'include'
    });

    if (!response.ok) {
      throw new Error(`Failed to clear all highlights: ${response.statusText}`);
    }

    return true;
  } catch (error) {
    console.error('Failed to clear all highlights:', error);
    return false;
  }
}; 