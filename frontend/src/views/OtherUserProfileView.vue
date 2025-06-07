<template>
    <main class="dashboard-container">
      <!-- Loading state -->
      <div v-if="loading" class="loading-container">
        <div class="loading-spinner"></div>
        <p>Loading user profile...</p>
      </div>
  
      <!-- Error state -->
      <div v-else-if="error" class="error-container">
        <h3>Error loading profile</h3>
        <p>{{ error }}</p>
        <button @click="fetchUserData" class="retry-button">Retry</button>
        <router-link to="/users" class="back-button">Back to Users</router-link>
      </div>
  
      <!-- Personal Information Overview -->
      <div v-else class="dashboard-header">
        <div class="user-info">
          <div class="user-avatar" :style="{ backgroundColor: getAvatarColor(user?.name) }">
            {{ getInitials(user?.name) }}
          </div>
          <div class="user-details">
            <h2 class="user-name">{{ user?.name || 'Unknown User' }}</h2>
            <p class="user-email">{{ user?.email || 'No email available' }}</p>
            <span class="user-role">{{ formatRole(user?.userType) }}</span>
            <div class="action-links">
              <router-link to="/users" class="back-to-list">
                Back to Users List
              </router-link>
              <router-link to="/profile" class="view-self">
                View My Profile
              </router-link>
            </div>
          </div>
        </div>
        <div class="quick-stats">
          <div class="stat-card">
            <h3>Total Attempts</h3>
            <p class="stat-value">{{ userStats?.stats?.total || 0 }}</p>
          </div>
          <div class="stat-card">
            <h3>Correct Exercises</h3>
            <p class="stat-value">{{ userStats?.stats?.correct || 0 }}</p>
          </div>
          <div class="stat-card">
            <h3>Incorrect Exercises</h3>
            <p class="stat-value">{{ userStats?.stats?.incorrect || 0 }}</p>
          </div>
          <div class="stat-card">
            <h3>Total Assigned</h3>
            <p class="stat-value">{{ userStats?.stats?.totalExercisesAssigned || 0 }}</p>
          </div>
        </div>
      </div>
  
      <!-- Main Content Area -->
      <div class="dashboard-content">
        <!-- Left Side: Topics -->
        <div class="content-left">
          <div class="section-card">
            <div class="card-header">
              <h3>User's Topics</h3>
            </div>
            <div v-if="userTopics.length === 0" class="empty-message">
              <p>No topics available for this user.</p>
            </div>
            <div v-else class="courses-list">
              <div v-for="(course, index) in userTopics" :key="index" class="course-item">
                <div class="course-info">
                  <h4>{{ course.name }}</h4>
                </div>
                <button class="view-btn">View Topic</button>
              </div>
            </div>
          </div>
        </div>
  
        <!-- Right Side: Progress -->
        <div class="content-right">
          <!-- Progress Circle Chart -->
          <div class="section-card">
            <div class="card-header">
              <h3>Overall Progress</h3>
            </div>
            <div class="circle-progress-container">
              <svg class="circle-progress" width="120" height="120" viewBox="0 0 120 120">
                <circle class="circle-bg" cx="60" cy="60" r="54" stroke="#e6e6e6" stroke-width="8" fill="none" />
                <circle 
                  class="circle-progress-bar" 
                  cx="60" 
                  cy="60" 
                  r="54" 
                  stroke="#0b59d6" 
                  stroke-width="8" 
                  fill="none"
                  :stroke-dasharray="circumference" 
                  :stroke-dashoffset="circumference * (1 - (userStats?.stats?.completionRate || 0) / 100)" 
                />
              </svg>
              <div class="percentage">{{ userStats?.stats?.completionRate || 0 }}%</div>
            </div>
          </div>
          
        </div>
      </div>
    </main>
  </template>
  
  <script>
  import { ref, computed, onMounted } from 'vue';
  import { useRoute } from 'vue-router';
  import { useUsersStore } from '@/stores/users';
  import { useTopicsStore } from '@/stores/topics';
  
  export default {
    name: 'OtherUserProfileView',
    setup() {
      const route = useRoute();
      const usersStore = useUsersStore();
      const topicsStore = useTopicsStore();
      
      // State variables
      const user = ref(null);
      const userStats = ref(null);
      const loading = ref(true);
      const error = ref(null);
      const userTopics = ref([]);
      
      // Get the user ID from the route params
      const userId = computed(() => route.params.id);
  
      // Circle progress calculation
      const circumference = computed(() => 2 * Math.PI * 54);
      
      // Format user role
      const formatRole = (role) => {
        if (!role) return 'Unknown';
        
        const roleUpper = typeof role === 'string' ? role.toUpperCase() : String(role).toUpperCase();
        if (roleUpper === 'STUDENT') return 'Student';
        if (roleUpper === 'TEACHER') return 'Teacher';
        if (roleUpper === 'ADMIN') return 'Admin';
        
        return role;
      };
      
      // Get initials from user name for avatar
      const getInitials = (name) => {
        if (!name || name === 'Unknown User') return '?';
        return name
          .split(' ')
          .map(part => part.charAt(0))
          .join('')
          .toUpperCase()
          .slice(0, 2);
      };
      
      // Generate a color for the avatar based on the user's name
      const getAvatarColor = (name) => {
        if (!name || name === 'Unknown User') return '#3498db';
        
        let hash = 0;
        for (let i = 0; i < name.length; i++) {
          hash = name.charCodeAt(i) + ((hash << 5) - hash);
        }
        
        const colors = [
          '#3498db', // blue
          '#2ecc71', // green
          '#e74c3c', // red
          '#f39c12', // orange
          '#9b59b6', // purple
          '#1abc9c', // teal
          '#34495e'  // dark blue
        ];
        
        return colors[Math.abs(hash) % colors.length];
      };
  
      // Fetch user data
      const fetchUserData = async () => {
        loading.value = true;
        error.value = null;
        
        try {
          // 1. Fetch user by ID
          const userData = await usersStore.getUserById(userId.value);
          if (!userData) {
            throw new Error('User not found');
          }
          
          user.value = userData;
          console.log('User data:', user.value);
          
          // 2. Fetch stats for this user
          const statsData = await usersStore.getUserStats(userId.value);
          console.log(`Raw stats data for user ${userId.value}:`, statsData);
          userStats.value = statsData;
          
          // 3. Fetch topics
          try {
            await topicsStore.fetchTopics();
            userTopics.value = topicsStore.topics.slice(0, 4); // Just show first 4 for now
          } catch (topicsError) {
            console.warn('Could not fetch topics:', topicsError);
            userTopics.value = [];
          }
          
        } catch (err) {
          console.error('Error fetching user data:', err);
          error.value = err.message || 'Failed to load user profile';
        } finally {
          loading.value = false;
        }
      };
  
      onMounted(() => {
        fetchUserData();
      });
  
      return {
        user,
        userStats,
        loading,
        error,
        userTopics,
        userId,
        circumference,
        fetchUserData,
        getInitials,
        getAvatarColor,
        formatRole
      };
    }
  };
  </script>
  
  <style scoped>
  .dashboard-container {
    max-width: 1000px;
    margin: 0 auto;
    padding: 24px;
    font-family: 'Helvetica Neue', sans-serif;
    background-color: #f9f9f9;
    min-height: 90vh;
  }
  
  .loading-container, .error-container {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 50vh;
    text-align: center;
  }
  
  .loading-spinner {
    width: 50px;
    height: 50px;
    border: 5px solid rgba(59, 130, 246, 0.2);
    border-left-color: #3b82f6;
    border-radius: 50%;
    animation: spin 1s linear infinite;
    margin-bottom: 20px;
  }
  
  @keyframes spin {
    to { transform: rotate(360deg); }
  }
  
  .retry-button, .back-button {
    padding: 8px 16px;
    border-radius: 4px;
    margin-top: 15px;
    cursor: pointer;
    font-weight: 500;
    border: none;
  }
  
  .retry-button {
    background-color: #3b82f6;
    color: white;
    margin-right: 10px;
  }
  
  .back-button {
    background-color: #6b7280;
    color: white;
    text-decoration: none;
  }
  
  .dashboard-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    background: white;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.05);
    margin-bottom: 24px;
  }
  
  .user-info {
    display: flex;
    align-items: center;
  }
  
  .user-avatar {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    margin-right: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 32px;
    font-weight: bold;
  }
  
  .user-details {
    display: flex;
    flex-direction: column;
  }
  
  .user-name {
    font-size: 24px;
    font-weight: bold;
    margin-bottom: 4px;
  }
  
  .user-email {
    color: #666;
    margin-bottom: 6px;
  }
  
  .user-role {
    background-color: #d1fae5;
    color: #065f46;
    font-size: 12px;
    padding: 4px 8px;
    border-radius: 4px;
    display: inline-block;
    width: fit-content;
  }
  
  .action-links {
    margin-top: 12px;
    display: flex;
    gap: 10px;
  }
  
  .back-to-list, .view-self {
    font-size: 14px;
    padding: 4px 10px;
    border-radius: 4px;
    text-decoration: none;
    color: white;
  }
  
  .back-to-list {
    background-color: #6b7280;
  }
  
  .view-self {
    background-color: #3b82f6;
  }
  
  .quick-stats {
    display: flex;
    gap: 16px;
    flex-wrap: wrap;
  }
  
  .stat-card {
    background-color: #f8fafc;
    padding: 12px 16px;
    border-radius: 8px;
    min-width: 120px;
    text-align: center;
  }
  
  .stat-card h3 {
    font-size: 14px;
    color: #64748b;
    margin-bottom: 8px;
  }
  
  .stat-value {
    font-size: 24px;
    font-weight: bold;
    color: #0f172a;
    margin: 0;
  }
  
  .dashboard-content {
    display: flex;
    gap: 24px;
  }
  
  .content-left {
    flex: 3;
    display: flex;
    flex-direction: column;
    gap: 24px;
  }
  
  .content-right {
    flex: 2;
    display: flex;
    flex-direction: column;
    gap: 24px;
  }
  
  .section-card {
    background: white;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
  }
  
  .card-header h3 {
    font-size: 18px;
    color: #0f172a;
    margin: 0;
  }
  
  .empty-message {
    padding: 20px;
    text-align: center;
    color: #64748b;
    background-color: #f8fafc;
    border-radius: 8px;
  }
  
  .courses-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  
  .course-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    border-radius: 8px;
    background-color: #f8fafc;
  }
  
  .course-info {
    flex: 1;
  }
  
  .course-info h4 {
    margin: 0;
    font-size: 16px;
  }
  
  .view-btn {
    background-color: #3b82f6;
    color: white;
    border: none;
    padding: 8px 12px;
    border-radius: 4px;
    cursor: pointer;
    font-size: 14px;
  }
  
  .circle-progress-container {
    display: flex;
    justify-content: center;
    align-items: center;
    position: relative;
    margin: 30px 0;
  }
  
  .circle-progress {
    transform: rotate(-90deg);
  }
  
  .circle-bg {
    stroke-linecap: round;
  }
  
  .circle-progress-bar {
    stroke-linecap: round;
    transition: stroke-dashoffset 0.5s;
  }
  
  .percentage {
    position: absolute;
    font-size: 24px;
    font-weight: bold;
  }
  
  @media (max-width: 1024px) {
    .dashboard-header {
      flex-direction: column;
      align-items: flex-start;
    }
    
    .quick-stats {
      margin-top: 20px;
      width: 100%;
      justify-content: space-between;
    }
    
    .dashboard-content {
      flex-direction: column;
    }
  }
  
  @media (max-width: 768px) {
    .dashboard-header {
      flex-direction: column;
      align-items: flex-start;
    }
    
    .quick-stats {
      margin-top: 20px;
      width: 100%;
      justify-content: space-between;
      flex-wrap: wrap;
      gap: 10px;
    }
    
    .stat-card {
      flex: 1 1 auto;
      min-width: 100px;
      padding: 10px;
    }
    
    .stat-card h3 {
      font-size: 12px;
    }
    
    .stat-value {
      font-size: 20px;
    }
    
    .user-avatar {
      width: 60px;
      height: 60px;
      font-size: 24px;
      margin-right: 15px;
    }

    .user-name {
      font-size: 20px;
    }

    .user-email {
      font-size: 14px;
    }
    
    .user-role {
      font-size: 11px;
      padding: 3px 6px;
    }

    .action-links {
      flex-direction: column;
      gap: 8px;
      margin-top: 10px;
    }

    .back-to-list, .view-self {
      font-size: 12px;
      padding: 6px 10px;
    }
    
    .dashboard-content {
      flex-direction: column;
      gap: 20px;
    }
    
    .section-card {
      padding: 15px;
    }

    .card-header h3 {
      font-size: 16px;
    }

    .course-item {
      flex-direction: column;
      align-items: flex-start;
      gap: 10px;
      padding: 12px;
    }

    .view-btn {
      width: 100%;
      text-align: center;
      padding: 8px 12px;
    }
  }
  
  @media (max-width: 576px) {
    .dashboard-container {
      padding: 15px;
    }

    .dashboard-header {
      padding: 15px;
    }
    
    .user-avatar {
      width: 50px;
      height: 50px;
      font-size: 20px;
      margin-right: 10px;
    }
    
    .user-name {
      font-size: 18px;
    }

    .user-email {
      font-size: 13px;
    }

    .quick-stats {
      gap: 8px;
    }

    .stat-card {
      padding: 8px;
      min-width: unset;
      flex-basis: calc(50% - 4px);
    }

    .stat-card h3 {
      font-size: 10px;
    }

    .stat-value {
      font-size: 18px;
    }

    .section-card {
      padding: 10px;
    }

    .card-header h3 {
      font-size: 15px;
    }

    .empty-message, .courses-list {
      padding: 10px;
    }
    
    .course-item {
      padding: 10px;
    }

    .course-info h4 {
      font-size: 14px;
    }

    .circle-progress-container {
      margin: 20px 0;
    }
    
    .circle-progress,
    .circle-bg,
    .circle-progress-bar {
      width: 100px;
      height: 100px;
      r: 46;
      stroke-width: 6;
    }

    .percentage {
      font-size: 20px;
    }

  }
  </style>