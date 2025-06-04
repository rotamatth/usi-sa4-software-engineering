<template>
  <main class="dashboard-container">
    <!-- Personal Information Overview -->
    <div class="dashboard-header">
      <div class="user-info">
        <img class="user-avatar" src="https://www.freshpoint.com/wp-content/uploads/2019/04/freshpoint-produce-101-banana-peel.jpg" alt="Avatar" />
        <div class="user-details">
          <h2 class="user-name">{{ userName }}</h2>
          <p class="user-email">{{ userEmail }}</p>
          <span class="user-role">{{userType}}</span>
        </div>
      </div>
      <div class="quick-stats">
        <div class="stat-card">
          <h3>Active Topics</h3>
          <p class="stat-value">{{ topicsCount }}</p>
        </div>
        <div class="stat-card">
          <h3>Total Students</h3>
          <p class="stat-value">{{ studentCount }}</p>
        </div>
        <div class="stat-card">
          <h3>Total Teachers</h3>
          <p class="stat-value">{{ teacherCount }}</p>
        </div>
      </div>
    </div>

    <!-- Main Content Area -->
    <div class="dashboard-content">
      <!-- Left Side: Course Management -->
      <div class="content-left">
        <div class="section-card">
          <div class="card-header">
            <h3>My Topics</h3>
            <RouterLink to="/TeacherTopics" class="view-all">Manage All</RouterLink>
          </div>
          <div class="courses-list">
            <div v-for="(course, index) in courses" :key="index" class="course-item">
              <div class="course-info">
                <h4>{{ course.name }}</h4>
                
              </div>
              <div class="course-actions">
                <RouterLink :to="`/topics/${course.id}`" class="action-btn view-btn">
                  <i class="pi pi-eye"></i> View
                </RouterLink>
                
              </div>
            </div>
          </div>
          
        </div>

      </div>
    </div>
  </main>
</template>

<script>
import { RouterLink } from 'vue-router';
import { ref, computed, onMounted } from 'vue';
import { useUsersStore } from '@/stores/users'
import { useTopicsStore } from '@/stores/topics'

const usersStore = useUsersStore()
const topicsStore = useTopicsStore()


