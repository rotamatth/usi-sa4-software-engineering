<template>
    <div class="topic-page">
        <main class="main-content">
            <div class="content-wrapper">
                <div class="subtopics-container">
                    <div class="header-section">
                        <h1 class="topic-title">
                            <i class="pi pi-book"></i> {{ topicTitle }}
                        </h1>

                        <div class="filter-controls">
                            <div class="search-box">
                                <input
                                    v-model="searchQuery"
                                    type="text"
                                    placeholder="Search content..."
                                    @input="handleSearch"
                                />
                                <i class="pi pi-search search-icon"></i>
                            </div>
                            <button
                                @click="selectedFilter = 'all'"
                                :class="{ active: selectedFilter === 'all' }"
                            >
                                All Content
                            </button>
                            <button
                                @click="selectedFilter = 'material'"
                                :class="{
                                    active: selectedFilter === 'material',
                                }"
                            >
                                Materials
                            </button>
                            <button
                                @click="selectedFilter = 'exercise'"
                                :class="{
                                    active: selectedFilter === 'exercise',
                                }"
                            >
                                Exercises
                            </button>
                        </div>
                    </div>

                    <div v-if="loading" class="loading-message">
                        <div class="loading-spinner"></div>
                        <p>Loading content...</p>
                    </div>

                    <div v-else-if="error" class="error-message">
                        <p>{{ error }}</p>
                        <button @click="loadItems" class="retry-button">
                            Retry
                        </button>
                    </div>

                    <div v-else class="subtopics-list">
                        <Subtopic
                            v-for="item in filteredItems"
                            :key="item.id"
                            :id="item.id"
                            :title="item.title"
                            :type="item.type"
                            :category="item.category"
                            :progress="item.progress"
                            :draft="item.draft"
                            :description="item.description"
                            :content="item.content"
                            :content-type="item.contentType"
                            :start-time="item.startTime"
                            :end-time="item.endTime"
                            @click="selectSubtopic(item)"
                        />
                    </div>

                    <div
                        v-if="!loading && !error && filteredItems.length === 0"
                        class="no-results"
                    >
                        <i class="pi pi-search"></i>
                        <p>No content available for this topic</p>
                    </div>
                </div>
            </div>
        </main>

        <!-- Fullscreen Reading Mode -->
        <div v-if="showViewModal" class="reading-mode">
            <div class="reading-header">
                <div class="header-left">
                    <button class="back-button" @click="closeViewModal">
                        <i class="pi pi-arrow-left"></i>
                    </button>
                    <h1 class="reading-title">{{ selectedItem?.title }}</h1>
                </div>
                <div class="header-right">
                    <button class="close-button" @click="closeViewModal">
                        <i class="pi pi-times"></i>
                    </button>
                </div>
            </div>
            <div class="reading-content">
                <div class="content-wrapper">
                    <div class="material-description">
                        {{ selectedItem?.description }}
                    </div>
                    <div
                        class="material-content"
                        v-html="formatContent(selectedItem?.content)"
                    ></div>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
import NavigationBar from "../components/NavigationBar.vue";
import Subtopic from "../components/Subtopic.vue";
import { useTopicsStore } from "@/stores/topics";
import { useUsersStore } from "@/stores/users";
import { onMounted, ref, computed } from "vue";
import { useRoute, useRouter } from "vue-router";

