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
                <h3>
                    Question {{ index + 1 }} ({{
                        getQuestionTypeLabel(question.questionType)
                    }})
                </h3>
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
                <strong>Context:</strong> {{ question.commonText }}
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
            <select v-model="newQuestion.questionType" id="questionType">
                <option value="MULTIPLE_CHOICE">Multiple Choice</option>
                <option value="TRUE_FALSE">True/False</option>
                <option value="SHORT_ANSWER">Short Answer</option>
            </select>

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
                <select
                    v-model="newQuestion.correctAnswerValue"
                    id="correctAnswerValue"
                >
                    <option :value="true">True</option>
                    <option :value="false">False</option>
                </select>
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
                        <select
                            v-model="variantForm.correctAnswerValue"
                            id="variantCorrectAnswerValue"
                        >
                            <option :value="true">True</option>
                            <option :value="false">False</option>
                        </select>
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
                    <p>
                        Edit context for question
                        {{ selectedQuestionIndex + 1 }}
                    </p>
                    <label for="contextText">Context:</label>
                    <VueEditor
                        v-model="editingContextText"
                        id="contextText"
                        placeholder="Enter the context for this question"
                        useCustomImageHandler
                        @image-added="handleImageAdded"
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
import { VueEditor } from "vue3-editor";
import { useExerciseStore } from "@/stores/exercise.js";

export default {
    name: "ExerciseEditView",
    components: {
        MultipleChoiceQuestionPreview,
        TrueFalseQuestionPreview,
        ShortAnswerQuestionPreview,
        VariantButton,
        VueEditor, // Added VueEditor from vue3-editor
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
        };
    },
    created() {
        this.fetchExercise();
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
            window.location.href = "http://localhost:3000/teacher/exercises";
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
                        const latestVariantIndex =
                            latestQuestionData.variants.length - 1;

                        // If the latest variant index is valid, update the active variant index
                        if (latestVariantIndex >= 0) {
                            this.activeVariantIndices[questionIndex] =
                                latestVariantIndex;
                            console.log(
                                "Updated active variant index to latest variant:",
                                latestVariantIndex
                            );
                        } else {
                            console.warn(
                                "Latest variant index is not valid, keeping current selection"
                            );
                        }
                    } catch (error) {
                        console.error("Failed to save variant:", error);
                        alert("Failed to save variant: " + error.message);
                    }
                }
            } catch (error) {
                console.error("Failed to generate AI variant:", error);
                alert("Failed to generate AI variant: " + error.message);
            } finally {
                this.aiVariantLoading[questionIndex] = false;
                // Log the diagnostic info object to the console
                console.log("AI Variant Diagnostic Info:", diagnosticInfo);
            }
        },
        handleImageAdded: async function (
            // Changed to async function
            file,
            Editor,
            cursorLocation,
            resetUploader
        ) {
            const formData = new FormData();
            formData.append("image", file);

            try {
                const response = await fetch(
                    "http://localhost:8080/images/storeImage", // Updated backend API endpoint for storing
                    {
                        method: "POST",
                        body: formData,
                        credentials: "include",
                    }
                );

                if (!response.ok) {
                    const errorData = await response.text();
                    throw new Error(
                        `Image upload failed with status: ${response.status}. ${errorData}`
                    );
                }

                const imagePathFromServer = await response.text(); // Backend returns the image path e.g., "/images/actualId"

                // Construct the URL to display the image using the path from the server
                const imageUrl = `http://localhost:8080${imagePathFromServer}`; // Corrected URL construction

                Editor.insertEmbed(cursorLocation, "image", imageUrl);
                resetUploader();
            } catch (err) {
                console.error("Image upload failed:", err);
                alert("Image upload failed. Please try again. " + err.message);
                resetUploader();
            }
        },
        async saveContext() {
            const questionIndex = this.selectedQuestionIndex;
            const updatedCommonText = this.editingContextText.trim();

            // Only proceed if there is a change in the common text
            if (this.currentCommonText !== updatedCommonText) {
                try {
                    const url = `http://localhost:8080/exercises/${
                        this.exercise.id
                    }/${questionIndex}/setCommonText?commonText=${encodeURIComponent(
                        updatedCommonText
                    )}`;
                    const response = await fetch(url, {
                        method: "POST",
                        credentials: "include",
                    });

                    if (!response.ok) {
                        const errorData = await response.text();
                        throw new Error(
                            `Failed to set context: ${response.status} ${errorData}`
                        );
                    }

                    // Update local state
                    this.exercise.questions[questionIndex].commonText =
                        updatedCommonText;

                    // Update currentCommonText to reflect the saved state
                    this.currentCommonText = updatedCommonText;

                    this.closeEditContextModal();
                } catch (error) {
                    console.error("Failed to save context:", error);
                    alert("Failed to save context: " + error.message);
                }
            } else {
                // If there is no change, just close the modal
                this.closeEditContextModal();
            }
        },
        openEditContextModal(questionIndex) {
            this.selectedQuestionIndex = questionIndex;
            this.currentCommonText =
                this.exercise.questions[questionIndex].commonText || "";
            this.editingContextText = this.currentCommonText; // Initialize with current common text
            this.showEditContextModal = true;
        },
        closeEditContextModal() {
            this.showEditContextModal = false;
            this.selectedQuestionIndex = -1;
        },
    },
};
</script>

