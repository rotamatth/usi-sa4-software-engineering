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
        
        <!-- Detailed Statistics Table (Overall Score Ranges) -->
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
                <td>{{ ((range.count / (stats.totalAttempts || 1)) * 100).toFixed(1) }}%</td>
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
  import { useExerciseStore } from '@/stores/exercise'
  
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
      const exercise = ref(null)
      const attempts = ref([])
      const exerciseStore = useExerciseStore()

      const drawChart = async () => {
        if (chartInstance.value) {
          chartInstance.value.destroy();
        }
        await nextTick();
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
          loading.value = true
          error.value = null
          const exerciseData = await exerciseStore.fetchExercise(exerciseId)
          if (!exerciseData) {
            throw new Error('Failed to fetch exercise details.')
          }
          exercise.value = exerciseData
          const attemptsResponse = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${exerciseId}/stats`, {
            credentials: 'include'
          })
          if (!attemptsResponse.ok) {
            if (attemptsResponse.status === 401 || attemptsResponse.status === 403) {
              window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
              return;
            }
            throw new Error('Failed to fetch statistics data');
          }
          const attemptsData = await attemptsResponse.json()
          attempts.value = attemptsData
          const totalAttempts = attemptsData.length;
          const completedAttempts = attemptsData.filter(a => a.successful).length;
          const avgScore = totalAttempts > 0 
            ? attemptsData.reduce((sum, a) => sum + (a.successful ? 100 : 0), 0) / totalAttempts 
            : 0;
          stats.value = {
            totalAttempts,
            completedAttempts,
            avgScore
          };
          scoreRanges.value.forEach(range => {
            const [min, max] = range.label.split('-').map(Number);
            const score = totalAttempts > 0 
              ? (attemptsData.filter(a => {
                  const attemptScore = a.successful ? 100 : 0;
                  return attemptScore >= min && attemptScore <= max;
                }).length / totalAttempts) * 100
              : 0;
            range.count = Math.round(score);
          });
          await drawChart();
        } catch (err) {
          console.error('Error fetching stats:', err);
          error.value = err.message;
          if (err.message === 'Failed to fetch') {
            window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/login/oauth2/code/switch-edu-id`;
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
        scoreRanges,
        exercise,
        attempts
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