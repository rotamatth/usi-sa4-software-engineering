<template>
  <div class="exercise-page-container">

    <!-- Exercise Header - full width -->
    <div class="exercise-header">
      <h1>Requirements Engineering/Categories-Exercise</h1>
    </div>

    <!-- Main question area - 80% -->
    <div class="question-container">
      <div class="question-content">
        <!-- Question text -->
        <h2>Question 1</h2>
        <p class="question-text">Which of the following are functional requirements?</p>

        <!-- Placeholder for dynamic question component -->
        <div class="question-placeholder">
          Question content will be rendered here
        </div>

        <!-- Navigation buttons -->
        <div class="question-navigation">
          <button class="nav-button" disabled>Previous</button>
          <button class="nav-button">Next</button>
        </div>
      </div>
    </div>

    <!-- Right sidebar with progress - 20% -->
    <div class="sidebar right-sidebar">
      <!-- Progress tracker will go here -->
      <div class="status-placeholder">
        Status information will be displayed here
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AttemptExercisePage',
  data() {
    return {
      // Basic structure - will be expanded later
      currentQuestionIndex: 0,
      exercise: {
        title: 'Requirements Engineering/Categories-Exercise',
        questions: [
          {
            type: 'multichoice',
            text: 'Which of the following are functional requirements?',
            options: [
              'The system shall authenticate users',
              'The system shall respond within 2 seconds',
              'The system shall store customer data',
              'The system shall have 99.9% uptime'
            ]
          }
        ]
      }
    };
  },
  methods: {
    // Basic methods - will be expanded later
    nextQuestion() {
      console.log('Next question clicked');
    },
    previousQuestion() {
      console.log('Previous question clicked');
    }
  }
};
</script>

<style scoped>
.exercise-page-container {
  display: grid;
  grid-template-columns: 80fr 20fr;  /* 80% for main content, 20% for status */
  grid-template-rows: auto 1fr;      /* First row for title, second for content */
  height: 100vh;
  width: 100%;
  box-sizing: border-box;
  font-family: Arial, sans-serif;
}
/* Navbar placeholder */
.navbar-placeholder {
  grid-column: 1 / span 3;
  background-color: #f8f8f8;
  padding: 10px 20px;
  border-bottom: 1px solid #e0e0e0;
}

.nav-items {
  display: flex;
  justify-content: center;
  gap: 50px;
}

.nav-item {
  padding: 10px;
  cursor: pointer;
}

.user-icon {
  margin-left: auto;
}

/* Exercise header - spans full width */
.exercise-header {
  grid-column: 1 / span 2;
  grid-row: 1;
  padding: 20px;
  text-align: center;
  border-bottom: 1px solid #e0e0e0;
}

.exercise-header h1 {
  margin: 0;
  font-size: 1.5rem;
}

/* Main question area */
.question-container {
  grid-column: 1;
  grid-row: 2;
  padding: 30px;
  overflow-y: auto;
}

.question-content {
  margin-bottom: 40px;
}

.question-text {
  font-size: 1.1rem;
  margin-bottom: 20px;
}

.question-placeholder {
  padding: 20px;
  border: 1px dashed #ccc;
  border-radius: 4px;
  text-align: center;
  color: #666;
}

.question-navigation {
  display: flex;
  justify-content: space-between;
  margin-top: 30px;
}

.nav-button {
  padding: 10px 20px;
  background-color: #4a90e2;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.nav-button:disabled {
  background-color: #a0a0a0;
  cursor: not-allowed;
}

/* Right sidebar with progress */
.right-sidebar {
  grid-column: 2;
  grid-row: 2;
  padding: 20px;
  border-left: 1px solid #e0e0e0;
  background-color: #f9f9f9;
}
</style>