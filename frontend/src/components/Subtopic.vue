<template>
    <div class="subtopic-wrapper">
        <div class="subtopic-card" @click="handleCardClick" @touchend="handleTouchEnd">
            <!-- Draft status badge -->
            <div v-if="type === 'exercise' && draft" class="draft-badge">
                <i class="pi pi-pencil"></i> Draft
            </div>

            <!-- Expired badge -->
            <div v-if="type === 'exercise' && isExpired" class="expired-badge">
                <i class="pi pi-clock"></i> Expired
            </div>

            <!-- Not Started badge -->
            <div v-if="type === 'exercise' && isNotStarted && !draft && !isExpired" class="not-started-badge">
                <i class="pi pi-clock"></i> Not Started
            </div>

            <h3 class="subtopic-title">{{ title }}</h3>

            <!-- Description section -->
            <div class="subtopic-description">
                {{ description }}
            </div>

            <!-- Type and content preview -->
            <div class="content-section">
                <div class="subtopic-type">
                    <i :class="typeIcon"></i>
                    <span>{{ typeLabel }}</span>
                </div>

                <!-- Material content preview -->
                <div v-if="type === 'material'" class="content-preview">
                    {{ truncatedContent }}
                </div>
            </div>

            <!-- Progress bar -->
            <div class="subtopic-progress" v-if="type === 'exercise'">
                <div class="progress-bar">
                    <div
                        class="progress-fill"
                        :style="{ width: `${progress}%` }"
                    ></div>
                </div>
                <span class="progress-text">
                    {{ progressStatus }}
                </span>
            </div>

            <!-- Time information -->
            <div v-if="type === 'exercise' && (startTime || endTime)" class="time-info">
                <div v-if="startTime" class="time-item">
                    <i class="pi pi-calendar"></i>
                    <span>Start Time: {{ formatDate(startTime) }}</span>
                </div>
                <div v-if="endTime" class="time-item">
                    <i class="pi pi-calendar"></i>
                    <span>End Time: {{ formatDate(endTime) }}</span>
                </div>
            </div>

            <!-- Action buttons -->
            <div class="action-button-container">
                <button
                    class="action-button"
                    :class="{ 
                        'disabled-button': draft || isNotStarted,
                        'not-started-button': isNotStarted
                    }"
                    @click="handleClick"
                    :disabled="draft || isNotStarted"
                >
                    {{ buttonText }}
                </button>
            </div>
        </div>
    </div>
</template>

<script>
export default {
    name: "Subtopic",
    props: {
        id: {
            type: String,
            required: true,
        },
        title: {
            type: String,
            required: true,
        },
        type: {
            type: String,
            validator: (value) => ["material", "exercise"].includes(value),
            required: true,
        },
        description: {
            type: String,
            default: "",
        },
        progress: {
            type: Number,
            default: 0,
            validator: (value) => value >= 0 && value <= 100,
        },
        draft: {
            type: Boolean,
            default: false,
        },
        content: {
            type: String,
            default: "",
        },
        contentType: {
            type: String,
            default: "",
        },
        startTime: {
            type: String,
            default: "",
        },
        endTime: {
            type: String,
            default: "",
        },
    },
    computed: {
        // Display type label
        typeLabel() {
            if (this.type === "material") {
                switch (this.contentType) {
                    case "url":
                        return "External Link";
                    case "pdf":
                        return "PDF Document";
                    case "md":
                        return "Markdown File";
                    case "image":
                        return "Image File";
                    default:
                        return "Learning Material";
                }
            } else {
                return "Practice Exercise";
            }
        },
        // Type-specific icon
        typeIcon() {
            if (this.type === "material") {
                switch (this.contentType) {
                    case "url":
                        return "pi pi-link";
                    case "pdf":
                        return "pi pi-file-pdf";
                    case "md":
                        return "pi pi-file";
                    case "image":
                        return "pi pi-image";
                    default:
                        return "pi pi-book";
                }
            } else {
                return "pi pi-question-circle";
            }
        },
        // Progress status text
        progressStatus() {
            if (this.type !== "exercise") return "";
            return this.progress === 100
                ? "Completed"
                : `${this.progress}% Progress`;
        },
        // Dynamic button text
        buttonText() {
            if (this.draft) return "Draft (Unavailable)";
            return this.type === "material"
                ? "View Content"
                : this.progress === 100
                ? "Review Feedback"
                : "Start Practice";
        },
        // Truncated content preview
        truncatedContent() {
            if (this.type !== "material") return "";
            return this.content.length > 100
                ? this.content.substring(0, 97) + "..."
                : this.content;
        },
        // Check if exercise is expired
        isExpired() {
            if (this.type !== 'exercise' || !this.endTime) return false;
            const now = new Date();
            const endDate = new Date(this.endTime);
            return now > endDate;
        },
        // Check if exercise has not started yet
        isNotStarted() {
            if (this.type !== 'exercise' || !this.startTime) return false;
            const now = new Date();
            const startDate = new Date(this.startTime);
            return now < startDate;
        },
    },
    methods: {
        handleClick() {
            if (!this.draft) {
                this.$router.push({
                    name: "MaterialDetailView",
                    params: {
                        materialId: this.id,
                        contentType: this.contentType,
                        content: this.content,
                    },
                });
            }
        },
        handleCardClick(event) {
            // Emit the click event to parent component
            this.$emit('click', {
                id: this.id,
                type: this.type,
                title: this.title,
                description: this.description,
                content: this.content,
                contentType: this.contentType,
                progress: this.progress,
                draft: this.draft,
                startTime: this.startTime,
                endTime: this.endTime
            });
        },
        handleTouchEnd(event) {
            // Remove focus from the element after touch to prevent sticky states
            if (event.target) {
                event.target.blur();
            }
            // Also blur the current active element
            if (document.activeElement) {
                document.activeElement.blur();
            }
        },
        formatDate(dateString) {
            if (!dateString) return '';
            const date = new Date(dateString);
            return date.toLocaleString('en-US', {
                year: 'numeric',
                month: '2-digit',
                day: '2-digit',
                hour: '2-digit',
                minute: '2-digit',
                hour12: false,
            });
        },
    },
};
</script>

