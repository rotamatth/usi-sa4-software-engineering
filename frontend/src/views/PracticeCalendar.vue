<template>
    <div class="practice-calendar">
        <div class="header-section">
            <h1 class="page-title"><i class="pi pi-calendar"></i> Practice Calendar</h1>
        </div>
        <div class="calendar-layout">
            <div class="calendar-container">
                <h2 class="calendar-header">Deadlines</h2>
                <Calendar
                    :attributes="[...calendarAttributes, ...attrs]"
                    :masks="masks"
                    is-expanded
                    trim-weeks
                    :first-day-of-week="1"
                    :theme="theme"
                    locale="en-US"
                    @update:from-page="updateCurrentMonth"
                />
            </div>
            <div class="exercise-list-container">
                <div class="month-navigation">
                    <button @click="previousMonth" class="nav-button">
                        &lt;
                    </button>
                    <h2 @click="showMonthPicker = true" class="month-title">
                        {{ currentMonth }}
                    </h2>
                    <button @click="nextMonth" class="nav-button">&gt;</button>
                </div>
                <div
                    v-if="showMonthPicker"
                    class="month-picker-overlay"
                    @click="showMonthPicker = false"
                >
                    <div class="month-picker" @click.stop>
                        <div class="month-picker-header">
                            <button @click="decrementYear" class="year-nav">
                                &lt;
                            </button>
                            <span>{{ currentYear }}</span>
                            <button @click="incrementYear" class="year-nav">
                                &gt;
                            </button>
                        </div>
                        <div class="month-grid">
                            <button
                                v-for="month in months"
                                :key="month.value"
                                @click="selectMonth(month.value)"
                                class="month-button"
                                :class="{
                                    selected: isCurrentMonth(month.value),
                                }"
                            >
                                {{ month.label }}
                            </button>
                        </div>
                    </div>
                </div>
                <div class="exercise-list">
                    <div
                        v-for="exercise in currentMonthExercises"
                        :key="exercise.id"
                        class="exercise-item"
                        :class="{
                            expired: isExerciseExpired(exercise.endTime),
                        }"
                    >
                        <div
                            class="exercise-color"
                            :style="{
                                backgroundColor: isExerciseExpired(
                                    exercise.endTime
                                )
                                    ? '#999'
                                    : getColorForExercise(exercise.id),
                            }"
                        ></div>
                        <div class="exercise-info">
                            <h3
                                @click="handleExerciseClick(exercise)"
                                :class="{
                                    'expired-text': isExerciseExpired(
                                        exercise.endTime
                                    ),
                                    'upcoming-text': isExerciseUpcoming(
                                        exercise.startTime
                                    ),
                                }"
                            >
                                {{ exercise.title }}
                                <span
                                    v-if="isExerciseExpired(exercise.endTime)"
                                    class="expired-label"
                                    >(Expired)</span
                                >
                                <span
                                    v-if="
                                        isExerciseUpcoming(exercise.startTime)
                                    "
                                    class="upcoming-label"
                                    >(Upcoming)</span
                                >
                            </h3>
                            <p>
                                <template v-if="exercise.startTime">{{
                                    formatDate(exercise.startTime)
                                }}</template>
                                <template
                                    v-if="
                                        exercise.startTime && !exercise.endTime
                                    "
                                >
                                    -</template
                                >
                                <template
                                    v-if="
                                        !exercise.startTime && exercise.endTime
                                    "
                                    >-
                                </template>
                                <template
                                    v-if="
                                        exercise.startTime && exercise.endTime
                                    "
                                >
                                    -
                                </template>
                                <template v-if="exercise.endTime">{{
                                    formatDate(exercise.endTime)
                                }}</template>
                            </p>
                        </div>
                    </div>
                    <div
                        v-if="currentMonthExercises.length === 0"
                        class="no-exercises"
                    >
                        No exercises scheduled for this month
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted, computed } from "vue";
import { Calendar } from "v-calendar";
import "v-calendar/style.css";
import axios from "axios";
import { useRouter } from "vue-router";

