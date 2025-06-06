<template>
    <div class="attempts-list-container">
        <div class="header-section">
            <h1>Attempts for {{ exerciseTitle }}</h1>
            <div class="exercise-time-info" v-if="exercise && (exercise.startTime || exercise.endTime)">
                <p v-if="exercise.startTime">Start Time: {{ formatDate(exercise.startTime) }}</p>
                <p v-if="exercise.endTime">End Time: {{ formatDate(exercise.endTime) }}</p>
                <p v-if="!isExerciseInTimeRange()" class="time-warning">
                    {{ getTimeWarningMessage() }}
                </p>
            </div>
        </div>

        <div v-if="loading" class="loading-message">
            <div class="loading-spinner"></div>
            <p>Loading attempts...</p>
        </div>

        <div v-else-if="error" class="error-message">
            <h3>We couldn't load your attempts</h3>
            <p>{{ error }}</p>
            <p class="api-note">This might be because the attempts feature is still under development.</p>
            <div class="error-actions">
                <button @click="fetchAttempts" class="retry-button">Retry</button>
                <button @click="startNewAttempt" class="start-button" :disabled="isExerciseNotStarted()">
                    {{ getStartButtonText() }}
                </button>
            </div>
        </div>

        <div v-else-if="attempts.length === 0" class="no-attempts">
            <div class="empty-state">
                <i class="empty-icon">📝</i>
                <h3>No Attempts Yet</h3>
                <p>You haven't attempted this exercise yet. Would you like to start?</p>
                <div class="empty-state-actions">
                    <button @click="startNewAttempt" class="start-button" :disabled="isExerciseNotStarted()">
                        {{ getStartButtonText() }}
                    </button>
                </div>
            </div>
        </div>

        <div v-else class="attempts-content">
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
                            <td>Attempt {{ index+1 }}</td>
                            <td>
                                <span class="status-badge" :class="getStatusClass(attempt)">
                                    {{ getStatusText(attempt) }}
                                </span>
                            </td>
                            <td>
                                <button @click="viewFeedback(attempt)" class="view-button">
                                    View Feedback
                                </button>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <div class="attempts-actions">
                <button @click="startNewAttempt" class="start-button" :disabled="isExerciseNotStarted()">
                    {{ getStartButtonText() }}
                </button>
            </div>
        </div>

        <!-- Add dialog component -->
        <div v-if="showExpiredDialog" class="dialog-overlay">
            <div class="dialog-content">
                <h3>Exercise Expired</h3>
                <p>This exercise has expired. You can only preview the content and cannot submit your answers.</p>
                <div class="dialog-actions">
                    <button @click="proceedToPreview" class="proceed-button">Continue to Preview</button>
                    <button @click="closeDialog" class="cancel-button">Cancel</button>
                </div>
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
    name: 'AttemptListView',
    setup() {
        const route = useRoute();
        const router = useRouter();
        const exerciseStore = useExerciseStore();
        const usersStore = useUsersStore();

        const exerciseId = computed(() => route.params.id);
        const exercise = ref(null);
        const attempts = ref([]);
        const loading = ref(true);
        const error = ref(null);
        const currentUserId = ref(null);
        const showExpiredDialog = ref(false);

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
            } finally {
                loading.value = false;
            }
        };

        // Get current user ID
        const fetchCurrentUser = async () => {
            try {
                const userData = await usersStore.checkLogin();
                console.log('User data response:', userData);

                if (!userData || !userData[0]) {
                    console.error('User not logged in or userData is empty');
                    error.value = 'User not logged in';
                    return null;
                }

                currentUserId.value = userData[0].id;
                console.log('Found user ID:', currentUserId.value);
                return currentUserId.value;
            } catch (userErr) {
                console.error('Error fetching user data:', userErr);
                error.value = 'Failed to get user information';
                return null;
            }
        };

        const fetchAttempts = async () => {
            if (!exerciseId.value) {
                console.error('No exercise ID provided');
                error.value = 'Missing exercise ID';
                return;
            }

            try {
                loading.value = true;
                error.value = null;

                console.log('Fetching attempts for exercise ID:', exerciseId.value);

                // Get user ID
                const userId = await fetchCurrentUser();
                if (!userId) {
                    throw new Error('Failed to retrieve user ID');
                }

                // Try the endpoint format
                const endpoint = `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${userId}/${exerciseId.value}/attempts`;
                console.log(`Trying endpoint: ${endpoint}`);

                try {
                    const response = await fetch(endpoint, {
                        method: 'GET',
                        headers: {
                            'Content-Type': 'application/json',
                            'Accept': 'application/json',
                            'Origin': `${import.meta.env.VITE_FRONTEND_BASE_URL}}`
                        },
                        credentials: 'include'  // Essential for CORS with authentication
                    });

                    console.log('Response status:', response.status);

                    if (!response.ok) {
                        if (response.status === 0) {
                            console.error('CORS error occurred. The server may not have the proper CORS headers configured.');
                            throw new Error('CORS error - server not allowing cross-origin requests');
                        }

                        let errorDetails = '';
                        try {
                            const errorText = await response.text();
                            console.error('Error response content:', errorText);
                            errorDetails = ` - ${errorText}`;
                        } catch (textErr) {
                            console.error('Could not read error response:', textErr);
                        }

                        throw new Error(`Failed to fetch attempts: ${response.status}${errorDetails}`);
                    }

                    const fetchedAttempts = await response.json();
                    console.log('Attempts data:', fetchedAttempts);

                    attempts.value = fetchedAttempts;

                } catch (fetchErr) {
                    console.error('Fetch error details:', fetchErr);

                    // Try the fallback endpoint 
                    console.log('Attempting to use fallback endpoint...');

                    try {
                        const fallbackEndpoint = `${import.meta.env.VITE_BACKEND_BASE_URL}/attempts/myattempts/${userId}`;
                        console.log(`Trying fallback: ${fallbackEndpoint}`);

                        const fallbackResponse = await fetch(fallbackEndpoint, {
                            method: 'GET',
                            headers: {
                                'Content-Type': 'application/json',
                                'Accept': 'application/json'
                            },
                            credentials: 'include',
                            mode: 'cors'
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

        const startNewAttempt = () => {
            if (isExerciseNotStarted()) {
                return;
            }
            if (exercise.value && exercise.value.endTime && new Date(exercise.value.endTime) < new Date()) {
                showExpiredDialog.value = true;
            } else {
                router.push(`/exercise/${exerciseId.value}`);
            }
        };

        const proceedToPreview = () => {
            router.push(`/exercise/${exerciseId.value}?preview=true`);
            showExpiredDialog.value = false;
        };

        const closeDialog = () => {
            showExpiredDialog.value = false;
        };

        const viewFeedback = (attempt) => {
            // Check all possible ID field names (including Attemptid with capital A)
            const attemptId = attempt.id || attempt._id || attempt.Attemptid || attempt.attemptId || attempt.attemptid;

            console.log('Navigating to feedback for attempt:', attemptId);
            console.log('Attempt object structure:', Object.keys(attempt));
            console.log('Full attempt object:', attempt);

            if (!attemptId) {
                console.error('No attempt ID found in:', attempt);
                alert('Cannot view feedback: Missing attempt ID');
                return;
            }

            // Store in localStorage as backup
            localStorage.setItem('currentAttemptId', attemptId);

            // Navigate to the feedback page - use direct path for maximum compatibility
            router.push(`/exercise-feedback/${attemptId}`);
        };

        const goToExerciseList = () => {
            router.push('/exercises');
        };

        const getStatusClass = (attempt) => {
            if (!attempt) return 'incomplete'; // Default for safety
            if (attempt.successful) { // 'successful' field from backend AttemptDTO
                return 'completed';
            } else if (attempt.checkedAnswers && attempt.checkedAnswers.length > 0) {
                // If not successful but has checked answers, it's 'checked'
                return 'checked';
            } else {
                // Otherwise, it's 'incomplete'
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

        const getStartButtonText = () => {
            if (!exercise.value) return 'Start Exercise';
            const now = new Date();
            if (exercise.value.startTime && new Date(exercise.value.startTime) > now) {
                return 'Not Available Yet';
            }
            if (exercise.value.endTime && new Date(exercise.value.endTime) < now) {
                return 'Continue Exercise (Expired)';
            }
            return 'Start Exercise';
        };

        const isExerciseInTimeRange = () => {
            if (!exercise.value) return false;
            const now = new Date();
            if (exercise.value.startTime && new Date(exercise.value.startTime) > now) {
                return false;
            }
            if (exercise.value.endTime && new Date(exercise.value.endTime) < now) {
                return false;
            }
            return true;
        };

        const getTimeWarningMessage = () => {
            if (!exercise.value) return '';
            const now = new Date();
            if (exercise.value.startTime && new Date(exercise.value.startTime) > now) {
                return 'This exercise is not available yet';
            }
            if (exercise.value.endTime && new Date(exercise.value.endTime) < now) {
                return 'This exercise has expired';
            }
            return '';
        };

        const formatDate = (dateString) => {
            const date = new Date(dateString);
            return date.toLocaleDateString('en-US', {
                year: 'numeric',
                month: 'long',
                day: 'numeric',
                hour: '2-digit',
                minute: '2-digit',
                hour12: false
            });
        };

        const isExerciseNotStarted = () => {
            if (!exercise.value) return true;
            const now = new Date();
            return exercise.value.startTime && new Date(exercise.value.startTime) > now;
        };

        onMounted(async () => {
            await fetchExercise();
            await fetchAttempts();
        });

        return {
            exercise,
            exerciseTitle,
            attempts,
            sortedAttempts,
            loading,
            error,
            startNewAttempt,
            viewFeedback,
            goToExerciseList,
            getStatusClass,
            getStatusText,
            fetchAttempts,
            isExerciseInTimeRange,
            getTimeWarningMessage,
            formatDate,
            getStartButtonText,
            showExpiredDialog,
            proceedToPreview,
            closeDialog,
            isExerciseNotStarted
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
    max-width: 600px;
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

@media (max-width: 480px) {
    .attempts-list-container {
        padding: 15px;
    }

    .header-section h1 {
        font-size: 1.8rem;
    }

    th,
    td {
        padding: 10px 12px;
        font-size: 0.8rem;
    }

    .status-badge {
        padding: 4px 8px;
        font-size: 0.75rem;
        min-width: 80px;
    }

    .view-button {
        padding: 6px 12px;
        font-size: 0.8rem;
    }

    .empty-state {
        padding: 20px;
    }

    .empty-state h3 {
        font-size: 1.3rem;
    }

    .empty-state p {
        font-size: 0.9rem;
    }

    .retry-button,
    .back-button,
    .start-button {
        padding: 12px 18px;
        font-size: 1rem;
    }

    .time-warning {
        padding: 8px;
        font-size: 0.9rem;
    }

    .exercise-time-info {
        padding: 10px;
        font-size: 0.9rem;
    }
}

@media (max-width: 360px) {
    .attempts-list-container {
        padding: 8px;
    }

    .header-section h1 {
        font-size: 1.5rem;
    }

    th,
    td {
        padding: 7px 8px;
        font-size: 0.7rem;
    }

    .status-badge {
        min-width: 60px;
        padding: 4px 6px;
        font-size: 0.7rem;
    }

    .view-button {
        padding: 4px 8px;
        font-size: 0.7rem;
    }

    .empty-state {
        padding: 10px;
    }

    .empty-state h3 {
        font-size: 1.1rem;
    }

    .empty-state p {
        font-size: 0.8rem;
    }

    .retry-button,
    .back-button,
    .start-button {
        padding: 8px 12px;
        font-size: 0.8rem;
    }

    .time-warning {
        padding: 5px;
        font-size: 0.8rem;
    }

    .exercise-time-info {
        padding: 6px;
        font-size: 0.8rem;
    }

    .dialog-content {
        padding: 20px;
    }

    .dialog-content h3 {
        font-size: 1.3rem;
    }

    .dialog-content p {
        font-size: 0.9rem;
    }

    .dialog-actions {
        gap: 5px;
    }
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

    .start-button,
    .back-button {
        width: 100%;
        margin: 5px 0;
        padding: 16px 24px;
        font-size: 1.2rem;
        font-weight: 600;
        border-radius: 8px;
        min-height: 50px;
    }
}

.time-warning {
    color: #d32f2f;
    font-weight: bold;
    margin-top: 8px;
    padding: 10px;
    background-color: #ffebee;
    border-radius: 4px;
    border: 1px solid #ffcdd2;
}

.start-button:disabled {
    background-color: #cccccc;
    cursor: not-allowed;
    opacity: 0.7;
}

.exercise-time-info {
    margin-top: 10px;
    color: #666;
    padding: 15px;
    background-color: #f5f5f5;
    border-radius: 8px;
}

.exercise-time-info p {
    margin: 5px 0;
}

.dialog-overlay {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-color: rgba(0, 0, 0, 0.5);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 1000;
}

.dialog-content {
    background-color: white;
    padding: 30px;
    border-radius: 8px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
    max-width: 400px;
    width: 90%;
}

.dialog-content h3 {
    margin: 0 0 15px 0;
    color: #2c3e50;
    font-size: 1.5rem;
}

.dialog-content p {
    margin: 0 0 20px 0;
    color: #666;
    line-height: 1.5;
}

.dialog-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
}

.proceed-button {
    background-color: #4caf50;
    color: white;
    border: none;
    padding: 10px 20px;
    border-radius: 4px;
    cursor: pointer;
    font-weight: 500;
    transition: background-color 0.3s;
}

.proceed-button:hover {
    background-color: #388e3c;
}

.cancel-button {
    background-color: #f5f5f5;
    color: #333;
    border: 1px solid #ddd;
    padding: 10px 20px;
    border-radius: 4px;
    cursor: pointer;
    font-weight: 500;
    transition: background-color 0.3s;
}

.cancel-button:hover {
    background-color: #e0e0e0;
}
</style>