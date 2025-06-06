import { defineStore } from 'pinia'
import { ref } from 'vue'
import { useExerciseStore } from './exercise'

export const useFeedbackStore = defineStore('feedback', {
    state: () => ({
        feedback: [],  //for every question
        feedbackData: null, //all the data
        loading: false,
        error: null
    }),

    getters: {
        // the number of all questions
        totalQuestions: (state) => state.feedback.length,

        //the number of right questions
        correctCount: (state) =>
            state.feedback.filter(item => item.isCorrect).length,

        // calculate the score
        score: (state) => {
            const total = state.feedback.length
            if (total === 0) return 0
            return Math.round((state.feedback.filter(i => i.isCorrect).length / total) * 100)
        },

        // get exerciseId from feedback data
        exerciseId: (state) => state.feedbackData?.exerciseid || null
    },

    actions: {


        async fetchFeedback(attemptId) {
            this.loading = true
            this.error = null

            // console.log('Fetching feedback for attempt ID:', attemptId)


            try {
                if (!attemptId) {
                    throw new Error('Missing attempt ID')
                }

                // Try to handle both potential ID formats
                const cleanId = attemptId.trim()


                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/attempts/${cleanId}`, {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}`
                    },
                    credentials: 'include',
                    mode: 'cors'
                })

                // console.log('Response status:', res.status)

                if (!res.ok) {
                    // Try to get more error details
                    let errorMessage = `Failed to fetch feedback: ${res.status}`
                    try {
                        const errorText = await res.text()
                        console.error('Error response content:', errorText)
                        errorMessage += ` - ${errorText}`
                    } catch (textErr) {
                        console.error('Could not read error response:', textErr)
                    }

                    throw new Error(errorMessage)
                }

                const data = await res.json()
                // console.log('Feedback data received:', data)
                this.feedbackData = data

                // Add isCorrect and variantIndex to every question feedback item
                const checked = data.checkedAnswers || []
                const variantsAnsweredByStudent = data.variantsAnswered || [] // Get the list of variant indices

                this.feedback = data.answers.map((answerItem, index) => ({
                    ...answerItem, // Spread AnswerDTO properties (frontendValue, questionType)
                    isCorrect: checked[index]?.correct,
                    variantIndex: variantsAnsweredByStudent[index] // Add the variantIndex for this answer
                }))

                // Store the attempt ID in localStorage as a backup
                localStorage.setItem('currentAttemptId', cleanId)

                return data
            } catch (error) {
                console.error('Error fetching feedback:', error)
                this.error = error.message

                // Try fallback to localStorage if we have this data cached
                const cachedData = localStorage.getItem('lastFeedbackData')
                if (cachedData) {
                    try {
                        const parsedData = JSON.parse(cachedData)
                        console.log('Using cached feedback data:', parsedData)

                        this.feedbackData = parsedData
                        const checkedFromCache = parsedData.checkedAnswers || []
                        const variantsFromCache = parsedData.variantsAnswered || []
                        this.feedback = parsedData.answers.map((item, index) => ({
                            ...item,
                            isCorrect: checkedFromCache[index]?.correct,
                            variantIndex: variantsFromCache[index] // Also handle for cached data
                        }))

                        return parsedData
                    } catch (cacheErr) {
                        console.error('Error parsing cached data:', cacheErr)
                    }
                }

                throw error
            } finally {
                this.loading = false
            }
        },

        // Helper method to store feedback data in case we need it later
        storeFeedbackData(data) {
            if (data) {
                localStorage.setItem('lastFeedbackData', JSON.stringify(data))
                console.log('Stored feedback data in localStorage')
            }
        },

        // get AI response
        async generateAIResponse(attemptId, index) {
            try {
                const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/ai/generateResponse/${attemptId}/${index}`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}`
                    },
                    credentials: 'include',
                    mode: 'cors'
                })

                if (!response.ok) {
                    throw new Error('Failed to generate AI response')
                }

                const newResponse = await response.json()

                // renew aiResponses
                if (!this.feedbackData) {
                    this.feedbackData = {}
                }
                if (!this.feedbackData.aiResponses) {
                    this.feedbackData.aiResponses = []
                }
                this.feedbackData.aiResponses.push(newResponse)

                return newResponse
            } catch (error) {
                console.error('Error generating AI response:', error)
                throw error
            }
        },

        // thumbsUp
        async thumbsUp(aiId, userId) {
            try {
                const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/ai/${aiId}/thumbsUp?userId=${userId}`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}`
                    },
                    credentials: 'include',
                    mode: 'cors'
                })

                if (!response.ok) {
                    throw new Error('Failed to thumbs up')
                }

                const updatedResponse = await response.json()

                // renew ai response
                if (this.feedbackData?.aiResponses) {
                    const index = this.feedbackData.aiResponses.findIndex(r => r.id === aiId)
                    if (index !== -1) {
                        this.feedbackData.aiResponses[index] = updatedResponse
                    }
                }

                return updatedResponse
            } catch (error) {
                console.error('Error thumbs up:', error)
                throw error
            }
        },

        // thumbsDown
        async thumbsDown(aiId, userId) {
            try {
                const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/ai/${aiId}/thumbsDown?userId=${userId}`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}`
                    },
                    credentials: 'include',
                    mode: 'cors'
                })

                if (!response.ok) {
                    throw new Error('Failed to thumbs down')
                }

                const updatedResponse = await response.json()

                if (this.feedbackData?.aiResponses) {
                    const index = this.feedbackData.aiResponses.findIndex(r => r.id === aiId)
                    if (index !== -1) {
                        this.feedbackData.aiResponses[index] = updatedResponse
                    }
                }

                return updatedResponse
            } catch (error) {
                console.error('Error thumbs down:', error)
                throw error
            }
        },

        async getQuestionText(attemptId, index) {
            try {
                // Get feedback data, which contains the exerciseId and variantsAnswered by the student
                const feedbackData = await this.fetchFeedback(attemptId);
                const exerciseId = this.exerciseId; // Relies on fetchFeedback populating this from attemptData.exerciseid

                if (!exerciseId) {
                    console.error(`getQuestionText: Unable to obtain exercise ID after fetching attempt ${attemptId}`);
                    throw new Error('Unable to obtain exercise ID.');
                }

                if (!feedbackData || !feedbackData.variantsAnswered || feedbackData.variantsAnswered[index] === undefined) {
                    console.error(`getQuestionText: Unable to determine variant index for question at original index ${index} in attempt ${attemptId}. VariantsAnswered:`, feedbackData?.variantsAnswered);
                    throw new Error(`Unable to determine variant index for question (original index ${index}).`);
                }
                const variantIndexForThisQuestion = feedbackData.variantsAnswered[index];

                const exerciseStore = useExerciseStore(); 
                // Fetch the entire exercise structure. This might be inefficient if called many times,
                // but is robust if exerciseStore doesn't offer a finer-grained getter for specific variant text.
                const exercise = await exerciseStore.fetchExercise(exerciseId);

                if (!exercise || !exercise.questions || !exercise.questions[index]) {
                    console.error(`getQuestionText: Exercise data or question at original index ${index} not found for exercise ${exerciseId}. Exercise:`, exercise);
                    throw new Error(`Exercise data or question (original index ${index}) not found.`);
                }

                const questionData = exercise.questions[index]; // This is the VariableQuestion DTO
                if (!questionData.variants || !questionData.variants[variantIndexForThisQuestion]) {
                    console.error(`getQuestionText: Variant at index ${variantIndexForThisQuestion} for question ${index} (original) not found. Variants available:`, questionData.variants);
                    throw new Error(`Variant (index ${variantIndexForThisQuestion}) for question (original index ${index}) not found.`);
                }

                const questionVariant = questionData.variants[variantIndexForThisQuestion]; // This is the AbstractQuestion DTO
                if (!questionVariant || typeof questionVariant.text !== 'string') { // Check for presence and type of text
                    console.warn(`getQuestionText: Question text is missing or not a string for exercise ${exerciseId}, qIndex ${index}, vIndex ${variantIndexForThisQuestion}. Variant:`, questionVariant);
                    return 'Question text not available.'; 
                }
                return questionVariant.text;
            } catch (error) {
                console.error(`Error in getQuestionText for attempt ${attemptId}, answerIndex ${index}:`, error);
                return 'Error loading question text.'; // Return a user-friendly error message
            }
        },
        // Publish/Unpublish AI Answers
        async togglePublish(aiId, published) {
            try {
                const url = `${import.meta.env.VITE_BACKEND_BASE_URL}/ai/${aiId}/publish?published=${published}`;

                const response = await fetch(url, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}`
                    },
                    credentials: 'include',
                    mode: 'cors'
                });

                console.log('Response status:', response.status);

                if (!response.ok) {
                    const errorText = await response.text();
                    console.error('Server error response:', errorText);
                    throw new Error(`Failed to toggle publish status: ${response.status} - ${errorText}`);
                }

                const updatedResponse = await response.json();
                console.log('Server response data:', updatedResponse);
                return updatedResponse;
            } catch (error) {
                console.error('Error in togglePublish:', error);
                throw error;
            }
        },

        // Add or update comment
        async addComment(aiId, comment) {
            try {
                console.log('Adding comment:', { aiId, comment });
                const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/ai/${aiId}/addComment`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}`
                    },
                    credentials: 'include',
                    mode: 'cors',
                    body: JSON.stringify({ comment })
                });

                if (!response.ok) {
                    const errorText = await response.text();
                    console.error('Server error response:', errorText);
                    throw new Error(`Failed to add comment: ${response.status} - ${errorText}`);
                }

                const updatedResponse = await response.json();
                console.log('Server response:', updatedResponse);

                // Update the locally stored AI response
                if (this.feedbackData?.aiResponses) {
                    const index = this.feedbackData.aiResponses.findIndex(r => r.id === aiId);
                    if (index !== -1) {
                        this.feedbackData.aiResponses[index] = updatedResponse;
                    }
                }

                return updatedResponse;
            } catch (error) {
                console.error('Error adding comment:', error);
                throw error;
            }
        },

        // Update existing comment
        async updateComment(aiId, comment, index) {
            try {
                console.log('Updating comment:', { aiId, comment, index });
                const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/ai/${aiId}/updateComment?index=${index}`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}`
                    },
                    credentials: 'include',
                    mode: 'cors',
                    body: JSON.stringify({ comment: comment.trim() })
                });

                if (!response.ok) {
                    const errorText = await response.text();
                    console.error('Server error response:', errorText);
                    throw new Error(`Failed to update comment: ${response.status} - ${errorText}`);
                }

                const updatedResponse = await response.json();
                console.log('Server response:', updatedResponse);

                // Update the locally stored AI response
                if (this.feedbackData?.aiResponses) {
                    const index = this.feedbackData.aiResponses.findIndex(r => r.id === aiId);
                    if (index !== -1) {
                        this.feedbackData.aiResponses[index] = updatedResponse;
                    }
                }

                return updatedResponse;
            } catch (error) {
                console.error('Error updating comment:', error);
                throw error;
            }
        },

        // Get published AI responses
        async fetchPublishedResponses(attemptId, answerIndex) {
            try {
                const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/ai/publishedResponses/${attemptId}/${answerIndex}`, {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}`
                    },
                    credentials: 'include',
                    mode: 'cors'
                });

                if (!response.ok) {
                    throw new Error('Failed to fetch published responses');
                }

                const data = await response.json();
                return data;
            } catch (error) {
                console.error('Error fetching published responses:', error);
                throw error;
            }
        },
    }
})