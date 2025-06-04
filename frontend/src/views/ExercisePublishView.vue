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
        };
    },
    created() {
        this.fetchExercise();
    },
    methods: {
        async fetchExercise() {
            const exerciseId = this.$route.params.id;
            this.exercise = await useExerciseStore().fetchExercise(exerciseId);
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
                this.exit();
            } catch (error) {
                console.error('Error publishing exercise:', error);
                alert('Failed to publish exercise. Please try again.');
            } finally {
                this.publishing = false;
            }
        },
        exit() {
            window.location.href = "http://localhost:3000/teacher/exercises";
        },
        printTimes() {
            console.log("Start Time:", this.exercise.startTime);
            console.log("End Time:", this.exercise.endTime);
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
</style>
