<!-- This is the attampts page for teacher stats view -->
<template>
    <div class="attempts-list-container">
        <div class="header-section">
            <h1>{{ studentInfo ? studentInfo.name + '\'s' : 'Student' }} Attempts for {{ exerciseTitle }}</h1>
        </div>

        <div v-if="loading" class="loading-message">
            <div class="loading-spinner"></div>
            <p>Loading attempts...</p>
        </div>

        <div v-else-if="error" class="error-message">
            <h3>We couldn't load the attempts</h3>
            <p>{{ error }}</p>
            <p class="api-note">This might be because the attempts feature is still under development.</p>
            <div class="error-actions">
                <button @click="fetchAttempts" class="retry-button">Retry</button>
                <button @click="goToExerciseList" class="back-button">Back to Exercise List</button>
                <button @click="goToStudentList" class="back-button">Back to Student List</button>
            </div>
        </div>

        <div v-else-if="attempts.length === 0" class="no-attempts">
            <div class="empty-state">
                <i class="empty-icon">📝</i>
                <h3>No Attempts Yet</h3>
                <p>This student hasn't attempted this exercise yet.</p>
                <div class="empty-state-actions">
                    <button @click="goToExerciseList" class="back-button">Back to Exercise List</button>
                    <button @click="goToStudentList" class="back-button">Back to Student List</button>
                </div>
            </div>
        </div>

        <div v-else class="attempts-content">
            <div class="student-info" v-if="studentInfo">
                <div class="info-card">
                    <h3>Student Information</h3>
                    <div class="info-item">
                        <span class="info-label">Name:</span>
                        <span class="info-value">{{ studentInfo.name }}</span>
                    </div>
                    <div class="info-item" v-if="studentInfo.email">
                        <span class="info-label">Email:</span>
                        <span class="info-value">{{ studentInfo.email }}</span>
                    </div>
                    <div class="info-item" v-if="studentInfo.class">
                        <span class="info-label">Class:</span>
                        <span class="info-value">{{ studentInfo.class }}</span>
                    </div>
                </div>
            </div>

            <div class="attempts-table">
                <table>
                    <thead>
                        <tr>
                            <th>Attempt</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="(attempt, index) in sortedAttempts" :key="attempt.id">
                            <td>Attempt {{ sortedAttempts.length - index }}</td>
                            <td>
                                <span class="status-badge" :class="getStatusClass(attempt)">
                                    {{ getStatusText(attempt) }}
                                </span>
                            </td>
                            <td>
                                <button @click="viewFeedback(attempt)" class="view-button">
                                    View Details
                                </button>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <div class="attempts-actions">
                <button @click="goToStudentList" class="back-button">
                    Return
                </button>
            </div>
        </div>
    </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useExerciseStore } from '@/stores/exercise';
import { useUsersStore } from '@/stores/users';

