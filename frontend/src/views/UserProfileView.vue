<script>
import { RouterLink } from 'vue-router';
import { ref, computed, onMounted } from 'vue';

import { useUsersStore } from '@/stores/users'
import { useTopicsStore } from '@/stores/topics'

const usersStore = useUsersStore()
const topicsStore = useTopicsStore()

export default {
  name: "StudentDashboardView",
  components: {
    RouterLink
  },
  setup() {
    // User information
    const user = ref(null)
    const completedTopics = ref([])
    onMounted(async () => {

      //fetch user

      await usersStore.fetchUsers()
      await usersStore.fetchUserStats()
      user.value = usersStore.users[0]

      //fetch topics
      await topicsStore.fetchTopics()

      const userId = usersStore.users[0]?.id
      if (userId) {
        const result = await topicsStore.fetchTopicStats(userId)
        completedTopics.value = result
        
       }

    })
    const userName = computed(() => user.value?.name || 'Loading...')
    const userEmail = computed(() => user.value?.email || 'Loading...')
    const userType = computed(() => user.value?.userType || 'Loading...')

    // Statistics data
    const overallProgress = computed(() => {
      return parseFloat((usersStore.userStats?.completionRate || 0).toFixed(1))
})
    const total = computed(() => usersStore.userStats?.total || 0)
    const correct = computed(() => usersStore.userStats?.correct || 0)
    const incorrect = computed(() => usersStore.userStats?.incorrect || 0)
    const totalExercisesAssigned = computed(() => usersStore.userStats?.totalExercisesAssigned || 0)

    const averageScore = computed(() => {
    const correct = usersStore.userStats?.correct || 0
    const total = usersStore.userStats?.total || 0
    return Math.round((correct / total) * 0)
})

    
    // Topic data
    const courses = computed(() => {return topicsStore.topics.slice(0, 4);
})
    
    // Circle progress calculation
    const circumference = computed(() => 2 * Math.PI * 54);
    const dashOffset = computed(() => {
      return circumference.value * (1 - overallProgress.value / 100);
    });
    
    
    
    onMounted(() => {
      // Logic for fetching data from API can be added here
      console.log('Dashboard mounted');
    });

    return {
      userName,
      userEmail,
      userType,
      overallProgress,
      total,
      correct,
      incorrect,
      totalExercisesAssigned,
      averageScore,
      courses,
      completedTopics,
      circumference,
      dashOffset,
    };
  }
};
</script>

<template>
  <main class="dashboard-container">
    <!-- Personal Information Overview -->
    <div class="dashboard-header">
      <div class="user-info">
        <img class="user-avatar"
          src="https://www.freshpoint.com/wp-content/uploads/2019/04/freshpoint-produce-101-banana-peel.jpg"
          alt="Avatar" />
        <div class="user-details">
          <h2 class="user-name">{{ userName }}</h2>
          <p class="user-email">{{ userEmail }}</p>
          <span class="user-role">{{ userType }}</span>
          <RouterLink to="/users" class="all-users-link">
            View All Users
          </RouterLink>
        </div>
      </div>
      <div class="quick-stats">
        <div class="stat-card">
          <h3>Total attempts</h3>
          <p class="stat-value">{{ total }}</p>
        </div>
        <div class="stat-card">
          <h3>Correct Exercises</h3>
          <p class="stat-value">{{ correct }}</p>
        </div>
        <div class="stat-card">
          <h3>Incorrect Exercise</h3>
          <p class="stat-value">{{ incorrect }}</p>
        </div>
        <div class="stat-card">
          <h3>Total Assigned Exercise</h3>
          <p class="stat-value">{{ totalExercisesAssigned }}</p>
        </div>
      </div>
    </div>

    <!-- Main Content Area -->
    <div class="dashboard-content">
      <!-- Left Side: Course Progress -->
      <div class="content-left">
        <div class="section-card">
          <div class="card-header">
            <h3>My Topics</h3>
            <RouterLink to="/topics" class="view-all">View All</RouterLink>
          </div>
          <div class="courses-list">
            <div v-for="(course, index) in courses" :key="index" class="course-item">
              <div class="course-info">
                <h4>{{ course.name }}</h4>
              </div>
              <!-- TODO:The link need to fix later -->
              <RouterLink :to="`/topics/${course.id}`" class="continue-btn">Continue Learning</RouterLink>
            </div>
          </div>
        </div>
      </div>

      <!-- Right Side: Recent Activities and Quick Access -->
      <div class="content-right">
        <!-- Progress Circle Chart -->
        <div class="section-card">
          <div class="card-header">
            <h3>Overall Progress</h3>
          </div>
          <div class="circle-progress-container">
            <svg class="circle-progress" width="120" height="120" viewBox="0 0 120 120">
              <circle class="circle-bg" cx="60" cy="60" r="54" stroke="#e6e6e6" stroke-width="8" fill="none" />
              <circle class="circle-progress-bar" cx="60" cy="60" r="54" stroke="#0b59d6" stroke-width="8" fill="none"
                :stroke-dasharray="circumference" :stroke-dashoffset="dashOffset" />
            </svg>
            <div class="percentage">{{ overallProgress }}%</div>
          </div>
        </div>


        <!-- Recent Exercises -->
        <div class="section-card">
          <div class="card-header">
            <h3>Completed Topics</h3>
          </div>
          <table class="exercises-table">
            <thead>
              <tr>
                <th>Topic Name</th>
                <th>Total Attampts</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(topic, index) in completedTopics" :key="index">
                <td>{{ topic.name }}</td>
                <td>{{ topic.totalAttampts }}</td>
              </tr>
            </tbody>
          </table>
        </div>
         
      </div>
    </div>
  </main>