const router = useRouter();

const masks = {
    weekdays: "WWW",
    title: "MMMM YYYY",
};

// Define calendar theme
const theme = {
    dayContent: {
        height: "100%",
    },
    dayCell: {
        height: "100%",
    },
};

// Define available colors array
const colors = ["blue", "green", "red", "purple", "orange", "teal", "pink"];

// Generate color based on exercise ID
const getColorForExercise = (id) => {
    const hash = id.split("").reduce((acc, char) => {
        return char.charCodeAt(0) + ((acc << 5) - acc);
    }, 0);
    return colors[Math.abs(hash) % colors.length];
};

const calendarAttributes = ref([]);
const currentMonth = ref("");
const exercises = ref([]);

// Add new reactive variables
const currentDate = ref(new Date());
const showMonthPicker = ref(false);
const currentYear = ref(new Date().getFullYear());

const months = [
    { label: "January", value: 0 },
    { label: "February", value: 1 },
    { label: "March", value: 2 },
    { label: "April", value: 3 },
    { label: "May", value: 4 },
    { label: "June", value: 5 },
    { label: "July", value: 6 },
    { label: "August", value: 7 },
    { label: "September", value: 8 },
    { label: "October", value: 9 },
    { label: "November", value: 10 },
    { label: "December", value: 11 },
];

// Calculate exercises for current month
const currentMonthExercises = computed(() => {
    const startOfMonth = new Date(
        currentDate.value.getFullYear(),
        currentDate.value.getMonth(),
        1
    );
    const endOfMonth = new Date(
        currentDate.value.getFullYear(),
        currentDate.value.getMonth() + 1,
        0
    );

    return exercises.value
        .filter((exercise) => {
            const exerciseStart = new Date(exercise.startTime);
            const exerciseEnd = new Date(exercise.endTime);
            return (
                (exerciseStart >= startOfMonth &&
                    exerciseStart <= endOfMonth) ||
                (exerciseEnd >= startOfMonth && exerciseEnd <= endOfMonth) ||
                (exerciseStart <= startOfMonth && exerciseEnd >= endOfMonth)
            );
        })
        .sort((a, b) => {
            // Expired exercises: sort by endTime descending
            const aExpired = isExerciseExpired(a.endTime);
            const bExpired = isExerciseExpired(b.endTime);
            if (aExpired && bExpired) {
                return new Date(b.endTime) - new Date(a.endTime);
            }
            if (aExpired) return 1;
            if (bExpired) return -1;

            // Available exercises: sort by endTime ascending
            const aAvailable = !isExerciseUpcoming(a.startTime);
            const bAvailable = !isExerciseUpcoming(b.startTime);
            if (aAvailable && bAvailable) {
                return new Date(a.endTime) - new Date(b.endTime);
            }
            if (aAvailable) return -1;
            if (bAvailable) return 1;

            // Upcoming exercises: sort by startTime ascending
            return new Date(a.startTime) - new Date(b.startTime);
        });
});

// Add exercise click handler
const handleExerciseClick = (exercise) => {
    if (!isExerciseUpcoming(exercise.startTime)) {
        router.push(`/exercise/${exercise.id}`);
    }
};

// Check if exercise is expired
const isExerciseExpired = (endTime) => {
    if (!endTime) return false;
    return new Date(endTime) < new Date();
};

// Check if exercise is upcoming
const isExerciseUpcoming = (startTime) => {
    if (!startTime) return false;
    return new Date(startTime) > new Date();
};

// Month navigation functions
const previousMonth = () => {
    currentDate.value = new Date(
        currentDate.value.getFullYear(),
        currentDate.value.getMonth() - 1,
        1
    );
    updateCurrentMonth({
        month: currentDate.value.getMonth(),
        year: currentDate.value.getFullYear(),
    });
};

