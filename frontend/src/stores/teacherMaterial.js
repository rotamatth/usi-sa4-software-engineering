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
                    fileId: item.fileId || "",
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

        async addMaterial(topicId, materialData) {
            this.loading = true;
            try {
                if (!topicId) {
                    throw new Error("Topic ID is required");
                }

                console.log(
                    `Starting to add material to topic ${topicId}, using API path: /topics/${topicId}/createMaterial`
                );

                const formData = new FormData();
                formData.append("title", materialData.title);
                formData.append("description", materialData.description || "");
                formData.append("content", materialData.content || ""); // Deprecated, but included just in case
                formData.append("valid", true); // Assuming you want to set this to true

                // Either append file or URL
                if (materialData.file) {
                    if (materialData.file.name.endsWith(".md")) {
                        const content = await materialData.file.text();
                        const mdBlob = new Blob([content], {
                            type: "text/markdown",
                        });
                        const mdFile = new File(
                            [mdBlob],
                            materialData.file.name,
                            {
                                type: "text/markdown",
                            }
                        );
                        formData.append("file", mdFile);
                    } else {
                        formData.append("file", materialData.file);
                    }
                    formData.append("url", null); // Ensure URL is null if file is provided
                } else if (materialData.url) {
                    formData.append("url", materialData.url);
                    formData.append("file", null); // Ensure file is null if URL is provided
                }

                // API call
                const res = await fetch(
                    `http://localhost:8080/topics/${topicId}/createMaterial`,
                    {
                        method: "POST",
                        mode: "cors",
                        credentials: "include",
                        headers: {
                            Accept: "application/json",
                        },
                        body: formData,
                    }
                );

                if (!res.ok) {
                    const errorText = await res.text();
                    console.error("Server error response:", errorText);
                    throw new Error(`Failed to add material: ${res.status}`);
                }

                const newMaterial = await res.json();
                console.log("Material added successfully:", newMaterial);

                // Process and store the new material
                return this.processMaterialResponse(newMaterial, topicId);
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
                fileId: material.fileId || "",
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
                console.log(`Updating material with ID ${materialId}`);

                const formData = new FormData();
                formData.append("title", materialData.title);
                formData.append("description", materialData.description || "");
                formData.append("content", materialData.content || "");
                formData.append("valid", true);

                // Either append file or URL
                if (materialData.file) {
                    if (materialData.file.name.endsWith(".md")) {
                        const content = await materialData.file.text();
                        const mdBlob = new Blob([content], {
                            type: "text/markdown",
                        });
                        const mdFile = new File(
                            [mdBlob],
                            materialData.file.name,
                            {
                                type: "text/markdown",
                            }
                        );
                        formData.append("file", mdFile);
                    } else {
                        formData.append("file", materialData.file);
                    }
                    formData.append("url", null); // Ensure URL is null if file is provided
                } else if (materialData.url) {
                    formData.append("url", materialData.url);
                    formData.append("file", null); // Ensure file is null if URL is provided
                }

                // API call to update material
                const res = await fetch(
                    `http://localhost:8080/materials/${materialId}`,
                    {
                        method: "PATCH",
                        mode: "cors",
                        credentials: "include",
                        headers: {
                            Accept: "application/json",
                        },
                        body: formData,
                    }
                );

                if (!res.ok) {
                    const errorText = await res.text();
                    console.error("Server error response:", errorText);
                    throw new Error(`Failed to update material: ${res.status}`);
                }

                const updatedMaterial = await res.json();
                console.log("Material updated successfully:", updatedMaterial);

                // Update the material in the store
                const topicMaterials =
                    this.materialsByTopic[materialData.topicId] || [];
                const index = topicMaterials.findIndex(
                    (m) => m.id === materialId
                );
                if (index !== -1) {
                    topicMaterials[index] = updatedMaterial;
                }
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

        async fetchMaterialById(materialId) {
            this.loading = true;
            try {
                const res = await fetch(
                    `http://localhost:8080/materials/${materialId}`,
                    {
                        method: "GET",
                        headers: {
                            "Content-Type": "application/json",
                            Accept: "application/json",
                        },
                        credentials: "include",
                        mode: "cors",
                    }
                );

                if (!res.ok) {
                    throw new Error(`HTTP error! status: ${res.status}`);
                }

                const data = await res.json();
                return {
                    id: data._id || data.id || "",
                    title: data.title || "Untitled",
                    description: data.description || "No description",
                    content: data.content || "",
                    fileId: data.fileId || null,  
                    topicId: data.topicId || "",
                    contentType: data.contentType || "Unknown",
                };
            } catch (error) {
                console.error("Error fetching material:", error);
                throw error;
            } finally {
                this.loading = false;
            }
        },

        async fetchAIHistory(fileId) {
            this.loading = true;
            try {
                const res = await fetch(
                    `http://localhost:8080/ai/getAllResponses/${fileId}`,
                    {
                        method: 'GET',
                        mode: 'cors',
                        credentials: 'include',
                        headers: {
                            'Accept': 'application/json',
                            'Content-Type': 'application/json'
                        }
                    }
                );
                
                if (!res.ok) throw new Error('Failed to fetch AI history');
                
                return await res.json();
            } catch (error) {
                console.error('Error fetching AI history:', error);
                throw error;
            } finally {
                this.loading = false;
            }
        },

        async fetchPublicAIHistory(fileId) {
            this.loading = true;
            try {
                const res = await fetch(
                    `http://localhost:8080/ai/getPublicResponses/${fileId}`,
                    {
                        method: 'GET',
                        credentials: 'include',
                        mode: 'cors',
                        headers: {
                            'Accept': 'application/json',
                            'Content-Type': 'application/json'
                        }
                    }
                );
                
                if (!res.ok) throw new Error('Failed to fetch public AI history');
                
                return await res.json();
            } catch (error) {
                console.error('Error fetching public AI history:', error);
                throw error;
            } finally {
                this.loading = false;
            }
        },

        async thumbsUp(aiId, userId) {
            this.loading = true;
            try {
                const res = await fetch(
                    `http://localhost:8080/ai/${aiId}/thumbsUp?userId=${userId}`,
                    {
                        method: 'POST',
                        mode: 'cors',
                        credentials: 'include',
                        headers: {
                            'Accept': 'application/json',
                            'Content-Type': 'application/json'
                        }
                    }
                );
                
                if (!res.ok) throw new Error('Failed to thumbs up');
                
                return await res.json();
            } catch (error) {
                console.error('Error giving thumbs up:', error);
                throw error;
            } finally {
                this.loading = false;
            }
        },

        async thumbsDown(aiId, userId) {
            this.loading = true;
            try {
                const res = await fetch(
                    `http://localhost:8080/ai/${aiId}/thumbsDown?userId=${userId}`,
                    {
                        method: 'POST',
                        mode: 'cors',
                        credentials: 'include',
                        headers: {
                            'Accept': 'application/json',
                            'Content-Type': 'application/json'
                        }
                    }
                );
                
                if (!res.ok) throw new Error('Failed to thumbs down');
                
                return await res.json();
            } catch (error) {
                console.error('Error giving thumbs down:', error);
                throw error;
            } finally {
                this.loading = false;
            }
        },

        async togglePublish(aiId, published) {
            this.loading = true;
            try {
                const res = await fetch(
                    `http://localhost:8080/ai/${aiId}/publish?published=${published}`,
                    {
                        method: 'POST',
                        mode: 'cors',
                        credentials: 'include',
                        headers: {
                            'Accept': 'application/json',
                            'Content-Type': 'application/json'
                        }
                    }
                );
                
                if (!res.ok) {
                    const errorText = await res.text();
                    console.error('Server error response:', errorText);
                    throw new Error(`Failed to toggle publish status: ${res.status} - ${errorText}`);
                }
                
                return await res.json();
            } catch (error) {
                console.error('Error toggling publish status:', error);
                throw error;
            } finally {
                this.loading = false;
            }
        },

        async fetchPublicAIHistory(fileId) {
            this.loading = true;
            try {
                const res = await fetch(
                    `http://localhost:8080/ai/getPublicResponses/${fileId}`,
                    {
                        method: 'GET',
                        credentials: 'include',
                        mode: 'cors',
                        headers: {
                            'Accept': 'application/json',
                            'Content-Type': 'application/json'
                        }
                    }
                );
                
                if (!res.ok) throw new Error('Failed to fetch public AI history');
                
                return await res.json();
            } catch (error) {
                console.error('Error fetching public AI history:', error);
                throw error;
            } finally {
                this.loading = false;
            }
        },

        async thumbsUp(aiId, userId) {
            this.loading = true;
            try {
                const res = await fetch(
                    `http://localhost:8080/ai/${aiId}/thumbsUp?userId=${userId}`,
                    {
                        method: 'POST',
                        mode: 'cors',
                        credentials: 'include',
                        headers: {
                            'Accept': 'application/json',
                            'Content-Type': 'application/json'
                        }
                    }
                );
                
                if (!res.ok) throw new Error('Failed to thumbs up');
                
                return await res.json();
            } catch (error) {
                console.error('Error giving thumbs up:', error);
                throw error;
            } finally {
                this.loading = false;
            }
        },

        async thumbsDown(aiId, userId) {
            this.loading = true;
            try {
                const res = await fetch(
                    `http://localhost:8080/ai/${aiId}/thumbsDown?userId=${userId}`,
                    {
                        method: 'POST',
                        mode: 'cors',
                        credentials: 'include',
                        headers: {
                            'Accept': 'application/json',
                            'Content-Type': 'application/json'
                        }
                    }
                );
                
                if (!res.ok) throw new Error('Failed to thumbs down');
                
                return await res.json();
            } catch (error) {
                console.error('Error giving thumbs down:', error);
                throw error;
            } finally {
                this.loading = false;
            }
        },

        async togglePublish(aiId, published) {
            this.loading = true;
            try {
                const res = await fetch(
                    `http://localhost:8080/ai/${aiId}/publish?published=${published}`,
                    {
                        method: 'POST',
                        mode: 'cors',
                        credentials: 'include',
                        headers: {
                            'Accept': 'application/json',
                            'Content-Type': 'application/json'
                        }
                    }
                );
                
                if (!res.ok) {
                    const errorText = await res.text();
                    console.error('Server error response:', errorText);
                    throw new Error(`Failed to toggle publish status: ${res.status} - ${errorText}`);
                }
                
                return await res.json();
            } catch (error) {
                console.error('Error toggling publish status:', error);
                throw error;
            } finally {
                this.loading = false;
            }
        },

        async addComment(aiId, comment) {
            try {
                console.log('Adding comment:', { aiId, comment });
                const response = await fetch(`http://localhost:8080/ai/${aiId}/comment`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        'Origin': 'http://localhost:3000'
                    },
                    credentials: 'include',
                    mode: 'cors',
                    body: JSON.stringify({ comment })
                });

                if (!response.ok) {
                    const errorText = await response.text();
                    console.error('Server error response:', errorText);
                    throw new Error(`Failed to add comment: ${response.status} - ${errorText}`);
                }

                const updatedResponse = await response.json();
                console.log('Server response:', updatedResponse);
                return updatedResponse;
            } catch (error) {
                console.error('Error adding comment:', error);
                throw error;
            }
        }
    },
    getters: {
        isLoading: (state) => state.loading,
        hasError: (state) => state.error !== null,
        errorMessage: (state) => state.error,
    },
});