</template>



<style scoped>
.dashboard-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 24px;
  font-family: 'Helvetica Neue', sans-serif;
  background-color: #f9f9f9;
  min-height: 90vh;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  margin-bottom: 24px;
}

.user-info {
  display: flex;
  align-items: center;
}

.user-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  margin-right: 20px;
  object-fit: cover;
}

.user-details {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 20px;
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

.quick-stats {
  display: flex;
  gap: 16px;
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
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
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

.view-all {
  color: #3b82f6;
  font-size: 14px;
  text-decoration: none;
  cursor: pointer;
}

.view-all:hover {
  text-decoration: underline;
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
  padding: 12px;
  border-radius: 8px;
  background-color: #f8fafc;
}

.course-info {
  flex: 1;
}

.course-info h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
}

.progress-bar {
  height: 8px;
  background-color: #e2e8f0;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 8px;
}

.progress-fill {
  height: 100%;
  border-radius: 4px;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #64748b;
}

.continue-btn {
  background-color: #3b82f6;
  color: white;
  border: none;
  padding: 8px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  text-decoration: none;
}

.continue-btn:hover {
  background-color: #2563eb;
}

.achievements {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.stars-section {
  margin-bottom: 16px;
}

.stars-label {
  font-size: 14px;
  color: #64748b;
  margin-bottom: 8px;
}

.stars-container {
  display: flex;
  gap: 8px;
}

.star {
  font-size: 24px;
  color: #e2e8f0;
}

.star-achieved {
  color: #f59e0b;
}

.badges {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.badge-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background-color: #f8fafc;
  border-radius: 8px;
}

.badge-icon {
  font-size: 24px;
  margin-right: 16px;
}

.badge-locked {
  opacity: 0.5;
}

.badge-info h4 {
  margin: 0 0 4px 0;
  font-size: 16px;
}

.badge-info p {
  margin: 0;
  font-size: 12px;
  color: #64748b;
}

.circle-progress-container {
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  margin: 20px 0;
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

.activities {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.activity-item {
  display: flex;
  padding: 12px;
  background-color: #f8fafc;
  border-radius: 8px;
}

.activity-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-right: 16px;
  color: white;
}

.activity-icon.course {
  background-color: #3b82f6;
}

.activity-icon.exercise {
  background-color: #10b981;
}

.activity-icon.achievement {
  background-color: #f59e0b;
}

.activity-info h4 {
  margin: 0 0 4px 0;
  font-size: 16px;
}

.activity-info p {
  margin: 0 0 4px 0;
  font-size: 14px;
}

.activity-time {
  font-size: 12px;
  color: #64748b;
}

.exercises-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.exercises-table th,
.exercises-table td {
  padding: 12px 8px;
  border-bottom: 1px solid #e2e8f0;
  text-align: left;
}

.status {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status.Completed {
  background-color: #d1fae5;
  color: #065f46;
}

.status.in-progress {
  background-color: #e0f2fe;
  color: #0369a1;
}

.status.not-started {
  background-color: #f3f4f6;
  color: #4b5563;
}

.all-users-link {
  display: inline-block;
  margin-top: 10px;
  padding: 6px 12px;
  background-color: #3b82f6;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  font-size: 14px;
  transition: background-color 0.2s;
}

.all-users-link:hover {
  background-color: #2563eb;
}

@media (max-width: 1024px) {
  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .quick-stats {
    margin-top: 16px;
    width: 100%;
    justify-content: space-between;
  }

  .dashboard-content {
    flex-direction: column;
  }
}

@media (max-width: 768px) {
  .quick-stats {
    flex-wrap: wrap;
  }

  .stat-card {
    flex: 1;
    min-width: 100px;
  }
}
</style>