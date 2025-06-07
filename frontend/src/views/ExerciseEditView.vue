<template>
    <div class="exercise-edit-container" v-if="exercise && exercise.draft">
        <div class="header">
            <h1>Edit Exercise</h1>
            <button type="button" class="exit-button" @click="exit">
                Exit
            </button>
        </div>

        <div class="exercise-details">
            <h2>Title</h2>
            <div class="input-group">
                <input
                    type="text"
                    v-model="newTitle"
                    placeholder="Enter exercise title"
                />
                <button
                    type="button"
                    class="revert-button"
                    @click="revertTitle"
                >
                    ↩
                </button>
            </div>
            <button type="button" class="nav-button" @click="saveTitle">
                Save Title
            </button>

            <h2>Description</h2>
            <div class="input-group">
                <textarea
                    v-model="newDescription"
                    placeholder="Enter exercise description"
                ></textarea>
                <button
                    type="button"
                    class="revert-button"
                    @click="revertDescription"
                >
                    ↩
                </button>
            </div>
            <button type="button" class="nav-button" @click="saveDescription">
                Save Description
            </button>
        </div>

        <h2>Questions (drag to reorder)</h2>
        <div
            v-if="exercise.questions.length > 0"
            v-for="(question, index) in exercise.questions"
            :key="index"
            class="question-item"
            draggable="true"
            @dragstart="onDragStart($event, index)"
            @dragover="onDragOver($event)"
            @drop="onDrop($event, index)"
        >
            <div class="question-header">
                <div class="question-title-section">
                    <h3>Question {{ index + 1 }}</h3>
                    <span
                        class="question-type-badge"
                        :class="
                            'type-' +
                            question.questionType
                                .toLowerCase()
                                .replace('_', '-')
                        "
                    >
                        {{ getQuestionTypeLabel(question.questionType) }}
                    </span>
                </div>
                <div class="question-actions">
                    <button
                        type="button"
                        class="edit-context-button"
                        @click="openEditContextModal(index)"
                    >
                        Edit Context
                    </button>
                    <VariantButton
                        :question-index="index"
                        :variants="question.variants"
                        :active-variant-index="activeVariantIndices[index] || 0"
                        :question-type="question.questionType"
                        @add-variant="openAddVariantModal"
                        @delete-variant="confirmDeleteVariant"
                        @select-variant="selectVariant"
                    />
                    <button
                        type="button"
                        class="ai-variant-button"
                        :disabled="aiVariantLoading[index]"
                        @click="generateAIVariant(index)"
                    >
                        {{
                            aiVariantLoading[index]
                                ? "Generating..."
                                : "Generate AI Variant"
                        }}
                    </button>
                    <button
                        type="button"
                        class="remove-option-button"
                        @click="removeQuestion(index)"
                    >
                        Remove
                    </button>
                </div>
            </div>
            <div v-if="question.commonText" class="question-common-text">
                <strong>Context:</strong>
                <VMarkdownView
                    :content="question.commonText"
                    class="markdown-view"
                    :mode="light"
                ></VMarkdownView>
            </div>
            <div class="question-body">
                <component
                    :is="getQuestionComponent(question.questionType)"
                    :question="getSelectedVariantQuestion(question, index)"
                >
                </component>
            </div>
        </div>
        <p v-else style="color: lightgrey">
            No questions yet, add some question first.
        </p>

        <h2>Add New Question</h2>
        <div class="new-question-form">
            <label for="questionType">Question Type:</label>
            <div
                class="custom-dropdown"
                :class="{ 'is-open': questionTypeDropdownOpen }"
            >
                <div
                    class="dropdown-trigger"
                    @click="toggleQuestionTypeDropdown"
                    :class="{ 'has-value': newQuestion.questionType }"
                >
                    <span class="dropdown-text">
                        {{ getQuestionTypeLabel(newQuestion.questionType) }}
                    </span>
                    <span
                        class="dropdown-arrow"
                        :class="{ rotated: questionTypeDropdownOpen }"
                        >▼</span
                    >
                </div>
                <div v-if="questionTypeDropdownOpen" class="dropdown-menu">
                    <div
                        class="dropdown-item"
                        @click="selectQuestionType('MULTIPLE_CHOICE')"
                        :class="{
                            selected:
                                newQuestion.questionType === 'MULTIPLE_CHOICE',
                        }"
                    >
                        Multiple Choice
                    </div>
                    <div
                        class="dropdown-item"
                        @click="selectQuestionType('TRUE_FALSE')"
                        :class="{
                            selected: newQuestion.questionType === 'TRUE_FALSE',
                        }"
                    >
                        True/False
                    </div>
                    <div
                        class="dropdown-item"
                        @click="selectQuestionType('SHORT_ANSWER')"
                        :class="{
                            selected:
                                newQuestion.questionType === 'SHORT_ANSWER',
                        }"
                    >
                        Short Answer
                    </div>
                </div>
            </div>

            <label for="questionText">Question:</label>
            <input
                type="text"
                v-model="newQuestion.text"
                id="questionText"
                placeholder="Enter question"
            />

            <div v-if="newQuestion.questionType === 'MULTIPLE_CHOICE'">
                <label>Options:</label>
                <div
                    v-for="(option, index) in newQuestion.options"
                    :key="index"
                    class="option-item"
                >
                    <div class="custom-checkbox">
                        <input
                            type="checkbox"
                            :value="index"
                            v-model="newQuestion.correctOptions"
                        />
                        <span class="checkmark"></span>
                    </div>
                    <input type="text" v-model="newQuestion.options[index]" />
                    <button
                        type="button"
                        class="remove-option-button"
                        @click="removeOption(index)"
                    >
                        Remove
                    </button>
                </div>
                <button type="button" class="add-button" @click="addOption">
                    +
                </button>
            </div>

            <div v-if="newQuestion.questionType === 'TRUE_FALSE'">
                <label for="correctAnswerValue">Correct Answer:</label>
                <div
                    class="custom-dropdown"
                    :class="{ 'is-open': trueFalseDropdownOpen }"
                >
                    <div
                        class="dropdown-trigger"
                        @click="toggleTrueFalseDropdown"
                        :class="{
                            'has-value':
                                newQuestion.correctAnswerValue !== null,
                        }"
                    >
                        <span class="dropdown-text">
                            {{
                                newQuestion.correctAnswerValue === true
                                    ? "True"
                                    : newQuestion.correctAnswerValue === false
                                    ? "False"
                                    : "Select answer"
                            }}
                        </span>
                        <span
                            class="dropdown-arrow"
                            :class="{ rotated: trueFalseDropdownOpen }"
                            >▼</span
                        >
                    </div>
                    <div v-if="trueFalseDropdownOpen" class="dropdown-menu">
                        <div
                            class="dropdown-item"
                            @click="selectTrueFalseAnswer(true)"
                            :class="{
                                selected:
                                    newQuestion.correctAnswerValue === true,
                            }"
                        >
                            True
                        </div>
                        <div
                            class="dropdown-item"
                            @click="selectTrueFalseAnswer(false)"
                            :class="{
                                selected:
                                    newQuestion.correctAnswerValue === false,
                            }"
                        >
                            False
                        </div>
                    </div>
                </div>
            </div>

            <div v-if="newQuestion.questionType === 'SHORT_ANSWER'">
                <label for="correctAnswerSentence"
                    >Correct Answer Sentence:</label
                >
                <textarea
                    v-model="newQuestion.correctAnswerSentence"
                    id="correctAnswerSentence"
                    placeholder="Enter the correct answer sentence"
                ></textarea>
            </div>

            <button type="button" class="nav-button" @click="addQuestion">
                Add Question
            </button>
        </div>

        <div v-if="showVariantModal" class="modal-overlay">
            <div class="modal-content">
                <div class="modal-header">
                    <h3>Add Variant</h3>
                    <button class="close-button" @click="closeVariantModal">
                        ×
                    </button>
                </div>
                <div class="modal-body">
                    <p>
                        Add a new variant to question
                        {{ selectedQuestionIndex + 1 }}
                    </p>

                    <label for="variantText">Question Text:</label>
                    <input
                        type="text"
                        v-model="variantForm.text"
                        id="variantText"
                        placeholder="Enter the question variant text"
                    />

                    <div v-if="variantForm.questionType === 'MULTIPLE_CHOICE'">
                        <label>Options:</label>
                        <div
                            v-for="(option, index) in variantForm.options"
                            :key="index"
                            class="option-item"
                        >
                            <div class="custom-checkbox">
                                <input
                                    type="checkbox"
                                    :value="index"
                                    v-model="variantForm.correctOptions"
                                />
                                <span class="checkmark"></span>
                            </div>
                            <input
                                type="text"
                                v-model="variantForm.options[index]"
                            />
                            <button
                                type="button"
                                class="remove-option-button"
                                @click="removeVariantOption(index)"
                            >
                                Delete
                            </button>
                        </div>
                        <button
                            type="button"
                            class="add-button"
                            @click="addVariantOption"
                        >
                            +
                        </button>
                    </div>

                    <div v-if="variantForm.questionType === 'TRUE_FALSE'">
                        <label for="variantCorrectAnswerValue"
                            >Correct Answer:</label
                        >
                        <div
                            class="custom-dropdown"
                            :class="{ 'is-open': variantTrueFalseDropdownOpen }"
                        >
                            <div
                                class="dropdown-trigger"
                                @click="toggleVariantTrueFalseDropdown"
                                :class="{
                                    'has-value':
                                        variantForm.correctAnswerValue !== null,
                                }"
                            >
                                <span class="dropdown-text">
                                    {{
                                        variantForm.correctAnswerValue === true
                                            ? "True"
                                            : variantForm.correctAnswerValue ===
                                              false
                                            ? "False"
                                            : "Select answer"
                                    }}
                                </span>
                                <span
                                    class="dropdown-arrow"
                                    :class="{
                                        rotated: variantTrueFalseDropdownOpen,
                                    }"
                                    >▼</span
                                >
                            </div>
                            <div
                                v-if="variantTrueFalseDropdownOpen"
                                class="dropdown-menu"
                            >
                                <div
                                    class="dropdown-item"
                                    @click="selectVariantTrueFalseAnswer(true)"
                                    :class="{
                                        selected:
                                            variantForm.correctAnswerValue ===
                                            true,
                                    }"
                                >
                                    True
                                </div>
                                <div
                                    class="dropdown-item"
                                    @click="selectVariantTrueFalseAnswer(false)"
                                    :class="{
                                        selected:
                                            variantForm.correctAnswerValue ===
                                            false,
                                    }"
                                >
                                    False
                                </div>
                            </div>
                        </div>
                    </div>

                    <div v-if="variantForm.questionType === 'SHORT_ANSWER'">
                        <label for="variantCorrectAnswerSentence"
                            >Correct Answer Sentence:</label
                        >
                        <textarea
                            v-model="variantForm.correctAnswerSentence"
                            id="variantCorrectAnswerSentence"
                            placeholder="Enter the correct answer sentence"
                        ></textarea>
                    </div>
                </div>
                <div class="modal-footer">
                    <button class="cancel-button" @click="closeVariantModal">
                        Cancel
                    </button>
                    <button class="submit-button" @click="submitVariantForm">
                        Add Variant
                    </button>
                </div>
            </div>
        </div>

        <div v-if="showDeleteVariantConfirm" class="modal-overlay">
            <div class="modal-content confirm-dialog">
                <div class="modal-header">
                    <h3>Confirm Delete</h3>
                    <button
                        class="close-button"
                        @click="closeDeleteVariantConfirm"
                    >
                        ×
                    </button>
                </div>
                <div class="modal-body">
                    <p>
                        Are you sure you want to delete the variant
                        {{ selectedVariantIndex + 1 }} of question
                        {{ selectedQuestionIndex + 1 }}?
                    </p>
                </div>
                <div class="modal-footer">
                    <button
                        class="cancel-button"
                        @click="closeDeleteVariantConfirm"
                    >
                        Cancel
                    </button>
                    <button class="delete-button" @click="deleteVariant">
                        Delete
                    </button>
                </div>
            </div>
        </div>

        <!-- Add new modal for editing context -->
        <div v-if="showEditContextModal" class="modal-overlay">
            <div class="modal-content">
                <div class="modal-header">
                    <h3>Edit Question Context</h3>
                    <button class="close-button" @click="closeEditContextModal">
                        ×
                    </button>
                </div>
                <div class="modal-body">
                    <VMarkdownEditor
                        v-model="editingContextText"
                        :options="{ placeholder: 'Enter context here...' }"
                        class="markdown-editor"
                        :upload-action="handleImageUpload"
                        locale="en"
                    />
                </div>
                <div class="modal-footer">
                    <button
                        class="cancel-button"
                        @click="closeEditContextModal"
                    >
                        Cancel
                    </button>
                    <button class="submit-button" @click="saveContext">
                        Save Context
                    </button>
                </div>
            </div>
        </div>
    </div>
    <p v-else>Exercise cannot be edited.</p>
