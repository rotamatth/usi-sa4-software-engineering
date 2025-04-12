import { defineStore } from 'pinia'

export const useUsersStore = defineStore('users', {
    state: () => ({
        users: [],
        loading: false,
        error: null,
    }),
    actions: {
        //fetch all users list
        async fetchAllUsers() {
            this.loading = true;
            this.error = null;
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
                this.error = error.message;
                return { studentCount: 0, teacherCount: 0 };
            } finally {
                this.loading = false;
            }
        },
        
        //fetch the logged in user
        async fetchUsers() {
            this.loading = true;
            this.error = null;
            try {
                const res = await fetch('http://localhost:8080/users/login', {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json'
                    },
                    credentials: 'include', 
                })
                
                if (!res.ok) {
                    throw new Error(`Failed to fetch users: ${res.status}`)
                }
                
                const data = await res.json()
                console.log('Fetched user data:', data)
                this.users = data
                return data
            } catch (error) {
                console.error('Fetch users error:', error)
                this.error = error.message;
                return null;
            } finally {
                this.loading = false;
            }
        },

        async postUser(user) {
            this.loading = true;
            this.error = null;
            try {
                const res = await fetch('http://localhost:8080/users/login', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(user),
                    credentials: 'include' 
                })
                
                if (!res.ok) {
                    throw new Error(`Failed to post user: ${res.status}`)
                }
                
                return await res.json()
            } catch (error) {
                console.error('Post user error:', error)
                this.error = error.message;
                return null;
            } finally {
                this.loading = false;
            }
        },

        //Check if user has login
        async checkLogin() {
            this.loading = true;
            this.error = null;
            try {
                const res = await fetch('http://localhost:8080/users/login', {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json'
                    },
                    credentials: 'include',
                });
                
                if (!res.ok) {
                    throw new Error(`Not logged in: ${res.status}`);
                }
                
                const data = await res.json();
                console.log('checkLogin result:', data);
                
                // Update the users array
                if (data && Array.isArray(data) && data.length > 0) {
                    this.users = data;
                }
                
                return data;
            } catch (error) {
                console.error('Check login error:', error)
                this.error = error.message;
                return null; 
            } finally {
                this.loading = false;
            }
        }
    },
    getters: {
        isLoading: (state) => state.loading,
        hasError: (state) => state.error !== null,
        errorMessage: (state) => state.error,
        currentUser: (state) => state.users.length > 0 ? state.users[0] : null
    }
})