export default {
    components: {
        NavigationBar,
        Subtopic,
    },
    setup() {
        const route = useRoute();
        const router = useRouter();
        const topicId = route.params.topicId;
        const topicTitle = ref("");
        const items = ref([]);
        const loading = ref(true);
        const error = ref(null);
        const currentUserId = ref(null);
        const showViewModal = ref(false);
        const selectedItem = ref(null);
        const selectedFilter = ref("all");
        const searchQuery = ref("");

        const loadResources = async () => {
            try {
                loading.value = true;
                error.value = null;

                // 1. Fetch current user ID
                const userRes = await fetch(
                    `${import.meta.env.VITE_BACKEND_BASE_URL}/users/login`,
                    {
                        credentials: "include",
                    }
                );
                if (!userRes.ok) throw new Error("Failed to fetch user data");
                const [userData] = await userRes.json();
                currentUserId.value = userData.id;

                // 2. Parallel fetching of topic metadata, materials, and exercises
                const [topicRes, materialsRes, exercisesRes] =
                    await Promise.all([
                        fetch(`${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}`, {
                            credentials: "include",
                        }),
                        fetch(
                            `${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/materials`,
                            { credentials: "include" }
                        ),
                        fetch(
                            `${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topicId}/exercises`,
                            { credentials: "include" }
                        ),
                    ]);

                console.log("topicRes", topicRes);
                console.log("materialsRes", materialsRes);
                console.log("exercisesRes", exercisesRes);

                // 3. Handle topic metadata
                if (!topicRes.ok)
                    throw new Error("Failed to load topic details");
                const topicData = await topicRes.json();
                topicTitle.value = topicData.name;

                // 4. Process materials response
                const materials = materialsRes.ok
                    ? await materialsRes.json()
                    : [];

                // 5. Process exercises response
                const rawExercises = exercisesRes.ok
                    ? await exercisesRes.json()
                    : [];

                console.log("materials", materials);
                console.log("rawExercises", rawExercises);
                // 6. Fetch completed exercises
                const completedRes = await fetch(
                    `${import.meta.env.VITE_BACKEND_BASE_URL}/exercises/completed/${currentUserId.value}`,
                    { credentials: "include" }
                );
                const completedExercises = completedRes.ok
                    ? await completedRes.json()
                    : [];

                console.log("completedExercises", completedExercises);

                // 7. Transform and merge data
                items.value = [
                    ...materials.map((material) => ({
                        id: material.id,
                        title: material.title,
                        description: material.description,
                        type: "material",
                        progress: 0,
                        content: material.content,
                        contentType: material.contentType,
                    })),
                    ...rawExercises
                        .filter((exercise) => !exercise.draft)
                        .map((exercise) => ({
                            id: exercise.id,
                            title: exercise.title,
                            description: exercise.description,
                            type: "exercise",
                            draft: exercise.draft,
                            progress: completedExercises.some(
                                (ce) => ce.id === exercise.id
                            )
                                ? 100
                                : 0,
                            startTime: exercise.startTime,
                            endTime: exercise.endTime,
                        })),
                ];
            } catch (err) {
                error.value = `Loading failed: ${err.message}`;
                console.error("Data loading error:", err);
            } finally {
                loading.value = false;
            }
        };

        console.log("items", items.value);

        const formatContent = (content) => {
            if (!content) return "";

            // URL regex pattern, matches links starting with http and https
            const urlRegex = /(https?:\/\/[^\s]+)/g;

            // Convert links to HTML links
            return content.replace(urlRegex, (url) => {
                // Ensure URL starts with http or https
                const fullUrl = url.startsWith("http") ? url : `https://${url}`;
                return `<a href="${fullUrl}" target="_blank" rel="noopener noreferrer" class="content-link">${url}</a>`;
            });
        };

        const handleItemSelection = async (item) => {
            // If the exercise is a draft, do not execute the jump
            if (item.type === "exercise" && item.draft) {
                return;
            }
            // Prevent navigation if exercise has not started yet
            if (item.type === "exercise" && !hasStarted(item)) {
                return;
            }

            if (item.type === "material") {
                // Navigate to MaterialDetailView
                router.push({
                    name: "MaterialDetailView",
                    params: {
                        materialId: item.id,
                        contentType: item.contentType,
                        content: item.content,
                    },
                });
            } else if (item.type === "exercise") {
                // navigate to the attempts list page for this exercise
                router.push(`/exercises/${item.id}/attempts`);
            }
        };

        const closeViewModal = () => {
            showViewModal.value = false;
            selectedItem.value = null;
            document.body.style.overflow = "auto";
        };

        const filteredItems = computed(() => {
            let filtered = items.value;
            
            // First apply type filtering
            if (selectedFilter.value !== 'all') {
                filtered = filtered.filter(item => item.type === selectedFilter.value);
            }
            
            // Then apply search filtering
            if (searchQuery.value.trim()) {
                const query = searchQuery.value.toLowerCase().trim();
                filtered = filtered.filter(item => 
                    item.title.toLowerCase().includes(query) ||
                    item.description.toLowerCase().includes(query)
                );
            }
            
            return filtered;
        });

        const handleSearch = () => {
            // Additional search logic can be added here, such as debouncing
        };

        const hasStarted = (item) => {
            if (item.type !== "exercise" || !item.startTime) return true;
            return new Date(item.startTime) <= new Date();
        };

        onMounted(loadResources);

        return {
            topicTitle,
            items,
            loading,
            error,
            selectSubtopic: handleItemSelection,
            showViewModal,
            selectedItem,
            closeViewModal,
            formatContent,
            selectedFilter,
            filteredItems,
            hasStarted,
            searchQuery,
            handleSearch
        };
    },
};
</script>