</template>

<script>
import MultipleChoiceQuestionPreview from "../components/MultipleChoiceQuestionPreview.vue";
import TrueFalseQuestionPreview from "../components/TrueFalseQuestionPreview.vue";
import ShortAnswerQuestionPreview from "../components/ShortAnswerQuestionPreview.vue";
import VariantButton from "../components/VariantButton.vue";
import { useExerciseStore } from "@/stores/exercise.js";
import { VMarkdownEditor, VMarkdownView } from "vue3-markdown";
import "vue3-markdown/dist/vue3-markdown.css";

export default {
    name: "ExerciseEditView",
    components: {
        MultipleChoiceQuestionPreview,
        TrueFalseQuestionPreview,
        ShortAnswerQuestionPreview,
        VariantButton,
        VMarkdownEditor,
        VMarkdownView,
    },
    data() {
        return {
            exercise: {
                title: "",
                description: "",
                draft: false,
                questions: [],
            },
            newTitle: "",
            newDescription: "",
            draggedIndex: null,
            newQuestion: {
                questionType: "MULTIPLE_CHOICE",
                text: "",
                options: [],
                correctOptions: [],
                correctAnswerValue: true,
                correctAnswerSentence: "",
            },
            showVariantModal: false,
            selectedQuestionIndex: -1,
            activeVariantIndices: {},
            variantForm: {
                questionType: "",
                text: "",
                options: [],
                correctOptions: [],
                correctAnswerValue: true,
                correctAnswerSentence: "",
            },
            showDeleteVariantConfirm: false,
            selectedVariantIndex: -1,
            currentCommonText: "",
            aiVariantLoading: {},
            showEditContextModal: false,
            editingContextText: "",
            questionTypeDropdownOpen: false,
            trueFalseDropdownOpen: false,
            variantTrueFalseDropdownOpen: false,
        };
    },
    created() {
        this.fetchExercise();
    },
    mounted() {
        document.addEventListener("click", this.closeDropdownsOnClickOutside);
    },
    unmounted() {
        document.removeEventListener(
            "click",
            this.closeDropdownsOnClickOutside
        );
    },
    watch: {
        "newQuestion.questionType": function () {
            if (this.newQuestion.questionType === "MULTIPLE_CHOICE") {
                this.newQuestion = {
                    questionType: "MULTIPLE_CHOICE",
                    text: this.newQuestion.text,
                    options: [],
                    correctOptions: [],
                    correctAnswerValue: true,
                    correctAnswerSentence: "",
                    commonText: this.newQuestion.commonText,
                };
            } else if (this.newQuestion.questionType === "TRUE_FALSE") {
                this.newQuestion = {
                    questionType: "TRUE_FALSE",
                    text: this.newQuestion.text,
                    options: [],
                    correctOptions: [],
                    correctAnswerValue: true,
                    correctAnswerSentence: "",
                    commonText: this.newQuestion.commonText,
                };
            } else if (this.newQuestion.questionType === "SHORT_ANSWER") {
                this.newQuestion = {
                    questionType: "SHORT_ANSWER",
                    text: this.newQuestion.text,
                    options: [],
                    correctOptions: [],
                    correctAnswerValue: true,
                    correctAnswerSentence: "",
                    commonText: this.newQuestion.commonText,
                };
            }
        },
    },
    methods: {
        async fetchExercise() {
            const exerciseId = this.$route.params.id;
            this.exercise = await useExerciseStore().fetchExercise(exerciseId);
            this.newTitle = this.exercise.title;
            this.newDescription = this.exercise.description;
        },
        async removeQuestion(index) {
            await useExerciseStore().removeQuestion(index, this.exercise);

            // Update activeVariantIndices after question removal
            const newActiveVariantIndices = {};
            Object.keys(this.activeVariantIndices).forEach((questionIndex) => {
                const currentIndex = parseInt(questionIndex);
                if (currentIndex < index) {
                    // Keep the same variant index for questions before the deleted one
                    newActiveVariantIndices[currentIndex] =
                        this.activeVariantIndices[currentIndex];
                } else if (currentIndex > index) {
                    // Shift down the variant indices for questions after the deleted one
                    newActiveVariantIndices[currentIndex - 1] =
                        this.activeVariantIndices[currentIndex];
                }
                // The deleted question's index is simply omitted
            });
            this.activeVariantIndices = newActiveVariantIndices;
        },
        onDragStart(event, index) {
            this.draggedIndex = index;
            event.dataTransfer.effectAllowed = "move";
        },
        onDragOver(event) {
            event.preventDefault();
            event.dataTransfer.dropEffect = "move";
        },
        onDrop(event, index) {
            event.preventDefault();
            this.swapQuestions(this.draggedIndex, index);

            // swap active variant indices
            const firstIndex = this.draggedIndex;
            const secondIndex = index;
            const tempVariantIndex = this.activeVariantIndices[firstIndex];
            this.activeVariantIndices[firstIndex] =
                this.activeVariantIndices[secondIndex];
            this.activeVariantIndices[secondIndex] = tempVariantIndex;

            this.draggedIndex = null;
        },
        swapQuestions(firstIndex, secondIndex) {
            useExerciseStore().swapQuestions(
                firstIndex,
                secondIndex,
                this.exercise
            );
        },
        getQuestionComponent(type) {
            switch (type) {
                case "MULTIPLE_CHOICE":
                    return "MultipleChoiceQuestionPreview";
                case "TRUE_FALSE":
                    return "TrueFalseQuestionPreview";
                case "SHORT_ANSWER":
                    return "ShortAnswerQuestionPreview";
                default:
                    return null;
            }
        },
        getSelectedVariantQuestion(question, index) {
            const selectedIndex = this.activeVariantIndices[index] || 0;
            if (question.variants && question.variants.length > selectedIndex) {
                return {
                    ...question,
                    variants: [question.variants[selectedIndex]],
                };
            }
            return question;
        },
        getQuestionTypeLabel(type) {
            switch (type) {
                case "MULTIPLE_CHOICE":
                    return "Multiple Choice";
                case "TRUE_FALSE":
                    return "True/False";
                case "SHORT_ANSWER":
                    return "Short Answer";
                default:
                    return "Unknown";
            }
        },
        addOption() {
            this.newQuestion.options.push("");
        },
        removeOption(index) {
            this.newQuestion.options.splice(index, 1);
            this.newQuestion.correctOptions = this.newQuestion.correctOptions
                .filter((i) => i !== index)
                .map((i) => (i > index ? i - 1 : i));
        },
        async addQuestion() {
            const questionPayload = {
                questionType: this.newQuestion.questionType,
                text: this.newQuestion.text,
            };

            if (this.newQuestion.questionType === "MULTIPLE_CHOICE") {
                questionPayload.options = this.newQuestion.options;
                questionPayload.correctOptions =
                    this.newQuestion.correctOptions;
            } else if (this.newQuestion.questionType === "TRUE_FALSE") {
                questionPayload.correctAnswerValue =
                    this.newQuestion.correctAnswerValue;
            } else if (this.newQuestion.questionType === "SHORT_ANSWER") {
                questionPayload.requiredKeywords =
                    this.newQuestion.correctAnswerSentence;
            }

            console.log("Add Question - Send Data:", questionPayload);

            await useExerciseStore().addQuestion(
                questionPayload,
                this.exercise
            );

            // Reset newQuestion form
            this.newQuestion = {
                questionType: "MULTIPLE_CHOICE",
                text: "",
                options: [],
                correctOptions: [],
                correctAnswerValue: true,
                correctAnswerSentence: "",
            };
        },
        saveTitle() {
            useExerciseStore().updateExerciseTitle(
                this.newTitle,
                this.exercise
            );
        },
        saveDescription() {
            useExerciseStore().updateExerciseDescription(
                this.newDescription,
                this.exercise
            );
        },
        revertTitle() {
            this.newTitle = this.exercise.title;
        },
        revertDescription() {
            this.newDescription = this.exercise.description;
        },
        exit() {
            window.location.href = `${import.meta.env.VITE_FRONTEND_BASE_URL}/teacher/exercises`;
        },
        selectVariant(questionIndex, variantIndex) {
            console.log(
                `Selecting variant ${variantIndex} for question ${questionIndex}`
            );
            this.activeVariantIndices = {
                ...this.activeVariantIndices,
                [questionIndex]: variantIndex,
            };
        },
        openAddVariantModal(questionIndex) {
            this.selectedQuestionIndex = questionIndex;
            const question = this.exercise.questions[questionIndex];

            this.variantForm = {
                questionType: question.questionType,
                text: "",
                options:
                    question.questionType === "MULTIPLE_CHOICE"
                        ? []
                        : undefined,
                correctOptions:
                    question.questionType === "MULTIPLE_CHOICE"
                        ? []
                        : undefined,
                correctAnswerValue:
                    question.questionType === "TRUE_FALSE" ? true : undefined,
                correctAnswerSentence:
                    question.questionType === "SHORT_ANSWER" ? "" : undefined,
            };

            this.showVariantModal = true;
        },
        closeVariantModal() {
            this.showVariantModal = false;
            this.selectedQuestionIndex = -1;
        },
        addVariantOption() {
            this.variantForm.options.push("");
        },
        removeVariantOption(index) {
            this.variantForm.options.splice(index, 1);
            this.variantForm.correctOptions = this.variantForm.correctOptions
                .filter((i) => i !== index)
                .map((i) => (i > index ? i - 1 : i));
        },
        async submitVariantForm() {
            const questionIndex = this.selectedQuestionIndex;
            const variantPayload = {
                questionType: this.variantForm.questionType,
                text: this.variantForm.text,
            };

            if (this.variantForm.questionType === "MULTIPLE_CHOICE") {
                variantPayload.options = this.variantForm.options;
                variantPayload.correctOptions = this.variantForm.correctOptions;
            } else if (this.variantForm.questionType === "TRUE_FALSE") {
                variantPayload.correctAnswerValue =
                    this.variantForm.correctAnswerValue;
            } else if (this.variantForm.questionType === "SHORT_ANSWER") {
                variantPayload.requiredKeywords =
                    this.variantForm.correctAnswerSentence;
            }

            try {
                await useExerciseStore().addVariant(
                    variantPayload,
                    questionIndex,
                    this.exercise
                );
                this.closeVariantModal();
            } catch (error) {
                console.error("Failed to add variant:", error);
                alert("Failed to add variant: " + error.message);
            }
        },
        confirmDeleteVariant(questionIndex, variantIndex) {
            this.selectedQuestionIndex = questionIndex;
            this.selectedVariantIndex = variantIndex;
            this.showDeleteVariantConfirm = true;
        },
        closeDeleteVariantConfirm() {
            this.showDeleteVariantConfirm = false;
            this.selectedQuestionIndex = -1;
            this.selectedVariantIndex = -1;
        },
        async deleteVariant() {
            try {
                await useExerciseStore().deleteVariant(
                    this.selectedQuestionIndex,
                    this.selectedVariantIndex,
                    this.exercise
                );
                this.closeDeleteVariantConfirm();
            } catch (error) {
                console.error("Failed to delete variant:", error);
                alert("Failed to delete variant: " + error.message);
            }
        },
        async generateAIVariant(questionIndex) {
            this.aiVariantLoading[questionIndex] = true;

            // Create diagnostic info object
            const diagnosticInfo = {
                time: new Date().toISOString(),
                operation: "AI Generate",
                questionIndex: questionIndex,
                originalQuestion: null,
                apiResponse: null,
                error: null,
            };

            try {
                console.log(
                    "Starting to generate AI variant for question index",
                    questionIndex
                );

                // Save original question information
                const originalQuestion = this.exercise.questions[questionIndex];
                diagnosticInfo.originalQuestion = {
                    commonText: originalQuestion.commonText,
                    questionType: originalQuestion.questionType,
                    variants: originalQuestion.variants
                        ? originalQuestion.variants.length
                        : 0,
                };

                console.log("Original question:", {
                    commonText: originalQuestion.commonText,
                    questionType: originalQuestion.questionType,
                    variantsCount: originalQuestion.variants
                        ? originalQuestion.variants.length
                        : 0,
                });

                const updatedVariableQuestion =
                    await useExerciseStore().generateAIVariant(
                        this.exercise.id,
                        questionIndex
                    );

                // Detailed logging of returned variant data structure
                console.log(
                    "Complete AI variant generated data:",
                    JSON.stringify(updatedVariableQuestion, null, 2)
                );

                // Save API response
                diagnosticInfo.apiResponse = updatedVariableQuestion;

                // Prepare variant data for saving
                let newVariant = null;
                let variantSource = "";

                // Record new generated variant specific content
                if (
                    updatedVariableQuestion.variants &&
                    updatedVariableQuestion.variants.length > 0
                ) {
                    newVariant =
                        updatedVariableQuestion.variants[
                            updatedVariableQuestion.variants.length - 1
                        ];
                    variantSource = "variants";
                    console.log("New generated variant content:", {
                        text: newVariant.text,
                        questionType: newVariant.questionType,
                        options: newVariant.options,
                        correctOptions: newVariant.correctOptions,
                        correctAnswerValue: newVariant.correctAnswerValue,
                        correctAnswerSentence:
                            newVariant.correctAnswerSentence ||
                            newVariant.correctAnswerValue,
                    });
                } else if (
                    updatedVariableQuestion.allVariants &&
                    updatedVariableQuestion.allVariants.length > 0
                ) {
                    // Handle backend returned allVariants field
                    newVariant =
                        updatedVariableQuestion.allVariants[
                            updatedVariableQuestion.allVariants.length - 1
                        ];
                    variantSource = "allVariants";
                    console.log(
                        "New generated variant content (from allVariants):",
                        {
                            text: newVariant.text,
                            questionType: newVariant.questionType,
                            options: newVariant.options,
                            correctOptions: newVariant.correctOptions,
                            correctAnswerValue: newVariant.correctAnswerValue,
                            correctAnswerSentence:
                                newVariant.correctAnswerSentence ||
                                newVariant.correctAnswerValue,
                        }
                    );
                } else {
                    console.log(
                        "Warning: No variants or allVariants array in returned variant data, or they are empty"
                    );
                }

                // Replace original VariableQuestion with newly returned one
                this.exercise.questions[questionIndex] =
                    updatedVariableQuestion;

                // Automatically select the newly generated variant (assuming it's the last one in variants or allVariants)
                let newVariantIndex = -1;

                // Determine new variant index based on returned data structure
                if (
                    updatedVariableQuestion.variants &&
                    updatedVariableQuestion.variants.length > 0
                ) {
                    newVariantIndex =
                        updatedVariableQuestion.variants.length - 1;
                    console.log(
                        "Selecting variant from variants, index:",
                        newVariantIndex
                    );
                } else if (
                    updatedVariableQuestion.allVariants &&
                    updatedVariableQuestion.allVariants.length > 0
                ) {
                    newVariantIndex =
                        updatedVariableQuestion.allVariants.length - 1;
                    console.log(
                        "Selecting variant from allVariants, index:",
                        newVariantIndex
                    );
                }

                // If a valid variant index was found, set the active variant index
                if (newVariantIndex >= 0) {
                    this.activeVariantIndices[questionIndex] = newVariantIndex;
                    console.log(
                        "Automatically selected new variant index:",
                        newVariantIndex
                    );
                } else {
                    console.warn(
                        "Cannot determine new variant index, keeping current selection"
                    );
                }

                // ===== New code: Save generated variant to database =====
                if (newVariant) {
                    console.log(
                        "Starting to save AI generated variant to database..."
                    );

                    // Prepare variant data
                    const variantPayload = {
                        questionType: newVariant.questionType,
                        text: newVariant.text,
                        questionIndexForVariant: questionIndex, // Mark this as a variant not a new question
                    };

                    // Add specific properties based on question type
                    if (newVariant.questionType === "MULTIPLE_CHOICE") {
                        variantPayload.options = newVariant.options || [];
                        variantPayload.correctOptions =
                            newVariant.correctOptions || [];
                    } else if (newVariant.questionType === "TRUE_FALSE") {
                        variantPayload.correctAnswerValue =
                            newVariant.correctAnswerValue;
                    } else if (newVariant.questionType === "SHORT_ANSWER") {
                        variantPayload.requiredKeywords =
                            newVariant.correctAnswerSentence ||
                            newVariant.correctAnswerValue;
                    }

                    try {
                        console.log(
                            "Variant save request data:",
                            variantPayload
                        );
                        const savedExercise =
                            await useExerciseStore().addVariant(
                                variantPayload,
                                questionIndex,
                                this.exercise
                            );
                        console.log(
                            "Variant successfully saved to database, updated exercise:",
                            savedExercise
                        );

                        // Update local exercise data
                        if (savedExercise) {
                            this.exercise.questions = savedExercise.questions;
                            console.log("Local exercise data updated");
                        }

                        // Get latest index
                        const latestQuestionData =
                            this.exercise.questions[questionIndex];
                        if (
                            latestQuestionData.variants &&
                            latestQuestionData.variants.length > 0
                        ) {
                            this.activeVariantIndices[questionIndex] =
                                latestQuestionData.variants.length - 1;
                            console.log(
                                "After update, selected latest variant, index:",
                                latestQuestionData.variants.length - 1
                            );
                        }
                    } catch (saveError) {
                        console.error(
                            "Failed to save AI generated variant:",
                            saveError
                        );
                        alert(
                            "AI variant generated, but saving failed: " +
                                (saveError.message || saveError)
                        );
                    }
                } else {
                    console.warn("No variant data found to save");
                }
                // ===== New code end =====
            } catch (e) {
                console.error("AI variant generation failed:", e);
                alert("AI variant generation failed: " + (e.message || e));

                // Save error information
                diagnosticInfo.error = {
                    message: e.message || String(e),
                    stack: e.stack,
                };
            } finally {
                this.aiVariantLoading[questionIndex] = false;

                // Output complete diagnostic information to console
                console.log(
                    "📊 AI variant generation diagnostic info:",
                    diagnosticInfo
                );

                // If needed, save diagnostic information to localStorage for later analysis
                try {
                    const diagHistory = JSON.parse(
                        localStorage.getItem("aiVariantDiagnostics") || "[]"
                    );
                    diagHistory.push(diagnosticInfo);
                    localStorage.setItem(
                        "aiVariantDiagnostics",
                        JSON.stringify(diagHistory)
                    );
                } catch (storageError) {
                    console.warn(
                        "Cannot save diagnostic information to localStorage:",
                        storageError
                    );
                }
            }
        },
        openEditContextModal(index) {
            this.selectedQuestionIndex = index;
            this.editingContextText =
                this.exercise.questions[index].commonText || "";
            this.showEditContextModal = true;
        },
        closeEditContextModal() {
            this.showEditContextModal = false;
            this.selectedQuestionIndex = -1;
            this.editingContextText = "";
        },
        async saveContext() {
            try {
                const url = `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/${
                    this.exercise.id
                }/${
                    this.selectedQuestionIndex
                }/setCommonText?commonText=${encodeURIComponent(
                    this.editingContextText
                )}`;
                const response = await fetch(url, {
                    method: "POST",
                    credentials: "include",
                });

                if (!response.ok) {
                    throw new Error("Failed to set context");
                }

                // Update local state
                this.exercise.questions[this.selectedQuestionIndex].commonText =
                    this.editingContextText;
                this.closeEditContextModal();
            } catch (error) {
                console.error("Error saving context:", error);
                alert("Failed to save context: " + error.message);
            }
        },
        // Handle uploading images to our own server/database
        handleImageUpload(file) {
            const formData = new FormData();
            formData.append("image", file);

            return fetch("${import.meta.env.VITE_BACKEND_BASE_URL}/images/storeImage", {
                method: "POST",
                body: formData,
                credentials: "include",
            })
                .then(async (response) => {
                    const text = await response.text();
                    if (text.startsWith("/")) {
                        return `${import.meta.env.VITE_BACKEND_BASE_URL}` + text;
                    }
                    throw new Error("Unexpected upload response: " + text);
                })
                .catch((error) => {
                    console.error("Image upload failed:", error);
                    alert("Image upload failed: " + error.message);
                    return null;
                });
        },
        // Custom dropdown methods
        getQuestionTypeLabel(type) {
            switch (type) {
                case "MULTIPLE_CHOICE":
                    return "Multiple Choice";
                case "TRUE_FALSE":
                    return "True/False";
                case "SHORT_ANSWER":
                    return "Short Answer";
                default:
                    return "Select question type";
            }
        },
        toggleQuestionTypeDropdown() {
            this.questionTypeDropdownOpen = !this.questionTypeDropdownOpen;
            this.trueFalseDropdownOpen = false;
            this.variantTrueFalseDropdownOpen = false;
        },
        selectQuestionType(type) {
            this.newQuestion.questionType = type;
            this.questionTypeDropdownOpen = false;
        },
        toggleTrueFalseDropdown() {
            this.trueFalseDropdownOpen = !this.trueFalseDropdownOpen;
            this.questionTypeDropdownOpen = false;
            this.variantTrueFalseDropdownOpen = false;
        },
        selectTrueFalseAnswer(value) {
            this.newQuestion.correctAnswerValue = value;
            this.trueFalseDropdownOpen = false;
        },
        toggleVariantTrueFalseDropdown() {
            this.variantTrueFalseDropdownOpen =
                !this.variantTrueFalseDropdownOpen;
            this.questionTypeDropdownOpen = false;
            this.trueFalseDropdownOpen = false;
        },
        selectVariantTrueFalseAnswer(value) {
            this.variantForm.correctAnswerValue = value;
            this.variantTrueFalseDropdownOpen = false;
        },
        closeDropdownsOnClickOutside(event) {
            if (!event.target.closest(".custom-dropdown")) {
                this.questionTypeDropdownOpen = false;
                this.trueFalseDropdownOpen = false;
                this.variantTrueFalseDropdownOpen = false;
            }
        },
    },
};
</script>

