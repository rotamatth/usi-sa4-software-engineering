<template>
  <div class="users-list-container">
    <h1 class="page-title">All Users</h1>
    
    <div v-if="loading" class="loading-message">
      <div class="spinner"></div>
      <p>Loading users...</p>
    </div>
    
    <div v-else-if="error" class="error-message">
      <p>{{ error }}</p>
      <button @click="fetchUsers" class="retry-button">Retry</button>
      <p class="error-tip" v-if="error.includes('Failed to fetch')">
        Check your network connection or API server status.
      </p>
    </div>
    
    <div v-else class="users-list">
      <div class="search-bar">
        <input 
          type="text" 
          v-model="searchQuery" 
          placeholder="Search users..." 
          class="search-input"
        />
      </div>
      
      <div class="user-list-items">
        <div v-for="user in filteredUsers" :key="user.id" class="user-item">
          <div class="user-item-header">
            <div class="user-basic-info" @click="navigateToUserProfile(user.id)">
              <span class="user-avatar" :style="{ backgroundColor: getAvatarColor(user.name) }">
                {{ getInitials(user.name) }}
              </span>
              <div class="user-text-info">
                <h3 class="user-name">{{ user.name }}</h3>
                <p class="user-email">{{ user.email }}</p>
              </div>
            </div>
            <div class="user-role">{{ formatRole(user.userType) }}</div>
            <div class="toggle-icon" @click="toggleUserDetails(user.id)">
              {{ expandedUsers.includes(user.id) ? '▼' : '►' }}
            </div>
          </div>
          
          <div v-if="expandedUsers.includes(user.id)" class="user-details">
            <div class="user-details-grid">
              <div class="detail-item">
                <strong>Name:</strong> {{ user.name }}
              </div>
              <div class="detail-item">
                <strong>Email:</strong> {{ user.email }}
              </div>
              <div class="detail-item">
                <strong>Role:</strong> {{ formatRole(user.userType) }}
              </div>
            </div>
            
            <div class="user-action-buttons">
              <button @click="navigateToUserProfile(user.id)" class="action-button">
                View Profile
              </button>
            </div>
          </div>
        </div>
      </div>
      
      <div v-if="filteredUsers.length === 0" class="no-results">
        <p>No users found matching your search.</p>
      </div>
    </div>
    
    <div class="back-link-container">
      <router-link to="/profile" class="back-link">Back to My Profile</router-link>
    </div>
  </div>
</template>

<script>
import { defineComponent, ref, computed, onMounted } from 'vue';
import { useUsersStore } from '@/stores/users';
import { useRouter } from 'vue-router';

export default defineComponent({
  name: 'AllUsersView',
  setup() {
    const usersStore = useUsersStore();
    const router = useRouter();
    const users = ref([]);
    const loading = ref(true);
    const error = ref(null);
    const searchQuery = ref('');
    const expandedUsers = ref([]);
    
    const fetchUsers = async () => {
      loading.value = true;
      error.value = null;
      
      try {
        const result = await usersStore.fetchAllUsers();
        users.value = result.allUsers || [];
        
        if (users.value.length === 0) {
          error.value = 'No users found';
        }
      } catch (err) {
        console.error('Error fetching users:', err);
        error.value = 'Failed to load users. Please try again.';
      } finally {
        loading.value = false;
      }
    };
    
    const filteredUsers = computed(() => {
      if (!searchQuery.value) return users.value;
      
      const query = searchQuery.value.toLowerCase();
      return users.value.filter(user => 
        user.name.toLowerCase().includes(query) || 
        user.email.toLowerCase().includes(query)
      );
    });
    
    const toggleUserDetails = (userId) => {
      if (expandedUsers.value.includes(userId)) {
        expandedUsers.value = expandedUsers.value.filter(id => id !== userId);
      } else {
        expandedUsers.value.push(userId);
      }
    };
    
    const navigateToUserProfile = (userId) => {
      router.push(`/users/${userId}`);
    };
    
    const getInitials = (name) => {
      if (!name) return '?';
      return name
        .split(' ')
        .map(part => part.charAt(0))
        .join('')
        .toUpperCase()
        .slice(0, 2);
    };
    
    const getAvatarColor = (name) => {
      if (!name) return '#3498db';
      
      // Generate deterministic color based on name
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
    
    const formatRole = (role) => {
      if (!role) return 'Unknown';
      
      const roleUpper = typeof role === 'string' ? role.toUpperCase() : String(role).toUpperCase();
      if (roleUpper === 'STUDENT') return 'Student';
      if (roleUpper === 'TEACHER') return 'Teacher';
      if (roleUpper === 'ADMIN') return 'Admin';
      
      return role;
    };
    
    onMounted(() => {
      fetchUsers();
    });
    
    return {
      users,
      loading,
      error,
      searchQuery,
      expandedUsers,
      filteredUsers,
      fetchUsers,
      toggleUserDetails,
      navigateToUserProfile,
      getInitials,
      getAvatarColor,
      formatRole
    };
  }
});
</script>

<style scoped>
.users-list-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 30px 20px;
}