<style scoped>
/* Draft badge styling */
.draft-badge {
    position: absolute;
    top: 10px;
    right: 10px;
    background: #ffd700;
    color: #856404;
    padding: 6px 12px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    display: flex;
    align-items: center;
    gap: 6px;
}

.expired-badge {
    position: absolute;
    top: 10px;
    right: 10px;
    background: #dc3545;
    color: white;
    padding: 6px 12px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    display: flex;
    align-items: center;
    gap: 6px;
}

.expired-badge i {
    font-size: 14px;
}

.not-started-badge {
    position: absolute;
    top: 10px;
    right: 10px;
    background: #6c757d;
    color: white;
    padding: 6px 12px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    display: flex;
    align-items: center;
    gap: 6px;
}

.not-started-badge i {
    font-size: 14px;
}

.subtopic-description {
    color: #6c757d;
    font-size: 14px;
    margin-bottom: 16px;
    line-height: 1.5;
}

.content-preview {
    background: #f8f9fa;
    padding: 12px;
    border-radius: 8px;
    margin-top: 12px;
    font-size: 13px;
    color: #495057;
    line-height: 1.4;
}

.disabled-button {
    background-color: #e9ecef !important;
    color: #6c757d !important;
    cursor: not-allowed !important;
}

/* Existing styles remain unchanged */
.subtopic-wrapper {
    box-sizing: border-box;
    padding: 10px;
    margin-bottom: 30px;
}

.subtopic-card {
    padding: 28px;
    border-radius: 12px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    transition: transform 0.2s, box-shadow 0.2s;
    background-color: white;
    height: 100%;
    display: flex;
    flex-direction: column;
    position: relative;
    overflow: visible;
    cursor: pointer;
    /* Remove default mobile tap highlighting */
    -webkit-tap-highlight-color: transparent;
    /* Prevent focus outline on mobile */
    outline: none;
    /* Ensure no focus styles persist */
    -webkit-touch-callout: none;
    -webkit-user-select: none;
    -khtml-user-select: none;
    -moz-user-select: none;
    -ms-user-select: none;
    user-select: none;
}

.action-button {
    padding: 8px 16px;
    background-color: #0066cc;
    color: white;
    border: none;
    border-radius: 4px;
    cursor: pointer;
    font-weight: 500;
    transition: all 0.3s ease;
    /* Remove default mobile tap highlighting */
    -webkit-tap-highlight-color: transparent;
    outline: none;
}

/* Action button hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .action-button:hover:not(.disabled-button) {
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(0, 102, 204, 0.2);
    }
}

/* Ensure action buttons don't retain focus on touch devices */
@media (hover: none) and (pointer: coarse) {
    .action-button:focus {
        outline: none;
        background-color: #0066cc;
        transform: none;
        box-shadow: none;
    }

    .action-button:active {
        background-color: #0055aa;
        transform: translateY(1px);
    }
}

/* Hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .subtopic-card:hover {
        transform: translateY(-8px);
        box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
    }
}

/* Active state for immediate feedback on all devices */
.subtopic-card:active {
    transform: translateY(-2px);
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
    transition: transform 0.1s, box-shadow 0.1s;
}

/* Ensure touch devices get proper feedback without sticky hover */
@media (hover: none) and (pointer: coarse) {
    .subtopic-card {
        /* Slightly enhanced default shadow for touch devices */
        box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
    }

    .subtopic-card:active {
        transform: translateY(-4px);
        box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
    }

    /* Prevent focus styles from persisting on mobile */
    .subtopic-card:focus {
        outline: none;
        box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
        transform: none;
    }

    /* Reset any focus-visible styles on touch devices */
    .subtopic-card:focus-visible {
        outline: none;
        box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
        transform: none;
    }
}

.subtopic-title {
    font-size: 20px;
    margin-bottom: 24px;
    font-weight: 600;
    color: #2c3e50;
    line-height: 1.3;
    word-break: break-word;
}

.content-section {
    margin-bottom: 24px;
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: flex-start;
}

.subtopic-progress {
    margin-top: auto;
    padding-top: 24px;
    border-top: 1px solid #f0f0f0;
}

.progress-bar {
    height: 8px;
    background-color: #e9ecef;
    border-radius: 4px;
    overflow: hidden;
    margin-bottom: 12px;
}

.progress-fill {
    height: 100%;
    background-color: #0066cc;
    border-radius: 4px;
    transition: width 0.5s ease;
}

.progress-text {
    font-size: 14px;
    color: #6c757d;
    font-weight: 500;
}

.action-button-container {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
}

.time-info {
    margin-top: 12px;
    padding: 8px;
    background: #f8f9fa;
    border-radius: 8px;
}

.time-item {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #6c757d;
    font-size: 13px;
    margin-bottom: 4px;
}

.time-item:last-child {
    margin-bottom: 0;
}

.time-item i {
    color: #0066cc;
}

.not-started-button {
    background-color: #e9ecef !important;
    color: #6c757d !important;
    cursor: not-allowed !important;
}
</style>
