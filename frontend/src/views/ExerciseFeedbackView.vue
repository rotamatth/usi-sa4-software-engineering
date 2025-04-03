<template>
  <div class="feedback-container">
    <div class="feedback-header">
      <h1>Exercise Feedback</h1>
      <div class="exercise-title">{{ exerciseTitle }}</div>
      
      <div class="score-summary">
        <div class="score-circle">
          <svg width="120" height="120" viewBox="0 0 120 120">
            <circle cx="60" cy="60" r="50" fill="transparent" stroke="#e6e6e6" stroke-width="10" />
            <circle 
              cx="60" 
              cy="60" 
              r="50" 
              fill="transparent" 
              :stroke="scoreColor" 
              stroke-width="10" 
              stroke-dasharray="314" 
              :stroke-dashoffset="scoreOffset" 
              transform="rotate(-90 60 60)" 
            />
            <text x="60" y="65" text-anchor="middle" fill="#333" font-size="24">{{ score }}%</text>
          </svg>
        </div>
        
        <div class="score-message">
          <h2>{{ scoreMessage }}</h2>
          <p>You answered {{ correctCount }} questions correctly out of {{ totalQuestions }}</p>
        </div>
      </div>
    </div>
    
    <div class="feedback-content">
      <h2>Detailed Feedback</h2>
      
      <div v-for="(item, index) in feedback" :key="index" class="question-feedback">
        <div class="question-header">
          <div class="question-number">Question {{ index + 1 }}</div>
          <div class="question-status" :class="{ correct: item.isCorrect, incorrect: !item.isCorrect }">
            {{ item.isCorrect ? '✓ Correct' : '✗ Incorrect' }}
          </div>
        </div>
        
        <div class="question-text">{{ item.questionText }}</div>
        
        <div class="answer-section">
          <div class="user-answer">
            <h4>Your Answer:</h4>
            <div>{{ formatUserAnswer(item) }}</div>
          </div>
          
          <div v-if="!item.isCorrect" class="correct-answer">
            <h4>Correct Answer:</h4>
            <div>{{ formatCorrectAnswer(item) }}</div>
          </div>
        </div>
        
        <div class="explanation">{{ item.explanation }}</div>
      </div>
    </div>
    
    <div class="feedback-actions">
      <button @click="retryExercise" class="action-button retry">Try Again</button>
      <button @click="goToExerciseList" class="action-button list">Back to Exercise List</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ExerciseFeedbackView',
  data() {
    return {
      attemptId: null,
      exerciseId: null,
      exerciseTitle: '',
      score: 0,
      feedback: [],
      loading: true,
      error: null
    };
  },
  computed: {
    totalQuestions() {
      return this.feedback.length;
    },
    correctCount() {
      return this.feedback.filter(item => item.isCorrect).length;
    },
    scoreOffset() {
      return 314 * (1 - this.score / 100);
    },
    scoreColor() {
      if (this.score >= 80) return '#4CAF50'; // Green
      if (this.score >= 60) return '#FFC107'; // Yellow
      return '#F44336'; // Red
    },
    scoreMessage() {
      if (this.score >= 90) return 'Excellent!';
      if (this.score >= 80) return 'Great job!';
      if (this.score >= 70) return 'Good work!';
      if (this.score >= 60) return 'Passed!';
      return 'Keep practicing!';
    }
  },
  created() {
    // Get attemptId and exerciseId from route params
    this.attemptId = this.$route.params.attemptId;
    this.exerciseId = this.$route.params.exerciseId;
    
    // Fetch feedback data
    this.fetchFeedbackData();
  },
  methods: {
    fetchFeedbackData() {
      this.loading = true;
      
      // TODO: Get feedback data from API
      // this.$api.getAttemptFeedback(this.attemptId)
      //   .then(response => {
      //     this.exerciseTitle = response.data.exerciseTitle;
      //     this.score = response.data.score;
      //     this.feedback = response.data.feedback;
      //     this.loading = false;
      //   })
      //   .catch(error => {
      //     this.error = 'Failed to fetch feedback data';
      //     this.loading = false;
      //     console.error('Error fetching feedback:', error);
      //   });
      
      // Get mock data from localStorage
      try {
        const attemptData = JSON.parse(localStorage.getItem('latestAttempt'));
        if (attemptData && attemptData.id === this.attemptId) {
          this.exerciseTitle = 'Requirements Engineering/Categories-Exercise';
          this.feedback = attemptData.feedback;
          
          // Ensure score is calculated based on correct answers
          if (this.feedback && this.feedback.length > 0) {
            const correctCount = this.feedback.filter(item => item.isCorrect).length;
            this.score = Math.round((correctCount / this.feedback.length) * 100);
          } else {
            this.score = attemptData.score || 0;
          }
        } else {
          // If no matching data found, generate mock data
          this.generateMockData();
        }
      } catch (error) {
        console.error('Error parsing attempt data:', error);
        this.generateMockData();
      }
      
      this.loading = false;
    },
    
    generateMockData() {
      this.exerciseTitle = 'Requirements Engineering/Categories-Exercise';
      
      // Generate mock feedback data
      this.feedback = [
        {
          questionId: 'q1',
          questionText: 'Which of the following are functional requirements?',
          userAnswer: [0, 2],
          correctAnswer: [0, 2],
          isCorrect: true,
          explanation: 'Correct! Functional requirements describe what the system should do, while non-functional requirements describe how the system should do it.'
        },
        {
          questionId: 'q2',
          questionText: 'Non-functional requirements specify what the system should do, not how it should do it.',
          userAnswer: true,
          correctAnswer: false,
          isCorrect: false,
          explanation: 'Incorrect. Non-functional requirements describe how the system should perform (e.g., performance, reliability), not what it should do.'
        }
        // Can add more mock feedback
      ];
      
      // Calculate score based on correct answers count
      const correctCount = this.feedback.filter(item => item.isCorrect).length;
      this.score = Math.round((correctCount / this.feedback.length) * 100);
    },
    
    formatUserAnswer(item) {
      if (item.userAnswer === null || item.userAnswer === undefined) {
        return 'Not answered';
      }
      
      if (Array.isArray(item.userAnswer)) {
        // Multiple choice
        return item.userAnswer.map(index => {
          // Assuming we have options data, in practice this might need to be fetched from elsewhere
          const options = [
            'The system shall authenticate users',
            'The system shall respond within 2 seconds',
            'The system shall store customer data',
            'The system shall have 99.9% uptime'
          ];
          return options[index];
        }).join(', ');
      } else if (typeof item.userAnswer === 'boolean') {
        // True/false
        return item.userAnswer ? 'True' : 'False';
      } else {
        // Short answer
        return item.userAnswer;
      }
    },
    
    formatCorrectAnswer(item) {
      if (Array.isArray(item.correctAnswer)) {
        // Multiple choice
        return item.correctAnswer.map(index => {
          // Assuming we have options data, in practice this might need to be fetched from elsewhere
          const options = [
            'The system shall authenticate users',
            'The system shall respond within 2 seconds',
            'The system shall store customer data',
            'The system shall have 99.9% uptime'
          ];
          return options[index];
        }).join(', ');
      } else if (typeof item.correctAnswer === 'boolean') {
        // True/false
        return item.correctAnswer ? 'True' : 'False';
      } else {
        // Short answer
        return Array.isArray(item.correctAnswer) 
          ? item.correctAnswer[0] 
          : item.correctAnswer;
      }
    },
    
    retryExercise() {
      // Navigate back to exercise page to try again
      this.$router.push({ name: 'Exercise', params: { id: this.exerciseId } });
    },
    
    goToExerciseList() {
      // Navigate to exercise list page
      this.$router.push({ name: 'ExerciseList' });
    }
  }
};
</script>

