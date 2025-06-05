<template>
    <div v-if="show" class="modal-overlay">
        <div class="modal-content">
            <div class="modal-header">
                <h2>{{ isEditing ? "Edit Material" : "Add New Material" }}</h2>
                <button class="close-button" @click="closeModal">
                    <i class="pi pi-times"></i>
                </button>
            </div>
            <div class="modal-body">
                <form @submit.prevent="submitMaterial">
                    <div v-if="isMaterialPage && !isEditing" class="form-group">
                        <label for="topic">Topic</label>
                        <div class="custom-dropdown" :class="{ 'open': dropdownOpen }">
                            <div class="dropdown-trigger" @click="toggleDropdown">
                                <span class="dropdown-text">
                                    {{ getSelectedTopicName() || 'Select a topic' }}
                                </span>
                                <i class="pi pi-chevron-down dropdown-arrow"></i>
                            </div>
                            <div v-if="dropdownOpen" class="dropdown-menu">
                                <div
                                    v-for="topic in topics"
                                    :key="topic.id"
                                    class="dropdown-item"
                                    @click="selectTopic(topic)"
                                    :class="{ 'selected': material.topicId === topic.id }"
                                >
                                    {{ topic.name }}
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="form-group">
                        <label for="title">Title</label>
                        <input
                            id="title"
                            v-model="material.title"
                            type="text"
                            required
                            placeholder="Enter material title"
                        />
                    </div>
                    <div class="form-group">
                        <label for="description">Description</label>
                        <textarea
                            id="description"
                            v-model="material.description"
                            rows="3"
                            placeholder="Enter material description"
                        ></textarea>
                    </div>
                    <div class="form-group">
                        <label>Content Type</label>
                        <div class="content-type-toggle">
                            <button
                                type="button"
                                :class="{
                                    active: material.contentType === 'url2',
                                }"
                                @click="material.contentType = 'url2'"
                            >
                                URL
                            </button>
                            <button
                                type="button"
                                :class="{
                                    active: material.contentType === 'file',
                                }"
                                @click="material.contentType = 'file'"
                            >
                                File
                            </button>
                        </div>
                        <div v-if="isEditing" class="content-type-warning">
                            <p
                                v-if="material.contentType === 'url2'"
                                class="warning-text"
                            >
                                ⚠️ Leave the URL field empty to keep the current
                                URL. Adding a new URL will replace the existing
                                one.
                            </p>
                            <p
                                v-if="material.contentType === 'file'"
                                class="warning-text"
                            >
                                ⚠️ Don't upload a new file if you want to keep
                                the current one. Uploading a new file will
                                replace the existing one.
                            </p>
                        </div>
                    </div>
                    <div
                        v-if="material.contentType === 'url2'"
                        class="form-group"
                    >
                        <label for="content">Content (URL)</label>
                        <input
                            id="content"
                            v-model="material.url"
                            type="url"
                            :placeholder="
                                isEditing
                                    ? 'Leave empty if you want to keep the current URL'
                                    : 'Enter the URL for your material'
                            "
                            @input="validateUrl"
                        />
                        <span v-if="urlError" class="error-message">{{
                            urlError
                        }}</span>
                    </div>
                    <div
                        v-if="material.contentType === 'file'"
                        class="form-group"
                    >
                        <label for="file">Upload File (.pdf or .md)</label>
                        <input
                            id="file"
                            type="file"
                            @change="handleFileUpload"
                            accept=".pdf, .md"
                        />
                    </div>
                    <div class="form-actions">
                        <button
                            type="button"
                            class="cancel-button"
                            @click="closeModal"
                        >
                            Cancel
                        </button>
                        <button
                            type="submit"
                            class="submit-button"
                            :disabled="
                                !isEditing &&
                                (isLoading ||
                                    !material.title ||
                                    (!material.file && !material.url))
                            "
                        >
                            {{
                                isLoading
                                    ? isEditing
                                        ? "Saving..."
                                        : "Adding..."
                                    : isEditing
                                    ? "Save Changes"
                                    : "Add"
                            }}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</template>

<script>
export default {
    name: "MaterialModal",
    props: {
        show: {
            type: Boolean,
            required: true,
        },
        isEditing: {
            type: Boolean,
            default: false,
        },
        material: {
            type: Object,
            required: true,
        },
        topics: {
            type: Array,
            required: false,
        },
        isLoading: {
            type: Boolean,
            default: false,
        },
        isMaterialPage: {
            type: Boolean,
            default: false,
        },
    },
    emits: ["close", "submit"],
    data() {
        return {
            urlError: null,
            dropdownOpen: false,
        };
    },
    mounted() {
        document.addEventListener('click', this.closeDropdownOnClickOutside);
    },
    beforeUnmount() {
        document.removeEventListener('click', this.closeDropdownOnClickOutside);
    },
    methods: {
        closeModal() {
            this.$emit("close");
        },
        submitMaterial() {
            if (this.material.contentType === "url2" && this.urlError) {
                return;
            }
            this.$emit("submit", this.material);
        },
        handleFileUpload(event) {
            const file = event.target.files[0];
            if (file) {
                this.material.file = file;
            }
        },
        validateUrl() {
            if (!this.material.url) {
                this.urlError = null;
                return;
            }
            try {
                const url = new URL(this.material.url);
                if (!["https:"].includes(url.protocol)) {
                    this.urlError = "URL must use HTTPS protocol";
                    return;
                }
                this.urlError = null;
            } catch (err) {
                this.urlError = "Please enter a valid URL";
            }
        },
        toggleDropdown() {
            this.dropdownOpen = !this.dropdownOpen;
        },
        selectTopic(topic) {
            this.material.topicId = topic.id;
            this.dropdownOpen = false;
        },
        getSelectedTopicName() {
            if (!this.material.topicId || !this.topics) return '';
            const selectedTopic = this.topics.find(topic => topic.id === this.material.topicId);
            return selectedTopic ? selectedTopic.name : '';
        },
        closeDropdownOnClickOutside(event) {
            const dropdown = event.target.closest('.custom-dropdown');
            if (!dropdown) {
                this.dropdownOpen = false;
            }
        },
    },
};
</script>

