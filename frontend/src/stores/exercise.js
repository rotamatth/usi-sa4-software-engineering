// store/exercise.js
// This is a Vuex store module for managing exercise data and state

const state = {
    currentExercise: null,
    currentAttempt: null,
    userAnswers: [],
    questionStatus: [],
    currentQuestionIndex: 0,
    isLoading: false,
    error: null
  };
  
  const getters = {
    // Get the current question based on currentQuestionIndex
    currentQuestion: (state) => {
      if (!state.currentExercise || !state.currentExercise.questions) return null;
      return state.currentExercise.questions[state.currentQuestionIndex];
    },
    
    // Get completion statistics
    completedCount: (state) => {
      return state.questionStatus.filter(status => status === 'completed').length;
    },
    
    bookmarkedCount: (state) => {
      return state.questionStatus.filter(status => status === 'bookmarked').length;
    },
    
    notAttemptedCount: (state) => {
      return state.questionStatus.filter(status => status === 'not-attempted').length;
    },
    
    completionPercentage: (state, getters) => {
      if (!state.currentExercise || !state.currentExercise.questions || state.currentExercise.questions.length === 0) {
        return 0;
      }
      return Math.round((getters.completedCount / state.currentExercise.questions.length) * 100);
    },
    
    isCurrentQuestionBookmarked: (state) => {
      return state.questionStatus[state.currentQuestionIndex] === 'bookmarked';
    }
  };
  
  const mutations = {
    SET_CURRENT_EXERCISE(state, exercise) {
      state.currentExercise = exercise;
    },
    
    SET_ATTEMPT(state, attempt) {
      state.currentAttempt = attempt;
    },
    
    SET_LOADING(state, isLoading) {
      state.isLoading = isLoading;
    },
    
    SET_ERROR(state, error) {
      state.error = error;
    },
    
    SET_CURRENT_QUESTION_INDEX(state, index) {
      if (index >= 0 && state.currentExercise && index < state.currentExercise.questions.length) {
        state.currentQuestionIndex = index;
      }
    },
    
    INITIALIZE_QUESTION_STATUS(state) {
      if (state.currentExercise && state.currentExercise.questions) {
        state.questionStatus = state.currentExercise.questions.map(() => 'not-attempted');
      } else {
        state.questionStatus = [];
      }
    },
    
    INITIALIZE_USER_ANSWERS(state) {
      if (state.currentExercise && state.currentExercise.questions) {
        state.userAnswers = state.currentExercise.questions.map(question => {
          if (question.type === 'multichoice') {
            return new Set(); // for storing selected indices
          } else if (question.type === 'truefalse') {
            return null; // true, false, or null (not answered)
          } else if (question.type === 'shortanswer') {
            return ''; // empty string for short answer
          }
          return null;
        });
      } else {
        state.userAnswers = [];
      }
    },
    
    UPDATE_ANSWER(state, { index, answer }) {
      if (index >= 0 && index < state.userAnswers.length) {
        state.userAnswers[index] = answer;
        
        // Update question status to completed if it has a valid answer
        if (answer !== null && answer !== undefined) {
          if (
            (answer instanceof Set && answer.size > 0) || 
            (typeof answer === 'boolean') || 
            (typeof answer === 'string' && answer.trim().length > 0)
          ) {
            if (state.questionStatus[index] !== 'bookmarked') {
              state.questionStatus[index] = 'completed';
            }
          }
        }
      }
    },
    
    TOGGLE_BOOKMARK(state, index) {
      const idx = index !== undefined ? index : state.currentQuestionIndex;
      if (idx >= 0 && idx < state.questionStatus.length) {
        const currentStatus = state.questionStatus[idx];
        if (currentStatus === 'bookmarked') {
          // If already bookmarked, revert to previous status or not-attempted
          const answer = state.userAnswers[idx];
          const hasValidAnswer = (
            (answer instanceof Set && answer.size > 0) || 
            (typeof answer === 'boolean') || 
            (typeof answer === 'string' && answer.trim().length > 0)
          );
          
          state.questionStatus[idx] = hasValidAnswer ? 'completed' : 'not-attempted';
        } else {
          // If not bookmarked, set to bookmarked
          state.questionStatus[idx] = 'bookmarked';
        }
      }
    }
  };
  
  const actions = {
    // Fetch exercise data from API
    async fetchExercise({ commit }, exerciseId) {
      commit('SET_LOADING', true);
      try {
        // TODO: Replace with actual API call
        // const response = await api.getExercise(exerciseId);
        // const exercise = response.data;
        
        // For demonstration, using mock data
        // In a real implementation, this would be an API call
        console.log('Fetching exercise with ID:', exerciseId);
        
        // Simulate API delay
        await new Promise(resolve => setTimeout(resolve, 500));
        
        // Mock exercise data - this would come from the API
        const exercise = {
          id: exerciseId || 'exercise-123',
          title: 'Requirements Engineering/Categories-Exercise',
          description: 'Practice categorizing requirements',
          questions: [
            {
              id: 'q1',
              type: 'multichoice',
              text: 'Which of the following are functional requirements?',
              options: [
                'The system shall authenticate users',
                'The system shall respond within 2 seconds',
                'The system shall store customer data',
                'The system shall have 99.9% uptime'
              ],
              correctAnswer: [0, 2]
            },
            // Additional questions would be here...
            {
              id: 'q2',
              type: 'truefalse',
              text: 'Non-functional requirements specify what the system should do, not how it should do it.',
              correctAnswer: false
            },
            // More questions...
          ]
        };
        
        commit('SET_CURRENT_EXERCISE', exercise);
        commit('INITIALIZE_QUESTION_STATUS');
        commit('INITIALIZE_USER_ANSWERS');
        commit('SET_LOADING', false);
      } catch (error) {
        console.error('Error fetching exercise:', error);
        commit('SET_ERROR', 'Failed to load exercise. Please try again.');
        commit('SET_LOADING', false);
      }
    },
    
    // Create a new attempt
    async startAttempt({ commit, state }) {
      if (!state.currentExercise) return;
      
      try {
        // TODO: Replace with actual API call to create a new attempt
        // const response = await api.createAttempt({
        //   exerciseId: state.currentExercise.id
        // });
        // const attempt = response.data;
        
        // For demonstration, creating a mock attempt
        const attempt = {
          id: 'attempt-' + Date.now(),
          exerciseId: state.currentExercise.id,
          userId: 'current-user', // This would come from auth context
          status: 'in-progress',
          answers: []
        };
        
        commit('SET_ATTEMPT', attempt);
      } catch (error) {
        console.error('Error starting attempt:', error);
        commit('SET_ERROR', 'Failed to start attempt. Please try again.');
      }
    },
    
    // Update the answer for a question
    updateAnswer({ commit }, { index, answer }) {
      commit('UPDATE_ANSWER', { index, answer });
    },
    
    // Navigate to a specific question
    navigateToQuestion({ commit }, index) {
      commit('SET_CURRENT_QUESTION_INDEX', index);
    },
    
    // Toggle bookmark status for current or specified question
    toggleBookmark({ commit }, index) {
      commit('TOGGLE_BOOKMARK', index);
    },
    
    // Submit the entire exercise attempt
    async submitAttempt({ commit, state }) {
      if (!state.currentExercise || !state.currentAttempt) return;
      
      commit('SET_LOADING', true);
      try {
        // Format answers according to what backend expects
        const formattedAnswers = state.userAnswers.map((answer, index) => {
          const question = state.currentExercise.questions[index];
          
          let formattedAnswer;
          if (question.type === 'multichoice') {
            formattedAnswer = Array.from(answer); // Convert Set to Array for JSON serialization
          } else {
            formattedAnswer = answer;
          }
          
          return {
            questionId: question.id,
            type: question.type,
            answer: formattedAnswer
          };
        });
        
        // Prepare submission data
        const submission = {
          attemptId: state.currentAttempt.id,
          exerciseId: state.currentExercise.id,
          userId: state.currentAttempt.userId,
          answers: formattedAnswers
        };
        
        // TODO: Replace with actual API call
        // const response = await api.submitAttempt(submission);
        // const result = response.data;
        
        console.log('Submitting attempt:', submission);
        
        // Simulate API delay
        await new Promise(resolve => setTimeout(resolve, 1000));
        
        // Mock result
        const result = {
          id: state.currentAttempt.id,
          status: 'completed',
          score: 80, // This would come from backend evaluation
          feedback: 'Good job!'
        };
        
        commit('SET_LOADING', false);
        
        // Return the result so the component can handle navigation
        return result;
      } catch (error) {
        console.error('Error submitting attempt:', error);
        commit('SET_ERROR', 'Failed to submit attempt. Please try again.');
        commit('SET_LOADING', false);
        return null;
      }
    }
  };
  
  export default {
    namespaced: true,
    state,
    getters,
    mutations,
    actions
  };