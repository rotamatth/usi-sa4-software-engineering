<template>
    <div class="exercise-publish-container" v-if="exercise && exercise.draft && exercise.questions.length > 0">
        <div class="header">
            <h1>Publish Exercise</h1>
            <button type="button" class="exit-button" @click="exit">
                Exit
            </button>
        </div>
        <div class="exercise-details">
            <label for="startTime">Start Time</label>
            <Datepicker
                v-model="exercise.startTime"
                :format="'yyyy-MM-dd HH:mm'"
                id="startTime"
                model-type="iso"
                placeholder="Select start date and time (optional)"
                :max-date="exercise.endTime || null"
                @update:model-value="printTimes"
            />
            <label for="endTime" style="margin-top: 18px">End Time</label>
            <Datepicker
                v-model="exercise.endTime"
                :format="'yyyy-MM-dd HH:mm'"
                id="endTime"
                model-type="iso"
                placeholder="Select end date and time (optional)"
                :min-date="exercise.startTime || null"
                @update:model-value="printTimes"
            />
            <button
                type="button"
                class="nav-button"
                style="margin-top: 24px"
                :disabled="publishing"
                @click="publishExercise"
            >
                {{ publishing ? "Publishing..." : "Publish" }}
            </button>
        </div>
    </div>

    <p v-else>Exercise cannot be published.</p>

    <!-- Success Toast -->
    <div v-if="showSuccessToast" class="toast-notification success-toast">
        <div class="toast-icon">
            <i class="pi pi-check-circle"></i>
        </div>
        <div class="toast-content">
            <div class="toast-title">Success!</div>
            <div class="toast-message">{{ successMessage }}</div>
        </div>
        <button class="toast-close" @click="closeSuccessToast">
            <i class="pi pi-times"></i>
        </button>
    </div>

    <!-- Error Toast -->
    <div v-if="showErrorToast" class="toast-notification error-toast">
        <div class="toast-icon">
            <i class="pi pi-exclamation-circle"></i>
        </div>
        <div class="toast-content">
            <div class="toast-title">Error!</div>
            <div class="toast-message">{{ errorMessage }}</div>
        </div>
        <button class="toast-close" @click="closeErrorToast">
            <i class="pi pi-times"></i>
        </button>
    </div>

    <!-- Warning Toast -->
    <div v-if="showWarningToast" class="toast-notification warning-toast">
        <div class="toast-icon">
            <i class="pi pi-exclamation-triangle"></i>
        </div>
        <div class="toast-content">
            <div class="toast-title">Warning!</div>
            <div class="toast-message">{{ warningMessage }}</div>
        </div>
        <button class="toast-close" @click="closeWarningToast">
            <i class="pi pi-times"></i>
        </button>
    </div>
</template>

<script>
import { useExerciseStore } from "@/stores/exercise.js";
import Datepicker from "@vuepic/vue-datepicker";
import "@vuepic/vue-datepicker/dist/main.css";

export default {
    name: "ExercisePublishView",
    components: { Datepicker },
    data() {
        return {
            exercise: {
                title: "",
                draft: undefined,
                startTime: "",
                endTime: "",
            },
            publishing: false,

            // Toast notification states
            showSuccessToast: false,
            showErrorToast: false,
            showWarningToast: false,
            successMessage: '',
            errorMessage: '',
            warningMessage: '',
        };
    },
    created() {
        this.fetchExercise();
    },
    methods: {
        async fetchExercise() {
            try {
                const exerciseId = this.$route.params.id;
                this.exercise = await useExerciseStore().fetchExercise(exerciseId);

                if (!this.exercise) {
                    this.showErrorNotification('Exercise not found or failed to load.');
                    return;
                }

                if (!this.exercise.draft) {
                    this.showWarningNotification('This exercise has already been published.');
                }

                if (this.exercise.questions.length === 0) {
                    this.showWarningNotification('This exercise has no questions. Add questions before publishing.');
                }
            } catch (error) {
                console.error('Error fetching exercise:', error);
                this.showErrorNotification('Failed to load exercise. Please try again.');
            }
        },
        async publishExercise() {
            this.publishing = true;
            try {
                const exerciseId = this.$route.params.id;
                await useExerciseStore().publishExercise(
                    exerciseId,
                    this.exercise.startTime,
                    this.exercise.endTime
                );

                // Show success notification
                this.showSuccessNotification(`Exercise "${this.exercise.title}" published successfully!`);

                // Delay navigation to show the toast
                setTimeout(() => {
                    this.exit();
                }, 1500);

            } catch (error) {
                console.error('Error publishing exercise:', error);
                this.showErrorNotification('Failed to publish exercise. Please try again.');
            } finally {
                this.publishing = false;
            }
        },
        exit() {
            window.location.href = `${import.meta.env.VITE_FRONTEND_BASE_URL}/teacher/exercises`;
        },
        printTimes() {
            console.log("Start Time:", this.exercise.startTime);
            console.log("End Time:", this.exercise.endTime);
        },

        // Toast notification functions
        showSuccessNotification(message) {
            this.successMessage = message;
            this.showSuccessToast = true;
            setTimeout(() => {
                this.showSuccessToast = false;
                this.successMessage = '';
            }, 3000);
        },

        showErrorNotification(message) {
            this.errorMessage = message;
            this.showErrorToast = true;
            setTimeout(() => {
                this.showErrorToast = false;
                this.errorMessage = '';
            }, 4000);
        },

        showWarningNotification(message) {
            this.warningMessage = message;
            this.showWarningToast = true;
            setTimeout(() => {
                this.showWarningToast = false;
                this.warningMessage = '';
            }, 4000);
        },

        // Close toast functions
        closeSuccessToast() {
            this.showSuccessToast = false;
            this.successMessage = '';
        },

        closeErrorToast() {
            this.showErrorToast = false;
            this.errorMessage = '';
        },

        closeWarningToast() {
            this.showWarningToast = false;
            this.warningMessage = '';
        },
    },
};
</script>

