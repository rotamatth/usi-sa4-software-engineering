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
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics`, {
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
                    // If authentication error, redirect to login page
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                    window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${id}`, {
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
                    // If authentication error, redirect to login page
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                    window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                    // If authentication error, redirect to login page
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                    window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/${itemIndex}`, {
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
                    // If authentication error, redirect to login page
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                    window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/completed/${userId}`, {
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
                    // If authentication error, redirect to login page
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                    window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                }
                return []
            } finally {
                this.loading = false
            }
        },

        // Create a new empty exercise in a topic
        async createEmptyExercise(topicId, exerciseData) {
            console.log('Starting to create empty exercise, topic ID:', topicId);
            console.log('Exercise data received:', exerciseData);
            this.loading = true;
            this.error = null;
            try {
                // 如果没有提供练习数据，使用默认值
                const requestData = exerciseData || {
                    title: "New Exercise",
                    description: "Exercise description"
                };
                
                const apiUrl = `${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/createEmptyExercise`;
                console.log('Sending create request to:', apiUrl);
                console.log('Request body:', JSON.stringify(requestData));
                
                // 保存this引用以便在Promise中使用
                const self = this;
                
                // 尝试手动构建XMLHttpRequest请求
                return new Promise((resolve, reject) => {
                    const xhr = new XMLHttpRequest();
                    xhr.open('POST', apiUrl, true);
                    xhr.setRequestHeader('Content-Type', 'application/json');
                    xhr.withCredentials = true;
                    
                    xhr.onload = function() {
                        if (xhr.status >= 200 && xhr.status < 300) {
                            console.log('Exercise created successfully');
                            try {
                                const response = JSON.parse(xhr.responseText);
                                console.log('Parsed response:', response);
                                
                                // Update local state
                                const topic = self.topics.find(t => t.id === topicId);
                                if (topic) {
                                    console.log('Topic found, adding exercise to local state');
                                    topic.items.push(response);
                                } else {
                                    console.warn('Topic not found, unable to update local state');
                                }
                                
                                resolve(response);
                            } catch (e) {
                                console.error('Error parsing response:', e);
                                reject(new Error('Error parsing response: ' + e.message));
                            }
                        } else {
                            console.error('XHR request failed with status:', xhr.status);
                            console.error('Response text:', xhr.responseText);
                            
                            if (xhr.status === 401 || xhr.status === 403) {
                                console.warn('Authentication error, need to login again');
                                window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                                reject(new Error('Authentication error'));
                                return;
                            }
                            
                            reject(new Error(`Failed to create exercise: XHR Error ${xhr.status} - ${xhr.responseText || 'Unknown error'}`));
                        }
                    };
                    
                    xhr.onerror = function() {
                        console.error('XHR request failed');
                        reject(new Error('XHR request failed'));
                    };
                    
                    xhr.send(JSON.stringify(requestData));
                });
            } catch (error) {
                console.error('Error occurred while creating exercise:', error);
                this.error = error.message || 'Failed to create exercise';
                
                // If network error, might be due to CORS issues, try redirecting to login page
                if (error.message === 'Failed to fetch' || error.message.includes('XHR request failed')) {
                    console.warn('Network error, possibly due to CORS issues, redirecting to login page');
                    window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                }
                
                throw error;
            } finally {
                this.loading = false;
                console.log('Exercise creation operation completed');
            }
        },

        // Calculate completion percentage based on items
        calculateCompletion(items = []) {
            if (!items || !items.length) return 0
            // 确保每个item存在并且有completed属性
            const validItems = items.filter(item => item && typeof item === 'object')
            if (!validItems.length) return 0
            
            const completedItems = validItems.filter(item => item.completed === true).length
            return Math.round((completedItems / validItems.length) * 100)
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
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/materials`, {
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
                    // If authentication error, redirect to login page
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                    window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
                    window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                }
                throw error
            } finally {
                this.loading = false
            }
        }
    }
}) 