export default {
  name: "TeacherDashboardView",
  components: {
    RouterLink
  },
  setup() {
    // User information
     const user = ref(null)
     onMounted(async () => {
      //fetch user
      await usersStore.fetchUsers()
      user.value = usersStore.users[0]
      //fetch topics
      await topicsStore.fetchTopics()
      //fetch the number of teachers and students
      const { studentCount: students, teacherCount: teachers } = await usersStore.fetchAllUsers()
        studentCount.value = students
        teacherCount.value = teachers
    })

    const userName = computed(() => user.value?.name || 'Loading...')
    const userEmail = computed(() => user.value?.email || 'Loading...')
    const userType = computed(() => user.value?.userType || 'Loading...')
    
    // Statistics data
    const topicsCount = computed(() => topicsStore.topicsCount);
    const studentCount = ref(0);
    const teacherCount = ref(0);

    // Topic data
    const courses = computed(() => {return topicsStore.topics.slice(0, 4);
})
    
    // Performance data
    const performanceData = ref([
      {
        name: 'Programming Fundamentals',
        excellent: 35,
        good: 40,
        average: 20,
        needsImprovement: 5
      },
      {
        name: 'Java Programming',
        excellent: 25,
        good: 45,
        average: 20,
        needsImprovement: 10
      },
      {
        name: 'React Frontend',
        excellent: 20,
        good: 30,
        average: 35,
        needsImprovement: 15
      }
    ]);
    
    // Upcoming deadlines
    const upcomingDeadlines = ref([
      {
        day: '15',
        month: 'Oct',
        title: 'Data Structures Assignment',
        course: 'Programming Fundamentals',
        time: '11:59 PM',
        submissions: '32/42'
      },
      {
        day: '18',
        month: 'Oct',
        title: 'OOP Concepts Quiz',
        course: 'Java Programming',
        time: '3:30 PM',
        submissions: '0/28'
      },
      {
        day: '22',
        month: 'Oct',
        title: 'React Components Project',
        course: 'React Frontend Development',
        time: '11:59 PM',
        submissions: '5/17'
      }
    ]);
    
    // Recent submissions
    const recentSubmissions = ref([
      { 
        id: 1,
        student: 'Alice Johnson', 
        exercise: 'Advanced Data Structures', 
        date: 'Today, 2:45 PM', 
        status: 'Pending Review' 
      },
      { 
        id: 2,
        student: 'Bob Smith', 
        exercise: 'Java Inheritance', 
        date: 'Today, 11:20 AM', 
        status: 'Pending Review' 
      },
      { 
        id: 3,
        student: 'Charlie Brown', 
        exercise: 'React Hooks', 
        date: 'Yesterday, 4:15 PM', 
        status: 'Reviewed' 
      },
      { 
        id: 4,
        student: 'Diana Prince', 
        exercise: 'Database Design', 
        date: 'Yesterday, 2:30 PM', 
        status: 'Needs Revision' 
      }
    ]);
    
    onMounted(() => {
      // Logic for fetching data from API can be added here
      console.log('Teacher Dashboard mounted');
    });
    
    return {
      userName,
      userEmail,
      userType,
      topicsCount,
      studentCount,
      teacherCount,
      courses,
      performanceData,
      upcomingDeadlines,
      recentSubmissions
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
  font-size: 14px;
}

.user-role {
  background-color: #e0f2fe;
  color: #0369a1;
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 4px;
  display: inline-block;
  width: fit-content;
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
  flex: 1;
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

.course-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #64748b;
}

.course-meta i {
  margin-right: 4px;
}

.course-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 12px;
  text-decoration: none;
  display: flex;
  align-items: center;
  gap: 4px;
}

.view-btn {
  background-color: #e0f2fe;
  color: #0369a1;
}

.edit-btn {
  background-color: #f1f5f9;
  color: #475569;
}

.add-new-container {
  margin-top: 16px;
  text-align: center;
}

.add-new-btn {
  background-color: #3b82f6;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.add-new-btn:hover {
  background-color: #2563eb;
}

.performance-chart {
  margin-top: 16px;
}

.chart-container {
  margin-top: 16px;
}

.chart-legend {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 4px;
}

.chart-bars {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.chart-bar-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.chart-bar-label {
  font-size: 14px;
  font-weight: 500;
}

.chart-bar-container {
  height: 24px;
  display: flex;
  width: 100%;
  border-radius: 4px;
  overflow: hidden;
}

.chart-bar {
  height: 100%;
}

.chart-bar.excellent {
  background-color: #4CAF50;
}

.chart-bar.good {
  background-color: #2196F3;
}

.chart-bar.average {
  background-color: #FFEB3B;
}

.chart-bar.needs-improvement {
  background-color: #FF5722;
}

.chart-bar-percentage {
  display: flex;
  font-size: 12px;
  color: #64748b;
}

.chart-bar-percentage span {
  flex: 1;
  text-align: center;
}

.deadlines-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.deadline-item {
  display: flex;
  padding: 12px;
  background-color: #f8fafc;
  border-radius: 8px;
  gap: 16px;
}

.deadline-date {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-width: 60px;
  padding: 8px;
  background-color: #e0f2fe;
  border-radius: 8px;
}

.date-day {
  font-size: 20px;
  font-weight: bold;
  color: #0369a1;
}

.date-month {
  font-size: 14px;
  color: #0369a1;
}

.deadline-info {
  flex: 1;
}

.deadline-info h4 {
  margin: 0 0 4px 0;
  font-size: 16px;
}

.deadline-info p {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #64748b;
}

.deadline-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #64748b;
}

.deadline-meta i {
  margin-right: 4px;
}

.submissions-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
  display: block;
  overflow-x: auto;
  white-space: nowrap;
}

.submissions-table thead {
  display: table;
  width: 100%;
  table-layout: fixed;
}

