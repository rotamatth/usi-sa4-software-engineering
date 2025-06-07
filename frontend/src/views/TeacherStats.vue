<template>
  <div class="container">
    <h1 class="page-title">Exercise Statistics</h1>

    <div class="layout">
      <!-- Left -->
      <div class="left-panel">
        <div class="card question-card">
          <div class="navigation-buttons">
            <button @click="prevQuestion" class="nav-button" :disabled="currentQuestionIndex === 0">
              <i class="pi pi-chevron-left"></i>
            </button>
            <div class="question-label">Q{{ currentQuestionIndex + 1 }}</div>
            <button @click="nextQuestion" class="nav-button"
              :disabled="currentQuestionIndex >= (exercise?.questions?.length - 1 || 0)">
              <i class="pi pi-chevron-right"></i>
            </button>
          </div>

          <div class="question-text" v-if="currentActualQuestion">
            {{ currentActualQuestion.text }}
          </div>
          <div class="question-text" v-else-if="exercise && exercise.questions && exercise.questions.length > 0">
            No question text available for this variant or question structure is unexpected.
          </div>
          <div class="question-text" v-else>
            Loading question... or no questions in this exercise.
          </div>

          <div class="question-stats" v-if="stats && questionStats && questionStats[currentQuestionIndex]">
            <div class="stat-item">
              <strong>Total Correct Answers:</strong> {{
                questionStats[currentQuestionIndex].numberOfCorrectAnswersOfAllAttempts }}<strong> submissions</strong>
            </div>
            <div class="stat-item">
              <strong>Total Number of Answers:</strong> {{ questionStats[currentQuestionIndex].totalNumberOfAnswers }}
            </div>
            <div class="stat-item">
              <strong>Average Accuracy Rate:</strong> {{
                (questionStats[currentQuestionIndex].averageCorrectAnswers).toFixed(1) }}%
            </div>
            <div class="stat-item">
              <strong>Number of Students with Correct Answers:</strong> {{
                questionStats[currentQuestionIndex].howManyStudentsAnsweredThisCorrectly }}
            </div>
            <div class="stat-item">
              <strong>Student Success Rate:</strong> {{
                (questionStats[currentQuestionIndex].averageSuccessRate).toFixed(1) }}%
            </div>
          </div>
          <div class="question-stats" v-else>
            No statistics available for this question
          </div>
        </div>
      </div>

      <!-- Right -->
      <div class="right-panel">
        <div class="card stats-card">
          <h3>General Statistics</h3>
          <div v-if="loading">Loading...</div>
          <div v-else-if="error" class="error">{{ error }}</div>
          <div v-else>
            <ul class="stat-list">
              <li><strong>Total Students who passed:</strong> {{ stats?.totalStudent ?? 'N/A' }}</li>
              <li><strong>Correct Attempts:</strong> {{ stats?.correctAttempt ?? 'N/A' }}</li>
              <li><strong>Students Attempted:</strong> {{ stats?.noStudentAttempted ?? 'N/A' }}</li>
              <li><strong>Average Grade:</strong> {{ stats?.averageGrade.toFixed(2) ?? 0 }}%</li>
            </ul>
          </div>
        </div>

        <div class="card student-list-card">
          <h3>Students Who Passed</h3>
          <ul class="student-list">
            <li v-for="(name, index) in stats?.studentNames" :key="index">
              <RouterLink :to="`/StudentAttempts/${exerciseId}/${stats.studentUids[index]}`">
                {{ name }}
              </RouterLink>
            </li>
          </ul>
        </div>

        <div class="card student-attempts-card">
          <h3>All Student Attempts</h3>
          <div v-if="loadingAttempts" class="loading-attempts">
            Loading attempts data...
          </div>
          <div v-else-if="attemptsError" class="error">
            {{ attemptsError }}
          </div>
          <div v-else>
            <table class="attempts-table" v-if="studentsWithAttempts.length > 0">
              <thead>
                <tr>
                  <th>Student Name</th>
                  <th>Attempt Count</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="student in studentsWithAttempts" :key="student.id">
                  <td>{{ student.name }}</td>
                  <td>{{ student.attemptCount }}</td>
                  <td>
                    <RouterLink :to="`/StudentAttempts/${exerciseId}/${student.id}`" class="view-details-link">
                      Details
                    </RouterLink>
                  </td>
                </tr>
              </tbody>
            </table>
            <p v-else class="no-attempts">No attempts data available</p>
          </div>
        </div>
      </div>
    </div>

    <!-- Detailed Short Answer Question Review Section -->
    <div class="short-answer-review-section card" v-if="shortAnswerBreakdown && shortAnswerBreakdown.length > 0">
      <h2>Detailed Short Answer Review</h2>
      <div v-for="(question, qIndex) in shortAnswerBreakdown" :key="`sa-q-${qIndex}`" class="question-block">
        <div class="question-header">
          <h3>Question: {{ question.text }}</h3>
          <button @click="toggleQuestionExpansion(question.id)" class="expand-toggle-btn">
            {{ isQuestionExpanded(question.id) ? 'Hide Responses' : 'Show Responses' }}
          </button>
        </div>
        <p class="teacher-model-answer"><strong>Teacher's Model Answer:</strong> {{ question.teacherModelAnswer }}</p>
        
        <div v-if="question.studentEntries && question.studentEntries.length > 0">
          <div v-if="isQuestionExpanded(question.id)">
            <table class="student-entry-table">
              <thead>
                <tr>
                  <th>Student Name</th>
                  <th>Student's Answer</th>
                  <th>AI Grade</th>
                  <th>AI Reasoning</th>
                  <th>Teacher Override</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(entry, eIndex) in question.studentEntries" :key="`sa-e-${qIndex}-${eIndex}`">
                  <td>{{ entry.studentName }}</td>
                  <td class="student-answer-cell">{{ entry.studentAnswer }}</td>
                  <td>
                    <span :class="{ 'grade-correct': entry.teacherOverrideGrade, 'grade-incorrect': !entry.teacherOverrideGrade }">
                      {{ entry.teacherOverrideGrade ? 'Correct' : 'Incorrect' }}
                    </span>
                  </td>
                  <td class="ai-reasoning-cell">{{ entry.aiReasoning }}</td>
                  <td class="override-controls">
                    <label>
                      <input type="checkbox" :checked="entry.teacherOverrideGrade" @change="handleOverrideGradeChange(qIndex, eIndex, $event.target.checked)"> Mark Correct
                    </label>
                    <textarea v-model="entry.teacherOverrideReasoning" @input="handleOverrideReasoningChange(qIndex, eIndex, $event.target.value)" placeholder="Teacher reasoning..."></textarea>
                    <button @click="saveOverride(entry.attemptId, question.originalIndex, qIndex, eIndex)">Save Override</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <p v-else>
            Student responses are hidden. Click "Show Responses" to view.
          </p>
        </div>
        <p v-else>
          No student attempts for this short answer question yet.
        </p>
      </div>
    </div>
    <div class="short-answer-review-section card" v-else-if="!loading && exercise && exercise.questions && exercise.questions.some(q => q.questionType === 'SHORT_ANSWER')">
        <h2>Detailed Short Answer Review</h2>
        <p>No student attempts found for the short answer questions in this exercise.</p>
    </div>
     <div class="short-answer-review-section card" v-else-if="!loading && exercise && exercise.questions && !exercise.questions.some(q => q.questionType === 'SHORT_ANSWER')">
        <h2>Detailed Short Answer Review</h2>
        <p>This exercise does not contain any short answer questions.</p>
    </div>
  </div>
