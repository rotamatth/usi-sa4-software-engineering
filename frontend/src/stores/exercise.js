import {defineStore} from 'pinia'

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
            } catch (error) {
                console.error('Error submitting attempt:', error);
            }
        }
    }
})