<style scoped>
.modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-color: rgba(0, 0, 0, 0.5);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 1000;
}

.modal-content {
    background-color: white;
    padding: 30px;
    border-radius: 16px;
    width: 90%;
    max-width: 500px;
    box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
}

.modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
}

.modal-header h2 {
    margin: 0;
    color: #2b2d42;
    font-size: 24px;
}

.close-button {
    background: none;
    border: none;
    font-size: 20px;
    color: #6c757d;
    cursor: pointer;
    padding: 8px;
    border-radius: 50%;
    transition: all 0.3s ease;
}

.close-button:hover {
    background-color: #f8f9fa;
    color: #dc3545;
}

.form-group {
    margin-bottom: 20px;
}

.form-group label {
    display: block;
    margin-bottom: 8px;
    font-weight: 600;
    color: #495057;
}

.form-group input,
.form-group textarea,
.form-group select {
    width: 100%;
    padding: 12px;
    border: 1px solid #ced4da;
    border-radius: 8px;
    font-size: 16px;
    transition: border-color 0.3s ease;
    box-sizing: border-box;
    min-height: 48px;
}

.form-group textarea {
    min-height: 80px;
    resize: vertical;
}

.form-group input:focus,
.form-group textarea:focus,
.form-group select:focus {
    outline: none;
    border-color: #4361ee;
    box-shadow: 0 0 0 3px rgba(67, 97, 238, 0.1);
}

.form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    margin-top: 30px;
}

.cancel-button {
    background-color: #e9ecef;
    color: #495057;
    border: none;
    padding: 10px 20px;
    border-radius: 8px;
    cursor: pointer;
    font-weight: 600;
    transition: all 0.3s ease;
}

.cancel-button:hover {
    background-color: #dee2e6;
}

.submit-button {
    background-color: #4361ee;
    color: white;
    border: none;
    padding: 10px 20px;
    border-radius: 8px;
    cursor: pointer;
    font-weight: 600;
    transition: all 0.3s ease;
}

.submit-button:hover {
    background-color: #3a0ca3;
    transform: translateY(-2px);
}

.content-type-toggle {
    display: flex;
    gap: 10px;
    margin-top: 10px;
}

.content-type-toggle button {
    flex: 1;
    padding: 10px 20px;
    border: 1px solid #ced4da;
    border-radius: 8px;
    background-color: #f8f9fa;
    color: #495057;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s ease;
}

.content-type-toggle button.active {
    background-color: #4361ee;
    color: white;
    border-color: #4361ee;
}

.content-type-toggle button:hover {
    background-color: #e2e6ea;
    color: #495057;
}

.error-message {
    color: #dc3545;
    font-size: 14px;
    margin-top: 8px;
}

.content-type-warning {
    margin-top: 10px;
}

.warning-text {
    color: #dc3545;
    font-size: 14px;
}

/* Custom Dropdown Styles */
.custom-dropdown {
    position: relative;
    width: 100%;
}

.dropdown-trigger {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px;
    background: white;
    border: 1px solid #ced4da;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
    font-size: 16px;
    width: 100%;
    box-sizing: border-box;
}

.dropdown-trigger:hover {
    border-color: #4361ee;
}

.dropdown-trigger.open {
    border-color: #4361ee;
    border-bottom-left-radius: 0;
    border-bottom-right-radius: 0;
}

.dropdown-text {
    color: #2b2d42;
    font-weight: 500;
}

.dropdown-arrow {
    color: #6c757d;
    transition: transform 0.3s ease;
    font-size: 0.8rem;
}

.custom-dropdown.open .dropdown-arrow {
    transform: rotate(180deg);
}

.dropdown-menu {
    position: absolute;
    top: 100%;
    left: 0;
    right: 0;
    background: white;
    border: 1px solid #4361ee;
    border-top: none;
    border-radius: 0 0 8px 8px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    z-index: 100;
    max-height: 200px;
    overflow-y: auto;
}

.dropdown-item {
    padding: 12px;
    cursor: pointer;
    transition: background-color 0.2s ease;
    font-size: 16px;
    color: #2b2d42;
}

.dropdown-item:hover {
    background-color: #f8f9fa;
}

.dropdown-item.selected {
    background-color: #4361ee;
    color: white;
}
</style>
