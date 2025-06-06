import { defineStore } from 'pinia'

export const useAttemptsStore = defineStore('attempts', {
  state: () => ({
    attempts: [],
    currentAttempt: null,
    loading: false,
    error: null
  }),
  
  getters: {
    getAttemptsByExerciseId: (state) => (exerciseId) => {
      return state.attempts.filter(attempt => attempt.exerciseid === exerciseId);
    },
    
    getAttemptById: (state) => (attemptId) => {
      return state.attempts.find(attempt => attempt.id === attemptId);
    }
  },
  
  actions: {
    async fetchUserAttempts(userId) {
      this.loading = true;
      this.error = null;
      
      try {
        const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/attempts/myattempts/${userId}`, {
          method: 'GET',
          credentials: 'include'
        });
        
        if (!response.ok) {
          throw new Error(`Failed to fetch attempts: ${response.status}`);
        }
        
        const data = await response.json();
        this.attempts = data;
        return data;
      } catch (error) {
        console.error('Error fetching attempts:', error);
        this.error = error.message || 'Failed to load attempts';
        throw error;
      } finally {
        this.loading = false;
      }
    },
    
    async fetchAttemptById(attemptId) {
      if (!attemptId) {
        console.error('No attempt ID provided');
        this.error = 'No attempt ID provided';
        return null;
      }
      
      this.loading = true;
      this.error = null;
      
      try {
        const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/attempts/${attemptId}`, {
          method: 'GET',
          credentials: 'include'
        });
        
        if (!response.ok) {
          throw new Error(`Failed to fetch attempt: ${response.status}`);
        }
        
        const data = await response.json();
        this.currentAttempt = data;
        return data;
      } catch (error) {
        console.error('Error fetching attempt:', error);
        this.error = error.message || 'Failed to load attempt';
        throw error;
      } finally {
        this.loading = false;
      }
    },
    async fetchUserAttemptsForExercise(userId, exerciseId) {
        if (!userId || !exerciseId) {
          console.error('Missing required parameters', { userId, exerciseId });
          this.error = 'Missing required parameters (user ID or exercise ID)';
          return [];
        }
        
        console.log(`Fetching attempts for user ID: ${userId} and exercise ID: ${exerciseId}`);
        this.loading = true;
        this.error = null;
        
        try {
          // Using the corrected endpoint format
          const endpoint = `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${userId}/${exerciseId}/attempts`;
          console.log(`Sending request to: ${endpoint}`);
          
          const response = await fetch(endpoint, {
            method: 'GET',
            headers: {
              'Content-Type': 'application/json',
              'Accept': 'application/json',
              'Origin': `${import.meta.env.VITE_BACKEND_BASE_URL}`
            },
            credentials: 'include',
            mode: 'cors'
          });
          
          console.log('Response status:', response.status);
          console.log('Response OK?', response.ok);
          
          if (!response.ok) {
            let errorMessage = `HTTP error! status: ${response.status}`;
            
            try {
              const errorText = await response.text();
              console.error('Error response content:', errorText);
              errorMessage += ` - ${errorText}`;
            } catch (textErr) {
              console.error('Could not read error response:', textErr);
            }
            
            throw new Error(errorMessage);
          }
          
          const data = await response.json();
          console.log('Attempts data received:', data);
          
          if (!Array.isArray(data)) {
            console.error('Expected array of attempts but got:', typeof data);
            throw new Error('Invalid data format received from server');
          }
          
          // Store these attempts
          const exerciseAttempts = data;
          
          // Update store state
          this.attempts = [...this.attempts.filter(a => a.exerciseid !== exerciseId), ...exerciseAttempts];
          
          return exerciseAttempts;
        } catch (error) {
          console.error('Error in fetchUserAttemptsForExercise:', error);
          this.error = error.message || 'Failed to load attempts';
          return [];
        } finally {
          this.loading = false;
        }
      },
    
    async createAttempt(attemptData) {
      this.loading = true;
      this.error = null;
      
      try {
        const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/attempts`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          credentials: 'include',
          body: JSON.stringify(attemptData)
        });
        
        if (!response.ok) {
          throw new Error(`Failed to create attempt: ${response.status}`);
        }
        
        const data = await response.json();
        
        // Add the new attempt to our store
        this.attempts.push(data);
        this.currentAttempt = data;
        
        return data;
      } catch (error) {
        console.error('Error creating attempt:', error);
        this.error = error.message || 'Failed to create attempt';
        throw error;
      } finally {
        this.loading = false;
      }
    },
    
    // Update an existing attempt with new data
    updateAttempt(attemptId, updatedData) {
      const index = this.attempts.findIndex(attempt => attempt.id === attemptId);
      if (index !== -1) {
        this.attempts[index] = { ...this.attempts[index], ...updatedData };
      }
      
      if (this.currentAttempt && this.currentAttempt.id === attemptId) {
        this.currentAttempt = { ...this.currentAttempt, ...updatedData };
      }
    },
    
    // Clear all attempts data (for logout, etc.)
    clearAttempts() {
      this.attempts = [];
      this.currentAttempt = null;
      this.loading = false;
      this.error = null;
    }
  }
});