<style scoped>
.exercise-edit-container {
    max-width: 800px;
    margin: 0 auto;
    padding: 20px;
    background-color: #fff;
    border-radius: 8px;
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
}

.header h1 {
    font-size: 24px;
    margin: 0;
}

.exit-button {
    padding: 10px 15px;
    font-size: 16px;
    color: #fff;
    background-color: #007bff;
    border: none;
    border-radius: 4px;
    cursor: pointer;
}

.exercise-details {
    margin-bottom: 30px;
}

.exercise-details h2 {
    font-size: 20px;
    margin-bottom: 10px;
}

.input-group {
    display: flex;
    align-items: center;
    margin-bottom: 15px;
}

.input-group input,
.input-group textarea,
.input-group select {
    flex: 1;
    padding: 10px;
    font-size: 16px;
    border: 1px solid #ccc;
    border-radius: 4px;
    margin-right: 10px;
}

.input-group textarea {
    resize: vertical;
}

.revert-button {
    padding: 10px 15px;
    font-size: 16px;
    color: #333;
    background-color: #f1f1f1;
    border: 1px solid #ccc;
    border-radius: 4px;
    cursor: pointer;
}

.nav-button {
    padding: 10px 15px;
    font-size: 16px;
    color: #fff;
    background-color: #28a745;
    border: none;
    border-radius: 4px;
    cursor: pointer;
}

h2 {
    font-size: 18px;
    margin: 20px 0 10px;
}

.question-item {
    background-color: #f9f9f9;
    padding: 15px;
    border: 1px solid #ddd;
    border-radius: 4px;
    margin-bottom: 10px;
}

.question-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;
}

.question-header h3 {
    font-size: 16px;
    margin: 0;
}

.question-actions {
    display: flex;
    gap: 10px;
}

.edit-context-button,
.remove-option-button {
    padding: 8px 12px;
    font-size: 14px;
    color: #fff;
    background-color: #007bff;
    border: none;
    border-radius: 4px;
    cursor: pointer;
}

.ai-variant-button {
    padding: 8px 12px;
    font-size: 14px;
    color: #fff;
    background-color: #17a2b8;
    border: none;
    border-radius: 4px;
    cursor: pointer;
}

.question-common-text {
    font-size: 14px;
    color: #555;
    margin-bottom: 10px;
}

.question-body {
    margin-top: 10px;
}

.new-question-form {
    background-color: #f9f9f9;
    padding: 15px;
    border: 1px solid #ddd;
    border-radius: 4px;
    margin-bottom: 20px;
}

.option-item {
    display: flex;
    align-items: center;
    margin-bottom: 10px;
}

.custom-checkbox {
    display: inline-block;
    width: 20px;
    height: 20px;
    border: 1px solid #007bff;
    border-radius: 3px;
    margin-right: 10px;
    position: relative;
}

.custom-checkbox input {
    display: none;
}

.checkmark {
    display: block;
    width: 100%;
    height: 100%;
    background-color: #007bff;
    border-radius: 3px;
    position: absolute;
    top: 0;
    left: 0;
    opacity: 0;
    transition: opacity 0.2s;
}

.custom-checkbox input:checked + .checkmark {
    opacity: 1;
}

.modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-color: rgba(0, 0, 0, 0.7);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 1000;
}

.modal-content {
    background-color: #fff;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
    max-width: 500px;
    width: 100%;
}

.modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
}

.modal-header h3 {
    font-size: 18px;
    margin: 0;
}

.close-button {
    background: none;
    border: none;
    font-size: 18px;
    color: #333;
    cursor: pointer;
}

.modal-body {
    margin-bottom: 15px;
}

.modal-footer {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
}

.cancel-button,
.submit-button,
.delete-button {
    padding: 10px 15px;
    font-size: 16px;
    color: #fff;
    border: none;
    border-radius: 4px;
    cursor: pointer;
}

.cancel-button {
    background-color: #6c757d;
}

.submit-button {
    background-color: #28a745;
}

.delete-button {
    background-color: #dc3545;
}
</style>
