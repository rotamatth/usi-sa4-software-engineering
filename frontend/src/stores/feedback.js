import { defineStore } from 'pinia'
import { ref } from 'vue'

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
        }
    },
    actions: {
        async fetchFeedback(attemptId) {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`http://localhost:8080/attempts/${attemptId}`, {
                    method: 'GET',
                    credentials: 'include',
                })

                if (!res.ok) {
                    throw new Error(`Failed to fetch feedback: ${res.status}`)
                }

                const data = await res.json()
                this.feedbackData = data

                // Add isCorrect to every question data
                const checked = data.checkedAnswers || []
                this.feedback = data.answers.map((item, index) => ({
                    ...item,
                    isCorrect: checked[index] === true
                }))
            } catch (error) {
                console.error('Error fetching feedback:', error)
                this.error = error.message
            } finally {
                this.loading = false
            }
        }
    }
})
