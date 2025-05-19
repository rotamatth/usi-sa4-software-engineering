<template>
    <div class="exercise-page-container" v-if="!exercise.draft">
        <!-- Exercise Header - full width -->
        <div class="exercise-header">
            <h1>{{ exercise.title }}</h1>
            <div class="progress-indicator">
                <div class="question-dots">
                    <div
                        v-for="(question, index) in exercise.questions"
                        :key="index"
                        class="question-dot"
                        :class="{
                            completed: questionStatus[index] === 'completed',
                            bookmarked: questionStatus[index] === 'bookmarked',
                            'not-attempted':
                                questionStatus[index] === 'not-attempted',
                            current: currentQuestionIndex === index,
                        }"
                        @click="navigateToQuestion(index)"
                    >
                        {{ index + 1 }}
                    </div>
                </div>
            </div>
        </div>

        <!-- Main question area - 80% -->
        <div class="question-container">
            <button @click="toggleBookmark" class="bookmark-btn">
                <span v-if="isCurrentQuestionBookmarked">🔖</span>
                <span v-else>☐</span>
            </button>
            <div v-if="currentQuestion" class="question-content">
                <!-- Question text -->
                <h2>Question {{ currentQuestionIndex + 1 }}</h2>
                <!-- Common text -->
                <div
                    v-if="currentQuestion.commonText"
                    class="common-text"
                    v-html="currentQuestion.commonText"
                ></div>
                <p class="question-text">{{ currentQuestion.text }}</p>

                <!-- Dynamic component based on question questionType uncomment when other questionType components ready-->
                <component
                    :is="getQuestionComponent(currentQuestionType)"
                    :question="currentQuestion"
                    :answer="userAnswers[currentQuestionIndex]"
                    @update-answer="updateAnswer"
                />
            </div>
            <div v-else class="no-question">No questions available</div>

            <!-- Navigation buttons -->
            <div class="question-navigation">
                <button
                    @click="previousQuestion"
                    :disabled="currentQuestionIndex === 0"
                    class="nav-button"
                >
                    Previous
                </button>
                <button
                    @click="nextQuestion"
                    :disabled="
                        currentQuestionIndex === exercise.questions.length - 1
                    "
                    class="nav-button"
                >
                    Next
                </button>
            </div>
        </div>

        <!-- Right sidebar with progress - 20% -->
        <div class="sidebar right-sidebar">
            <div class="status-indicator">
                <div class="checklist-icon">📋</div>
            </div>

            <div class="progress-summary">
                <div class="progress-circle">
                    <svg width="60" height="60" viewBox="0 0 60 60">
                        <circle
                            cx="30"
                            cy="30"
                            r="25"
                            fill="transparent"
                            stroke="#e6e6e6"
                            stroke-width="5"
                        />
                        <circle
                            cx="30"
                            cy="30"
                            r="25"
                            fill="transparent"
                            stroke="#b3d9ff"
                            stroke-width="5"
                            stroke-dasharray="157"
                            :stroke-dashoffset="progressOffset"
                            transform="rotate(-90 30 30)"
                        />
                        <text x="30" y="35" text-anchor="middle" fill="#333">
                            {{ completionPercentage }}%
                        </text>
                    </svg>
                </div>

                <div class="status-legend">
                    <div class="status-item">
                        <div class="status-dot completed"></div>
                        <span>Completed</span>
                        <span class="status-count"
                            >{{ completedCount }}/{{
                                exercise.questions.length
                            }}</span
                        >
                    </div>
                    <div class="status-item">
                        <div class="status-dot bookmarked"></div>
                        <span>Bookmarked</span>
                        <span class="status-count"
                            >{{ bookmarkedCount }}/{{
                                exercise.questions.length
                            }}</span
                        >
                    </div>
                    <div class="status-item">
                        <div class="status-dot not-attempted"></div>
                        <span>Not attempted</span>
                        <span class="status-count"
                            >{{ notAttemptedCount }}/{{
                                exercise.questions.length
                            }}</span
                        >
                    </div>
                </div>

                <button
                    @click="submitAttempt"
                    class="submit-btn"
                    :disabled="submitting"
                >
                    <span v-if="submitting">Submitting...</span>
                    <span v-else>Submit entire exercise</span>
                </button>
            </div>
        </div>
    </div>

    <p v-else>Exercise is a draft and cannot be solved yet, come back later.</p>
