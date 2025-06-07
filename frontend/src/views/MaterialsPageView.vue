<template>
    <div class="resources-page">
        <main class="main-content">
            <div class="content-wrapper">
                <div class="resources-container">
                    <div class="header-section">
                        <h1 class="page-title">Materials</h1>
                    </div>

                    <div class="sections-container">
                        <section
                            v-for="topic in topics"
                            :key="topic.id"
                            class="resource-section"
                        >
                            <h2 class="section-title">{{ topic.name }}</h2>
                            <div class="resource-table">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>Resource</th>
                                            <th>Description</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <tr
                                            v-for="material in getMaterialsByTopic(
                                                topic.id
                                            )"
                                            :key="material.id"
                                        >
                                            <td class="resource-name">
                                                <i
                                                    :class="
                                                        getResourceIcon(
                                                            material.icon
                                                        )
                                                    "
                                                ></i>
                                                {{ material.title }}
                                            </td>
                                            <td>{{ material.description }}</td>
                                            <td class="actions">
                                                <button
                                                    class="view-button"
                                                    @click="
                                                        viewMaterial(material)
                                                    "
                                                >
                                                    <i class="pi pi-eye"></i>
                                                </button>
                                            </td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                        </section>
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
                    <h1 class="reading-title">{{ selectedMaterial?.title }}</h1>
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
                        {{ selectedMaterial?.description }}
                    </div>
                    <div
                        class="material-content"
                        v-html="formatContent(selectedMaterial?.content)"
                    ></div>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
import { useTopicsStore } from "@/stores/topics";
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
export default {
    name: "MaterialsPageView",
    setup() {
        const topicsStore = useTopicsStore();
        const materialsByTopic = ref({});
        const showViewModal = ref(false);
        const selectedMaterial = ref(null);
        const router = useRouter();

        onMounted(async () => {
            await topicsStore.fetchTopics();
            // Fetch materials for each topic
            const materialsPromises = topicsStore.topics.map(async (topic) => {
                const response = await fetch(
                    `${import.meta.env.VITE_BACKEND_BASE_URL}/topics/${topic.id}/materials`,
                    { credentials: "include" }
                );
                if (response.ok) {
                    const materials = await response.json();
                    materialsByTopic.value[topic.id] = materials;
                    console.log("Topics:", topicsStore.topics);
                    console.log("Materials by topic:", topicsStore.materials);
                }
            });
            await Promise.all(materialsPromises);
        });

        const getMaterialsByTopic = (topicId) => {
            return materialsByTopic.value[topicId] || [];
        };

        const getResourceIcon = (icon) => {
            const icons = {
                pdf: "pi-file-pdf",
                video: "pi-video",
                document: "pi-file",
                default: "pi-file",
            };
            return `pi ${icons[icon] || icons.default}`;
        };

        const viewMaterial = (material) => {
            router.push({
                name: "MaterialDetailView",
                params: {
                    materialId: material.id,
                    contentType: material.contentType,
                    content: material.content,
                },
            });
        };

        const closeViewModal = () => {
            showViewModal.value = false;
            selectedMaterial.value = null;
            // Restore scrolling
            document.body.style.overflow = "auto";
        };

        const formatContent = (content) => {
            if (!content) return "";

            // URL regex, match http and https links
            const urlRegex = /(https?:\/\/[^\s]+)/g;

            // Convert links to HTML links
            return content.replace(urlRegex, (url) => {
                // Ensure URL starts with http or https
                const fullUrl = url.startsWith("http") ? url : `https://${url}`;
                return `<a href="${fullUrl}" target="_blank" rel="noopener noreferrer" class="content-link">${url}</a>`;
            });
        };

        return {
            topics: topicsStore.topics,
            getMaterialsByTopic,
            getResourceIcon,
            viewMaterial,
            loading: topicsStore.loading,
            error: topicsStore.error,
            showViewModal,
            selectedMaterial,
            closeViewModal,
            formatContent,
        };
    },
};
</script>

