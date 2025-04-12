<template>
    <div class="exercise-stats">
      <h1 class="title">Exercise Statistics</h1>
      
      <div v-if="loading" class="loading">
        Loading...
      </div>
      
      <div v-else-if="error" class="error">
        {{ error }}
      </div>
      
      <div v-else class="stats-container">
        <!-- Basic Information Cards -->
        <div class="stats-cards">
          <div class="stat-card">
            <h3>Total Attempts</h3>
            <p class="stat-value">{{ stats.totalAttempts }}</p>
          </div>
          <div class="stat-card">
            <h3>Completed</h3>
            <p class="stat-value">{{ stats.completedAttempts }}</p>
          </div>
          <div class="stat-card">
            <h3>Average Score</h3>
            <p class="stat-value">{{ stats.avgScore.toFixed(1) }}</p>
          </div>
        </div>
        
        <!-- Score Distribution Chart -->
        <div class="chart-container">
          <canvas ref="scoreChart"></canvas>
        </div>
        
        <!-- Detailed Statistics Table -->
        <div class="stats-table">
          <table>
            <thead>
              <tr>
                <th>Score Range</th>
                <th>Number of Students</th>
                <th>Percentage</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(range, index) in scoreRanges" :key="index">
                <td>{{ range.label }}</td>
                <td>{{ range.count }}</td>
                <td>{{ ((range.count / stats.totalAttempts) * 100).toFixed(1) }}%</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </template>
  
  <script>
  import { ref, onMounted, nextTick } from 'vue'
  import { useRoute } from 'vue-router'
  import Chart from 'chart.js/auto'
  
  export default {
    name: 'ExerciseStatsView',
    setup() {
      const route = useRoute()
      const exerciseId = route.params.id
      const loading = ref(true)
      const error = ref(null)
      const stats = ref({
        totalAttempts: 0,
        completedAttempts: 0,
        avgScore: 0
      })
      const scoreChart = ref(null)
      const chartInstance = ref(null)
      const scoreRanges = ref([
        { label: '0-20', count: 0 },
        { label: '21-40', count: 0 },
        { label: '41-60', count: 0 },
        { label: '61-80', count: 0 },
        { label: '81-100', count: 0 }
      ])
  
      const drawChart = async () => {
        // Ensure previous chart instance is destroyed
        if (chartInstance.value) {
          chartInstance.value.destroy();
        }
  
        // Wait for DOM update
        await nextTick();
  
        // Ensure canvas element exists
        if (!scoreChart.value) {
          console.error('Canvas element not found');
          return;
        }
  
        const ctx = scoreChart.value.getContext('2d');
        chartInstance.value = new Chart(ctx, {
          type: 'bar',
          data: {
            labels: scoreRanges.value.map(r => r.label),
            datasets: [{
              label: 'Student Score Distribution (%)',
              data: scoreRanges.value.map(r => r.count),
              backgroundColor: 'rgba(54, 162, 235, 0.5)',
              borderColor: 'rgba(54, 162, 235, 1)',
              borderWidth: 1
            }]
          },
          options: {
            responsive: true,
            scales: {
              y: {
                beginAtZero: true,
                max: 100,
                title: {
                  display: true,
                  text: 'Percentage (%)'
                }
              },
              x: {
                title: {
                  display: true,
                  text: 'Score Range'
                }
              }
            },
            plugins: {
              title: {
                display: true,
                text: 'Student Score Distribution'
              }
            }
          }
        });
      };
  
      const fetchStats = async () => {
        try {
          // Fetch exercise attempt data
          const attemptsResponse = await fetch(`http://localhost:8080/exercises/${exerciseId}/stats`, {
            credentials: 'include'
          });
          
          if (!attemptsResponse.ok) {
            // If authentication error, redirect to login page
            if (attemptsResponse.status === 401 || attemptsResponse.status === 403) {
              window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
              return;
            }
            throw new Error('Failed to fetch statistics data');
          }
          
          const attempts = await attemptsResponse.json();
          
          // Calculate statistics
          const totalAttempts = attempts.length;
          const completedAttempts = attempts.filter(a => a.successful).length;
          const avgScore = attempts.length > 0 
            ? attempts.reduce((sum, a) => sum + (a.successful ? 100 : 0), 0) / attempts.length 
            : 0;
          
          stats.value = {
            totalAttempts,
            completedAttempts,
            avgScore
          };
          
          // Calculate score distribution
          scoreRanges.value.forEach(range => {
            const [min, max] = range.label.split('-').map(Number);
            const score = attempts.length > 0 
              ? (attempts.filter(a => {
                  const attemptScore = a.successful ? 100 : 0;
                  return attemptScore >= min && attemptScore <= max;
                }).length / attempts.length) * 100
              : 0;
            range.count = Math.round(score);
          });
          
          // Draw chart
          await drawChart();
        } catch (err) {
          console.error('Error fetching stats:', err);
          error.value = err.message;
          // If network error, might be due to CORS issues, redirect to login page
          if (err.message === 'Failed to fetch') {
            window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
          }
        } finally {
          loading.value = false;
        }
      }
  
      onMounted(fetchStats)
  
      return {
        loading,
        error,
        stats,
        scoreChart,
        scoreRanges
      }
    }
  }
  </script>
  
  <style scoped>
  .exercise-stats {
    padding: 20px;
    max-width: 1200px;
    margin: 0 auto;
  }
  
  .title {
    text-align: center;
    margin-bottom: 30px;
    color: #2c3e50;
  }
  
  .stats-cards {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 20px;
    margin-bottom: 30px;
  }
  
  .stat-card {
    background: white;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    text-align: center;
  }
  
  .stat-value {
    font-size: 24px;
    font-weight: bold;
    color: #3498db;
    margin: 10px 0;
  }
  
  .chart-container {
    background: white;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    margin-bottom: 30px;
  }
  
  .stats-table {
    background: white;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  }
  
  table {
    width: 100%;
    border-collapse: collapse;
  }
  
  th, td {
    padding: 12px;
    text-align: left;
    border-bottom: 1px solid #eee;
  }
  
  th {
    background-color: #f8f9fa;
    font-weight: 600;
  }
  
  .loading, .error {
    text-align: center;
    padding: 20px;
    font-size: 18px;
  }
  
  .error {
    color: #e74c3c;
  }
  
  @media (max-width: 768px) {
    .stats-cards {
      grid-template-columns: 1fr;
    }
    
    .chart-container {
      overflow-x: auto;
    }
  }
  </style> 