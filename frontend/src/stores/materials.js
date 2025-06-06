import { defineStore } from 'pinia'

export const useMaterialsStore = defineStore('materials', {
    state: () => ({
        materials: [],
        loading: false,
        error: null
    }),
    actions: {
        async fetchMaterials() {
            this.loading = true
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/materials`, {
                    method: 'GET',
                    mode: 'cors',
                    credentials: 'include',
                    headers: {
                        'Accept': 'application/json',
                        'Content-Type': 'application/json'
                    }
                })
                const data = await res.json()
                console.log('Raw data from backend:', data)
                
                if (!Array.isArray(data)) {
                    console.error('Backend data is not an array:', data)
                    this.materials = []
                    return
                }

                this.materials = data.map(item => {
                    console.log('Processing individual material:', item)
                    // Try to get _id first, then fallback to id
                    const materialId = item._id || item.id || ''
                    return {
                        id: materialId,
                        title: item.title || 'Untitled',
                        description: item.description || 'No description',
                        content: item.content || '',
                        type: this.getTypeFromContent(item.content || '')
                    }
                })
                console.log('Transformed materials data:', this.materials)
            } catch (error) {
                console.error('Failed to fetch materials:', error)
                this.error = 'Failed to fetch materials'
                this.materials = []
            } finally {
                this.loading = false
            }
        },

        // Helper method to determine type from content
        getTypeFromContent(content) {
            if (!content) return 'Document'
            if (content.endsWith('.pdf')) return 'PDF'
            if (content.includes('docs.gitlab.com')) return 'Document'
            if (content.endsWith('.mp4') || content.endsWith('.avi') || content.endsWith('.mov')) return 'Video'
            if (content.endsWith('.html') || content.endsWith('.js')) return 'Interactive'
            return 'Document'
        },

        async fetchRecentUploads() {
            this.loading = true
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/materials/recent`)
                const data = await res.json()
                this.recentUploads = data.map(item => ({
                    id: item._id,
                    title: item.title || 'Untitled',
                    description: item.description || 'No description',
                    date: new Date().toLocaleString(),
                    status: 'Published'
                }))
            } catch (error) {
                console.error('Error fetching recent uploads:', error)
                this.error = 'Failed to fetch recent uploads'
            } finally {
                this.loading = false
            }
        },

        async addMaterial(materialData) {
            this.loading = true
            try {
                const submitData = {
                    ...materialData,
                    icon: ''
                }

                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/materials`, {
                    method: 'POST',
                    mode: 'cors',
                    credentials: 'include',
                    headers: {
                        'Accept': 'application/json',
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(submitData)
                })
                
                if (!res.ok) {
                    const errorText = await res.text()
                    console.error('Server error response:', errorText)
                    throw new Error('Failed to add material')
                }
                
                const newMaterial = await res.json()
                const formattedMaterial = {
                    id: newMaterial._id || newMaterial.id,
                    title: newMaterial.title || 'Untitled',
                    description: newMaterial.description || 'No description',
                    content: newMaterial.content || '',
                    type: this.getTypeFromContent(newMaterial.content || '')
                }
                this.materials.push(formattedMaterial)
                return formattedMaterial
            } catch (error) {
                console.error('Failed to add material:', error)
                this.error = error.message || 'Failed to add material'
                throw error
            } finally {
                this.loading = false
            }
        },

        async updateMaterial(materialId, materialData) {
            this.loading = true
            try {
                if (!materialId) {
                    throw new Error('Material ID is required')
                }

                const submitData = {
                    ...materialData,
                    icon: ''
                }

                console.log('Updating material:', materialId, submitData)
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/materials/${materialId}`, {
                    method: 'PATCH',
                    mode: 'cors',
                    credentials: 'include',
                    headers: {
                        'Accept': 'application/json',
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(submitData)
                })
                
                if (!res.ok) {
                    const errorText = await res.text()
                    console.error('Server error response:', errorText)
                    throw new Error('Failed to update material')
                }
                
                const updatedMaterial = await res.json()
                const formattedMaterial = {
                    id: updatedMaterial._id || updatedMaterial.id,
                    title: updatedMaterial.title || 'Untitled',
                    description: updatedMaterial.description || 'No description',
                    content: updatedMaterial.content || '',
                    type: this.getTypeFromContent(updatedMaterial.content || '')
                }
                
                const index = this.materials.findIndex(m => m.id === materialId)
                if (index !== -1) {
                    this.materials[index] = formattedMaterial
                }
                return formattedMaterial
            } catch (error) {
                console.error('Error updating material:', error)
                this.error = error.message || 'Failed to update material'
                throw error
            } finally {
                this.loading = false
            }
        },

        async deleteMaterial(id) {
            this.loading = true
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/materials/${id}`, {
                    method: 'DELETE',
                    mode: 'cors',
                    credentials: 'include',
                    headers: {
                        'Accept': 'application/json',
                        'Content-Type': 'application/json'
                    }
                })
                
                if (!res.ok) {
                    throw new Error('Failed to delete material')
                }
                
                this.materials = this.materials.filter(m => m.id !== id)
            } catch (error) {
                console.error('Error deleting material:', error)
                this.error = 'Failed to delete material'
                throw error
            } finally {
                this.loading = false
            }
        },

        getMaterialsByTopicId(topicId) {
            return this.materials.filter(material => material.topicId === topicId)
        },

        async fetchPublicAIHistory(fileId) {
            this.loading = true;
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/ai/getPublicResponses/${fileId}`, {
                    method: 'GET',
                    credentials: 'include',
                    mode: 'cors',
                    headers: {
                        'Accept': 'application/json',
                        'Content-Type': 'application/json'
                    }
                });
                if (!res.ok) throw new Error('Failed to fetch public AI history');
                return await res.json();
            } catch (error) {
                console.error('Error fetching public AI history:', error);
                throw error;
            } finally {
                this.loading = false;
            }
        },

        // Add thumbs up API
        async thumbsUp(aiId, userId) {
            this.loading = true;
            try {
                const res = await fetch(
                    `${import.meta.env.VITE_BACKEND_BASE_URL}/ai/${aiId}/thumbsUp?userId=${userId}`,
                    {
                        method: 'POST',
                        mode: 'cors',
                        credentials: 'include',
                        headers: {
                            'Accept': 'application/json',
                            'Content-Type': 'application/json'
                        }
                    }
                );
                
                if (!res.ok) throw new Error('Failed to thumbs up');
                
                return await res.json();
            } catch (error) {
                console.error('Error giving thumbs up:', error);
                throw error;
            } finally {
                this.loading = false;
            }
        },

        // Add thumbs down API
        async thumbsDown(aiId, userId) {
            this.loading = true;
            try {
                const res = await fetch(
                    `${import.meta.env.VITE_BACKEND_BASE_URL}/ai/${aiId}/thumbsDown?userId=${userId}`,
                    {
                        method: 'POST',
                        mode: 'cors',
                        credentials: 'include',
                        headers: {
                            'Accept': 'application/json',
                            'Content-Type': 'application/json'
                        }
                    }
                );
                
                if (!res.ok) throw new Error('Failed to thumbs down');
                
                return await res.json();
            } catch (error) {
                console.error('Error giving thumbs down:', error);
                throw error;
            } finally {
                this.loading = false;
            }
        },
    },
    getters: {
        isLoading: (state) => state.loading,
        hasError: (state) => state.error !== null,
        errorMessage: (state) => state.error
    }
})