<style scoped>
.exercise-edit-container {
    max-width: 900px;
    margin: 0 auto;
    overflow-y: auto;
    padding: 24px 20px 10vh;

    @media (max-width: 768px) {
        padding: 16px 16px 10vh;
        max-width: 100%;
    }
}

/* Questions section header */
h2 {
    color: #2c3e50;
    font-size: 1.5rem;
    font-weight: 600;
    margin: 32px 0 20px;
    padding-bottom: 8px;
    border-bottom: 2px solid #e1e5e9;

    @media (max-width: 768px) {
        font-size: 1.3rem;
        margin: 24px 0 16px;
    }
}

.question-item {
    margin-bottom: 24px;
    padding: 0;
    border: 1px solid #e1e5e9;
    border-radius: 12px;
    background-color: white;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    overflow: hidden;
    transition: all 0.2s ease;

    @media (max-width: 768px) {
        margin-bottom: 20px;
        border-radius: 8px;
    }
}

.question-item:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    border-color: #d1d9e0;
}

.question-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    padding: 20px 24px 16px;
    background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
    border-bottom: 1px solid #e1e5e9;

    @media (max-width: 768px) {
        flex-direction: column;
        gap: 16px;
        padding: 16px 20px;
        align-items: stretch;
    }
}

.question-title-section {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;

    @media (max-width: 768px) {
        flex-direction: column;
        align-items: flex-start;
        gap: 8px;
    }
}