</template>

<script>
import { RouterLink, useRoute } from 'vue-router'
import { ref, computed, onMounted } from 'vue'
import { useExerciseStatsStore } from '@/stores/TeacherStats'
import { useExerciseStore } from '@/stores/exercise'
import { useUsersStore } from '@/stores/users'

export default {
  name: 'TeacherStatsView',
  components: {
    RouterLink
  },
  setup() {
    const route = useRoute()
    const exerciseId = route.params.id
    const stats = ref(null)
    const questionStats = ref(null)
    const exercise = ref(null)
    const currentQuestionIndex = ref(0)

    const statsStore = useExerciseStatsStore()
    const exerciseStore = useExerciseStore()
    const usersStore = useUsersStore()

    const loading = computed(() => statsStore.loading)
    const error = computed(() => statsStore.error)

    // For student attempts data
    const loadingAttempts = ref(true)
    const attemptsError = ref(null)
    const allAttempts = ref([])
    const students = ref([])
    const studentsWithAttempts = ref([])
    const localOverrides = ref({}) // For teacher overrides
    const expandedQuestions = ref({}) // To track expanded state of questions in review

    const currentActualQuestion = computed(() => {
      if (
        exercise.value &&
        exercise.value.questions &&
        exercise.value.questions[currentQuestionIndex.value] &&
        exercise.value.questions[currentQuestionIndex.value].variants &&
        exercise.value.questions[currentQuestionIndex.value].variants.length > 0
      ) {
        return exercise.value.questions[currentQuestionIndex.value].variants[0];
      }
      return null;
    });

    const fetchExerciseDetails = async () => {
      try {
        exercise.value = await exerciseStore.fetchExercise(exerciseId)
        console.log('Exercise fetched:', exercise.value)
      } catch (err) {
        console.error('Error fetching exercise details:', err)
      }
    }

    const fetchAllAttempts = async () => {
      try {
        loadingAttempts.value = true;
        attemptsError.value = null;

        const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/attempts/stuattempts`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
          },
          credentials: 'include'
        });

        if (!response.ok) {
          if (response.status === 500) {
            // use alternative method to fetch data
            await fetchAttemptsAlternative();
            return;
          }
          throw new Error(`Failed to get attempts: ${response.status}`);
        }

        const data = await response.json();
        allAttempts.value = data;
      } catch (err) {
        console.error('Error fetching attempts:', err);
        attemptsError.value = err.message || 'Failed to fetch attempts';
      }
    };

    // add alternative method as a separate function
    const fetchAttemptsAlternative = async () => {
      try {
        await usersStore.fetchAllUsers();
        const userIds = usersStore.allUsers
          .filter(user => user.userType === 'STUDENT' || user.userType === 'student')
          .map(user => user.id);

        // collect all student attempts data
        const allStudentAttempts = [];
        for (const userId of userIds) {
          try {
            const userResponse = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/attempts/myattempts/${userId}`, {
              method: 'GET',
              headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
              },
              credentials: 'include'
            });

            if (userResponse.ok) {
              const userAttempts = await userResponse.json();
              allStudentAttempts.push(...userAttempts);
            }
          } catch (userErr) {
            console.error(`Error fetching attempts for user ${userId}:`, userErr);
          }
        }

        allAttempts.value = allStudentAttempts;
      } catch (err) {
        console.error('Error in alternative fetch method:', err);
        attemptsError.value = 'Failed to get student attempts data';
      }
    };

    const fetchAllStudents = async () => {
      try {
        await usersStore.fetchAllUsers()
        students.value = usersStore.allUsers.filter(user =>
          user.userType === 'STUDENT' || user.userType === 'student'
        )
      } catch (err) {
        console.error('Error fetching student information:', err)
        attemptsError.value = err.message || 'Failed to fetch student information'
      }
    }

    const processAttemptsData = () => {
      if (!allAttempts.value.length || !students.value.length) {
        studentsWithAttempts.value = []; // Ensure it's empty if no data
        return;
      }

      // Filter attempts for current exercise
      const exerciseAttempts = allAttempts.value.filter(
        attempt => String(attempt.exerciseid) === String(exerciseId) // Ensure type comparison
      )

      // Log the first exercise attempt to the console
      if (exerciseAttempts.length > 0) {
        console.log('First exercise attempt for current exercise (TeacherStatsView):', JSON.parse(JSON.stringify(exerciseAttempts[0])));
      }

      // Calculate attempt count for each student
      const studentAttemptsMap = {}

      exerciseAttempts.forEach(attempt => {
        if (!studentAttemptsMap[attempt.userid]) {
          studentAttemptsMap[attempt.userid] = 0
        }
        studentAttemptsMap[attempt.userid]++
      })

      // Combine student information with attempt counts
      studentsWithAttempts.value = students.value.map(student => ({
        id: student.id,
        name: student.name,
        attemptCount: studentAttemptsMap[student.id] || 0
      }))

      // Add users with attempts who might not be in the student list
      const studentIds = new Set(students.value.map(student => student.id))

      Object.keys(studentAttemptsMap).forEach(userId => {
        if (!studentIds.has(userId)) {
          const user = usersStore.allUsers.find(u => u.id === userId)
          studentsWithAttempts.value.push({
            id: userId,
            name: user?.name || `User ${userId.substring(0, 8)}...`,
            attemptCount: studentAttemptsMap[userId]
          })
        }
      })


      // Sort by attempt count in descending order
      studentsWithAttempts.value.sort((a, b) => b.attemptCount - a.attemptCount)

      // Only show students with attempts
      studentsWithAttempts.value = studentsWithAttempts.value.filter(student => student.attemptCount > 0)
    }

    onMounted(async () => {
      await Promise.all([
        statsStore.fetchExerciseStats(exerciseId),
        fetchExerciseDetails(),
        fetchAllAttempts(),
        fetchAllStudents()
      ])

      stats.value = statsStore.stats
      questionStats.value = statsStore.questionStats
      processAttemptsData()
      loadingAttempts.value = false

      console.log('Stats loaded:', stats.value)
      console.log('questionStats loaded:', questionStats.value)
    })

    const nextQuestion = () => {
      if (exercise.value && exercise.value.questions &&
        currentQuestionIndex.value < exercise.value.questions.length - 1) {
        currentQuestionIndex.value++
      }
    }

    const prevQuestion = () => {
      if (currentQuestionIndex.value > 0) {
        currentQuestionIndex.value--
      }
    }

    const formatPercentage = (value) => {
      if (typeof value === 'number') {
        return `${(value * 100).toFixed(1)}%`
      }
      return '-'
    }

    const shortAnswerBreakdown = computed(() => {
      if (!exercise.value || !exercise.value.questions || !allAttempts.value || !usersStore.allUsers) {
        return [];
      }

      // exercise.value.questions is List<VariableQuestionDTO>
      const saVariableQuestions = exercise.value.questions
        .map((vqDto, i) => ({ vqDto, originalIndex: i })) // Keep original index for attempt mapping
        .filter(item => item.vqDto.questionType === 'SHORT_ANSWER' && item.vqDto.variants && item.vqDto.variants.length > 0);

      if (saVariableQuestions.length === 0) return [];

      const exerciseSpecificAttempts = allAttempts.value.filter(
        attempt => String(attempt.exerciseid) === String(exerciseId)
      );
      
      if (exerciseSpecificAttempts.length === 0 && saVariableQuestions.length > 0) {
           return saVariableQuestions.map(item => {
            const actualSaQuestion = item.vqDto.variants[0]; // This is the AbstractQuestion (ShortQuestion)
            return {
              id: actualSaQuestion.id, // Assuming AbstractQuestion has an id, otherwise generate one or use originalIndex
              text: actualSaQuestion.text,
              originalIndex: item.originalIndex,
              teacherModelAnswer: actualSaQuestion.correctAnswerValue || "Not set",
              studentEntries: []
            };
          });
      }

      return saVariableQuestions.map(item => {
        const actualSaQuestion = item.vqDto.variants[0]; // This is the AbstractQuestion (ShortQuestion)
        const questionDetails = {
          id: actualSaQuestion.id, // Assuming AbstractQuestion has an id
          text: actualSaQuestion.text,
          originalIndex: item.originalIndex, // Use the original index from the exercise.questions array
          teacherModelAnswer: actualSaQuestion.correctAnswerValue || "Not set"
        };

        const studentEntries = exerciseSpecificAttempts.map(attempt => {
          const studentUser = usersStore.allUsers.find(s => 
            s.id === attempt.userid && 
            (String(s.userType).toLowerCase() === 'student') // Case-insensitive check
          );
          const studentName = studentUser ? studentUser.name : `User ID: ${attempt.userid.substring(0,8)}...`;
          
          const studentAnswerObj = attempt.answers[item.originalIndex];
          const studentAnswerText = studentAnswerObj ? String(studentAnswerObj.frontendValue) : "No answer";
          
          // Get the specific CheckedAnswer object for this question by its original index
          const checkedAnswerForThisQuestion = attempt.checkedAnswers && attempt.checkedAnswers.length > item.originalIndex ? 
                                              attempt.checkedAnswers[item.originalIndex] : null;

          const aiIsCorrect = checkedAnswerForThisQuestion ? checkedAnswerForThisQuestion.correct : false;
          let aiReasoningText = checkedAnswerForThisQuestion && checkedAnswerForThisQuestion.aiThoughtProcess ? 
                                 checkedAnswerForThisQuestion.aiThoughtProcess : "No AI reasoning available.";
          
          // Fallback or further refinement for aiReasoningText if needed, e.g. if aiThoughtProcess is empty string
          if (aiReasoningText === "") aiReasoningText = "AI provided no specific reasoning.";

          const overrideKey = `${attempt.attemptid}_${item.originalIndex}`;
          const currentOverride = localOverrides.value[overrideKey] || {};

          return {
            attemptId: attempt.attemptid,
            studentId: attempt.userid,
            studentName: studentName,
            studentAnswer: studentAnswerText,
            aiGrade: aiIsCorrect, // Use the boolean 'correct' field from CheckedAnswer
            aiReasoning: aiReasoningText, // Use the 'aiThoughtProcess' field from CheckedAnswer
            teacherOverrideGrade: currentOverride.grade !== undefined ? currentOverride.grade : aiIsCorrect,
            teacherOverrideReasoning: currentOverride.reasoning !== undefined ? currentOverride.reasoning : ''
          };
        }).filter(entry => entry.studentAnswer !== "No answer" || entry.aiGrade !== undefined); // entry.aiGrade is boolean now

        return {
          ...questionDetails,
          studentEntries
        };
      }).filter(question => question.studentEntries.length > 0 || 
                  (exerciseSpecificAttempts.length === 0 && saVariableQuestions.some(saVarQ => saVarQ.vqDto.variants[0].id === question.id)) // Adjusted this condition too
      );
    });

    const handleOverrideGradeChange = (qIndex, eIndex, newGrade) => {
      const question = shortAnswerBreakdown.value[qIndex];
      const entry = question.studentEntries[eIndex];
      const overrideKey = `${entry.attemptId}_${question.originalIndex}`;
      localOverrides.value[overrideKey] = {
        ...(localOverrides.value[overrideKey] || {}),
        grade: newGrade,
        reasoning: entry.teacherOverrideReasoning // Preserve existing reasoning
      };
      entry.teacherOverrideGrade = newGrade; // Update for immediate reactivity in UI
    };

    const handleOverrideReasoningChange = (qIndex, eIndex, newReasoning) => {
      const question = shortAnswerBreakdown.value[qIndex];
      const entry = question.studentEntries[eIndex];
      const overrideKey = `${entry.attemptId}_${question.originalIndex}`;
      localOverrides.value[overrideKey] = {
        ...(localOverrides.value[overrideKey] || {}),
        grade: entry.teacherOverrideGrade, // Preserve existing grade
        reasoning: newReasoning
      };
      entry.teacherOverrideReasoning = newReasoning; // Update for immediate reactivity
    };

    const saveOverride = async (attemptId, questionOriginalIndex, qIndex, eIndex) => {
      const question = shortAnswerBreakdown.value[qIndex];
      const entry = question.studentEntries[eIndex];
      const finalGradeToSave = entry.teacherOverrideGrade; // This is a boolean
      const finalReasoningToSave = entry.teacherOverrideReasoning; // This is a string, currently not sent to backend

      console.log(`Attempting to save override for Attempt ID: ${attemptId}, Question Index: ${questionOriginalIndex}`);
      console.log(`Grade to save: ${finalGradeToSave}, Reasoning: ${finalReasoningToSave}`);

      try {
        const response = await fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/attempts/updateShortAnswerCheck/${attemptId}`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            // Add Authorization header if your API requires it
            // 'Authorization': `Bearer ${your_auth_token_here}` 
          },
          credentials: 'include', // If using cookies/session-based auth
          body: JSON.stringify({ 
            index: questionOriginalIndex, 
            correctness: finalGradeToSave 
          })
        });

        if (!response.ok) {
          const errorData = await response.text();
          throw new Error(`API error: ${response.status} - ${errorData}`);
        }

        const result = await response.text(); // Or response.json() if it returns JSON
        console.log('Override save response:', result);
        alert('Override saved successfully! ');

        // Optionally, update the UI to reflect that the override is saved and no longer "local"
        // For example, update the underlying aiGrade and aiReasoning if the backend now reflects this.
        // Or, clear the localOverride for this item:
        // const overrideKey = `${attemptId}_${questionOriginalIndex}`;
        // delete localOverrides.value[overrideKey];
        // This would require re-thinking how teacherOverrideGrade/Reasoning are initialized if localOverride is deleted.
        // For now, we just alert success. The UI already reflects the overridden state.

      } catch (error) {
        console.error('Error saving override:', error);
        alert(`Failed to save override: ${error.message}`);
      }
    };

    // Method to toggle question expansion
    const toggleQuestionExpansion = (questionId) => {
      expandedQuestions.value = {
        ...expandedQuestions.value,
        [questionId]: !expandedQuestions.value[questionId]
      };
    };

    // Method to check if a question is expanded
    const isQuestionExpanded = (questionId) => {
      return !!expandedQuestions.value[questionId]; // Return true if defined and true, false otherwise
    };

    return {
      exerciseId,
      stats,
      questionStats,
      exercise,
      loading,
      error,
      currentQuestionIndex,
      nextQuestion,
      prevQuestion,
      formatPercentage,
      // Student attempts data
      loadingAttempts,
      attemptsError,
      studentsWithAttempts,
      // Short answer breakdown
      shortAnswerBreakdown,
      handleOverrideGradeChange,
      handleOverrideReasoningChange,
      saveOverride,
      // Expansion controls
      toggleQuestionExpansion,
      isQuestionExpanded,
      // Current question display
      currentActualQuestion
    }
  }
}
</script>

<style scoped>
.container {
  padding: 24px;
  font-family: 'Segoe UI', sans-serif;
  background-color: #f9f9f9;
}

.page-title {
  font-size: 28px;
  margin-bottom: 24px;
  color: #333;
  text-align: center;
}

.layout {
  display: flex;
  gap: 20px;
}

.left-panel,
.right-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.card {
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e0e0e0;
}

.navigation-buttons {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 15px;
}

.nav-button {
  background: #f0f0f0;
  border: 1px solid #ddd;
  border-radius: 50%;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
}

.nav-button:hover:not(:disabled) {
  background: #e0e0e0;
}

.nav-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.question-label {
  font-weight: bold;
  font-size: 18px;
  text-align: center;
  flex-grow: 1;
}

.question-text {
  margin-bottom: 20px;
  font-size: 16px;
  line-height: 1.5;
  padding: 10px;
  background: #f7f7f7;
  border-radius: 8px;
  min-height: 80px;
}

.question-stats {
  border-top: 1px solid #eee;
  padding-top: 15px;
  color: #555;
  font-size: 14px;
}

.stat-item {
  margin-bottom: 8px;
}

.student-list-card {
  height: 200px;
  /* Fixed height for the entire card */
  display: flex;
  flex-direction: column;
}

.student-list-card h3 {
  margin-bottom: 5px;
  font-size: 20px;
  color: #34495e;
  text-align: center;
}

.stats-card h3 {
  margin-bottom: 5px;
  font-size: 20px;
  color: #34495e;
  text-align: center;
}

.student-list {
  list-style-type: none;
  padding: 0;
  line-height: 1.6;
  flex: 1;
  overflow-y: auto;
  margin: 0;
}

.stat-list {
  list-style: none;
  padding: 0;
  line-height: 1.8;
}

.student-list {
  list-style-type: none;
  padding: 0;
  line-height: 1.6;
  max-height: 300px;
  overflow-y: auto;
}

.student-list li a {
  color: #3498db;
  text-decoration: none;
}

.student-list li a:hover {
  text-decoration: underline;
}

.error {
  color: red;
  font-weight: bold;
  text-align: center;
}

.action-card {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 15px;
  margin-top: 20px;
}

.view-attempts-button {
  display: inline-block;
  padding: 10px 20px;
  background-color: #3498db;
  color: white;
  border-radius: 6px;
  text-decoration: none;
  font-weight: 500;
  text-align: center;
  transition: background-color 0.3s;
  width: 100%;
}

.view-attempts-button:hover {
  background-color: #2980b9;
}

.student-attempts-card {
  height: auto;
  /* Allow the card to expand based on content */
  max-height: 400px;
  /* Set a maximum height */
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  /* Add scrolling if content exceeds max height */
}

.student-attempts-card h3 {
  margin-bottom: 5px;
  font-size: 20px;
  color: #34495e;
  text-align: center;
}

.loading-attempts {
  text-align: center;
  padding: 10px;
}

.attempts-table {
  width: 100%;
  border-collapse: collapse;
}

.attempts-table th,
.attempts-table td {
  padding: 8px;
  text-align: center;
  border-bottom: 1px solid #ddd;
}

.attempts-table th {
  background-color: #f8f8f8;
}

.view-details-link {
  color: #3498db;
  text-decoration: none;
}

.view-details-link:hover {
  text-decoration: underline;
}

.no-attempts {
  text-align: center;
  padding: 10px;
}

/* Styles for the new short answer breakdown section */
.short-answer-review-section {
  margin-top: 20px; /* Add some space above this section */
  /* Inherits .card styles if added to class attribute in template */
  max-height: 70vh; /* Set a maximum height (e.g., 70% of viewport height) */
  overflow-y: auto; /* Add vertical scroll if content exceeds max-height */
  padding: 20px; /* Ensure padding is explicitly set if not inheriting fully from .card */
  background-color: #f9f9f9; /* Ensure background if not inheriting from .card */
}

.short-answer-review-section h2 {
  color: #2c3e50;
  margin-bottom: 20px;
  border-bottom: 2px solid #e0e0e0;
  padding-bottom: 10px;
  text-align: center;
}

.question-block {
  background: white; /* Ensures white background if not inheriting from card */
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  margin-bottom: 30px;
  border: 1px solid #eee; /* Softer border for individual question blocks */
}

.question-block h3 {
  color: #34495e;
  margin-bottom: 8px;
  font-size: 1.1em;
  flex-grow: 1; /* Allow h3 to take available space */
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.expand-toggle-btn {
  padding: 5px 10px;
  font-size: 0.85em;
  background-color: #e9ecef;
  color: #495057;
  border: 1px solid #ced4da;
  border-radius: 4px;
  cursor: pointer;
  margin-left: 15px; /* Add some space between title and button */
}

.expand-toggle-btn:hover {
  background-color: #dee2e6;
}

.teacher-model-answer {
  font-style: italic;
  color: #555;
  background: #e8f4fd;
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 15px;
  border-left: 3px solid #3498db;
}

.student-entry-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 15px;
}

.student-entry-table th,
.student-entry-table td {
  border: 1px solid #ddd;
  padding: 10px; /* Slightly reduced padding */
  text-align: left;
  vertical-align: top;
  font-size: 0.95em; /* Slightly smaller font for table content */
}

.student-entry-table th {
  background-color: #f2f2f2;
  color: #333;
  font-weight: bold;
}

.student-entry-table tr:nth-child(even) {
  background-color: #f9f9f9;
}

.student-entry-table .student-answer-cell {
  white-space: pre-wrap; 
  max-width: 250px; 
  word-wrap: break-word;
}
.student-entry-table .ai-reasoning-cell {
   max-width: 300px;
   word-wrap: break-word;
}

.grade-correct {
  color: green;
  font-weight: bold;
}

.grade-incorrect {
  color: red;
  font-weight: bold;
}

.override-controls {
  min-width: 220px; /* Ensure enough space for controls */
}
.override-controls label {
  display: block;
  margin-bottom: 5px;
  font-size: 0.9em;
}
.override-controls textarea {
  width: 100%;
  min-height: 50px;
  margin-bottom: 5px;
  padding: 5px;
  border: 1px solid #ccc;
  border-radius: 4px;
  box-sizing: border-box; /* Include padding and border in the element's total width and height */
}
.override-controls button {
    padding: 6px 10px;
    font-size: 0.9em;
    background-color: #5cb85c;
    color: white;
    border: none;
    border-radius: 4px;
    cursor: pointer;
    transition: background-color 0.2s;
}
.override-controls button:hover {
    background-color: #4cae4c;
}

.attempts-table th:first-child,
.attempts-table td:first-child {
  text-align: left; /* Align first column (Student Name) to the left */
}

@media (max-width: 768px) {
  .layout {
    flex-direction: column;
    gap: 15px; /* Reduce gap for smaller screens */
  }

  .left-panel,
  .right-panel {
    flex: none; /* Remove flex: 1 property */
    width: 100%; /* Make panels take full width */
  }

  .card {
    padding: 15px; /* Reduce padding on smaller screens */
  }

  .student-entry-table th,
  .student-entry-table td {
    font-size: 0.9em; /* Further reduce font size in table */
    padding: 8px; /* Reduce padding in table cells */
  }

  .override-controls {
     min-width: auto; /* Allow controls to resize */
     width: 100%; /* Take full width */
     display: flex;
     flex-direction: column;
     align-items: flex-start; /* Align items to the start */
  }

  .override-controls label {
      margin-bottom: 8px;
  }

  .override-controls textarea {
      min-height: 80px; /* Increase textarea height */
      margin-bottom: 8px;
  }
}
</style>