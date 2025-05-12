import {defineStore} from 'pinia'
//import {createRouter as $router} from "vue-router/dist/vue-router.esm-browser.js";
import router from '../router/index' // Import your router instance

export const useExerciseStore = defineStore('exercise', {
    actions: {
        async fetchExercise(exerciseId) {
            try {
                const res = await fetch(`http://localhost:8080/exercises/${exerciseId}`, {
                    credentials: 'include',
                })
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                        return;
                    }
                    throw new Error('Network response was not ok');
                }
                const exercise = await res.json();
                return exercise;
            } catch (error) {
                console.error('Error fetching exercise:', error)
            }
        },
        async submitAttempt(attempt) {
            console.log('Submitting attempt:', attempt);
            
            // validate attempt data structure
            if (!attempt || !attempt.userid || !attempt.exerciseid || !Array.isArray(attempt.answers)) {
                console.error('submit attempt data structure error:', attempt);
                throw new Error('submit data structure error, please ensure all necessary information is filled');
            }
            
            try {
                const res = await fetch('http://localhost:8080/attempts', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    credentials: 'include',
                    body: JSON.stringify(attempt)
                });
                
                if (!res.ok) {
                    // try to read error message
                    let errorMessage = 'server return error: ' + res.status;
                    try {
                        const errorText = await res.text();
                        console.error('server error message:', errorText);
                        errorMessage += ' - ' + errorText;
                    } catch (e) {
                        console.error('cannot read error message:', e);
                    }
                    throw new Error(errorMessage);
                }
                
                const returnAttempt = await res.json();
                console.log('attempt submission successful, received:', returnAttempt);
                
                // Make sure we have a valid attempt ID before redirecting
                if (returnAttempt && returnAttempt.id) {
                    console.log('redirecting to feedback with attempt ID:', returnAttempt.id);
                    // Return the attempt so the component can use it
                    return returnAttempt;
                } else {
                    console.error('No valid attempt ID returned from the server');
                    throw new Error('server did not return a valid submission ID');
                }
            } catch (error) {
                console.error('Error submitting attempt:', error);
                throw error; // Rethrow so the component can handle it
            }
        },
        async swapQuestions(firstIndex, secondIndex, exercise) {
            try {
                const res = await fetch(`http://localhost:8080/exercises/${exercise.id}/swapQuestions`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    credentials: 'include',
                    body: JSON.stringify({first: firstIndex, second: secondIndex})
                });
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                        return;
                    }
                    throw new Error('Network response was not ok');
                }
                // Swap the questions in the local array
                const temp = exercise.questions[firstIndex];
                exercise.questions[firstIndex] = exercise.questions[secondIndex];
                exercise.questions[secondIndex] = temp;
            } catch (error) {
                console.error('Error swapping questions:', error);
            }
        },
        async addQuestion(questionData, exercise) {
            let url;
            switch (questionData.questionType) {
                case 'MULTIPLE_CHOICE':
                    url = `http://localhost:8080/exercises/${exercise.id}/addMultipleChoiceQuestion`;
                    break;
                case 'TRUE_FALSE':
                    url = `http://localhost:8080/exercises/${exercise.id}/addTrueFalseQuestion`;
                    break;
                case 'SHORT_ANSWER':
                    url = `http://localhost:8080/exercises/${exercise.id}/addShortAnswerQuestion`;
                    break;
            }
            try {
                const res = await fetch(url, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    credentials: 'include',
                    body: JSON.stringify(questionData)
                });
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                        return;
                    }
                    throw new Error('Network response was not ok');
                }
                const body = await res.json();
                exercise.questions.push(body.questions[body.questions.length - 1]);
            } catch (error) {
                console.error('Error adding question:', error);
            }
        },
        async removeQuestion(index, exercise) {
            try {
                const res = await fetch(`http://localhost:8080/exercises/${exercise.id}/deleteQuestion/${index}`, {
                    method: 'DELETE',
                    credentials: 'include',
                });
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                        return;
                    }
                    throw new Error('Network response was not ok');
                }
                exercise.questions.splice(index, 1);
            } catch (error) {
                console.error('Error removing question:', error);
            }
        },
        async updateExerciseTitle(newTitle, exercise) {
            try {
                const res = await fetch(`http://localhost:8080/exercises/${exercise.id}/changeTitle?title=${newTitle}`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    credentials: 'include',
                });
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                        return;
                    }
                    throw new Error('Network response was not ok');
                }
                exercise.title = newTitle;
            } catch (error) {
                console.error('Error updating exercise title:', error);
            }
        },
        async updateExerciseDescription(newDescription, exercise) {
            try {
                const res = await fetch(`http://localhost:8080/exercises/${exercise.id}/changeDescription?description=${newDescription}`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    credentials: 'include',
                });
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                        return;
                    }
                    throw new Error('Network response was not ok');
                }
                exercise.description = newDescription;
            } catch (error) {
                console.error('Error updating exercise description:', error);
            }
        },
        /**
         * Add a true/false variant to a question
         * @param {string} exerciseId - The ID of the exercise
         * @param {number} questionIndex - The index of the question to add a variant to
         * @param {Object} variantData - The variant data
         */
        async addTrueFalseVariant(exerciseId, questionIndex, variantData) {
            try {
                const response = await api.post(
                    `/exercises/${exerciseId}/questions/${questionIndex}/addTrueFalseVariant`,
                    variantData
                );
                return response.data;
            } catch (error) {
                console.error('Error adding true/false variant:', error);
                throw error;
            }
        },
        /**
         * Add a short answer variant to a question
         * @param {string} exerciseId - The ID of the exercise
         * @param {number} questionIndex - The index of the question to add a variant to
         * @param {Object} variantData - The variant data
         */
        async addShortAnswerVariant(exerciseId, questionIndex, variantData) {
            try {
                const response = await api.post(
                    `/exercises/${exerciseId}/questions/${questionIndex}/addShortAnswerVariant`,
                    variantData
                );
                return response.data;
            } catch (error) {
                console.error('Error adding short answer variant:', error);
                throw error;
            }
        },
        /**
         * Add a multiple choice variant to a question
         * @param {string} exerciseId - The ID of the exercise
         * @param {number} questionIndex - The index of the question to add a variant to
         * @param {Object} variantData - The variant data
         */
        async addMultipleChoiceVariant(exerciseId, questionIndex, variantData) {
            try {
                const response = await api.post(
                    `/exercises/${exerciseId}/questions/${questionIndex}/addMultipleChoiceVariant`,
                    variantData
                );
                return response.data;
            } catch (error) {
                console.error('Error adding multiple choice variant:', error);
                throw error;
            }
        },
        /**
         * Get all variants of a question
         * @param {string} exerciseId - The ID of the exercise
         * @param {number} questionIndex - The index of the question
         */
        async getQuestionVariants(exerciseId, questionIndex) {
            try {
                const response = await api.get(
                    `/exercises/${exerciseId}/questions/${questionIndex}/variants`
                );
                return response.data;
            } catch (error) {
                console.error('Error getting question variants:', error);
                throw error;
            }
        },
        /**
         * Delete a variant from a question
         * @param {string} exerciseId - The ID of the exercise
         * @param {number} questionIndex - The index of the question
         * @param {number} variantIndex - The index of the variant to delete
         */
        async deleteQuestionVariant(exerciseId, questionIndex, variantIndex) {
            try {
                const response = await api.delete(
                    `/exercises/${exerciseId}/questions/${questionIndex}/variants/${variantIndex}`
                );
                return response.data;
            } catch (error) {
                console.error('Error deleting question variant:', error);
                throw error;
            }
        }
    }
})