</template>

<script>
import MultipleChoiceQuestion from "../components/MultipleChoiceQuestion.vue";
import TrueFalseQuestion from "../components/TrueFalseQuestion.vue";
import ShortAnswerQuestion from "../components/ShortAnswerQuestion.vue";

import { useExerciseStore } from "@/stores/exercise.js";
import { useUsersStore } from "@/stores/users.js";

const exerciseStore = useExerciseStore();
const usersStore = useUsersStore();

export default {
    name: "AttemptExercisePage",
    components: {
        MultipleChoiceQuestion,
        TrueFalseQuestion,
        ShortAnswerQuestion,
    },
    data() {
        return {
            // This will come from API/store later
            exerciseId: null,
            currentQuestionIndex: 0,
            userAnswers: [], // Will store user's answers for each question
            attemptId: null, // Will be set when exercise is started
            submitting: false, // New flag to track submission state

            // Actual exercise will be set when exercise data is fetched
            exercise: {
                id: null,
                title: "",
                description: "",
                draft: false,
                questions: [], // This will be List<VariableQuestionDTO>
            },

            // Track status of each question: completed, bookmarked, not-attempted
            questionStatus: [],
        };
    },
    computed: {
        currentQuestion() {
            if (
                this.exercise &&
                this.exercise.questions &&
                this.exercise.questions.length > this.currentQuestionIndex
            ) {
                // this.exercise.questions now holds the array of pre-selected variants for the attempt.
                return this.exercise.questions[this.currentQuestionIndex];
            }
            return null;
        },
        currentQuestionType() {
            const question = this.currentQuestion; // This is now the pre-selected variant.
            if (question) {
                // The variant itself (e.g., TrueFalseQuestionDTO) should have its own questionType property.
                return question.questionType;
            }
            return null;
        },
        isCurrentQuestionBookmarked() {
            return (
                this.questionStatus[this.currentQuestionIndex] === "bookmarked"
            );
        },
        completedCount() {
            return this.questionStatus.filter(
                (status) => status === "completed"
            ).length;
        },
        bookmarkedCount() {
            return this.questionStatus.filter(
                (status) => status === "bookmarked"
            ).length;
        },
        notAttemptedCount() {
            return this.questionStatus.filter(
                (status) => status === "not-attempted"
            ).length;
        },
        completionPercentage() {
            return Math.round(
                (this.completedCount / this.exercise.questions.length) * 100
            );
        },
        progressCircumference() {
            return 2 * Math.PI * 25; // 2πr where r=25
        },
        progressOffset() {
            const progress =
                this.completedCount / this.exercise.questions.length;
            return this.progressCircumference * (1 - progress);
        },
    },
    created() {
        // Initialize status for all questions as not-attempted
        this.initializeQuestionStatus();

        // Get the exercise ID from route
        this.exerciseId = this.$route?.params?.id || "default-exercise";

        this.fetchExerciseData();

        // Initialize empty answers for all questions
        this.initializeUserAnswers();
    },
    methods: {
        initializeQuestionStatus() {
            // Set initial status for all questions as 'not-attempted'
            // Needs to map over exercise.questions which are VariableQuestionDTOs
            this.questionStatus = this.exercise.questions.map(
                () => "not-attempted"
            );
        },
        initializeUserAnswers() {
            // Initialize empty answers for each question based on questionType
            // exercise.questions[i].questionType is correct here (from VariableQuestionDTO)
            this.userAnswers = this.exercise.questions.map((vqDto) => {
                if (vqDto.questionType === "MULTIPLE_CHOICE") {
                    return new Set(); // for storing selected indices
                } else if (vqDto.questionType === "TRUE_FALSE") {
                    return null; // true, false, or null (not answered)
                } else if (vqDto.questionType === "SHORT_ANSWER") {
                    return ""; // empty string for short answer
                }
                return null;
            });
        },
        getQuestionComponent(questionType) {
            // questionType comes from currentQuestionType computed prop
            switch (questionType) {
                case "MULTIPLE_CHOICE":
                    return "MultipleChoiceQuestion";
                case "TRUE_FALSE":
                    return "TrueFalseQuestion";
                case "SHORT_ANSWER":
                    return "ShortAnswerQuestion";
                default:
                    console.error(`Unknown question type: ${questionType}`);
                    return null;
            }
        },
        updateAnswer(answer) {
            // Update the answer for current question
            this.userAnswers[this.currentQuestionIndex] = answer;

            // Mark question as completed if it has an answer
            if (this.hasValidAnswer(answer)) {
                this.questionStatus[this.currentQuestionIndex] = "completed";
            }
        },
        hasValidAnswer(answer) {
            if (answer === null || answer === undefined) return false;

            // For multichoice (Set)
            if (answer instanceof Set) return answer.size > 0;

            // For truefalse (boolean)
            if (typeof answer === "boolean") return true;

            // For shortanswer (string)
            if (typeof answer === "string") return answer.trim().length > 0;

            return false;
        },
        nextQuestion() {
            if (
                this.currentQuestionIndex <
                this.exercise.questions.length - 1
            ) {
                this.currentQuestionIndex++;
            }
        },
        previousQuestion() {
            if (this.currentQuestionIndex > 0) {
                this.currentQuestionIndex--;
            }
        },
        navigateToQuestion(index) {
            if (index >= 0 && index < this.exercise.questions.length) {
                this.currentQuestionIndex = index;
            }
        },
        toggleBookmark() {
            const currentStatus =
                this.questionStatus[this.currentQuestionIndex];
            if (currentStatus === "bookmarked") {
                // If already bookmarked, revert to previous status or not-attempted
                this.questionStatus[this.currentQuestionIndex] =
                    this.hasValidAnswer(
                        this.userAnswers[this.currentQuestionIndex]
                    )
                        ? "completed"
                        : "not-attempted";
            } else {
                // If not bookmarked, set to bookmarked
                this.questionStatus[this.currentQuestionIndex] = "bookmarked";
            }
        },
        async fetchExerciseData() {
            const rawExercise = await exerciseStore.fetchExercise(
                this.exerciseId
            );

            if (rawExercise && rawExercise.questions) {
                const questionsForThisAttempt = rawExercise.questions.map(
                    (variableQuestion) => {
                        if (
                            variableQuestion.variants &&
                            variableQuestion.variants.length > 0
                        ) {
                            const originalVariantIndex = Math.floor(
                                Math.random() * variableQuestion.variants.length
                            );
                            const selectedVariant =
                                variableQuestion.variants[originalVariantIndex];
                            return {
                                ...selectedVariant,
                                // Include the commonText from the variableQuestion
                                commonText: variableQuestion.commonText,
                                // Also store the original VariableQuestionDTO's questionType for consistency if needed
                                // and the original index of the chosen variant for submission.
                                originalVariableQuestionType:
                                    variableQuestion.questionType,
                                originalVariantIndex: originalVariantIndex,
                                allVariants: variableQuestion.variants,
                            };
                        } else {
                            console.warn(
                                "Question DTO has no variants or variants array is empty:",
                                variableQuestion
                            );
                            return {
                                text: "Error: Question variant not available.",
                                questionType:
                                    variableQuestion.questionType ||
                                    "UNKNOWN_TYPE",
                                commonText: variableQuestion.commonText || "",
                                options: [],
                                correctAnswerValue: null,
                                originalVariantIndex: -1, // Indicate no valid variant was selected
                                allVariants: [],
                            };
                        }
                    }
                );
                this.exercise = {
                    ...rawExercise,
                    questions: questionsForThisAttempt,
                };
            } else {
                this.exercise = rawExercise; // Fallback if exercise is null or has no questions
            }

            console.log(
                "Processed exercise data for current attempt (variants selected with index):",
                JSON.stringify(this.exercise, null, 2)
            );
            this.initializeQuestionStatus();
            this.initializeUserAnswers();
        },
        // Replace the submitAttempt method in ExerciseView.vue

        async submitAttempt() {
            try {
                // Get current user info first
                const userData = await usersStore.checkLogin();
                if (!userData || !userData[0]) {
                    console.error("User not logged in or userData is empty");
                    alert("You must be logged in to submit an attempt.");
                    return;
                }

                const userId = userData[0].id;
                console.log("User ID for submission:", userId);

                // Prepare variantsAnswered: list of original variant indices for each question answered.
                const variantsAnsweredIndices = this.exercise.questions.map(
                    (q) => q.originalVariantIndex
                );

                const attempt = {
                    userid: userId,
                    exerciseid: this.exercise.id,
                    answers: this.userAnswers.map((answer, index) => {
                        const questionAttemptData =
                            this.exercise.questions[index];

                        let formattedAnswer;
                        if (
                            questionAttemptData.questionType ===
                            "MULTIPLE_CHOICE"
                        ) {
                            formattedAnswer = Array.from(answer);
                        } else {
                            formattedAnswer = answer;
                        }

                        // AnswerDTO on the backend expects only frontendValue and questionType.
                        // The variantIndex is now passed in the separate 'variantsAnswered' list.
                        return {
                            questionType: questionAttemptData.questionType,
                            frontendValue: formattedAnswer,
                        };
                    }),
                    variantsAnswered: variantsAnsweredIndices, // Pass the list of variant indices
                };

                console.log(
                    "Submitting attempt:",
                    JSON.stringify(attempt, null, 2)
                );

                // Show a loading indicator or message
                this.submitting = true;

                try {
                    console.log(
                        "Sending request to: http://localhost:8080/attempts"
                    );

                    // Submit the attempt
                    const response = await fetch(
                        "http://localhost:8080/attempts",
                        {
                            method: "POST",
                            headers: {
                                "Content-Type": "application/json",
                                Accept: "application/json",
                                Origin: "http://localhost:3000",
                            },
                            credentials: "include",
                            mode: "cors",
                            body: JSON.stringify(attempt),
                        }
                    );

                    console.log("Response status:", response.status);

                    if (!response.ok) {
                        let errorMessage = `HTTP error! status: ${response.status}`;

                        try {
                            const errorText = await response.text();
                            console.error("Error response content:", errorText);
                            errorMessage += ` - ${errorText}`;
                        } catch (textErr) {
                            console.error(
                                "Could not read error response:",
                                textErr
                            );
                        }

                        throw new Error(errorMessage);
                    }

                    try {
                        const responseData = await response.json();
                        console.log(
                            "Attempt submitted successfully. Response:",
                            responseData
                        );

                        // Store the attempt ID if available (for future reference)
                        if (responseData && responseData.attemptid) {
                            localStorage.setItem(
                                "lastAttemptId",
                                responseData.attemptid
                            );
                            console.log(
                                "Stored attempt ID:",
                                responseData.attemptid
                            );
                        }
                    } catch (parseErr) {
                        console.warn(
                            "Could not parse response as JSON:",
                            parseErr
                        );
                    }

                    // Show success message
                    alert("Your attempt was submitted successfully!");

                    this.$router.push(
                        `/exercises/${this.exercise.id}/attempts`
                    );
                } catch (fetchError) {
                    console.error("API error during submission:", fetchError);

                    alert(
                        "Your attempt was submitted, but we couldn't get confirmation from the server. Please check the exercises page for your results."
                    );

                    // Navigate back to exercises
                    // this.$router.push(`/exercises`);
                }
            } catch (error) {
                console.error("Error during attempt submission:", error);
                alert(
                    "Error submitting attempt: " +
                        (error.message || "Unknown error")
                );
            } finally {
                // Hide loading indicator
                this.submitting = false;
            }
        },

        // Helper method to generate mock feedback data
        generateMockFeedback() {
            return this.exercise.questions.map((question, index) => {
                const userAnswer = this.userAnswers[index];
                const isCorrect = this.evaluateAnswer(question, userAnswer);

                return {
                    questionId: question.id,
                    questionText: question.text,
                    userAnswer:
                        userAnswer instanceof Set
                            ? Array.from(userAnswer)
                            : userAnswer,
                    correctAnswer: question.correctAnswer,
                    isCorrect,
                    explanation: isCorrect
                        ? "Correct answer!"
                        : "Incorrect. The correct answer is: " +
                          this.formatCorrectAnswer(question),
                };
            });
        },

        // evaluateAnswer
        evaluateAnswer(question, userAnswer) {
            if (!userAnswer) return false;

            if (question.questionType === "MULTIPLE_CHOICE") {
                const userAnswerArray = Array.from(userAnswer);
                if (userAnswerArray.length !== question.correctAnswer.length)
                    return false;
                return question.correctAnswer.every((ans) =>
                    userAnswerArray.includes(ans)
                );
            } else if (question.questionType === "TRUE_FALSE") {
                return userAnswer === question.correctAnswer;
            } else if (question.questionType === "SHORT_ANSWER") {
                const userAnswerLower = userAnswer.toLowerCase().trim();
                return question.correctAnswer.some((ans) =>
                    userAnswerLower.includes(ans.toLowerCase())
                );
            }

            return false;
        },

        // Helper method to format the correct answer
        formatCorrectAnswer(question) {
            if (question.questionType === "MULTIPLE_CHOICE") {
                return question.correctAnswer
                    .map((index) => question.options[index])
                    .join(", ");
            } else if (question.questionType === "TRUE_FALSE") {
                return question.correctAnswer ? "True" : "False";
            } else if (question.questionType === "SHORT_ANSWER") {
                return question.correctAnswer[0];
            }
            return "";
        },
    },
};
</script>

