import { defineStore } from 'pinia'

export const useUsersStore = defineStore('users', {
    state: () => ({
        users: [],
        userStats: null // store user's stats
    }),

    actions: {
        // fetch all users list
        async fetchAllUsers() {
            try {
                const res = await fetch('http://localhost:8080/users/all', {
                    credentials: 'include',
                })
                if (!res.ok) throw new Error('Failed to fetch users')

                const data = await res.json()
                this.users = data

                // count all student and teacher number
                const studentCount = data.filter(user => user.userType === 'STUDENT').length
                const teacherCount = data.filter(user => user.userType === 'TEACHER').length

                return { studentCount, teacherCount }
            } catch (error) {
                console.error('Fetch users error:', error)
            }
        },

        // fetch the logged in user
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
        },

        // check if user has login
        async checkLogin() {
            try {
                const res = await fetch('http://localhost:8080/users/login', {
                    credentials: 'include',
                });
                if (!res.ok) throw new Error('Not logged in');
                const data = await res.json();
                return data;
            } catch (error) {
                return null;
            }
        },

        // fetch user's stat
        async fetchUserStats() {
            try {
                const res = await fetch('http://localhost:8080/users/stats', {
                    credentials: 'include',
                })
                if (!res.ok) throw new Error('Failed to fetch user stats')
                const data = await res.json()
                this.userStats = data
            } catch (error) {
                console.error('Error fetching user stats:', error)
            }
        }
    }
})