<style scoped>
.exercise-publish-container {
    max-width: 800px;
    margin: 0 auto;
    padding: 20px 20px 10vh;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
}

.header h1 {
    margin: 0;
}

.exit-button {
    padding: 8px 16px;
    background-color: #f5f5f5;
    border: 1px solid #ccc;
    border-radius: 4px;
    cursor: pointer;
}

.exit-button:hover {
    background-color: #e5e5e5;
}

.exercise-details {
    margin-top: 20px;
    margin-bottom: 20px;
}

label {
    font-weight: 500;
    margin-bottom: 8px;
    display: block;
    margin-top: 10px;
}

.nav-button {
    padding: 8px 16px;
    background-color: #4a90e2;
    color: white;
    border: none;
    border-radius: 4px;
    cursor: pointer;
}

.nav-button:hover:not(:disabled) {
    background-color: #3a7bc8;
}

.nav-button:disabled {
    background-color: #a0a0a0;
    cursor: not-allowed;
}

/* Toast Notifications */
.toast-notification {
    position: fixed;
    top: 20px;
    right: 20px;
    background-color: white;
    border-radius: 12px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
    border: 1px solid #e1e5e9;
    z-index: 1001;
    animation: slideInRight 0.3s ease-out;
    max-width: 400px;
    min-width: 320px;
    display: flex;
    align-items: flex-start;
    padding: 16px;
    gap: 12px;
}

.success-toast {
    border-left: 4px solid #10b981;
    animation: slideInRight 0.3s ease-out, fadeOutRight 0.3s ease-out 2.7s;
}

.error-toast {
    border-left: 4px solid #ef4444;
}

.warning-toast {
    border-left: 4px solid #f59e0b;
}

.toast-icon {
    flex-shrink: 0;
    width: 24px;
    height: 24px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    margin-top: 2px;
}

.success-toast .toast-icon {
    background-color: #dcfce7;
    color: #16a34a;
}

.error-toast .toast-icon {
    background-color: #fef2f2;
    color: #dc2626;
}

.warning-toast .toast-icon {
    background-color: #fef3c7;
    color: #d97706;
}

.toast-content {
    flex: 1;
    min-width: 0;
}

.toast-title {
    font-weight: 600;
    font-size: 14px;
    color: #111827;
    margin-bottom: 4px;
    line-height: 1.2;
}

.toast-message {
    font-size: 13px;
    color: #6b7280;
    line-height: 1.4;
    word-wrap: break-word;
}

.toast-close {
    flex-shrink: 0;
    background: none;
    border: none;
    color: #9ca3af;
    cursor: pointer;
    padding: 4px;
    border-radius: 4px;
    font-size: 12px;
    line-height: 1;
    transition: all 0.2s ease;
    margin-top: -2px;
}

.toast-close:hover {
    background-color: #f3f4f6;
    color: #6b7280;
}

@keyframes slideInRight {
    from {
        opacity: 0;
        transform: translateX(100%);
    }
    to {
        opacity: 1;
        transform: translateX(0);
    }
}

@keyframes fadeOutRight {
    from {
        opacity: 1;
        transform: translateX(0);
    }
    to {
        opacity: 0;
        transform: translateX(100%);
    }
}

/* Mobile responsiveness for toasts */
@media (max-width: 768px) {
    .toast-notification {
        top: 20px;
        left: 50%;
        right: auto;
        transform: translateX(-50%);
        max-width: 90%;
        min-width: 280px;
        width: auto;
        padding: 14px 16px;
        gap: 12px;
    }

    .toast-icon {
        width: 24px;
        height: 24px;
        font-size: 14px;
        margin-top: 1px;
    }

    .toast-title {
        font-size: 15px;
        margin-bottom: 4px;
    }

    .toast-message {
        font-size: 14px;
        line-height: 1.4;
    }

    .toast-close {
        padding: 6px;
        font-size: 12px;
        margin-top: -1px;
        min-width: 28px;
        min-height: 28px;
        display: flex;
        align-items: center;
        justify-content: center;
    }
}

@media (max-width: 480px) {
    .toast-notification {
        top: 15px;
        max-width: 95%;
        min-width: 260px;
        padding: 12px 14px;
    }

    .toast-icon {
        width: 22px;
        height: 22px;
        font-size: 13px;
    }

    .toast-title {
        font-size: 14px;
    }

    .toast-message {
        font-size: 13px;
    }

    .toast-close {
        min-width: 26px;
        min-height: 26px;
        padding: 5px;
        font-size: 11px;
    }
}
</style>