<style scoped>
.resources-page {
    display: flex;
    min-height: 100vh;
    background-color: #f8f9fa;
    background-image: linear-gradient(to bottom right, #f8f9fa, #e9ecef);
    font-family: "Helvetica Neue", Arial, sans-serif;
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

.page-title i {
    font-size: 32px;
    color: #0066cc;
    margin-right: 12px;
    vertical-align: middle;
}

.sections-container {
    display: flex;
    flex-direction: column;
    gap: 40px;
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

.resource-section {
    background-color: white;
    border-radius: 16px;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
    overflow: hidden;
    transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.resource-section:hover {
    transform: translateY(-5px);
    box-shadow: 0 12px 30px rgba(0, 0, 0, 0.1);
}

.section-title {
    font-size: 22px;
    padding: 24px 30px;
    margin: 0;
    color: #2c3e50;
    border-bottom: 1px solid #e0e0e0;
    background: linear-gradient(to right, #f8f9fa, white);
    font-weight: 600;
}

.resource-table {
    width: 100%;
    overflow-x: auto;
    padding: 10px;
}

table {
    width: 100%;
    border-collapse: separate;
    border-spacing: 0;
}

th {
    text-align: left;
    padding: 20px;
    font-weight: 600;
    color: #2c3e50;
    background-color: #f8f9fa;
    border-bottom: 2px solid #e0e0e0;
    font-size: 15px;
    text-transform: uppercase;
    letter-spacing: 0.5px;
}

td {
    padding: 20px;
    border-bottom: 1px solid #e0e0e0;
    color: #2c3e50;
    transition: background-color 0.2s ease;
}

tr:hover td {
    background-color: #f8f9fa;
}

.resource-name {
    align-items: center;
    gap: 12px;
    font-weight: 500;
    color: #0066cc;
    /* display: inline-flex; */
}

.resource-name i {
    color: #0066cc;
    font-size: 20px;
    width: 32px;
    height: 32px;
    background-color: rgba(0, 102, 204, 0.1);
    border-radius: 8px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    transition: all 0.2s ease;
}

.resource-name:hover i {
    background-color: #0066cc;
    color: white;
    transform: scale(1.1);
}

.actions {
    display: flex;
    align-items: center;
    gap: 12px;
}

.view-button {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    border: none;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.3s ease;
    background-color: #0066cc;
    color: white;
    font-size: 16px;
    box-shadow: 0 2px 6px rgba(0, 102, 204, 0.2);
}

.view-button:hover {
    transform: scale(1.1);
    box-shadow: 0 4px 12px rgba(0, 102, 204, 0.3);
}

@media (max-width: 768px) {
    .content-wrapper {
        padding: 20px;
    }

    .page-title {
        font-size: 28px;
    }

    .section-title {
        font-size: 20px;
        padding: 20px;
    }

    .resource-table {
        overflow-x: auto;
    }

    th,
    td {
        padding: 15px;
        font-size: 14px;
    }
}

@media (max-width: 480px) {
    .content-wrapper {
        padding: 15px;
    }

    .sections-container {
        gap: 20px;
    }

    .page-title {
        font-size: 24px;
    }

    th,
    td {
        padding: 12px;
        font-size: 13px;
    }

    .resource-name {
        gap: 8px;
    }

    .resource-name i {
        width: 28px;
        height: 28px;
        font-size: 16px;
    }

    .view-button {
        width: 32px;
        height: 32px;
    }
}

/* Reading Mode Styles */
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

.back-button:hover {
    background-color: #f8f9fa;
    transform: translateX(-2px);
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

.close-button:hover {
    background-color: #f8f9fa;
    color: #dc3545;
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

.content-link:hover {
    color: #0055aa;
    border-bottom-color: #0055aa;
}

/* 确保链接在移动设备上也能正常点击 */
@media (max-width: 768px) {
    .reading-header {
        padding: 15px 20px;
    }

    .reading-title {
        font-size: 20px;
    }

    .reading-content .content-wrapper {
        padding: 0 20px;
    }

    .material-description {
        font-size: 16px;
    }

    .material-content {
        font-size: 15px;
    }

    .content-link {
        padding: 2px 0;
    }
}
</style>
