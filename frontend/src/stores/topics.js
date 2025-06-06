import { defineStore } from 'pinia'

export const useTopicsStore = defineStore('topics', {
    state: () => ({
        topics: [],
        currentTopic: null,
        topicsCount: 0,
        loading: false,
        error: null,
        materials: {}, // Cache for materials by topic
    }),

    getters: {
        getTopicById: (state) => (id) => {
            return state.topics.find(topic => topic.id === id)
        },
        getMaterialsByTopicId: (state) => (topicId) => {
            return state.materials[topicId] || []
        }
    },

    actions: {
        // Fetch all topics
        async fetchTopics() {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics`,{
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}`
                    },
                    credentials: 'include',
                    mode: 'cors'
                })

                if (!res.ok) {
                    throw new Error(`HTTP error! status: ${res.status}`)
                }

                const data = await res.json()
                this.topics = data.map(topic => ({
                    ...topic,
                    // completion: this.calculateCompletion(topic.items),
                    locked: false,
                    imageUrl: this.getTopicImage(topic.name)
                }))

                // count all topics number
                this.topicsCount = data.length
            }
            catch (err) {
                console.error('Error fetching topics:', err)
                this.error = err.message
            } finally {
                this.loading = false
            }
        },

        // Fetch a single topic by ID
        async fetchTopicById(id) {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${id}`, {
                    credentials: 'include'
                })
                if (!res.ok) {
                    throw new Error(`HTTP error! status: ${res.status}`)
                }
                const data = await res.json()
                this.currentTopic = {
                    ...data,
                    // completion: this.calculateCompletion(data.items),
                    locked: false,
                    imageUrl: this.getTopicImage(data.name)
                }
                return this.currentTopic
            } catch (error) {
                console.error('Error fetching topic details:', error)
                this.error = error.message
                throw error
            } finally {
                this.loading = false
            }
        },

        // Create a new topic
        async createTopic(topicData) {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}`
                    },
                    credentials: 'include',
                    mode: 'cors',
                    body: JSON.stringify({
                        name: topicData.name
                    })
                })

                if (!res.ok) {
                    throw new Error(`HTTP error! status: ${res.status}`)
                }

                const data = await res.json()
                const newTopic = {
                    ...data,
                    // completion: 0,
                    locked: this.topics.length > 0,
                    imageUrl: this.getTopicImage(data.name)
                }
                this.topics.push(newTopic)
                return newTopic
            } catch (error) {
                console.error('Error creating topic:', error)
                this.error = error.message
                throw error
            } finally {
                this.loading = false
            }
        },

        // Get exercise from a topic
        async getTopicExercise(topicId, itemIndex) {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/${itemIndex}`, { credentials: 'include' }, {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}`
                    },
                    credentials: 'include',
                    mode: 'cors'
                })

                if (!res.ok) {
                    throw new Error(`HTTP error! status: ${res.status}`)
                }

                return await res.json()
            } catch (error) {
                console.error('Error fetching exercise:', error)
                this.error = error.message
                throw error
            } finally {
                this.loading = false
            }
        },

        // Create an empty exercise
        async createEmptyExercise(topicId, exerciseData) {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/createEmptyExercise`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}`
                    },
                    credentials: 'include',
                    mode: 'cors',
                    body: JSON.stringify(exerciseData)
                })

                if (!res.ok) {
                    throw new Error(`HTTP error! status: ${res.status}`)
                }

                return await res.json()
            } catch (error) {
                console.error('Error creating exercise:', error)
                this.error = error.message
                throw error
            } finally {
                this.loading = false
            }
        },

        // Calculate completion percentage based on items
        // calculateCompletion(items = []) {
        //     if (!items || !items.length) return 0;

        //     // Only count the completion of exercise
        //     const exercises = items.filter(item => item.type === 'exercise');
        //     if (!exercises.length) return 0;

        //     const completedExercises = exercises.filter(e => e.completed).length;
        //     return Math.round((completedExercises / exercises.length) * 100);
        // },

        // Get topic image based on topic name
        getTopicImage(topicName) {
            const imageMap = {
                'Frontend Basics': 'https://images.unsplash.com/photo-1621839673705-6617adf9e890?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80',
                'Vue Framework': 'https://images.unsplash.com/photo-1607799279861-4dd421887fb3?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80',
                'Backend Development': 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80',
                'Database': 'https://images.unsplash.com/photo-1544383835-bda2bc66a55d?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80',
                'Mobile Development': 'https://images.unsplash.com/photo-1526498460520-4c246339dccb?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80',
                'Cloud Deployment': 'https://images.unsplash.com/photo-1603695762547-fba8b88ac8ad?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80',
                'Project Practice': 'https://images.unsplash.com/photo-1522071820081-009f0129c71c?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80'
            }
            return imageMap[topicName] || 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80'
        },

        // Fetch materials for a specific topic
        async fetchMaterialsByTopicId(topicId) {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/materials`, { credentials: 'include' }, {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}`
                    },
                    credentials: 'include',
                    mode: 'cors'
                })

                if (!res.ok) {
                    throw new Error(`HTTP error! status: ${res.status}`)
                }

                const data = await res.json()
                // Update cache
                this.materials = {
                    ...this.materials,
                    [topicId]: data
                }
                return data
            } catch (error) {
                console.error('Error fetching materials:', error)
                this.error = error.message
                throw error
            } finally {
                this.loading = false
            }
        },

        // Fetch materials for all topics
        async fetchAllMaterials() {
            this.loading = true
            this.error = null
            try {
                // Ensure topics are loaded
                if (this.topics.length === 0) {
                    await this.fetchTopics()
                }

                // Fetch materials for all topics in parallel
                const promises = this.topics.map(topic =>
                    this.fetchMaterialsByTopicId(topic.id)
                )

                await Promise.all(promises)
            } catch (error) {
                console.error('Error fetching all materials:', error)
                this.error = error.message
                throw error
            } finally {
                this.loading = false
            }
        },

        // get the completion stage of a topic
        async fetchTopicCompletionStage(topicId, userId) {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/${userId}/completionStage`, { 
                    credentials: 'include'
                })

                if (!res.ok) {
                    throw new Error(`HTTP error! status: ${res.status}`)
                }

                return await res.json()
            } catch (error) {
                console.error('Error fetching topic completion stage:', error)
                this.error = error.message
                throw error
            } finally {
                this.loading = false
            }
        },

        // Fetch completed topic attempt stats for a given user
        async fetchTopicStats(userId) {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${userId}/topicStats`, {
                    credentials: 'include'
                })

                if (!res.ok) {
                    throw new Error(`HTTP error! status: ${res.status}`)
                }

                const rawStats = await res.json()

                // 转换为 [{ name: 'UserTesting', totalAttampts: 1 }, ...]
                const parsedStats = Object.entries(rawStats).map(([key, value]) => {
                    const nameMatch = key.match(/name=([^,]+)/)
                    const name = nameMatch ? nameMatch[1] : 'Unknown Topic'
                    return {
                        name,
                        totalAttampts: value
                    }
                })

                return parsedStats
            } catch (error) {
                console.error('Error fetching topic stats:', error)
                this.error = error.message
                return []
            } finally {
                this.loading = false
            }
        }



        
    }
})