<style scoped>
.exercise-page-container {
    display: grid;
    grid-template-columns: 80fr 20fr;
    /* 80% for main content, 20% for status */
    grid-template-rows: auto 1fr;
    /* First row for title, second for content */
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

/* Question navigation dots */
.question-dots {
    display: flex;
    justify-content: center;
    gap: 10px;
    flex-wrap: wrap;
    margin: 20px 0;
}

.question-dot {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    font-weight: bold;
    transition: all 0.2s ease;
    border: 2px solid #ccc;
    background-color: #ff9999;
    color: #990000;
}

.question-dot.current {
    border-color: #333;
    box-shadow: 0 0 0 2px rgba(0, 0, 0, 0.2);
}

/* Bookmark button */
.bookmark-container {
    display: flex;
    justify-content: flex-end;
    margin-bottom: 10px;
}

.bookmark-btn {
    width: 40px;
    height: 40px;
    font-size: 1.5rem;
    background: none;
    border: none;
    cursor: pointer;
}

/* Progress tracking */
.progress-circle {
    width: 80px;
    height: 80px;
    margin-bottom: 20px;
}

.progress-summary {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 20px;
}

.status-legend {
    width: 100%;
}

.status-item {
    display: flex;
    align-items: center;
    margin-bottom: 12px;
}

.status-dot {
    width: 16px;
    height: 16px;
    border-radius: 50%;
    margin-right: 10px;
}

.status-dot.completed {
    background-color: #a0e4a0;
}

.status-dot.bookmarked {
    background-color: #ffe066;
}

.status-dot.not-attempted {
    background-color: #ff9999;
}

.status-count {
    margin-left: auto;
}

.submit-btn {
    padding: 12px 20px;
    background-color: #4caf50;
    color: white;
    border: none;
    border-radius: 4px;
    cursor: pointer;
    font-weight: bold;
    margin-top: 20px;
    width: 100%;
    transition: background-color 0.3s;
}

.submit-btn:hover {
    background-color: #3e9142;
}

/* Question navigation dots */
.progress-indicator {
    margin-top: 15px;
}

.nav-button:hover:not(:disabled) {
    background-color: #3a7bc8;
}

.no-question {
    text-align: center;
    padding: 40px;
    color: #666;
}

.checklist-icon {
    font-size: 30px;
    text-align: center;
    margin-bottom: 20px;
}

.question-dot.completed {
    background-color: #a0e4a0;
    border-color: #a0e4a0;
    color: #006600;
}

.question-dot.bookmarked {
    background-color: #ffe066;
    border-color: #ffe066;
    color: #806600;
}

.question-dot.not-attempted {
    background-color: #ff9999;
    border-color: #ff9999;
    color: #990000;
}

.submit-btn:disabled {
    background-color: #a5d6a7;
    cursor: not-allowed;
}

.common-text {
    background-color: #f5f5f5;
    padding: 15px;
    border-left: 4px solid #4a90e2;
    margin-bottom: 20px;
    font-style: italic;
    border-radius: 4px;
    max-width: 60;
}

.common-text img {
    max-width: 50% !important; /* Set max-width to control size */
    width: 50% !important; /* Force width to be exactly 50% of parent */
    height: auto !important; /* Maintain aspect ratio */
    display: block !important; /* Make it a block element */
    margin-left: auto !important; /* Center horizontally */
    margin-right: auto !important;
    object-fit: contain !important; /* Ensure the entire image fits */
}

/* Add a global style for images in common-text that will apply to v-html content */
:deep(.common-text img) {
    max-width: 50%;
    width: 50%;
    height: auto;
    display: block;
    margin-left: auto;
    margin-right: auto;
    object-fit: contain;
}
</style>