.question-header h3 {
    margin: 0;
    font-size: 1.2rem;
    font-weight: 600;
    color: #2c3e50;
    line-height: 1.3;

    @media (max-width: 768px) {
        font-size: 1.1rem;
    }
}

.question-type-badge {
    display: inline-flex;
    align-items: center;
    padding: 4px 12px;
    border-radius: 20px;
    font-size: 0.8rem;
    font-weight: 500;
    text-transform: uppercase;
    letter-spacing: 0.5px;

    @media (max-width: 768px) {
        font-size: 0.75rem;
        padding: 3px 10px;
    }
}

.question-type-badge.type-multiple-choice {
    background-color: #e3f2fd;
    color: #1976d2;
    border: 1px solid #bbdefb;
}

.question-type-badge.type-true-false {
    background-color: #f3e5f5;
    color: #7b1fa2;
    border: 1px solid #ce93d8;
}

.question-type-badge.type-short-answer {
    background-color: #e8f5e8;
    color: #388e3c;
    border: 1px solid #a5d6a7;
}

.question-actions {
    display: flex;
    gap: 8px;
    align-items: center;
    flex-wrap: wrap;

    @media (max-width: 768px) {
        flex-direction: column;
        align-items: stretch;
        gap: 12px;
    }
}

.question-body {
    padding: 20px 24px;
    background-color: white;

    @media (max-width: 768px) {
        padding: 16px 20px;
    }
}