.page-title {
  text-align: center;
  font-size: 2rem;
  color: #2c3e50;
  margin-bottom: 30px;
}

.loading-message, .error-message, .no-results {
  text-align: center;
  padding: 40px 0;
  color: #6c757d;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid rgba(0, 0, 0, 0.1);
  border-left-color: #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.retry-button {
  padding: 8px 16px;
  background-color: #e74c3c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-top: 15px;
}

.error-tip {
  font-size: 0.85rem;
  color: #666;
  margin-top: 10px;
  font-style: italic;
}

.search-bar {
  margin-bottom: 20px;
}

.search-input {
  width: 100%;
  padding: 10px 15px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
  box-sizing: border-box;
}

.search-input:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 3px rgba(52, 152, 219, 0.5);
}

.user-list-items {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.user-item {
  border: 1px solid #ddd;
  border-radius: 8px;
  overflow: hidden;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.user-item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 20px;
  transition: background-color 0.2s;
  flex-wrap: wrap;
}

.user-basic-info {
  display: flex;
  align-items: center;
  gap: 15px;
  flex-grow: 1;
  flex-basis: 0;
  cursor: pointer;
}

.user-basic-info:hover {
  background-color: #f8f9fa;
}

.user-avatar {
  width: 40px;
  height: 40px;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  flex-shrink: 0;
}

.user-text-info {
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.user-name {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
  word-break: break-word;
}

.user-email {
  margin: 0;
  font-size: 0.85rem;
  color: #6c757d;
  word-break: break-word;
}

.user-role {
  background-color: #e9ecef;
  padding: 5px 10px;
  border-radius: 15px;
  font-size: 0.85rem;
  color: #495057;
  flex-shrink: 0;
  margin-left: 15px;
  margin-right: 15px;
  align-self: center;
}

.toggle-icon {
  color: #6c757d;
  font-size: 0.85rem;
  cursor: pointer;
  padding: 5px;
  flex-shrink: 0;
  align-self: center;
}

.user-details {
  padding: 20px;
  border-top: 1px solid #ddd;
  background-color: #f8f9fa;
}

.user-details-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 15px;
  margin-bottom: 20px;
}

.detail-item {
  font-size: 0.9rem;
}

.detail-item strong {
  font-weight: 600;
  color: #495057;
}

.user-action-buttons {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.action-button {
  padding: 8px 15px;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: background-color 0.2s;
}

.action-button:hover {
  background-color: #2980b9;
}

.back-link-container {
  text-align: center;
  margin-top: 30px;
}

.back-link {
  display: inline-block;
  padding: 8px 15px;
  background-color: #6c757d;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.back-link:hover {
  background-color: #5a6268;
}

@media (max-width: 768px) {
  .user-item-header {
    /* align-items: flex-start; */
  }
  
  .user-basic-info {
    flex-basis: 100%;
    margin-bottom: 10px;
  }
  
  .user-role {
    margin-top: 0;
    margin-left: 0;
    margin-right: 15px;
  }
  
  .user-details-grid {
    grid-template-columns: 1fr;
  }
  
  .user-action-buttons {
    flex-direction: column;
  }
  
  .action-button {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .users-list-container {
    padding: 20px 15px;
  }
  
  .user-list-items {
    gap: 10px;
  }
  
  .back-link-container {
    margin-top: 20px;
  }
  
  .back-link {
    padding: 6px 12px;
    font-size: 0.85rem;
  }
  
  .search-input {
    padding: 8px 12px;
    font-size: 14px;
  }
  
  .page-title {
    font-size: 1.5rem;
    margin-bottom: 20px;
  }
  
  .user-item-header {
    padding: 12px 15px;
  }
  
  .user-avatar {
    width: 32px;
    height: 32px;
    font-size: 0.8rem;
  }
  
  .user-name {
    font-size: 0.9rem;
  }
  
  .user-email {
    font-size: 0.8rem;
  }
  
  .user-role {
    font-size: 0.75rem;
    padding: 4px 8px;
    margin-right: 10px;
  }
  
  .toggle-icon {
    /* margin-top: 10px; */
  }
  
  .loading-message, .error-message, .no-results {
    padding: 30px 0;
  }
  
  .spinner {
    width: 30px;
    height: 30px;
    border-width: 3px;
  }
  
  .retry-button {
    padding: 6px 12px;
    font-size: 0.85rem;
  }
}

@media (min-width: 481px) and (max-width: 768px) {
  .users-list-container {
    max-width: 100%;
    padding: 25px 20px;
  }
  
  .user-details-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>