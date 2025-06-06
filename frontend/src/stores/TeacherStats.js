import { defineStore } from 'pinia'

export const useExerciseStatsStore = defineStore('exerciseStats', {
    state: () => ({
        stats: null,   
        questionStats:null,  
        loading: false,
        error: null
    }),

    actions: {
        async fetchExerciseStats(exerciseId) {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exerciseId}/statistics`, {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json'
                    },
                    credentials: 'include'
                })

                if (!res.ok) {
                    throw new Error(`Failed to fetch stats for exercise ${exerciseId}`)
                }

                const data = await res.json()
                this.stats = data.statistic || null
                this.questionStats = data.questionStatistic || null
                console.log("Successful fetch",this.stats)
                console.log("Successful fetch question stats", this.questionStats)
                return this.stats
            } catch (error) {
                console.error('Error fetching exercise stats:', error)
                this.error = error.message || 'Failed to fetch exercise stats'
                return null
            } finally {
                this.loading = false
            }
        }
    }
})