.nav-button {
    padding: 8px 16px; /* Reduced padding */
    background-color: #4a90e2;
    color: white;
    border: none;
    border-radius: 4px;
    cursor: pointer;

    @media (max-width: 768px) {
        padding: 12px 20px;
        font-size: 1.1rem;
        border-radius: 8px;
        min-height: 48px;
        font-weight: 500;
    }
}

.nav-button:hover:not(:disabled) {
    background-color: #3a7bc8;
}

.nav-button:disabled {
    background-color: #a0a0a0;
    cursor: not-allowed;
}

.new-question-form {
    margin-top: 20px;
}

.new-question-form label {
    display: block;
    margin-top: 10px;
}

.new-question-form input,
.new-question-form select,
.new-question-form textarea {
    width: 100%;
    padding: 8px;
    margin-top: 5px;
    box-sizing: border-box;
}

/* Enhanced styling for question text input */
.new-question-form input#questionText {
    padding: 12px 16px;
    border: 1px solid #d9e2ec;
    border-radius: 8px;
    font-size: 1rem;
    line-height: 1.5;
    transition: all 0.2s ease;
    background-color: white;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);

    @media (max-width: 768px) {
        padding: 16px 20px;
        font-size: 1.2rem;
        line-height: 1.6;
        border-radius: 12px;
        border-width: 2px;
        min-height: 56px;
        margin-top: 8px;
        box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
    }
}

