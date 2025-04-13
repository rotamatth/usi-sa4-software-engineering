import { defineStore } from 'pinia'

export const useTeacherTopicsStore = defineStore('teacherTopics', {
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

        async fetchCompletedExercises(userId) {
            this.loading = true
            this.error = null
            try {
                const res = await fetch(`http://localhost:8080/exercises/completed/${userId}`, {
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
                        return [];
                    }
                    throw new Error(`HTTP error! status: ${res.status}`)
                }
                
                return await res.json()
            } catch (error) {
                console.error('Error fetching completed exercises:', error)
                this.error = error.message
                // If network error, might be due to CORS issues, try redirecting to login page
                if (error.message === 'Failed to fetch') {
                    window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                }
                return []
            } finally {
                this.loading = false
            }
        },

        // Create a new empty exercise in a topic
        async createEmptyExercise(topicId) {
            console.log('Starting to create empty exercise, topic ID:', topicId)
            this.loading = true
            this.error = null
            try {
                console.log('Sending create request to:', `http://localhost:8080/topics/${topicId}/createEmptyExercise`)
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
                
                console.log('Server response status:', res.status)
                
                if (!res.ok) {
                    // If authentication error, redirect to login page
                    if (res.status === 401 || res.status === 403) {
                        console.warn('Authentication error, need to login again')
                        window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                        return null;
                    }
                    
                    // Try to read error response content
                    let errorText = '';
                    try {
                        errorText = await res.text();
                    } catch (e) {
                        console.error('Unable to read error response content:', e);
                    }
                    console.error('Failed to create exercise, status:', res.status, 'error content:', errorText);
                    throw new Error(`Failed to create exercise: HTTP ${res.status} - ${errorText || 'Unknown error'}`);
                }
                
                const newExercise = await res.json()
                console.log('Exercise created successfully, returned data:', newExercise)
                
                // Update local state
                const topic = this.topics.find(t => t.id === topicId)
                if (topic) {
                    console.log('Topic found, adding exercise to local state')
                    topic.items.push(newExercise)
                } else {
                    console.warn('Topic not found, unable to update local state')
                }
                
                return newExercise
            } catch (error) {
                console.error('Error occurred while creating exercise:', error)
                this.error = error.message || 'Failed to create exercise'
                // If network error, might be due to CORS issues, try redirecting to login page
                if (error.message === 'Failed to fetch') {
                    console.warn('Network error, possibly due to CORS issues, redirecting to login page')
                    window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
                }
                throw error
            } finally {
                this.loading = false
                console.log('Exercise creation operation completed')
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