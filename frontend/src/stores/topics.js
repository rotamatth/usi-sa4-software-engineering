import { defineStore } from 'pinia'

export const useTopicsStore = defineStore('topics', {
    state: () => ({
        topics: [],
        currentTopic: null,
        loading: false,
        error: null,
<<<<<<< HEAD
        isLocalMode: false // Switch for local test mode
=======
        isLocalMode: true // Switch for local test mode
>>>>>>> 8af2e9ebb156b1c67fa4079ae02b2dd914816aef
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
                // Return test data if in local mode
                if (this.isLocalMode) {
                    this.topics = this.getMockTopics()
                    return
                }

                const res = await fetch('http://localhost:8080/topics', {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': 'http://localhost:3000'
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
                    completion: this.calculateCompletion(topic.items),
                    locked: false, // Calculate lock status based on backend data
                    imageUrl: this.getTopicImage(topic.name)
                }))
            } catch (error) {
                console.error('Error fetching topics:', error)
                this.error = error.message
                // Use test data if request fails
                this.topics = this.getMockTopics()
            } finally {
                this.loading = false
            }
        },

        // Get mock data for testing
        getMockTopics() {
            return [
                {
                    id: '1',
                    name: 'Frontend Basics',
                    items: [
                        { id: '1', name: 'HTML Basics', completed: true },
                        { id: '2', name: 'CSS Fundamentals', completed: true },
                        { id: '3', name: 'JavaScript Intro', completed: false }
                    ],
                    completion: 66,
                    locked: false,
                    imageUrl: 'https://images.unsplash.com/photo-1621839673705-6617adf9e890?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80'
                },
                {
                    id: '2',
                    name: 'Vue Framework',
                    items: [
                        { id: '4', name: 'Vue Components', completed: false },
                        { id: '5', name: 'Vue Router', completed: false },
                        { id: '6', name: 'Vuex State Management', completed: false }
                    ],
                    completion: 0,
                    locked: true,
                    imageUrl: 'https://images.unsplash.com/photo-1607799279861-4dd421887fb3?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80'
                },
                {
                    id: '3',
                    name: 'Backend Development',
                    items: [
                        { id: '7', name: 'Node.js Basics', completed: false },
                        { id: '8', name: 'Express Framework', completed: false },
                        { id: '9', name: 'RESTful APIs', completed: false }
                    ],
                    completion: 0,
                    locked: true,
                    imageUrl: 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?ixlib=rb-1.2.1&auto=format&fit=crop&w=1200&q=80'
                }
            ]
        },

        // Fetch a single topic by ID
        async fetchTopicById(id) {
            this.loading = true
            this.error = null
            try {
                if (this.isLocalMode) {
                    const topic = this.getMockTopics().find(t => t.id === id)
                    if (!topic) throw new Error('Topic not found')
                    this.currentTopic = topic
                    return topic
                }

                const res = await fetch(`http://localhost:8080/topics/${id}`, {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': 'http://localhost:3000'
                    },
                    credentials: 'include',
                    mode: 'cors'
                })
                
                if (!res.ok) {
                    throw new Error(`HTTP error! status: ${res.status}`)
                }
                
                const data = await res.json()
                this.currentTopic = {
                    ...data,
                    completion: this.calculateCompletion(data.items),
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
                if (this.isLocalMode) {
                    const newTopic = {
                        id: String(Date.now()),
                        name: topicData.name,
                        items: [],
                        completion: 0,
                        locked: this.topics.length > 0,
                        imageUrl: this.getTopicImage(topicData.name)
                    }
                    this.topics.push(newTopic)
                    return newTopic
                }

                const res = await fetch('http://localhost:8080/topics', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': 'http://localhost:3000'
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
                if (this.isLocalMode) {
                    const topic = this.getMockTopics().find(t => t.id === topicId)
                    if (!topic) throw new Error('Topic not found')
                    const item = topic.items[itemIndex]
                    if (!item) throw new Error('Exercise not found')
                    return item
                }

                const res = await fetch(`http://localhost:8080/topics/${topicId}/${itemIndex}`, {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': 'http://localhost:3000'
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
        async createEmptyExercise(topicId) {
            this.loading = true
            this.error = null
            try {
                if (this.isLocalMode) {
                    const topic = this.getMockTopics().find(t => t.id === topicId)
                    if (!topic) throw new Error('Topic not found')
                    const newExercise = {
                        id: String(Date.now()),
                        name: 'New Exercise',
                        completed: false
                    }
                    topic.items.push(newExercise)
                    return newExercise
                }

                const res = await fetch(`http://localhost:8080/topics/${topicId}/createEmptyExercise`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': 'http://localhost:3000'
                    },
                    credentials: 'include',
                    mode: 'cors'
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