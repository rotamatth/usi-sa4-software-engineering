import { defineStore } from 'pinia'

export const useUsersStore = defineStore('users', {
    state: () => ({
        users: [],
    }),
    actions: {
        async fetchUsers() {
            try {
                const res = await fetch('http://localhost:8080/users/login', {
                    credentials: 'include', 
                })
                if (!res.ok) throw new Error('Failed to fetch users')
                this.users = await res.json()
            } catch (error) {
                console.error('Fetch users error:', error)
            }
        },

        async postUser(user) {
            try {
                await fetch('http://localhost:8080/users/login', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(user),
                    credentials: 'include' 
                })
            } catch (error) {
                console.error('Post user error:', error)
            }
        }
    }
})