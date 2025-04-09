import { defineStore } from 'pinia'

export const useTeacherTopicStore = defineStore('teacherTopic', {
  state: () => ({
    exercises: [],
    exerciseStats: {},
    loading: false,
    error: null,
    currentExerciseId: null
  }),

  getters: {
    getExerciseById: (state) => (id) => {
      if (!id) return null
      return state.exercises.find(exercise => exercise.id === id)
    },
    getExerciseStats: (state) => (exerciseId) => {
      if (!exerciseId) return { completed: 0, failed: 0 }
      return state.exerciseStats[exerciseId] || {
        completed: 0,
        failed: 0
      }
    },
    isLoading: (state) => state.loading,
    hasError: (state) => state.error !== null,
    errorMessage: (state) => state.error
  },

  actions: {
    async fetchExercises() {
      this.loading = true
      this.error = null
      try {
        // Check for cached data
        const cachedExercises = localStorage.getItem('cachedExercises')
        const cachedExerciseStats = localStorage.getItem('cachedExerciseStats')
        const cacheTimestamp = localStorage.getItem('exercisesCacheTimestamp')
        
        if (cachedExercises && cachedExerciseStats && cacheTimestamp && 
            (Date.now() - parseInt(cacheTimestamp)) < 3600000) {
          console.log('Using cached exercise data')
          this.exercises = JSON.parse(cachedExercises)
          this.exerciseStats = JSON.parse(cachedExerciseStats)
          this.loading = false
          return
        }

        // First, get all topics
        const topicsResponse = await fetch('http://localhost:8080/topics', {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            'Origin': 'http://localhost:3000'
          },
          credentials: 'include',
          mode: 'cors'
        })

        if (!topicsResponse.ok) {
          if (topicsResponse.status === 401 || topicsResponse.status === 403) {
            window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id'
            return
          }
          throw new Error(`HTTP error! status: ${topicsResponse.status}`)
        }

        const topics = await topicsResponse.json()
        
        // Get exercises for each topic
        const exercisesPromises = topics.map(async (topic) => {
          const response = await fetch(`http://localhost:8080/topics/${topic.id}/exercises`, {
            method: 'GET',
            headers: {
              'Content-Type': 'application/json',
              'Accept': 'application/json',
              'Origin': 'http://localhost:3000'
            },
            credentials: 'include',
            mode: 'cors'
          })
          
          if (!response.ok) {
            if (response.status === 401 || response.status === 403) {
              window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id'
              return
            }
            console.error(`Error fetching exercises for topic ${topic.id}: ${response.status}`)
            return []
          }
          
          const exercises = await response.json()
          return exercises.map(exercise => ({
            ...exercise,
            topicId: topic.id,
            topicName: topic.name
          }))
        })
        
        const exercisesResults = await Promise.all(exercisesPromises)
        this.exercises = exercisesResults.flat()

        // Fetch stats in parallel - only for exercises with valid IDs
        const validExercises = this.exercises.filter(exercise => exercise && exercise.id)
        console.log('Valid exercises with IDs:', validExercises.length)
        
        const statsPromises = validExercises.map(exercise => 
          fetch(`http://localhost:8080/exercises/${exercise.id}/stats`, {
            method: 'GET',
            headers: {
              'Content-Type': 'application/json',
              'Accept': 'application/json',
              'Origin': 'http://localhost:3000'
            },
            credentials: 'include',
            mode: 'cors'
          }).then(async response => {
            if (!response.ok) {
              if (response.status === 401 || response.status === 403) {
                window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id'
                return
              }
              console.error(`Error fetching stats for exercise ${exercise.id}: ${response.status}`)
              return { exerciseId: exercise.id, stats: { completed: 0, failed: 0 } }
            }
            const stats = await response.json()
            return { exerciseId: exercise.id, stats }
          }).catch(error => {
            console.error(`Failed to fetch stats for exercise ${exercise.id}:`, error)
            return { exerciseId: exercise.id, stats: { completed: 0, failed: 0 } }
          })
        )

        const statsResults = await Promise.all(statsPromises)
        statsResults.forEach(({ exerciseId, stats }) => {
          if (exerciseId) {
            this.exerciseStats[exerciseId] = stats
          }
        })

        // Update cache
        this.updateCache()

      } catch (error) {
        console.error('Failed to load exercise data:', error)
        this.error = error.message
      } finally {
        this.loading = false
      }
    },

    async addQuestion(exerciseId, questionType, questionData) {
      try {
        const endpoint = questionType === 'trueFalse' 
          ? `http://localhost:8080/exercises/${exerciseId}/addTrueFalseQuestion`
          : questionType === 'shortAnswer'
          ? `http://localhost:8080/exercises/${exerciseId}/addShortAnswerQuestion`
          : `http://localhost:8080/exercises/${exerciseId}/addMultipleChoiceQuestion`

        const response = await fetch(endpoint, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            'Origin': 'http://localhost:3000'
          },
          credentials: 'include',
          mode: 'cors',
          body: JSON.stringify(questionData)
        })

        if (!response.ok) {
          if (response.status === 401 || response.status === 403) {
            window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id'
            return
          }
          throw new Error(`HTTP error! status: ${response.status}`)
        }

        await response.json()
        await this.fetchExercises()
        this.updateCache()
      } catch (error) {
        console.error('Failed to add question:', error)
        throw error
      }
    },

    async deleteQuestion(exerciseId, questionIndex) {
      try {
        const response = await fetch(`http://localhost:8080/exercises/${exerciseId}/deleteQuestion/${questionIndex}`, {
          method: 'DELETE',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            'Origin': 'http://localhost:3000'
          },
          credentials: 'include',
          mode: 'cors'
        })

        if (!response.ok) {
          if (response.status === 401 || response.status === 403) {
            window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id'
            return
          }
          throw new Error(`HTTP error! status: ${response.status}`)
        }

        await response.json()
        await this.fetchExercises()
        this.updateCache()
      } catch (error) {
        console.error('Failed to delete question:', error)
        throw error
      }
    },

    async closeDraftMode(exerciseId) {
      try {
        const response = await fetch(`http://localhost:8080/exercises/${exerciseId}/closeDraftMode`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            'Origin': 'http://localhost:3000'
          },
          credentials: 'include',
          mode: 'cors'
        })

        if (!response.ok) {
          if (response.status === 401 || response.status === 403) {
            window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id'
            return
          }
          throw new Error(`HTTP error! status: ${response.status}`)
        }

        await response.json()
        await this.fetchExercises()
        this.updateCache()
      } catch (error) {
        console.error('Failed to close draft mode:', error)
        throw error
      }
    },

    async swapQuestions(exerciseId, firstIndex, secondIndex) {
      try {
        const response = await fetch(`http://localhost:8080/exercises/${exerciseId}/swapQuestions`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            'Origin': 'http://localhost:3000'
          },
          credentials: 'include',
          mode: 'cors',
          body: JSON.stringify({
            first: firstIndex,
            second: secondIndex
          })
        })

        if (!response.ok) {
          if (response.status === 401 || response.status === 403) {
            window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id'
            return
          }
          throw new Error(`HTTP error! status: ${response.status}`)
        }

        await response.json()
        await this.fetchExercises()
        this.updateCache()
      } catch (error) {
        console.error('Failed to swap questions:', error)
        throw error
      }
    },

    updateCache() {
      localStorage.setItem('cachedExercises', JSON.stringify(this.exercises))
      localStorage.setItem('cachedExerciseStats', JSON.stringify(this.exerciseStats))
      localStorage.setItem('exercisesCacheTimestamp', Date.now().toString())
      console.log('Exercise cache updated')
    },

    clearCache() {
      localStorage.removeItem('cachedExercises')
      localStorage.removeItem('cachedExerciseStats')
      localStorage.removeItem('exercisesCacheTimestamp')
    },

    setCurrentExerciseId(id) {
      this.currentExerciseId = id
    }
  }
}) 