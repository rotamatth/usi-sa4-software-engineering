import { defineStore } from 'pinia'

export const useTopicsStore = defineStore('topics', {
    state: () => ({
        topics: [],
        currentTopic: null,
        loading: false,
        error: null
    }),
    
    getters: {
        getTopicById: (state) => (id) => {
            return state.topics.find(topic => topic.id === id)
        }
    },

    actions: {
        // Fetch all topics
        async fetchTopics() {
            this.loading = true
            this.error = null
            try {
                const res = await fetch('http://localhost:8080/topics')
                if (!res.ok) throw new Error('Failed to fetch topics')
                const data = await res.json()
                // Map backend data to frontend model with additional UI-specific fields
                this.topics = data.map((topic, index) => ({
                    ...topic,
                    completion: this.calculateCompletion(topic.items),
                    locked: index > 0 && this.calculateCompletion(data[index - 1]?.items || []) < 100,
                    imageUrl: this.getTopicImage(topic.name)
                }))
            } catch (error) {
                console.error('Error fetching topics:', error)
                this.error = error.message
            } finally {
                this.loading = false
            }
        },

        // Fetch a single topic by ID
        async fetchTopicById(id) {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`http://localhost:8080/topics/${id}`)
                if (!res.ok) throw new Error('Failed to fetch topic details')
                const data = await res.json()
                this.currentTopic = {
                    ...data,
                    completion: this.calculateCompletion(data.items),
                    locked: false, // Individual topic view is never locked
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
                const res = await fetch('http://localhost:8080/topics', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        name: topicData.name
                    })
                })
                if (!res.ok) throw new Error('Failed to create topic')
                const data = await res.json()
                const newTopic = {
                    ...data,
                    completion: 0,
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
                const res = await fetch(`http://localhost:8080/topics/${topicId}/${itemIndex}`)
                if (!res.ok) throw new Error('Failed to fetch exercise')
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
        async createEmptyExercise(topicId) {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`http://localhost:8080/topics/${topicId}/createEmptyExercise`, {
                    method: 'POST'
                })
                if (!res.ok) throw new Error('Failed to create exercise')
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
        calculateCompletion(items = []) {
            if (!items.length) return 0
            const completedItems = items.filter(item => item.completed).length
            return Math.round((completedItems / items.length) * 100)
        },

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
        }
    }
}) 