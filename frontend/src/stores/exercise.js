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
                if (!res.ok) throw new Error('Network response was not ok')
                const exercise = await res.json();
                return exercise;
            } catch (error) {
                console.error('Error fetching exercise:', error)
            }
        },
        async submitAttempt(attempt) {
            console.log('Submitting attempt:', attempt);
            try {
                const res = await fetch('http://localhost:8080/attempts', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    credentials: 'include',
                    body: JSON.stringify(attempt)
                });
                
                if (!res.ok) throw new Error('Network response was not ok');
                
                const returnAttempt = await res.json();
                console.log('Attempt submission successful, received:', returnAttempt);
                
                // Make sure we have a valid attempt ID before redirecting
                if (returnAttempt && returnAttempt.id) {
                    console.log('Redirecting to feedback with attempt ID:', returnAttempt.id);
                    // Return the attempt so the component can use it
                    return returnAttempt;
                } else {
                    console.error('No valid attempt ID returned from the server');
                    throw new Error('No valid attempt ID returned');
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
                if (!res.ok) throw new Error('Network response was not ok');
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
                if (!res.ok) throw new Error('Network response was not ok');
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
                if (!res.ok) throw new Error('Network response was not ok');
                exercise.questions.splice(index, 1);
            } catch (error) {
                console.error('Error removing question:', error);
            }
        },
    }
})