.new-question-form input#questionText:hover {
    border-color: #4a90e2;
    box-shadow: 0 2px 8px rgba(74, 144, 226, 0.1);
}

.new-question-form input#questionText:focus {
    border-color: #4a90e2;
    box-shadow: 0 0 0 3px rgba(74, 144, 226, 0.2);
    outline: none;

    @media (max-width: 768px) {
        box-shadow: 0 0 0 4px rgba(74, 144, 226, 0.25);
    }
}

.new-question-form input#questionText::placeholder {
    color: #a0a0a0;
    font-style: italic;

    @media (max-width: 768px) {
        font-size: 1.1rem;
    }
}

/* Enhanced styling for question label */
.new-question-form label[for="questionText"] {
    font-weight: 600;
    color: #2c3e50;
    margin-bottom: 8px;
    display: block;
    font-size: 1.05rem;

    @media (max-width: 768px) {
        font-size: 1.2rem;
        margin-bottom: 12px;
        font-weight: 700;
    }
}

/* Custom Dropdown Styles */
.custom-dropdown {
    position: relative;
    width: 100%;
    z-index: 10;
}

.custom-dropdown.is-open {
    z-index: 10000;
}

.dropdown-trigger {
    width: 100%;
    padding: 8px;
    border: 1px solid #ddd;
    border-radius: 4px;
    font-size: 1rem;
    color: #2c3e50;
    background-color: white;
    box-sizing: border-box;
    cursor: pointer;
    display: flex;
    justify-content: space-between;
    align-items: center;
    transition: all 0.2s ease;
    margin-top: 5px;

    @media (max-width: 768px) {
        padding: 1rem;
        font-size: 1.2rem;
        border-radius: 8px;
        min-height: 50px;
        border: 2px solid #ddd;
    }
}

.dropdown-trigger:hover {
    border-color: #bbb;
}

.dropdown-trigger.has-value {
    color: #2c3e50;
}

.dropdown-text {
    flex: 1;
    text-align: left;
    color: inherit;
}

.dropdown-trigger:not(.has-value) .dropdown-text {
    color: #999;
}

.dropdown-arrow {
    margin-left: 0.5rem;
    transition: transform 0.2s ease;
    font-size: 0.8rem;
}

.dropdown-arrow.rotated {
    transform: rotate(180deg);
}

.dropdown-menu {
    position: absolute;
    top: 100%;
    left: 0;
    right: 0;
    background: white;
    border: 1px solid #ddd;
    border-top: none;
    border-radius: 0 0 4px 4px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    z-index: 9999;
    max-height: 200px;
    overflow-y: auto;

    @media (max-width: 768px) {
        border-radius: 0 0 8px 8px;
        max-height: 250px;
        border: 2px solid #ddd;
        border-top: none;
        box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
        z-index: 99999;
    }
}

.dropdown-item {
    padding: 8px;
    cursor: pointer;
    transition: background-color 0.2s ease;
    border-bottom: 1px solid #f0f0f0;

    @media (max-width: 768px) {
        padding: 1rem;
        font-size: 1.2rem;
        line-height: 1.4;
    }
}

.dropdown-item:hover {
    background-color: #f8f9fa;
}

.dropdown-item.selected {
    background-color: #e3f2fd;
    color: #1976d2;
    font-weight: 500;
}

.dropdown-item:last-child {
    border-bottom: none;
}

.custom-dropdown.is-open .dropdown-trigger {
    border-color: #1976d2;
    border-radius: 4px 4px 0 0;

    @media (max-width: 768px) {
        border-radius: 8px 8px 0 0;
    }
}

.new-question-form button {
    margin-top: 10px;
    margin-bottom: 5px;
}

.option-item {
    min-width: 300px;
    width: 50%;
    display: flex;
    align-items: center;
    margin-top: 5px;
}

.option-item input[type="text"] {
    flex: 1;
    margin-right: 10px;
}

.option-item button {
    margin-right: 10px;
}

.exercise-details {
    margin-bottom: 20px;
}

.exercise-details label {
    display: block;
    margin-top: 10px;
}

.exercise-details input,
.exercise-details textarea {
    width: 100%;
    padding: 8px;
    margin-top: 5px;
    box-sizing: border-box;
}

.exercise-details button {
    margin-top: 10px;
}

.input-group {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 10px;
}

.input-group input,
.input-group textarea {
    flex: 1;
}

.revert-button {
    padding: 8px;
    background-color: #f5f5f5;
    border: 1px solid #ccc;
    border-radius: 4px;
    cursor: pointer;
    font-size: 1rem;
}

.revert-button:hover {
    background-color: #e5e5e5;
}