const nextMonth = () => {
    currentDate.value = new Date(
        currentDate.value.getFullYear(),
        currentDate.value.getMonth() + 1,
        1
    );
    updateCurrentMonth({
        month: currentDate.value.getMonth(),
        year: currentDate.value.getFullYear(),
    });
};

// Date formatting function
const formatDate = (dateString) => {
    const date = new Date(dateString);
    return (
        date.toLocaleDateString("en-US", {
            month: "short",
            day: "numeric",
            year: "numeric",
        }) +
        " " +
        date.toLocaleTimeString("it", { hour: "2-digit", minute: "2-digit" })
    );
};

// Update current month when calendar page changes
const updateCurrentMonth = (page) => {
    const date = new Date(page.year, page.month, 1);
    currentMonth.value = date.toLocaleDateString("en-US", {
        month: "long",
        year: "numeric",
    });
    currentDate.value = date;
};

// Fetch practice data from backend
const fetchPracticeData = async () => {
    try {
        const response = await axios.get("/api/exercises");
        // Sort exercises by endTime
        exercises.value = response.data
            .slice()
            .sort((a, b) => new Date(b.endTime) - new Date(a.endTime));

        // Convert exercise data to calendar attributes
        calendarAttributes.value = exercises.value.map((exercise) => ({
            key: exercise.id,
            highlight: {
                color:
                    new Date(exercise.endTime) < new Date()
                        ? "gray"
                        : getColorForExercise(exercise.id),
                fillMode: "light",
                contentStyle: {
                    height: "4px",
                    marginTop: "2px",
                    marginBottom: "2px",
                    opacity:
                        new Date(exercise.endTime) < new Date() ? "0.5" : "1",
                },
            },
            dates: new Date(exercise.endTime),
            popover: {
                label: exercise.endTime
                    ? `${exercise.title} (${new Date(
                          exercise.endTime
                      ).toLocaleTimeString("it", {
                          hour: "2-digit",
                          minute: "2-digit",
                      })})`
                    : exercise.title || "Exercise",
            },
        }));

        // Set initial month
        const now = new Date();
        currentMonth.value = now.toLocaleDateString("en-US", {
            month: "long",
            year: "numeric",
        });
        currentDate.value = now;
    } catch (error) {
        console.error("Failed to fetch exercise data:", error);
    }
};

const decrementYear = () => {
    currentYear.value--;
};

const incrementYear = () => {
    currentYear.value++;
};

const selectMonth = (month) => {
    currentDate.value = new Date(currentYear.value, month, 1);
    updateCurrentMonth({ month, year: currentYear.value });
    showMonthPicker.value = false;
};

const isCurrentMonth = (month) => {
    return (
        currentDate.value.getMonth() === month &&
        currentDate.value.getFullYear() === currentYear.value
    );
};

// today's underline
const attrs = ref([
  {
    key: 'today',
    bar: true,
    dates: new Date(),
  },
]);

onMounted(() => {
    fetchPracticeData();
    currentYear.value = currentDate.value.getFullYear();
});
</script>

<style scoped>
@import url('https://unpkg.com/primeicons/primeicons.css');

