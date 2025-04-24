import { defineStore } from "pinia";

export const useTeacherMaterialStore = defineStore("teacherMaterial", {
    state: () => ({
        materials: [],
        materialsByTopic: {},
        loading: false,
        error: null,
    }),
    actions: {
        async fetchMaterials() {
            this.loading = true;
            try {
                const res = await fetch("http://localhost:8080/materials", {
                    method: "GET",
                    mode: "cors",
                    credentials: "include",
                    headers: {
                        Accept: "application/json",
                        "Content-Type": "application/json",
                    },
                });
                const data = await res.json();
                console.log("Raw data from backend:", data);

                if (!Array.isArray(data)) {
                    console.error("Backend data is not an array:", data);
                    this.materials = [];
                    return;
                }

                this.materials = data.map((item) => {
                    console.log("Processing individual material:", item);
                    // Try to get _id first, then fallback to id
                    const materialId = item._id || item.id || "";
                    return {
                        id: materialId,
                        title: item.title || "Untitled",
                        description: item.description || "No description",
                        content: item.content || "",
                        type: this.getTypeFromContent(item.content || ""),
                    };
                });
                console.log("Transformed materials data:", this.materials);
            } catch (error) {
                console.error("Failed to fetch materials:", error);
                this.error = "Failed to fetch materials";
                this.materials = [];
            } finally {
                this.loading = false;
            }
        },

        async fetchMaterialsByTopicId(topicId) {
            this.loading = true;
            this.error = null;
            try {
                const res = await fetch(
                    `http://localhost:8080/topics/${topicId}/materials`,
                    {
                        method: "GET",
                        headers: {
                            "Content-Type": "application/json",
                            Accept: "application/json",
                            Origin: "http://localhost:3000",
                        },
                        credentials: "include",
                        mode: "cors",
                    }
                );

                if (!res.ok) {
                    if (res.status === 401 || res.status === 403) {
                        window.location.href =
                            "http://localhost:8080/login/oauth2/code/switch-edu-id";
                        return [];
                    }
                    throw new Error(`HTTP error! status: ${res.status}`);
                }

                const data = await res.json();
                const formattedMaterials = data.map((item) => ({
                    id: item._id || item.id || "",
                    title: item.title || "Untitled",
                    description: item.description || "No description",
                    content: item.content || "",
                    type: this.getTypeFromContent(item.content || ""),
                    topicId: topicId,
                    contentType: item.contentType || "Unknown",
                }));

                this.materialsByTopic = {
                    ...this.materialsByTopic,
                    [topicId]: formattedMaterials,
                };

                return formattedMaterials;
            } catch (error) {
                console.error("Error fetching materials for topic:", error);
                this.error = error.message;
                throw error;
            } finally {
                this.loading = false;
            }
        },

        async fetchAllMaterialsByTopics(topics) {
            this.loading = true;
            this.error = null;
            try {
                const promises = topics.map((topic) =>
                    this.fetchMaterialsByTopicId(topic.id)
                );

                const results = await Promise.all(promises);

                this.materials = results.flat();

                return this.materials;
            } catch (error) {
                console.error("Error fetching all materials by topics:", error);
                this.error = error.message;
                throw error;
            } finally {
                this.loading = false;
            }
        },

        // Helper method to determine type from content
        getTypeFromContent(content) {
            if (!content) return "Document";
            if (content.endsWith(".pdf")) return "PDF";
            if (content.includes("docs.gitlab.com")) return "Document";
            if (
                content.endsWith(".mp4") ||
                content.endsWith(".avi") ||
                content.endsWith(".mov")
            )
                return "Video";
            if (content.endsWith(".html") || content.endsWith(".js"))
                return "Interactive";
            return "Document";
        },

        async fetchRecentUploads() {
            this.loading = true;
            try {
                const res = await fetch(
                    "http://localhost:8080/materials/recent"
                );
                const data = await res.json();
                this.recentUploads = data.map((item) => ({
                    id: item._id,
                    title: item.title || "Untitled",
                    description: item.description || "No description",
                    date: new Date().toLocaleString(),
                    status: "Published",
                }));
            } catch (error) {
                console.error("Error fetching recent uploads:", error);
                this.error = "Failed to fetch recent uploads";
            } finally {
                this.loading = false;
            }
        },

        async addMaterial(materialData) {
            this.loading = true;
            try {
                const topicId = materialData.topicId;
                if (!topicId) {
                    throw new Error("Topic ID is required");
                }

                console.log(
                    `Starting to add material to topic ${topicId}, using API path: /topics/${topicId}/createMaterial`
                );

                // Using the correct API path: /topics/{topicId}/createMaterial
                const res = await fetch(
                    `http://localhost:8080/topics/${topicId}/createMaterial`,
                    {
                        method: "POST",
                        mode: "cors",
                        credentials: "include",
                        headers: {
                            Accept: "application/json",
                            "Content-Type": "application/json",
                        },
                        body: JSON.stringify({
                            title: materialData.title,
                            description: materialData.description,
                            content: materialData.content,
                        }),
                    }
                );

                // Log the original response
                console.log(
                    "Server response status:",
                    res.status,
                    res.statusText
                );

                if (!res.ok) {
                    let errorText = "Unknown error";
                    try {
                        errorText = await res.text();
                    } catch (e) {
                        console.error("Failed to read error response:", e);
                    }
                    console.error("Server error response:", errorText);
                    throw new Error(
                        `Failed to add material: ${res.status} ${res.statusText}`
                    );
                }

                // Try to parse JSON response, record raw data
                let rawResponse = null;
                try {
                    rawResponse = await res.text();
                    console.log("Server raw response:", rawResponse);

                    // If the response is empty, return a mock success response
                    if (!rawResponse || rawResponse.trim() === "") {
                        console.warn(
                            "Server returned an empty response, creating mock response..."
                        );
                        const mockResponse = {
                            _id: `temp_${Date.now()}`,
                            title: materialData.title,
                            description: materialData.description,
                            content: materialData.content,
                        };
                        return this.processMaterialResponse(
                            mockResponse,
                            topicId
                        );
                    }

                    const newMaterial = JSON.parse(rawResponse);
                    console.log(
                        "Material added successfully, server returned JSON:",
                        newMaterial
                    );
                    return this.processMaterialResponse(newMaterial, topicId);
                } catch (error) {
                    console.error(
                        "Failed to parse server response:",
                        error,
                        "Raw response:",
                        rawResponse
                    );
                    throw new Error("Cannot parse server response");
                }
            } catch (error) {
                console.error("Failed to add material:", error);
                this.error = error.message || "Failed to add material";
                throw error;
            } finally {
                this.loading = false;
            }
        },

        // Helper method: process material response
        processMaterialResponse(material, topicId) {
            const formattedMaterial = {
                id: material._id || material.id,
                title: material.title || "Untitled",
                description: material.description || "No description",
                content: material.content || "",
                type: this.getTypeFromContent(material.content || ""),
                topicId: topicId, // Ensure material has topic ID
            };

            // Add to all materials list
            this.materials.push(formattedMaterial);

            // Add to materials organized by topic
            if (!this.materialsByTopic[topicId]) {
                this.materialsByTopic[topicId] = [];
            }
            this.materialsByTopic[topicId].push(formattedMaterial);

            return formattedMaterial;
        },

        async updateMaterial(materialId, materialData) {
            this.loading = true;
            try {
                if (!materialId) {
                    throw new Error("Material ID is required");
                }

                const topicId = materialData.topicId;
                if (!topicId) {
                    throw new Error("Topic ID is required");
                }

                console.log(
                    `Updating material: materialId=${materialId}, topicId=${topicId}`,
                    materialData
                );

                const formData = new FormData();
                if (materialData.title)
                    formData.append("title", materialData.title);
                if (materialData.description)
                    formData.append("description", materialData.description);
                if (materialData.url) formData.append("url", materialData.url); // for URLMaterial
                if (materialData.file instanceof File)
                    formData.append("file", materialData.file); // for file uploads

                const res = await fetch(
                    `http://localhost:8080/materials/${materialId}`,
                    {
                        method: "PATCH",
                        mode: "cors",
                        credentials: "include",
                        body: formData,
                        headers: {
                            Accept: "application/json",
                        },
                    }
                );

                if (!res.ok) {
                    const errorText = await res.text();
                    console.error("Server error response:", errorText);
                    throw new Error("Failed to update material");
                }

                const updatedMaterial = await res.json();
                console.log(
                    "Material updated successfully, server returned:",
                    updatedMaterial
                );

                const formattedMaterial = {
                    id: updatedMaterial._id || updatedMaterial.id,
                    title: updatedMaterial.title || "Untitled",
                    description:
                        updatedMaterial.description || "No description",
                    content: updatedMaterial.content || "",
                    type: this.getTypeFromContent(
                        updatedMaterial.content || ""
                    ),
                    topicId: topicId,
                };

                // Update locally stored materials
                const index = this.materials.findIndex(
                    (m) => m.id === materialId
                );
                if (index !== -1) {
                    this.materials[index] = formattedMaterial;
                }

                if (this.materialsByTopic[topicId]) {
                    const topicIndex = this.materialsByTopic[topicId].findIndex(
                        (m) => m.id === materialId
                    );
                    if (topicIndex !== -1) {
                        this.materialsByTopic[topicId][topicIndex] =
                            formattedMaterial;
                    }
                }

                return formattedMaterial;
            } catch (error) {
                console.error("Failed to update material:", error);
                this.error = error.message || "Failed to update material";
                throw error;
            } finally {
                this.loading = false;
            }
        },

        async deleteMaterial(topicId, materialId) {
            this.loading = true;
            try {
                console.log(
                    `Deleting material: topicId=${topicId}, itemId=${materialId}`
                );

                // Using the correct API path format: /topics/{topicId}/{itemId}
                const res = await fetch(
                    `http://localhost:8080/topics/${topicId}/${materialId}`,
                    {
                        method: "DELETE",
                        mode: "cors",
                        credentials: "include",
                        headers: {
                            Accept: "application/json",
                            "Content-Type": "application/json",
                        },
                    }
                );

                if (!res.ok) {
                    console.error(`Deletion failed: status code ${res.status}`);
                    try {
                        const errorText = await res.text();
                        console.error("Error response content:", errorText);
                    } catch (e) {
                        console.error("Unable to read error response content");
                    }
                    throw new Error(`Failed to delete material: ${res.status}`);
                }

                console.log("Material deleted successfully");

                // Update local materials array
                this.materials = this.materials.filter(
                    (m) => m.id !== materialId
                );

                // Update materials organized by topic
                if (this.materialsByTopic[topicId]) {
                    this.materialsByTopic[topicId] = this.materialsByTopic[
                        topicId
                    ].filter((m) => m.id !== materialId);
                }

                return true;
            } catch (error) {
                console.error("Error deleting material:", error);
                this.error = `Failed to delete material: ${error.message}`;
                throw error;
            } finally {
                this.loading = false;
            }
        },

        getMaterialsByTopicId(topicId) {
            if (this.materialsByTopic[topicId]) {
                return this.materialsByTopic[topicId];
            }

            return this.materials.filter(
                (material) => material.topicId === topicId
            );
        },
    },
    getters: {
        isLoading: (state) => state.loading,
        hasError: (state) => state.error !== null,
        errorMessage: (state) => state.error,
    },
});