.add-button {
    background-color: #4caf50;
    color: white;
    border: none;
    border-radius: 4px;
    padding: 5px 10px;
    cursor: pointer;
    font-size: 0.9rem;

    @media (max-width: 768px) {
        padding: 10px 16px;
        font-size: 1.1rem;
        border-radius: 8px;
        min-height: 44px;
        font-weight: 500;
    }
}

.add-button:hover {
    background-color: #45a049;
}

.remove-option-button {
    background-color: #f44336;
    color: white;
    border: none;
    border-radius: 4px;
    padding: 5px 10px;
    cursor: pointer;
    font-size: 0.9rem;

    @media (max-width: 768px) {
        padding: 8px 12px;
        font-size: 1rem;
        border-radius: 6px;
        min-height: 40px;
        font-weight: 500;
    }
}

.remove-option-button:hover {
    background-color: #d32f2f;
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

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
}

.header h1 {
    margin: 0;
}

.custom-checkbox {
    position: relative;
    height: 20px;
    width: 20px;
    margin-right: 10px;
}

.custom-checkbox input {
    position: absolute;
    opacity: 0;
    cursor: pointer;
    height: 20px;
    width: 20px;
    z-index: 2;
}

.checkmark {
    position: absolute;
    top: 0;
    left: 0;
    height: 20px;
    width: 20px;
    background-color: #eee;
    border-radius: 4px;
    z-index: 1;
}

.custom-checkbox:hover input ~ .checkmark {
    background-color: #ccc;
}

.custom-checkbox input:checked ~ .checkmark {
    background-color: #2196f3;
}

.checkmark:after {
    content: "";
    position: absolute;
    display: none;
}

.custom-checkbox input:checked ~ .checkmark:after {
    display: block;
}

.custom-checkbox .checkmark:after {
    left: 7px;
    top: 3px;
    width: 5px;
    height: 10px;
    border: solid white;
    border-width: 0 2px 2px 0;
    transform: rotate(45deg);
}

.modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.5);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 9999;
}

.modal-content {
    background-color: white;
    border-radius: 10px;
    width: 80vw;
    max-width: 90%;
    max-height: 90vh;
    overflow-y: auto;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
    animation: modal-appear 0.3s ease-out;

    @media (max-width: 768px) {
        width: 95%;
        max-width: 95%;
        max-height: 85vh;
        border-radius: 12px;
        margin: 20px;
    }
}

@keyframes modal-appear {
    from {
        opacity: 0;
        transform: translateY(-20px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

.modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 18px 24px;
    border-bottom: 1px solid #eee;
    background-color: #f9f9f9;
    border-radius: 10px 10px 0 0;
}

.modal-header h3 {
    margin: 0;
    font-size: 1.3rem;
    color: #333;
    font-weight: 600;
}

.modal-body {
    padding: 24px;
    min-height: 60vh;
    display: flex;

    @media (max-width: 768px) {
        padding: 20px;
    }
}

.modal-body p {
    color: #666;
    margin-bottom: 20px;
    font-size: 1rem;
    line-height: 1.5;
}

.modal-body div[v-if="variantForm.questionType === 'TRUE_FALSE'"] {
    background-color: #f0f7ff;
    padding: 18px;
    border-radius: 8px;
    border-left: 5px solid #4a90e2;
    margin: 18px 0;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    transition: all 0.2s ease;
}

.modal-body div[v-if="variantForm.questionType === 'TRUE_FALSE'"] label {
    font-weight: 600;
    color: #4a90e2;
    margin-bottom: 10px;
    display: block;
    font-size: 1.05rem;
}

.modal-body div[v-if="variantForm.questionType === 'TRUE_FALSE'"] select {
    width: 100%;
    padding: 12px 15px;
    border: 1px solid #d9e2ec;
    border-radius: 8px;
    background-color: white;
    font-size: 1rem;
    margin-top: 8px;
    cursor: pointer;
    transition: all 0.2s ease;
    appearance: none;
    background-image: url("data:image/svg+xml;charset=utf-8,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24' fill='none' stroke='%234a90e2' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpath d='M6 9l6 6 6-6'/%3E%3C/svg%3E");
    background-repeat: no-repeat;
    background-position: right 12px center;
    background-size: 16px;
}

.modal-body div[v-if="variantForm.questionType === 'TRUE_FALSE'"] select:hover {
    border-color: #4a90e2;
}

.modal-body div[v-if="variantForm.questionType === 'TRUE_FALSE'"] select:focus {
    border-color: #4a90e2;
    box-shadow: 0 0 0 3px rgba(74, 144, 226, 0.2);
    outline: none;
}

.markdown-editor {
    height: auto;
}

.markdown-view {
    background: linear-gradient(135deg, #f0f7ff 0%, #e8f4fd 100%);
}

/* Style for Short Answer questions in main form */
.new-question-form div[v-if="newQuestion.questionType === 'SHORT_ANSWER'"] {
    background-color: #f6fbf3;
    padding: 18px;
    border-radius: 8px;
    border-left: 5px solid #52c41a;
    margin: 18px 0;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    transition: all 0.2s ease;

    @media (max-width: 768px) {
        padding: 20px;
        border-radius: 12px;
        margin: 20px 0;
        border-left-width: 6px;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    }
}

.new-question-form
    div[v-if="newQuestion.questionType === 'SHORT_ANSWER'"]
    label {
    font-weight: 600;
    color: #52c41a;
    margin-bottom: 12px;
    display: block;
    font-size: 1.05rem;

    @media (max-width: 768px) {
        font-size: 1.2rem;
        margin-bottom: 16px;
        font-weight: 700;
    }
}

.new-question-form
    div[v-if="newQuestion.questionType === 'SHORT_ANSWER'"]
    textarea {
    width: 100%;
    min-height: 120px;
    padding: 12px 15px;
    border: 1px solid #d9e2ec;
    border-radius: 8px;
    font-size: 0.95rem;
    line-height: 1.6;
    resize: vertical;
    margin-top: 8px;
    transition: all 0.2s ease;
    font-family: inherit;
    background-color: white;

    @media (max-width: 768px) {
        min-height: 150px;
        padding: 16px 20px;
        font-size: 1.1rem;
        line-height: 1.7;
        border-radius: 12px;
        border-width: 2px;
        margin-top: 12px;
    }
}

.new-question-form
    div[v-if="newQuestion.questionType === 'SHORT_ANSWER'"]
    textarea:hover {
    border-color: #52c41a;
    box-shadow: 0 2px 8px rgba(82, 196, 26, 0.1);
}

.new-question-form
    div[v-if="newQuestion.questionType === 'SHORT_ANSWER'"]
    textarea:focus {
    border-color: #52c41a;
    box-shadow: 0 0 0 3px rgba(82, 196, 26, 0.2);
    outline: none;

    @media (max-width: 768px) {
        box-shadow: 0 0 0 4px rgba(82, 196, 26, 0.25);
    }
}

.new-question-form
    div[v-if="newQuestion.questionType === 'SHORT_ANSWER'"]
    textarea::placeholder {
    color: #a0a0a0;
    font-style: italic;

    @media (max-width: 768px) {
        font-size: 1rem;
    }
}

/* Style for Short Answer questions in modal */
.modal-body div[v-if="variantForm.questionType === 'SHORT_ANSWER'"] {
    background-color: #f6fbf3;
    padding: 18px;
    border-radius: 8px;
    border-left: 5px solid #52c41a;
    margin: 18px 0;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    transition: all 0.2s ease;
}

.modal-body div[v-if="variantForm.questionType === 'SHORT_ANSWER'"] label {
    font-weight: 600;
    color: #52c41a;
    margin-bottom: 10px;
    display: block;
    font-size: 1.05rem;
}

.modal-body div[v-if="variantForm.questionType === 'SHORT_ANSWER'"] textarea {
    width: 100%;
    min-height: 120px;
    padding: 12px 15px;
    border: 1px solid #d9e2ec;
    border-radius: 8px;
    font-size: 0.95rem;
    line-height: 1.6;
    resize: vertical;
    margin-top: 8px;
    transition: all 0.2s ease;
    font-family: inherit;
}

.modal-body
    div[v-if="variantForm.questionType === 'SHORT_ANSWER'"]
    textarea:hover {
    border-color: #52c41a;
}

.modal-body
    div[v-if="variantForm.questionType === 'SHORT_ANSWER'"]
    textarea:focus {
    border-color: #52c41a;
    box-shadow: 0 0 0 3px rgba(82, 196, 26, 0.2);
    outline: none;
}

/* Enhanced styling for variant question text input */
.modal-body input#variantText {
    width: 100%;
    padding: 12px 16px;
    border: 1px solid #d9e2ec;
    border-radius: 8px;
    margin-top: 8px;
    margin-bottom: 18px;
    font-size: 1rem;
    line-height: 1.5;
    transition: all 0.2s ease;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
    background-color: white;
    box-sizing: border-box;

    @media (max-width: 768px) {
        padding: 16px 20px;
        font-size: 1.1rem;
        line-height: 1.6;
        border-radius: 12px;
        border-width: 2px;
        min-height: 52px;
        margin-top: 12px;
        margin-bottom: 20px;
        box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
    }
}

.modal-body input#variantText:hover {
    border-color: #4a90e2;
    box-shadow: 0 2px 8px rgba(74, 144, 226, 0.1);
}

.modal-body input#variantText:focus {
    border-color: #4a90e2;
    box-shadow: 0 0 0 3px rgba(74, 144, 226, 0.2);
    outline: none;

    @media (max-width: 768px) {
        box-shadow: 0 0 0 4px rgba(74, 144, 226, 0.25);
    }
}

