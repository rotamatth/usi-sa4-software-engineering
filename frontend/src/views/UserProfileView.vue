<script>
export default {
  name: "UserProfileView"
}
</script>

<template>
  <main class="profile-container">
    <!-- Header -->
     <!-- TODO: All the value should be changed according to backend. -->
    <div class="profile-header">
      <img class="profile-avatar" src="https://www.freshpoint.com/wp-content/uploads/2019/04/freshpoint-produce-101-banana-peel.jpg" alt="Avatar" />
      <div class="profile-info">
        <h2 class="profile-name">banana</h2>
        <p class="profile-email">banana@usi.ch</p>
        <span class="profile-role">student</span>
      </div>
    </div>


   <div class="profile-cards">
    <!-- The value should be changed according to backend -->
       <InfoCard title="Progress" :value="profile?.progress" subtitle="Overall Completion" />
       <InfoCard title="Exercises Attempted" :value="profile?.attempted" subtitle="Overall Completion" />
       <InfoCard title="Average Score" :value="profile?.avgScore" />
   </div>



    <div class="profile-table">
      <div class="table-header">
        <h3>Recent Exercises</h3>
        <button class="view-all-button">View All</button>
      </div>
      <table>
        <thead>
          <tr>
            <th>Exercise</th>
            <th>Score</th>
            <th>Date</th>
            <th>Status</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item, index) in exercises" :key="index">
            <td>{{ item.name }}</td>
            <td>{{ item.score }}</td>
            <td>{{ item.date }}</td>
            <td><span class="status">{{ item.status }}</span></td>
            <td><a href="#">View Details</a></td>
          </tr>
        </tbody>
      </table>
    </div>
  </main>
</template>

<script setup>
import InfoCard from '@/components/Profile_InfoCard.vue'
const exercises = [
  { name: 'Advanced Data Structures', score: '95%', date: 'Oct 15, 2023', status: 'Completed' },
  { name: 'Algorithm Analysis', score: '88%', date: 'Oct 12, 2023', status: 'Completed' },
  { name: 'Database Design', score: '92%', date: 'Oct 10, 2023', status: 'Completed' },
]
</script>

<style scoped>
main.profile-container {
  max-width: 1000px;
  margin: 40px auto;
  padding: 24px;
  font-family: 'Helvetica Neue', sans-serif;
  background-color: #f9f9f9;
  min-height: 90vh;
}

.profile-header {
  display: flex;
  align-items: center;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  margin-bottom: 32px;
}

.profile-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  margin-right: 20px;
}

.profile-info {
  display: flex;
  flex-direction: column;
}

.profile-name {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 4px;
}

.profile-email {
  color: #666;
  margin-bottom: 6px;
}

.profile-role {
  background-color: #d1fae5;
  color: #065f46;
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 4px;
  display: inline-block;
  width: fit-content;
}

.profile-cards {
  display: flex;
  gap: 20px;
  margin-bottom: 32px;
}



.profile-table {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.view-all-button {
  background-color: #3b82f6;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.view-all-button:hover {
  background-color: #2563eb;
}

table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

th, td {
  padding: 12px 8px;
  border-bottom: 1px solid #eee;
  text-align: left;
}

.status {
  background-color: #d1fae5;
  color: #065f46;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
}
</style>