.submissions-table tbody {
  display: table;
  width: 100%;
  table-layout: fixed;
}

.submissions-table th, .submissions-table td {
  padding: 12px 8px;
  border-bottom: 1px solid #e2e8f0;
  text-align: left;
}

.status {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  white-space: nowrap;
}

.status.pending-review {
  background-color: #fef3c7;
  color: #92400e;
}

.status.reviewed {
  background-color: #d1fae5;
  color: #065f46;
}

.status.needs-revision {
  background-color: #fee2e2;
  color: #991b1b;
}

.review-btn {
  background-color: #3b82f6;
  color: white;
  border: none;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  text-decoration: none;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-top: 8px;
}

.quick-action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 16px;
  background-color: #f8fafc;
  border-radius: 8px;
  text-decoration: none;
  color: #0f172a;
  transition: transform 0.2s, background-color 0.2s;
}

.quick-action-btn:hover {
  background-color: #f1f5f9;
  transform: translateY(-2px);
}

.quick-action-btn i {
  font-size: 24px;
  margin-bottom: 8px;
  color: #3b82f6;
}

@media (max-width: 1024px) {
  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
    padding: 20px;
  }
  
  .user-info {
    margin-bottom: 16px;
  }

  .quick-stats {
    margin-top: 16px;
    width: 100%;
    justify-content: space-between;
    gap: 10px;
  }
  
  .stat-card {
    flex: 1;
    min-width: 100px;
    padding: 10px;
  }

  .stat-card h3 {
    font-size: 12px;
  }

  .stat-value {
    font-size: 20px;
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

  .view-all {
    font-size: 12px;
  }

  .courses-list {
    gap: 12px;
  }

  .course-item {
    padding: 10px;
  }

  .course-info h4 {
    font-size: 14px;
  }

  .course-meta {
    gap: 10px;
    font-size: 10px;
  }

  .action-btn {
    padding: 5px 10px;
    font-size: 11px;
  }

  .add-new-btn {
    padding: 6px 12px;
    font-size: 12px;
  }

  .quick-actions {
    gap: 10px;
  }

  .quick-action-btn {
    padding: 12px;
  }

  .quick-action-btn i {
    font-size: 20px;
  }
}

@media (max-width: 768px) {
  .dashboard-container {
    padding: 20px;
  }

  .dashboard-header {
    padding: 15px;
  }

  .user-avatar {
    width: 50px;
    height: 50px;
    font-size: 20px;
    margin-right: 15px;
  }

  .user-name {
    font-size: 18px;
  }

  .user-email {
    font-size: 12px;
  }

  .user-role {
    font-size: 10px;
    padding: 3px 6px;
  }

  .quick-stats {
    gap: 8px;
    justify-content: space-between;
  }

  .stat-card {
    flex-basis: calc(50% - 4px);
    min-width: unset;
    padding: 8px;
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

  .view-all {
    font-size: 11px;
  }

  .courses-list {
    gap: 10px;
  }

  .course-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
    padding: 8px;
  }

  .course-info h4 {
    font-size: 14px;
    margin-bottom: 4px;
  }

  .course-meta { 
    flex-direction: column;
    gap: 4px;
    font-size: 10px;
  }

  .course-actions {
    flex-direction: column;
    gap: 4px;
    width: 100%;
  }

  .action-btn {
    width: 100%;
    text-align: center;
    justify-content: center;
    padding: 6px 10px;
    font-size: 11px;
    gap: 4px;
    box-sizing: border-box;
  }

  .add-new-btn {
    padding: 6px 10px;
    font-size: 12px;
    gap: 6px;
  }

  .chart-legend {
    gap: 10px;
  }

  .legend-item {
    font-size: 10px;
  }

  .deadline-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
    padding: 10px;
  }

  .deadline-date {
    min-width: unset;
    padding: 6px;
    flex-direction: row;
    gap: 8px;
    align-self: flex-end;
  }

  .date-day {
    font-size: 18px;
  }

  .date-month {
    font-size: 12px;
  }

  .deadline-info h4 {
    font-size: 14px;
  }

  .deadline-info p {
    font-size: 12px;
  }

  .deadline-meta {
    flex-direction: column;
    gap: 4px;
    font-size: 10px;
  }

  .submissions-table th, .submissions-table td {
    padding: 10px 6px;
    font-size: 12px;
  }

  .review-btn {
    padding: 3px 6px;
    font-size: 11px;
  }

  .quick-actions {
    grid-template-columns: 1fr;
    gap: 10px;
  }

  .quick-action-btn {
    padding: 10px;
  }

  .quick-action-btn i {
    font-size: 20px;
    margin-bottom: 4px;
  }

  .quick-action-btn span {
    font-size: 12px;
  }
}

