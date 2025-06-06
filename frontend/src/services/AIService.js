/**
 * AI Service - Provides API calls related to AI
 */

/**
 * Ask AI a question about specific material
 * @param {Object} data - Object containing fileId, selectedText, prompt and ownerUserId
 * @returns {Promise<Object>} - Returns a Promise with the AI response
 */
export const askQuestionAboutMaterial = async (data) => {
  const formData = new FormData();
  formData.append('fileId', data.fileId);
  formData.append('selectedText', data.selectedText);
  formData.append('prompt', data.prompt);
  formData.append('ownerUserId', data.ownerUserId);

  const response = await fetch(`${import.meta.env.VITE_FRONTEND_BASE_URL_WITH_BACKEND}/ai/materialPrompt`, {
    method: 'POST',
    body: formData,
    credentials: 'include'
  });

  if (!response.ok) {
    throw new Error(`Request failed: ${response.statusText}`);
  }

  return await response.json();
};

/**
 * Get all public AI responses for a specific file
 * @param {string} fileId - File ID
 * @returns {Promise<Array>} - Returns a Promise with the list of public responses
 */
export const getPublicResponses = async (fileId) => {
  const response = await fetch(`${import.meta.env.VITE_FRONTEND_BASE_URL_WITH_BACKEND}/ai/getPublicResponses/${fileId}`, {
    method: 'GET',
    credentials: 'include'
  });

  if (!response.ok) {
    throw new Error(`Request failed: ${response.statusText}`);
  }

  return await response.json();
};

/**
 * Get all AI responses for a specific file (including private ones)
 * @param {string} fileId - File ID
 * @returns {Promise<Array>} - Returns a Promise with the list of responses
 */
export const getAIResponsesByFileId = async (fileId) => {
  const response = await fetch(`${import.meta.env.VITE_FRONTEND_BASE_URL_WITH_BACKEND}/ai/getAllResponses/${fileId}`, {
    method: 'GET',
    credentials: 'include'
  });

  if (!response.ok) {
    throw new Error(`Request failed: ${response.statusText}`);
  }

  return await response.json();
};

/**
 * Make an AI response public
 * @param {string} responseId - Response ID
 * @returns {Promise<Object>} - Returns a Promise with the operation result
 */
export const publishResponse = async (responseId) => {
  const response = await fetch(`${import.meta.env.VITE_FRONTEND_BASE_URL_WITH_BACKEND}/ai/responses/${responseId}/publish`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ published: true }),
    credentials: 'include'
  });

  if (!response.ok) {
    throw new Error(`Request failed: ${response.statusText}`);
  }

  return await response.json();
};

/**
 * Like an AI response
 * @param {string} responseId - Response ID
 * @returns {Promise<Object>} - Returns a Promise with the operation result
 */
export const likeResponse = async (responseId) => {
  const response = await fetch(`${import.meta.env.VITE_FRONTEND_BASE_URL_WITH_BACKEND}/ai/responses/${responseId}/like`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    credentials: 'include'
  });

  if (!response.ok) {
    throw new Error(`Request failed: ${response.statusText}`);
  }

  return await response.json();
};

/**
 * Dislike an AI response
 * @param {string} responseId - Response ID
 * @returns {Promise<Object>} - Returns a Promise with the operation result
 */
export const dislikeResponse = async (responseId) => {
  const response = await fetch(`${import.meta.env.VITE_FRONTEND_BASE_URL_WITH_BACKEND}/ai/responses/${responseId}/dislike`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    credentials: 'include'
  });

  if (!response.ok) {
    throw new Error(`Request failed: ${response.statusText}`);
  }

  return await response.json();
};

/**
 * Delete an AI response
 * @param {string} responseId - Response ID
 * @returns {Promise<Object>} - Returns a Promise with the operation result
 */
export const deleteAIResponse = async (responseId) => {
  const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/ai/responses/${responseId}`, {
    method: 'DELETE',
    credentials: 'include'
  });

  if (!response.ok) {
    throw new Error(`Request failed: ${response.statusText}`);
  }

  return await response.json();
};

/**
 * Get AI responses for a specific file and user
 * @param {string} fileId - File ID
 * @param {string} userId - User ID
 * @returns {Promise<Array>} - Returns a Promise with the list of responses for the specific user
 */
export const getSpecificUserResponses = async (fileId, userId) => {
  const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/ai/getSpecificUserResponses/${fileId}/${userId}`, {
    method: 'GET',
    credentials: 'include'
  });

  if (!response.ok) {
    throw new Error(`Request failed: ${response.statusText}`);
  }

  return await response.json();
}; 