.modal-body input#variantText::placeholder {
    color: #a0a0a0;
    font-style: italic;

    @media (max-width: 768px) {
        font-size: 1rem;
    }
}

.modal-body label {
    display: block;
    font-weight: 600;
    margin-bottom: 10px;
    color: #333;
    font-size: 1.05rem;
}

/* Enhanced styling for variant question text label */
.modal-body label[for="variantText"] {
    font-weight: 600;
    color: #2c3e50;
    margin-bottom: 8px;
    display: block;
    font-size: 1.05rem;

    @media (max-width: 768px) {
        font-size: 1.2rem;
        margin-bottom: 12px;
        font-weight: 700;
    }
}

.modal-footer {
    display: flex;
    justify-content: flex-end;
    padding: 18px 24px;
    border-top: 1px solid #eee;
    gap: 12px;
    background-color: #f9f9f9;
    border-radius: 0 0 10px 10px;

    @media (max-width: 768px) {
        padding: 16px 20px;
        gap: 10px;
        flex-direction: column-reverse;
    }
}

.cancel-button {
    padding: 10px 20px;
    background-color: #f5f5f5;
    color: #333;
    border: 1px solid #ddd;
    border-radius: 6px;
    cursor: pointer;
    font-size: 0.95rem;
    font-weight: 500;
    transition: all 0.2s;

    @media (max-width: 768px) {
        padding: 14px 24px;
        font-size: 1.1rem;
        border-radius: 8px;
        min-height: 48px;
        width: 100%;
        font-weight: 600;
    }
}

.cancel-button:hover {
    background-color: #e5e5e5;
    border-color: #ccc;
}

.submit-button {
    padding: 10px 20px;
    background-color: #4a90e2;
    color: white;
    border: none;
    border-radius: 6px;
    cursor: pointer;
    font-size: 0.95rem;
    font-weight: 500;
    transition: all 0.2s;

    @media (max-width: 768px) {
        padding: 14px 24px;
        font-size: 1.1rem;
        border-radius: 8px;
        min-height: 48px;
        width: 100%;
        font-weight: 600;
    }
}

.submit-button:hover {
    background-color: #3a7bc8;
    box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}

.close-button {
    background: none;
    border: none;
    font-size: 1.5rem;
    cursor: pointer;
    color: #666;
    transition: color 0.2s;
    width: 32px;
    height: 32px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
}

.close-button:hover {
    color: #333;
    background-color: rgba(0, 0, 0, 0.05);
}

.modal-content.confirm-dialog {
    width: 400px;
}

.delete-button {
    padding: 8px 16px;
    background-color: #f44336;
    color: white;
    border: none;
    border-radius: 4px;
    cursor: pointer;
}

.delete-button:hover {
    background-color: #d32f2f;
}

.question-common-text {
    background: linear-gradient(135deg, #f0f7ff 0%, #e8f4fd 100%);
    border-left: 4px solid #4a90e2;
    padding: 16px 20px;
    margin: 0;
    border-bottom: 1px solid #e1e5e9;
    color: #2c3e50;
    font-size: 0.95rem;
    line-height: 1.6;

    @media (max-width: 768px) {
        padding: 12px 16px;
        font-size: 0.9rem;
    }
}

.question-common-text strong {
    color: #4a90e2;
    font-weight: 600;
    margin-right: 8px;
}

.ai-variant-button {
    background-color: #ffb300;
    color: #fff;
    border: none;
    border-radius: 4px;
    padding: 6px 12px;
    cursor: pointer;
    font-size: 0.95rem;
    margin-left: 8px;

    @media (max-width: 768px) {
        padding: 10px 16px;
        font-size: 1rem;
        border-radius: 6px;
        min-height: 44px;
        margin-left: 0;
        margin-top: 8px;
        font-weight: 500;
    }
}
.ai-variant-button:disabled {
    background-color: #ffe082;
    color: #888;
    cursor: not-allowed;
}

.edit-context-button {
    background-color: #4caf50;
    color: white;
    border: none;
    border-radius: 4px;
    padding: 6px 12px;
    cursor: pointer;
    font-size: 0.95rem;

    @media (max-width: 768px) {
        padding: 10px 16px;
        font-size: 1rem;
        border-radius: 6px;
        min-height: 44px;
        font-weight: 500;
    }
}

.edit-context-button:hover {
    background-color: #45a049;
}

/* Context modal textarea styling */
.modal-body textarea {
    width: 100%;
    min-height: 150px;
    padding: 12px;
    border: 1px solid #ddd;
    border-radius: 4px;
    margin-top: 8px;
    font-family: inherit;
    resize: vertical;
    box-sizing: border-box;
    transition: all 0.2s ease;

    @media (max-width: 768px) {
        min-height: 180px;
        padding: 16px;
        font-size: 1rem;
        line-height: 1.6;
        border-radius: 8px;
        border-width: 2px;
    }
}

.modal-body textarea:focus {
    border-color: #4a90e2;
    outline: none;
    box-shadow: 0 0 0 2px rgba(74, 144, 226, 0.2);

    @media (max-width: 768px) {
        box-shadow: 0 0 0 3px rgba(74, 144, 226, 0.25);
    }
}

.modal-body textarea:hover {
    border-color: #7bb3f0;
}
</style>