@media (max-width: 576px) {
  .dashboard-container {
    padding: 15px;
  }

  .dashboard-header {
    padding: 10px;
  }

  .user-info {
    flex-direction: column;
    align-items: center;
    margin-bottom: 16px;
    width: 100%;
  }

  .user-avatar {
    width: 40px;
    height: 40px;
    font-size: 18px;
    margin-right: 0;
    margin-bottom: 8px;
  }

  .user-details {
    align-items: center;
    text-align: center;
    width: 100%;
    margin-left: 0;
    margin-right: 0;
  }

  .user-name {
    font-size: 16px;
    margin-top: 0;
    margin-bottom: 4px;
  }

  .user-email {
    font-size: 11px;
    margin-top: 0;
    margin-bottom: 6px;
  }

  .user-role {
    font-size: 9px;
    padding: 2px 5px;
  }

  .quick-stats {
    gap: 6px;
    justify-content: space-between;
  }

  .stat-card {
    flex-basis: calc(50% - 3px);
    padding: 6px;
  }

  .stat-card h3 {
    font-size: 8px;
  }

  .stat-value {
    font-size: 14px;
  }

  .dashboard-content {
    gap: 15px;
  }

  .section-card {
    padding: 8px;
  }

  .card-header h3 {
    font-size: 14px;
  }

  .view-all {
    font-size: 10px;
  }

  .courses-list {
    gap: 8px;
  }

  .course-item {
    padding: 6px;
    gap: 6px;
  }

  .course-info h4 {
    font-size: 12px;
  }

  .course-meta {
    gap: 4px;
    font-size: 9px;
  }

  .action-btn {
    width: 100%;
    text-align: center;
    justify-content: center;
    padding: 4px 8px;
    font-size: 10px;
    gap: 3px;
    box-sizing: border-box;
  }

  .add-new-btn {
    padding: 5px 10px;
    font-size: 11px;
    gap: 5px;
  }

  .chart-legend {
    gap: 8px;
  }

  .legend-item {
    font-size: 9px;
  }

  .chart-bar-group {
    gap: 2px;
  }

  .chart-bar-label {
    font-size: 12px;
  }

  .chart-bar-container {
    height: 18px;
  }

  .chart-bar-percentage {
    font-size: 9px;
  }

  .deadline-item {
    gap: 8px;
    padding: 8px;
  }

  .deadline-date {
    padding: 4px;
    gap: 6px;
  }

  .date-day {
    font-size: 16px;
  }

  .date-month {
    font-size: 10px;
  }

  .deadline-info h4 {
    font-size: 12px;
  }

  .deadline-info p {
    font-size: 10px;
  }

  .deadline-meta {
    gap: 3px;
    font-size: 9px;
  }

  .submissions-table th, .submissions-table td {
    padding: 8px 4px;
    font-size: 10px;
  }

  .review-btn {
    padding: 2px 4px;
    font-size: 10px;
  }

  .quick-actions {
    gap: 8px;
  }

  .quick-action-btn {
    padding: 8px;
  }

  .quick-action-btn i {
    font-size: 18px;
    margin-bottom: 4px;
  }

  .quick-action-btn span {
    font-size: 10px;
  }
}
</style>