import { defineStore } from 'pinia'
//import {createRouter as $router} from "vue-router/dist/vue-router.esm-browser.js";
import router from '../router/index' // Import your router instance

export const useExerciseStore = defineStore('exercise', {
    actions: {
        async fetchExercise(exerciseId) {
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exerciseId}`, {
                    method: 'GET',
                    credentials: 'include'
                })
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/attempts`, {
                    method: 'POST',
                    credentials: 'include',
                    headers: {
                        'Content-Type': 'application/json'
                    },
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
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exercise.id}/swapQuestions`, {
                    method: 'POST',
                    credentials: 'include',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({ first: firstIndex, second: secondIndex })
                });
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                    url = `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exercise.id}/addMultipleChoiceQuestion`;
                    break;
                case 'TRUE_FALSE':
                    url = `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exercise.id}/addTrueFalseQuestion`;
                    break;
                case 'SHORT_ANSWER':
                    url = `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exercise.id}/addShortAnswerQuestion`;
                    break;
            }
            try {
                const res = await fetch(url, {
                    method: 'POST',
                    credentials: 'include',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(questionData)
                });
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exercise.id}/deleteQuestion/${index}`, {
                    method: 'DELETE',
                    credentials: 'include',
                });
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exercise.id}/changeTitle?title=${newTitle}`, {
                    method: 'POST',
                    credentials: 'include',
                });
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exercise.id}/changeDescription?description=${newDescription}`, {
                    method: 'POST',
                    credentials: 'include',
                });
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return;
                    }
                    throw new Error('Network response was not ok');
                }
                exercise.description = newDescription;
            } catch (error) {
                console.error('Error updating exercise description:', error);
            }
        },
        async fetchAIAnswers(exerciseId) {
            try {
                const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/ai/${exerciseId}/getAllAnswers`, {
                    method: 'GET',
                    credentials: 'include',
                    headers: {
                        'Accept': 'application/json',
                        'Content-Type': 'application/json'
                    }
                });

                if (!response.ok) {
                    if (response.status === 401 || response.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return;
                    }
                    throw new Error('Failed to fetch AI responses');
                }

                return await response.json();
            } catch (error) {
                console.error('Error fetching AI answers:', error);
                throw error;
            }
        },
        async addVariant(questionData, questionIndex, exercise) {
            console.log('Adding variant to question', questionIndex, questionData);
            
            // set questionIndexForVariant parameter to mark this as a variant instead of a new question
            questionData.questionIndexForVariant = questionIndex;
            
            let url;
            switch (questionData.questionType) {
                case 'MULTIPLE_CHOICE':
                    url = `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exercise.id}/addMultipleChoiceQuestion`;
                    break;
                case 'TRUE_FALSE':
                    url = `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exercise.id}/addTrueFalseQuestion`;
                    break;
                case 'SHORT_ANSWER':
                    url = `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exercise.id}/addShortAnswerQuestion`;
                    break;
            }
            
            try {
                const res = await fetch(url, {
                    method: 'POST',
                    credentials: 'include',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(questionData)
                });
                
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return;
                    }
                    throw new Error('Network response was not ok');
                }
                
                const updatedExercise = await res.json();
                
                // update the exercise object with the new variant
                exercise.questions = updatedExercise.questions;
                
                return updatedExercise;
            } catch (error) {
                console.error('Error adding variant:', error);
                throw error;
            }
        },
        
        async deleteVariant(questionIndex, variantIndex, exercise) {
            console.log('Deleting variant', variantIndex, 'from question', questionIndex);
            
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exercise.id}/deleteQuestion/${questionIndex}?variantIndex=${variantIndex}`, {
                    method: 'DELETE',
                    credentials: 'include',
                });
                
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication failed, redirecting to login page');
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return;
                    }
                    throw new Error('Network response was not ok');
                }
                
                const updatedExercise = await res.json();
                
                // update the exercise object with the new variant
                exercise.questions = updatedExercise.questions;
                
                return updatedExercise;
            } catch (error) {
                console.error('Error deleting variant:', error);
                throw error;
            }
        },
        async generateAIVariant(exerciseId, questionIndex) {
            try {
                console.log('🚀 Starting AI variant generation API call, exerciseId:', exerciseId, 'questionIndex:', questionIndex);
                const res = await fetch(
                    `${import.meta.env.VITE_BACKEND_BASE_URL}/ai/${exerciseId}/generateVariant?index=${questionIndex}`,
                    {
                        method: 'POST',
                        credentials: 'include',
                        headers: {
                            'Accept': 'application/json',
                        },
                    }
                );
                console.log('📢 API response status:', res.status);
                
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        console.warn('⚠️ Authentication failed, redirecting to login page');
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return;
                    }
                    throw new Error('AI variant generation API request failed');
                }
                
                const result = await res.json(); // Returns VariableQuestion object
                console.log('✅ AI variant generation successful, raw data returned:', result);
                console.log('📋 API returned variant data structure:', {
                    commonText: result.commonText,
                    questionType: result.questionType,
                    variantsCount: result.allVariants ? result.allVariants.length : 0
                });
                
                // Convert backend data structure to frontend expected structure
                const adaptedResult = {
                    ...result,
                    type: result.questionType,  // Add type field expected by frontend
                    variants: result.allVariants || [],  // Map allVariants to variants field expected by frontend
                };
                
                console.log('🔄 Converted variant data structure:', {
                    commonText: adaptedResult.commonText,
                    type: adaptedResult.type,
                    questionType: adaptedResult.questionType,
                    variantsCount: adaptedResult.variants.length
                });
                
                return adaptedResult;
            } catch (error) {
                console.error('❌ AI variant generation failed:', error);
                throw error;
            }
        },
        async publishExercise(exerciseId, startTime, endTime) {
            try {
                let url = `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exerciseId}/closeDraftMode`;
                if (startTime) {
                    url += `?startTime=${encodeURIComponent(startTime)}`;
                }
                if (endTime) {
                    url += `&endTime=${encodeURIComponent(endTime)}`;
                }

                const response = await fetch(url, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        Accept: "application/json",
                        Origin: `${import.meta.env.VITE_FRONTEND_BASE_URL}`,
                    },
                    credentials: "include",
                    mode: "cors",
                });

                if (!response.ok) {
                    // If authentication error, redirect to login page
                    if (response.status === 401 || response.status === 403) {
                        window.location.href =
                            `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return;
                    }
                    throw new Error("Failed to publish exercise");
                }

                return await response.json();
            } catch (error) {
                console.error("Error publishing exercise:", error);
            }
        },
        async changeTime(exerciseId, startTime, endTime) {
            try {
                let url = `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exerciseId}/changeTime`;
                const params = new URLSearchParams();
                if (startTime) {
                    params.append('startTime', startTime);
                }
                if (endTime) {
                    params.append('endTime', endTime);
                }
                const queryString = params.toString();
                if (queryString) {
                    url += `?${queryString}`;
                }

                const response = await fetch(url, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        Accept: "application/json",
                        Origin: `${import.meta.env.VITE_FRONTEND_BASE_URL}`,
                    },
                    credentials: "include",
                    mode: "cors",
                });

                if (!response.ok) {
                    // If authentication error, redirect to login page
                    if (response.status === 401 || response.status === 403) {
                        window.location.href =
                            `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return;
                    }
                    throw new Error("Failed to change exercise time");
                }

                return await response.json();
            } catch (error) {
                console.error("Error changing exercise time:", error);
                throw error;
            }
        }
    }
})