<style scoped>
.topic-page {
    display: flex;
    min-height: 100vh;
    background-color: #f8f9fa;
    background-image: linear-gradient(to bottom right, #f8f9fa, #e9ecef);
    font-family: "Helvetica Neue", Arial, sans-serif;
}

.filter-controls {
    margin: 20px 0;
    display: flex;
    gap: 10px;
    justify-content: center;
    align-items: center;
    flex-wrap: wrap;
}

.search-box {
    position: relative;
    margin-right: 10px;
}

.search-box input {
    padding: 8px 16px;
    padding-right: 40px;
    border: 1px solid #e0e0e0;
    border-radius: 20px;
    width: 250px;
    font-size: 14px;
    transition: all 0.3s ease;
}

.search-box input:focus {
    outline: none;
    border-color: #4a90e2;
    box-shadow: 0 0 0 2px rgba(74, 144, 226, 0.1);
}

.search-icon {
    position: absolute;
    right: 12px;
    top: 50%;
    transform: translateY(-50%);
    color: #6c757d;
    font-size: 14px;
}

.filter-controls button {
    padding: 8px 16px;
    border: 1px solid #e0e0e0;
    border-radius: 20px;
    background: white;
    cursor: pointer;
    transition: all 0.3s ease;
}

.filter-controls button.active {
    background: #4a90e2;
    color: white;
    border-color: #4a90e2;
}

/* Filter button hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .filter-controls button:hover:not(.active) {
        background: #f0f0f0;
    }
}

/* Ensure filter buttons don't retain focus/hover on touch devices */
@media (hover: none) and (pointer: coarse) {
    .filter-controls button:focus {
        outline: none;
        background: white;
    }

    .filter-controls button.active:focus {
        background: #4a90e2;
        color: white;
    }

    .filter-controls button:active {
        background: #e6e6e6;
        transform: scale(0.98);
        transition: all 0.1s ease;
    }

    .filter-controls button.active:active {
        background: #3a7bc8;
    }
}

.main-content {
    flex: 1;
    height: calc(100vh - 80px);
    overflow-y: auto;
    position: relative;
    padding: 20px 0;
}

.content-wrapper {
    max-width: 1200px;
    margin: 0 auto;
    padding: 30px 40px;
}

.header-section {
    margin-bottom: 40px;
    text-align: center;
    position: relative;
}

.topic-title {
    font-size: 36px;
    margin-bottom: 15px;
    color: #2c3e50;
    font-weight: 700;
    letter-spacing: 0.5px;
    position: relative;
    display: inline-block;
    padding-bottom: 15px;
}

.topic-title::after {
    content: "";
    position: absolute;
    bottom: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 60px;
    height: 4px;
    background: linear-gradient(to right, #0066cc, #0099ff);
    border-radius: 2px;
}

.subtopics-list {
    display: flex;
    flex-wrap: wrap;
    gap: 40px;
    margin-bottom: 50px;
    padding: 10px;
    animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
    from {
        opacity: 0;
        transform: translateY(20px);
    }

    to {
        opacity: 1;
        transform: translateY(0);
    }
}

:deep(.subtopic-wrapper) {
    width: calc(33.333% - 30px);
    box-sizing: border-box;
}

:deep(.subtopic-card) {
    padding: 28px;
    border-radius: 16px;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
    transition: transform 0.3s ease, box-shadow 0.3s ease;
    background-color: white;
    height: 100%;
    display: flex;
    flex-direction: column;
}

/* Hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    :deep(.subtopic-card:hover) {
        transform: translateY(-5px);
        box-shadow: 0 12px 30px rgba(0, 0, 0, 0.1);
    }
}

:deep(.subtopic-title) {
    font-size: 18px;
    margin-bottom: 12px;
    font-weight: 600;
    color: #2c3e50;
}

:deep(.subtopic-type),
:deep(.subtopic-category) {
    margin-bottom: 10px;
    color: #6c757d;
    display: flex;
    align-items: center;
    gap: 8px;
}

:deep(.subtopic-progress) {
    margin-top: 15px;
}

.no-results {
    text-align: center;
    padding: 40px 0;
    color: #6c757d;
    animation: fadeIn 0.5s ease-out;
}

.no-results i {
    font-size: 48px;
    margin-bottom: 16px;
    opacity: 0.5;
}

/* basic responsive layout */

@media (max-width: 768px) {
    .header-section {
        margin-bottom: 20px;
    }

    .topic-title {
        font-size: 28px;
    }

    .filter-controls {
        flex-direction: column;
        align-items: stretch;
    }
    
    .search-box {
        margin-right: 0;
        margin-bottom: 10px;
        width: 100%;
        box-sizing: border-box;
    }
    
    .search-box input {
        width: 100%;
        box-sizing: border-box;
    }

    .filter-controls button {
        padding: 6px 12px;
        font-size: 14px;
    }

    :deep(.subtopic-wrapper) {
        width: calc(50% - 15px); /* change to two columns layout */
    }

    .subtopics-list {
        gap: 20px;
    }
}

@media (max-width: 480px) {
    .content-wrapper {
        padding: 15px;
    }

    .topic-title {
        font-size: 24px;
    }

    .header-section {
        padding: 15px 0;
    }

    .filter-controls {
        width: 100%;
        justify-content: center;
        gap: 10px;
        margin: 20px 0;
    }

    .filter-controls button {
        width: auto;
        flex-grow: 1;
        margin: 0 5px;
    }
    
    /* Specific adjustments for search box on very small screens */
    .filter-controls .search-box {
        width: 100%; /* Make search box take full width */
        margin-right: 0; /* Remove any right margin */
        margin-bottom: 15px; /* Add space below search box */
        flex-basis: 100%; /* Force search box to its own row */
    }

    .filter-controls .search-box input {
        width: 100%; 
        box-sizing: border-box;
        padding-right: 30px; 
    }

    :deep(.subtopic-wrapper) {
        width: 100%; /* change to one column layout */
    }

    .subtopics-list {
        gap: 15px;
    }
}

    /* reading mode responsive layout */
.reading-mode {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-color: #ffffff;
    z-index: 1000;
    display: flex;
    flex-direction: column;
    animation: fadeIn 0.3s ease-out;
}

.reading-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px 40px;
    background-color: #ffffff;
    border-bottom: 1px solid #e0e0e0;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-left {
    display: flex;
    align-items: center;
    gap: 20px;
}

.back-button {
    background: none;
    border: none;
    font-size: 20px;
    color: #2c3e50;
    cursor: pointer;
    padding: 8px;
    border-radius: 50%;
    transition: all 0.3s ease;
}

/* Back button hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .back-button:hover {
        background-color: #f8f9fa;
        transform: translateX(-2px);
    }
}

.reading-title {
    margin: 0;
    font-size: 24px;
    color: #2c3e50;
    font-weight: 600;
}

.header-right {
    display: flex;
    align-items: center;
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

/* Close button hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .close-button:hover {
        background-color: #f8f9fa;
        color: #dc3545;
    }
}

.reading-content {
    flex: 1;
    overflow-y: auto;
    padding: 40px 0;
    background-color: #f8f9fa;
}

.reading-content .content-wrapper {
    max-width: 800px;
    margin: 0 auto;
    padding: 0 40px;
}

.material-description {
    font-size: 18px;
    color: #6c757d;
    margin-bottom: 30px;
    line-height: 1.6;
}

.material-content {
    font-size: 16px;
    line-height: 1.8;
    color: #2c3e50;
    white-space: pre-wrap;
    word-break: break-word;
}

.content-link {
    color: #0066cc;
    text-decoration: none;
    border-bottom: 1px solid rgba(0, 102, 204, 0.2);
    transition: all 0.3s ease;
}

/* Content link hover effects only on non-touch devices */
@media (hover: hover) and (pointer: fine) {
    .content-link:hover {
        color: #0055aa;
        border-bottom-color: #0055aa;
    }
}

</style>