export default {
    name: 'StudentAttemptsView',
    setup() {
        const route = useRoute();
        const router = useRouter();
        const exerciseStore = useExerciseStore();
        const usersStore = useUsersStore();

        const exerciseId = computed(() => route.params.id);
        const studentId = computed(() => route.params.Uid);
        const exercise = ref(null);
        const studentInfo = ref(null);
        const attempts = ref([]);
        const loading = ref(true);
        const error = ref(null);

        // Computed properties
        const exerciseTitle = computed(() => exercise.value?.title || exercise.value?.name || 'Exercise');

        const sortedAttempts = computed(() => {
            return [...attempts.value].sort((a, b) => {
                // Sort by date descending (newest first)
                return new Date(b.createdAt || 0) - new Date(a.createdAt || 0);
            });
        });

        // Methods
        const fetchExercise = async () => {
            if (!exerciseId.value) return;

            try {
                loading.value = true;
                error.value = null;

                const exerciseData = await exerciseStore.fetchExercise(exerciseId.value);
                exercise.value = exerciseData;
            } catch (err) {
                console.error('Error fetching exercise:', err);
                error.value = 'Failed to load exercise details';
            }
        };

        const fetchStudentInfo = async () => {
            if (!studentId.value) return;

            try {
                const userData = await usersStore.fetchUserById(studentId.value);
                if (userData) {
                    studentInfo.value = userData;
                    console.log('Found student info:', studentInfo.value);
                } else {
                    console.error('Student data not found');
                }
            } catch (err) {
                console.error('Error fetching student info:', err);
                // Don't set error here as it's not critical - we can show attempts without student info
            }
        };

        const fetchAttempts = async () => {
            if (!exerciseId.value || !studentId.value) {
                console.error('Missing exercise ID or student ID');
                error.value = 'Missing required information';
                loading.value = false;
                return;
            }

            try {
                loading.value = true;
                error.value = null;

                console.log('Fetching attempts for exercise ID:', exerciseId.value, 'and student ID:', studentId.value);

                // Try the primary endpoint
                const endpoint = `http://localhost:8080/exercises/${studentId.value}/${exerciseId.value}/attempts`;
                console.log(`Trying endpoint: ${endpoint}`);

                try {
                    const response = await fetch(endpoint, {
                        method: 'GET',
                        headers: {
                            'Content-Type': 'application/json',
                            'Accept': 'application/json',
                        },
                        credentials: 'include'
                    });

                    console.log('Response status:', response.status);

                    if (!response.ok) {
                        throw new Error(`Failed to fetch attempts: ${response.status}`);
                    }

                    const fetchedAttempts = await response.json();
                    console.log('Attempts data:', fetchedAttempts);

                    attempts.value = fetchedAttempts;

                } catch (fetchErr) {
                    console.error('Fetch error details:', fetchErr);

                    // Try the fallback endpoint 
                    console.log('Attempting to use fallback endpoint...');

                    try {
                        const fallbackEndpoint = `http://localhost:8080/attempts/student/${studentId.value}`;
                        console.log(`Trying fallback: ${fallbackEndpoint}`);

                        const fallbackResponse = await fetch(fallbackEndpoint, {
                            method: 'GET',
                            headers: {
                                'Content-Type': 'application/json',
                                'Accept': 'application/json'
                            },
                            credentials: 'include'
                        });

                        if (!fallbackResponse.ok) {
                            throw new Error(`Fallback request failed: ${fallbackResponse.status}`);
                        }

                        const allAttempts = await fallbackResponse.json();
                        console.log('All attempts from fallback:', allAttempts);

                        // Filter attempts for this specific exercise
                        const filteredAttempts = allAttempts.filter(attempt =>
                            attempt.exerciseid === exerciseId.value ||
                            attempt.exerciseId === exerciseId.value
                        );
                        console.log('Filtered attempts for this exercise:', filteredAttempts);

                        attempts.value = filteredAttempts;
                    } catch (fallbackErr) {
                        console.error('Fallback endpoint also failed:', fallbackErr);
                        throw fallbackErr; // Re-throw to be caught by the outer catch
                    }
                }

            } catch (err) {
                console.error('Error fetching attempts:', err);
                error.value = err.message || 'Failed to load attempts';
            } finally {
                loading.value = false;
            }
        };

        const viewFeedback = (attempt) => {
            // Check all possible ID field names
            const attemptId = attempt.id || attempt._id || attempt.Attemptid || attempt.attemptId || attempt.attemptid;

            console.log('Navigating to feedback for attempt:', attemptId);
            console.log('Attempt object structure:', Object.keys(attempt));

            if (!attemptId) {
                console.error('No attempt ID found in:', attempt);
                alert('Cannot view details: Missing attempt ID');
                return;
            }

            // Navigate to the feedback page for teachers
            router.push(`/attempt-details/${attemptId}`);
        };

        const goToExerciseList = () => {
            router.push('/teacher/exercises');
        };

        const goToStudentList = () => {
            // Could be specific to the exercise or a general student list
            router.push(`/teacher/students/${exerciseId.value || ''}`);
        };

        const getStatusClass = (attempt) => {
            if (!attempt) return 'incomplete';

            if (attempt.successful) {
                return 'completed';
            } else if (attempt.checkedAnswers && attempt.checkedAnswers.length > 0) {
                return 'checked';
            } else {
                return 'incomplete';
            }
        };

        const getStatusText = (attempt) => {
            if (!attempt) return 'Incomplete';

            if (attempt.successful) {
                return 'Completed';
            } else if (attempt.checkedAnswers && attempt.checkedAnswers.length > 0) {
                return 'Checked';
            } else {
                return 'Incomplete';
            }
        };

        const formatDate = (dateString) => {
            if (!dateString) return '-';
            
            try {
                const date = new Date(dateString);
                return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
            } catch {
                return dateString;
            }
        };

        const formatScore = (score) => {
            if (score === null || score === undefined) return '-';
            return typeof score === 'number' ? `${(score * 100).toFixed(1)}%` : score;
        };

        onMounted(async () => {
            await Promise.all([fetchExercise(), fetchStudentInfo()]);
            await fetchAttempts();
        });

        return {
            exercise,
            exerciseTitle,
            studentInfo,
            attempts,
            sortedAttempts,
            loading,
            error,
            viewFeedback,
            goToExerciseList,
            goToStudentList,
            getStatusClass,
            getStatusText,
            formatDate,
            formatScore,
            fetchAttempts
        };
    }
};
</script>

<style scoped>
.attempts-list-container {
    max-width: 1000px;
    margin: 0 auto;
    padding: 40px 20px;
    font-family: Arial, sans-serif;
}

.header-section {
    text-align: center;
    margin-bottom: 40px;
}

