import { defineStore } from 'pinia'

export const useMaterialsStore = defineStore('materials', {
    state: () => ({
        materials: [],
        userRole: 'teacher', // This would normally come from auth store
        recentUploads: []
    }),
    actions: {
        async fetchMaterials() {
            try {
                const res = await fetch('http://localhost:8080/materials')
                this.materials = await res.json()
            } catch (error) {
                console.error('Error fetching materials:', error)
                // Initialize with sample data if API fails
                this.materials = [
                    { 
                        id: 1, 
                        title: 'Introduction to Programming', 
                        type: 'PDF',
                        course: 'Programming Fundamentals',
                        dateAdded: '2 days ago',
                        views: 42
                    },
                    { 
                        id: 2, 
                        title: 'Object-Oriented Programming Concepts', 
                        type: 'Video',
                        course: 'Java Programming',
                        dateAdded: 'Yesterday',
                        views: 28
                    },
                    { 
                        id: 3, 
                        title: 'React Hooks Tutorial', 
                        type: 'Interactive',
                        course: 'React Frontend Development',
                        dateAdded: 'Today',
                        views: 17
                    }
                ]
            }
        },
        async fetchRecentUploads() {
            try {
                const res = await fetch('http://localhost:8080/materials/recent')
                this.recentUploads = await res.json()
            } catch (error) {
                console.error('Error fetching recent uploads:', error)
                // Initialize with sample data if API fails
                this.recentUploads = [
                    { 
                        id: 1,
                        title: 'Data Structures Lecture Notes', 
                        course: 'Programming Fundamentals', 
                        date: 'Today, 2:45 PM', 
                        status: 'Published' 
                    },
                    { 
                        id: 2,
                        title: 'Java Inheritance Examples', 
                        course: 'Java Programming', 
                        date: 'Today, 11:20 AM', 
                        status: 'Draft' 
                    },
                    { 
                        id: 3,
                        title: 'React Components Video', 
                        course: 'React Frontend Development', 
                        date: 'Yesterday, 4:15 PM', 
                        status: 'Published' 
                    }
                ]
            }
        },
        async addMaterial(material) {
            try {
                const res = await fetch('http://localhost:8080/materials', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify(material)
                })
                const newMaterial = await res.json()
                this.materials.push(newMaterial)
                return newMaterial
            } catch (error) {
                console.error('Error adding material:', error)
                throw error
            }
        },
        async updateMaterial(material) {
            try {
                const res = await fetch(`http://localhost:8080/materials/${material.id}`, {
                    method: 'PUT',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify(material)
                })
                const updatedMaterial = await res.json()
                const index = this.materials.findIndex(m => m.id === updatedMaterial.id)
                if (index !== -1) {
                    this.materials[index] = updatedMaterial
                }
                return updatedMaterial
            } catch (error) {
                console.error('Error updating material:', error)
                throw error
            }
        },
        async deleteMaterial(id) {
            try {
                await fetch(`http://localhost:8080/materials/${id}`, {
                    method: 'DELETE'
                })
                this.materials = this.materials.filter(m => m.id !== id)
            } catch (error) {
                console.error('Error deleting material:', error)
                throw error
            }
        }
    }
})