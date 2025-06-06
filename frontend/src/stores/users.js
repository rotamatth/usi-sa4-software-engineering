import { defineStore } from 'pinia'

export const useUsersStore = defineStore('users', {
    state: () => ({
        users: [],
        userStats: null, // store user's stats

        allUsers: [], // New state for all users
        loading: false,
        error: null
    }),

    actions: {
        // fetch all users list
        async fetchAllUsers() {
            this.loading = true;
            this.error = null;
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/users/all`, {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json'
                    },
                    credentials: 'include'
                });

                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return { studentCount: 0, teacherCount: 0, allUsers: [] };
                    }
                    throw new Error(`Failed to fetch users: ${res.status} ${res.statusText}`);
                }

                const data = await res.json();
                console.log('All users data received:', data);
                this.allUsers = data; // Store all users in the new state

                // count all student and teacher number
                const studentCount = data.filter(user => (
                    user.userType === 'STUDENT' ||
                    user.userType === 'student'
                )).length;

                const teacherCount = data.filter(user => (
                    user.userType === 'TEACHER' ||
                    user.userType === 'teacher'
                )).length;


                return { studentCount, teacherCount, allUsers: data };
            } catch (error) {
                console.error('Fetch users error:', error);
                this.error = error.message || 'Failed to fetch users';
                throw error; // Rethrow to allow component to handle it
            } finally {
                this.loading = false;
            }
        },


        //fetch the log in user

        async fetchUsers() {
            this.loading = true;
            this.error = null;
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/users/login`, {
                    credentials: 'include',
                })
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return;
                    }
                    throw new Error('Failed to fetch users');
                }
                this.users = await res.json();
            } catch (error) {
                console.error('Fetch users error:', error);
                this.error = error.message || 'Failed to fetch logged in user';
            } finally {
                this.loading = false;
            }
        },

        async postUser(user) {
            this.loading = true;
            this.error = null;
            try {
                await fetch('${import.meta.env.VITE_BACKEND_BASE_URL}/users/login', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(user),
                    credentials: 'include'
                })
            } catch (error) {
                console.error('Post user error:', error);
                this.error = error.message || 'Failed to post user';
            } finally {
                this.loading = false;
            }
        },

        // check if user has login
        async checkLogin() {
            this.loading = true;
            this.error = null;
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/users/login`, {
                    credentials: 'include',
                });
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        return null;
                    }
                    throw new Error('Not logged in');
                }
                const data = await res.json();
                return data;
            } catch (error) {
                return null;
            }
        },

        // fetch user's stat
        async fetchUserStats() {
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/users/stats`, {
                    credentials: 'include',
                })
                if (!res.ok) throw new Error('Failed to fetch user stats')
                const data = await res.json()
                this.userStats = data
            } catch (error) {
                console.error('Error fetching user stats:', error)
                this.error = error.message || 'Failed to check login status';
                return null;
            } finally {
                this.loading = false;
            }
        },

        async getUserStats(userId) {
            this.loading = true;
            this.error = null;
            try {
                if (userId) {
                    try {
                        const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/users/${userId}/stats`, {
                            credentials: 'include',
                        });
                        if (res.ok) {
                            const data = await res.json();
                            return data;
                        }
                        console.warn(`Failed to fetch stats for user ${userId}, trying general endpoint`);
                    } catch (err) {
                        console.warn(`Error fetching specific user stats: ${err.message}`);
                    }
                }

                // Fallback to general stats endpoint (works for current user)
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/users/stats`, {
                    credentials: 'include',
                });
                if (!res.ok) throw new Error('Failed to fetch user stats');
                const data = await res.json();
                return data;
            } catch (error) {
                console.error('Error fetching user stats:', error);
                this.error = error.message || 'Failed to fetch user stats';

                // Return default stats object on error
                return {
                    total: 0,
                    correct: 0,
                    incorrect: 0,
                    totalExercisesAssigned: 0,
                    completionRate: 0
                };
            } finally {
                this.loading = false;
            }
        },

        // Get a single user by ID
        async getUserById(userId) {
            this.loading = true;
            this.error = null;
            try {
                const res = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/users/${userId}`, {
                    credentials: 'include',
                });
                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
                        return null;
                    }
                    throw new Error(`Failed to fetch user with ID: ${userId}`);
                }
                const userData = await res.json();
                return userData;
            } catch (error) {
                console.error('Fetch user by ID error:', error);
                this.error = error.message || `Failed to fetch user with ID: ${userId}`;
                return null;
            } finally {
                this.loading = false;
            }
        },

        // get current login user info
        async getCurrentUser() {
            this.loading = true;
            this.error = null;
            try {
                // use existing checkLogin method to get current user
                const userData = await this.checkLogin();
                if (userData) {
                    return userData;
                }
                return null;
            } catch (error) {
                console.error('Get current user error:', error);
                this.error = error.message || 'Failed to get current user';
                return null;
            } finally {
                this.loading = false;
            }
        }
    }
})