.header-section h1 {
    font-size: 2.5rem;
    color: #2c3e50;
    margin-bottom: 10px;
}

.loading-message {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 40px;
}

.loading-spinner {
    width: 50px;
    height: 50px;
    border: 5px solid rgba(0, 102, 204, 0.1);
    border-radius: 50%;
    border-top-color: #0066cc;
    animation: spin 1s linear infinite;
    margin-bottom: 20px;
}

@keyframes spin {
    to {
        transform: rotate(360deg);
    }
}

.error-message {
    background-color: #ffebee;
    color: #d32f2f;
    padding: 20px;
    border-radius: 8px;
    margin: 20px 0;
    text-align: center;
}

.student-info {
    margin-bottom: 30px;
}

.info-card {
    background-color: #f5f5f5;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
    max-width: 600px;
    margin: 0 auto 30px;
}

.info-card h3 {
    font-size: 1.2rem;
    margin-bottom: 15px;
    color: #333;
    text-align: center;
}

.info-item {
    display: flex;
    margin-bottom: 10px;
    padding: 5px 0;
}

.info-label {
    font-weight: 600;
    width: 120px;
    color: #555;
}

.info-value {
    flex: 1;
}

.retry-button,
.back-button,
.start-button {
    padding: 10px 20px;
    border: none;
    border-radius: 4px;
    margin-top: 15px;
    cursor: pointer;
    font-weight: 500;
    transition: background-color 0.3s, transform 0.2s;
}

.retry-button {
    background-color: #d32f2f;
    color: white;
    margin-right: 10px;
}

.retry-button:hover {
    background-color: #b71c1c;
}

.back-button {
    background-color: #607d8b;
    color: white;
}

.back-button:hover {
    background-color: #455a64;
}

.start-button {
    background-color: #4caf50;
    color: white;
    margin-right: 10px;
}

.start-button:hover {
    background-color: #388e3c;
}

.no-attempts {
    display: flex;
    justify-content: center;
    padding: 40px 0;
}

.empty-state {
    text-align: center;
    max-width: 500px;
    padding: 40px;
    background-color: #f5f5f5;
    border-radius: 8px;
}

.empty-icon {
    font-size: 48px;
    margin-bottom: 20px;
    display: inline-block;
}

.empty-state h3 {
    font-size: 1.5rem;
    margin-bottom: 10px;
    color: #333;
}

.empty-state p {
    color: #666;
    margin-bottom: 25px;
}

.attempts-content {
    margin-bottom: 40px;
}

.attempts-table {
    width: 100%;
    overflow-x: auto;
    margin-bottom: 30px;
}

table {
    width: 100%;
    border-collapse: collapse;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
    margin: 0 auto;
}

th,
td {
    padding: 15px 20px;
    text-align: center;
}

th {
    background-color: #f5f5f5;
    color: #333;
    font-weight: 600;
    font-size: 0.9rem;
    text-transform: uppercase;
    letter-spacing: 0.5px;
}

td {
    border-bottom: 1px solid #eee;
}

tr:last-child td {
    border-bottom: none;
}

tr:hover td {
    background-color: #f9f9f9;
}

.status-badge {
    display: inline-block;
    padding: 6px 12px;
    border-radius: 50px;
    font-size: 0.85rem;
    font-weight: 500;
    min-width: 100px;
}

.status-badge.completed {
    background-color: #e8f5e9;
    color: #2e7d32;
}

.status-badge.checked {
    background-color: #e3f2fd;
    color: #1565c0;
}

.status-badge.incomplete {
    background-color: #fff3e0;
    color: #e65100;
}

.view-button {
    background-color: #3498db;
    color: white;
    border: none;
    border-radius: 4px;
    padding: 8px 15px;
    cursor: pointer;
    font-weight: 500;
    transition: background-color 0.3s;
}

.view-button:hover {
    background-color: #2980b9;
}

.attempts-actions {
    display: flex;
    justify-content: center;
    gap: 15px;
    margin-top: 30px;
}

.api-note {
    font-style: italic;
    color: #777;
    margin-top: 10px;
}

.error-actions,
.empty-state-actions {
    display: flex;
    justify-content: center;
    gap: 15px;
    margin-top: 25px;
}

@media (max-width: 767px) {
    .error-actions,
    .empty-state-actions {
        flex-direction: column;
        align-items: center;
    }

    .error-actions button,
    .empty-state-actions button {
        width: 100%;
        margin-bottom: 10px;
    }
}

@media (max-width: 768px) {
    .attempts-list-container {
        padding: 20px 15px;
    }

    .header-section h1 {
        font-size: 2rem;
    }

    th,
    td {
        padding: 12px 15px;
    }

    .attempts-actions {
        flex-direction: column;
        align-items: center;
        gap: 10px;
    }

    .back-button {
        width: 100%;
        margin: 5px 0;
    }
}
</style>