.practice-calendar {
  flex: 1;
  min-height: 100vh;
  background-color: #f8f9fa;
  background-image: linear-gradient(to bottom right, #f8f9fa, #e9ecef);
  font-family: "Helvetica Neue", Arial, sans-serif;
  padding: 48px 24px;
}

.header-section {
  text-align: center;
  position: relative;
}

.page-title {
  font-size: 36px;
  margin-bottom: 15px;
  color: #2c3e50;
  font-weight: 700;
  letter-spacing: 0.5px;
  position: relative;
  display: inline-block;
  padding-bottom: 15px;
}

.page-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 80px;
  height: 4px;
  background: linear-gradient(90deg, #0066cc, #0099ff);
  border-radius: 4px;
}

.page-title i {
  font-size: 32px;
  color: #0066cc;
  margin-right: 12px;
  vertical-align: middle;
}

.calendar-layout {
    display: flex;
    width: 100%;
    max-width: 1400px;
    margin: 0 auto;
    position: relative;
    gap: 20px;
}

.calendar-container {
    flex: 2;
    background: white;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    position: sticky;
    top: 20px;
    height: fit-content;
    align-self: flex-start;
}

.exercise-list-container {
    flex: 1;
    background: white;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    min-width: 300px;
}

.month-navigation {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 20px;
}

.nav-button {
    background: #f0f0f0;
    border: none;
    border-radius: 4px;
    padding: 8px 12px;
    cursor: pointer;
    font-size: 16px;
    transition: background-color 0.2s;
}

.nav-button:hover {
    background: #e0e0e0;
}

.exercise-item {
    display: flex;
    align-items: center;
    padding: 12px;
    border-bottom: 1px solid #eee;
    gap: 12px;
    transition: background-color 0.2s;
}

.exercise-item.expired {
    opacity: 0.6;
}

.exercise-color {
    width: 12px;
    height: 12px;
    border-radius: 50%;
}

.exercise-info h3 {
    margin: 0;
    font-size: 16px;
    color: #333;
    transition: color 0.2s;
    cursor: pointer;
}

.exercise-info h3:hover {
    color: #2196f3;
    text-decoration: underline;
}

.exercise-info h3.expired-text {
    color: #666;
}

.exercise-info h3.upcoming-text {
    color: #666;
    cursor: default;
}

.exercise-info h3.upcoming-text:hover {
    color: #666;
    text-decoration: none;
}

.expired-label {
    color: #ff4444;
    font-size: 14px;
    margin-left: 8px;
}

.upcoming-label {
    color: #2196f3;
    font-size: 14px;
    margin-left: 8px;
}

.exercise-info p {
    margin: 4px 0 0;
    font-size: 14px;
    color: #666;
}

.no-exercises {
    text-align: center;
    color: #666;
    padding: 20px;
}

:deep(.vc-container) {
    width: 100%;
    margin: 0 auto;
}

:deep(.vc-day-content) {
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
}

:deep(.vc-highlight) {
    width: 100%;
    margin: 2px 0;
}

.month-title {
    cursor: pointer;
    padding: 8px 12px;
    border-radius: 4px;
    transition: background-color 0.2s;
}

.month-title:hover {
    background-color: #f0f0f0;
}

.month-picker-overlay {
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

.month-picker {
    background: white;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
    width: 300px;
}

.month-picker-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
}

.year-nav {
    background: none;
    border: none;
    font-size: 18px;
    cursor: pointer;
    padding: 4px 8px;
    border-radius: 4px;
}

.year-nav:hover {
    background-color: #f0f0f0;
}

.month-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 8px;
}

.month-button {
    padding: 8px;
    border: 1px solid #eee;
    background: none;
    cursor: pointer;
    border-radius: 4px;
    transition: all 0.2s;
}

.month-button:hover {
    background-color: #f0f0f0;
}

.month-button.selected {
    background-color: #2196f3;
    color: white;
    border-color: #2196f3;
}

.calendar-header {
    margin-bottom: 18px;
    font-size: 1.5rem;
    font-weight: 600;
    color: #333;
    text-align: center;
    width: 100%;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 28px;
  }
  .practice-calendar {
    padding: 24px 8px;
  }
}

@media (max-width: 480px) {
  .page-title {
    font-size: 24px;
  }
}

@media (max-width: 900px) {
  .calendar-layout {
    flex-direction: column;
    gap: 0;
  }
  .calendar-container,
  .exercise-list-container {
    width: 100%;
    min-width: 0;
    margin: 0;
    box-sizing: border-box;
  }
  .calendar-container {
    margin-bottom: 20px;
    position: static !important;
    top: auto !important;
  }
}
</style>
