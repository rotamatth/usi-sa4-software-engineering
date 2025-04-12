import { defineStore } from 'pinia'

export const useUsersStore = defineStore('users', {
    state: () => ({
        users: [],
    }),
    actions: {
        //fetch all users list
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
        //fetch the log in user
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

        //Check if user has login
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
        }

    }
})