<style scoped>
.feedback-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  font-family: Arial, sans-serif;
}

.feedback-header {
  text-align: center;
  margin-bottom: 40px;
}

.exercise-title {
  font-size: 1.2rem;
  color: #666;
  margin-bottom: 20px;
}

.score-summary {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 30px;
  margin-top: 30px;
}

.score-circle {
  width: 120px;
  height: 120px;
}

.score-message {
  text-align: left;
}

.score-message h2 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #333;
}

.feedback-content {
  margin-bottom: 40px;
}

.question-feedback {
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.question-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
}

.question-number {
  font-weight: bold;
  color: #555;
}

.question-status {
  font-weight: bold;
}

.question-status.correct {
  color: #4CAF50;
}

.question-status.incorrect {
  color: #F44336;
}

.question-text {
  font-size: 1.1rem;
  margin-bottom: 20px;
}

.answer-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 15px;
}

.user-answer, .correct-answer {
  background-color: #fff;
  padding: 15px;
  border-radius: 6px;
  border: 1px solid #e0e0e0;
}

.user-answer h4, .correct-answer h4 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #555;
}

.explanation {
  background-color: #e8f4fd;
  padding: 15px;
  border-radius: 6px;
  color: #0277bd;
}

.feedback-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 40px;
}

.action-button {
  padding: 12px 24px;
  border: none;
  border-radius: 4px;
  font-weight: bold;
  cursor: pointer;
  transition: background-color 0.3s;
}

.action-button.retry {
  background-color: #4CAF50;
  color: white;
}

.action-button.retry:hover {
  background-color: #3e8e41;
}

.action-button.list {
  background-color: #2196F3;
  color: white;
}

.action-button.list:hover {
  background-color: #0b7dda;
}

@media (max-width: 768px) {
  .score-summary {
    flex-direction: column;
  }
  
  .answer-section {
    grid-template-columns: 1fr;
  }
}
</style>