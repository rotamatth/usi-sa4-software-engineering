import { defineStore } from 'pinia'

export const useTopicsStore = defineStore('topics', {
    state: () => ({
        topics: [],
        currentTopic: null,
        loading: false,
        error: null,
        materials: {} // Cache for materials by topic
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
                    // If authentication error, redirect to login page
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                        return;
                    }
                    throw new Error(`HTTP error! status: ${res.status}`)
                }
                
                const data = await res.json()
                this.topics = data.map(topic => ({
                    ...topic,
                    completion: this.calculateCompletion(topic.items),
                    locked: false,
                    imageUrl: this.getTopicImage(topic.name)
                }))
            } catch (error) {
                console.error('Error fetching topics:', error)
                this.error = error.message
                // If network error, might be due to CORS issues, try redirecting to login page
                if (error.message === 'Failed to fetch') {
                    window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                }
            } finally {
                this.loading = false
            }
        },

        // Fetch a single topic by ID
        async fetchTopicById(id) {
            this.loading = true
            this.error = null
            try {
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
                    // If authentication error, redirect to login page
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                        return;
                    }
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
                // If network error, might be due to CORS issues, try redirecting to login page
                if (error.message === 'Failed to fetch') {
                    window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                }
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
                    // If authentication error, redirect to login page
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                        return;
                    }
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
                // If network error, might be due to CORS issues, try redirecting to login page
                if (error.message === 'Failed to fetch') {
                    window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                }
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
                    // If authentication error, redirect to login page
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                        return;
                    }
                    throw new Error(`HTTP error! status: ${res.status}`)
                }
                
                return await res.json()
            } catch (error) {
                console.error('Error fetching exercise:', error)
                this.error = error.message
                // If network error, might be due to CORS issues, try redirecting to login page
                if (error.message === 'Failed to fetch') {
                    window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                }
                throw error
            } finally {
                this.loading = false
            }
        },

        // Create a new empty exercise in a topic
        async createEmptyExercise(topicId) {
            this.loading = true
            this.error = null
            let newExercise = null
            
            try {
                console.log('Creating empty exercise for topic:', topicId)
                
                const createExerciseRes = await fetch('http://localhost:8080/exercises', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': 'http://localhost:3000'
                    },
                    credentials: 'include',
                    mode: 'cors',
                    body: JSON.stringify({
                        title: 'New Exercise',
                        description: 'Exercise description',
                        type: 'EXERCISE'
                    })
                })
                
                if (!createExerciseRes.ok) {
                    // If authentication error, redirect to login page
                    if (createExerciseRes.status === 401 || createExerciseRes.status === 403) {
                        console.error('Authentication error:', createExerciseRes.status)
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id'
                        return
                    }
                    throw new Error(`HTTP error! status: ${createExerciseRes.status}`)
                }
                
                const exerciseData = await createExerciseRes.json()
                console.log('Created exercise:', exerciseData)
                
                if (!exerciseData || !exerciseData.id) {
                    throw new Error('Failed to create exercise: No ID returned')
                }
                
                const addToTopicRes = await fetch(`http://localhost:8080/topics/${topicId}/items`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': 'http://localhost:3000'
                    },
                    credentials: 'include',
                    mode: 'cors',
                    body: JSON.stringify({
                        itemId: exerciseData.id
                    })
                })
                
                if (!addToTopicRes.ok) {
                    // If authentication error, redirect to login page
                    if (addToTopicRes.status === 401 || addToTopicRes.status === 403) {
                        console.error('Authentication error:', addToTopicRes.status)
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id'
                        return
                    }
                    throw new Error(`HTTP error! status: ${addToTopicRes.status}`)
                }
                
                const responseData = await addToTopicRes.json()
                console.log('API Response after adding to topic:', responseData)
                
                if (responseData.id && responseData.title) {
                    console.log('Found exercise directly in response')
                    newExercise = responseData
                } 
                else if (responseData.items && responseData.items.length > 0) {
                    console.log('Found exercise in items array')
                    newExercise = responseData.items[responseData.items.length - 1]
                }
                
                
                const topicIndex = this.topics.findIndex(t => t.id === topicId)
                if (!newExercise && topicIndex !== -1) {
                    console.log('Trying to find exercise in local state')
                    const topic = this.topics[topicIndex]
                    if (topic.items && topic.items.length > 0) {
                        newExercise = topic.items[topic.items.length - 1]
                    }
                }
                
                
                if (!newExercise) {
                    console.log('Trying to fetch the exercise directly...')
                    
                    const topicRes = await fetch(`http://localhost:8080/topics/${topicId}`, {
                        method: 'GET',
                        headers: {
                            'Content-Type': 'application/json',
                            'Accept': 'application/json',
                            'Origin': 'http://localhost:3000'
                        },
                        credentials: 'include',
                        mode: 'cors'
                    })
                    
                    if (topicRes.ok) {
                        const topicData = await topicRes.json()
                        console.log('Topic data:', topicData)
                        
                        if (topicData.items && topicData.items.length > 0) {
                            console.log('Found exercise in topic data')
                            newExercise = topicData.items[topicData.items.length - 1]
                        }
                    }
                }
                
                
                if (!newExercise) {
                    console.log('Using the initially created exercise')
                    newExercise = exerciseData
                }
                
                console.log('New exercise:', newExercise)
                return newExercise
            } catch (error) {
                console.error('Error creating exercise:', error)
                this.error = error.message
                // If network error, might be due to CORS issues, try redirecting to login page
                if (error.message === 'Failed to fetch') {
                    window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id'
                }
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
        },

        // Fetch materials for a specific topic
        async fetchMaterialsByTopicId(topicId) {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`http://localhost:8080/topics/${topicId}/materials`, {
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
                    // If authentication error, redirect to login page
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                        return;
                    }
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
                // If network error, might be due to CORS issues, try redirecting to login page
                if (error.message === 'Failed to fetch') {
                    window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                }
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
                // If network error, might be due to CORS issues, try redirecting to login page
                if (error.message === 'Failed to fetch') {
                    window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                }
                throw error
            } finally {
                this.loading = false
            }
        }
    }
})