<template>
  <div class="teacher-materials-page">
    <main class="main-content">
      <div class="content-wrapper">
        <div class="materials-container">
          <div class="header-section">
            <h1 class="page-title">
              <i class="pi pi-book"></i>
              Material Management
            </h1>
            <div class="header-actions">
              <button class="action-button refresh-button" @click="refreshData" title="Refresh Data">
                <i class="pi pi-refresh"></i>
              </button>
              <button class="action-button add-button" @click="openAddMaterialModal">
                <i class="pi pi-plus"></i> Add Material
              </button>
            </div>
          </div>

          <div v-if="loadingTopics" class="loading-container">
            <div class="loading-spinner"></div>
            <p>Loading topics...</p>
          </div>

          <div v-else-if="materialsStore.hasError" class="error-container">
            <i class="pi pi-exclamation-triangle"></i>
            <p>{{ materialsStore.errorMessage }}</p>
            <button class="retry-button" @click="retryFetch">Retry</button>
          </div>

          <div v-else class="sections-container">
            <section v-for="topic in topicsWithMaterials" :key="topic.id" class="material-section">
              <h2 class="section-title">{{ topic.name }}</h2>
              <div class="material-table">
                <table>
                  <thead>
                    <tr>
                      <th>Name</th>
                      <th>Description</th>
                      <th>Content</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="material in getMaterialsByTopic(topic.id)" :key="material.id">
                      <td class="material-name">
                        <i :class="getResourceIcon(material.type)"></i>
                        {{ material.title }}
                      </td>
                      <td>{{ material.description }}</td>
                      <td>{{ material.content }}</td>
                      <td class="actions">
                        <button 
                          class="action-icon view-button"
                          @click="viewMaterial(material)"
                          title="View"
                        >
                          <i class="pi pi-eye"></i>
                        </button>
                        <button 
                          class="action-icon edit-button"
                          @click="openEditMaterial(material, topic.id)"
                          title="Edit"
                        >
                          <i class="pi pi-pencil"></i>
                        </button>
                        <button 
                          class="action-icon delete-button"
                          @click="confirmDelete(material, topic.id)"
                          title="Delete"
                        >
                          <i class="pi pi-trash"></i>
                        </button>
                      </td>
                    </tr>
                    <tr v-if="!getMaterialsByTopic(topic.id).length">
                      <td colspan="4" class="empty-message">
                        No materials in this topic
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

    <!-- Add Material Modal -->
    <div v-if="showAddMaterialModal" class="modal-overlay">
      <div class="modal-content">
        <div class="modal-header">
          <h2>Add New Material</h2>
          <button class="close-button" @click="closeAddMaterialModal">
            <i class="pi pi-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="submitNewMaterial">
            <div class="form-group">
              <label for="topic">Topic</label>
              <select 
                id="topic" 
                v-model="newMaterial.topicId"
                required
                class="form-select"
              >
                <option value="" disabled>Select a topic</option>
                <option 
                  v-for="topic in topicsStore.topics" 
                  :key="topic.id" 
                  :value="topic.id"
                >
                  {{ topic.name }}
                </option>
              </select>
            </div>
            <div class="form-group">
              <label for="title">Title</label>
              <input 
                id="title" 
                v-model="newMaterial.title" 
                type="text" 
                required
                placeholder="Enter material title"
              >
            </div>
            <div class="form-group">
              <label for="description">Description</label>
              <textarea 
                id="description" 
                v-model="newMaterial.description" 
                rows="3"
                placeholder="Enter material description"
              ></textarea>
            </div>
            <div class="form-group">
              <label for="content">Content</label>
              <input 
                id="content" 
                v-model="newMaterial.content" 
                type="text" 
                required
                placeholder="Enter material content or URL"
              >
            </div>
            <div class="form-actions">
              <button type="button" class="cancel-button" @click="closeAddMaterialModal">Cancel</button>
              <button 
                type="submit" 
                class="submit-button" 
                :disabled="!newMaterial.topicId || materialsStore.isLoading"
              >
                {{ materialsStore.isLoading ? 'Adding...' : 'Add' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Delete Confirmation Modal -->
    <div v-if="showDeleteModal" class="modal-overlay">
      <div class="modal-content">
        <div class="modal-header">
          <h2>Confirm Delete</h2>
          <button class="close-button" @click="closeDeleteModal">
            <i class="pi pi-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="delete-warning">
            <i class="pi pi-exclamation-triangle warning-icon"></i>
            <p class="delete-message">Are you sure you want to delete this material? <span class="delete-emphasis">This action cannot be undone!</span></p>
          </div>
          <div class="form-group material-info" v-if="materialToDelete">
            <label>Title</label>
            <div class="info-value">{{ materialToDelete.title }}</div>
          </div>
          <div class="form-group material-info" v-if="materialToDelete">
            <label>Description</label>
            <div class="info-value">{{ materialToDelete.description || 'No description' }}</div>
          </div>
          <div class="form-actions">
            <button class="cancel-button" @click="closeDeleteModal">Cancel</button>
            <button class="submit-button delete-confirm-button" @click="deleteExistingMaterial">
              Delete
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Edit Material Modal -->
    <div v-if="showEditModal" class="modal-overlay">
      <div class="modal-content">
        <div class="modal-header">
          <h2>Edit Material</h2>
          <button class="close-button" @click="closeEditModal">
            <i class="pi pi-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="submitEditMaterial">
            <input type="hidden" v-model="editingMaterial.id">
            <div class="form-group">
              <label for="edit-title">Title</label>
              <input 
                id="edit-title" 
                v-model="editingMaterial.title" 
                type="text" 
                required
                placeholder="Enter material title"
              >
            </div>
            <div class="form-group">
              <label for="edit-description">Description</label>
              <textarea 
                id="edit-description" 
                v-model="editingMaterial.description" 
                rows="3"
                placeholder="Enter material description"
              ></textarea>
            </div>
            <div class="form-group">
              <label for="edit-content">Content</label>
              <input 
                id="edit-content" 
                v-model="editingMaterial.content" 
                type="text" 
                required
                placeholder="Enter material content or URL"
              >
            </div>
            <div class="form-actions">
              <button type="button" class="cancel-button" @click="closeEditModal">Cancel</button>
              <button type="submit" class="submit-button" :disabled="materialsStore.isLoading">
                {{ materialsStore.isLoading ? 'Saving...' : 'Save Changes' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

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
          <div class="material-content" v-html="formatContent(selectedMaterial?.content)"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useTeacherMaterialStore } from '../stores/teacherMaterial'
import { useTopicsStore } from '../stores/topics'

export default {
  name: 'TeacherMaterialPage',
  setup() {
    const materialsStore = useTeacherMaterialStore()
    const topicsStore = useTopicsStore()
    const router = useRouter()

    // State variables
    const showAddMaterialModal = ref(false)
    const showDeleteModal = ref(false)
    const showEditModal = ref(false)
    const showViewModal = ref(false)
    const materialToDelete = ref(null)
    const editingMaterial = reactive({
      id: '',
      title: '',
      description: '',
      content: '',
      type: 'Document'
    })
    const selectedMaterial = ref(null)
    
    // Form data
    const newMaterial = reactive({
      title: '',
      description: '',
      content: '',
      topicId: ''
    })

    // Add local loading state
    const loadingTopics = ref(false)
    const loadingMaterials = ref({})  // Track loading status for materials of each topic

    // Lifecycle hooks
    onMounted(async () => {
      await loadInitialData()
    })

    // Methods
    const loadInitialData = async () => {
      loadingTopics.value = true

      try {
        // Try to load from cache
        const cachedTopics = localStorage.getItem('cachedTopics')
        const cacheTimestamp = localStorage.getItem('topicsCacheTimestamp')
        const now = Date.now()
        const cacheMaxAge = 30 * 60 * 1000 // 30 minutes cache validity period

        // If cache exists and has not expired
        if (cachedTopics && cacheTimestamp && (now - parseInt(cacheTimestamp)) < cacheMaxAge) {
          console.log('Loading topics from cache')
          const parsedTopics = JSON.parse(cachedTopics)
          topicsStore.topics = parsedTopics

          // Load materials from cache
          const cachedMaterials = localStorage.getItem('cachedMaterials')
          if (cachedMaterials) {
            topicsStore.materials = JSON.parse(cachedMaterials)
          }

          console.log('Successfully loaded from cache')
          return
        }

        console.log('Cache expired or not found, fetching fresh data')

        // Get topic data
        await topicsStore.fetchTopics()
        const topics = topicsStore.topics

        if (!topics || topics.length === 0) {
          console.log('No topics found')
          return
        }

        // Use the new method to get materials by topic
        await materialsStore.fetchAllMaterialsByTopics(topics)

        // Cache data
        localStorage.setItem('cachedTopics', JSON.stringify(topics))
        localStorage.setItem('cachedMaterials', JSON.stringify(materialsStore.materialsByTopic))
        localStorage.setItem('topicsCacheTimestamp', Date.now().toString())
        console.log('Successfully cached new data')

      } catch (error) {
        console.error('Failed to load initial data:', error)
        // Clear potentially corrupted cache
        localStorage.removeItem('cachedTopics')
        localStorage.removeItem('cachedMaterials')
        localStorage.removeItem('topicsCacheTimestamp')
      } finally {
        loadingTopics.value = false
      }
    }

    const getMaterialsByTopic = (topicId) => {
      // First try to get from store
      const materials = materialsStore.getMaterialsByTopicId(topicId)
      
      // Make sure each material has topicId
      return materials.map(material => {
        if (!material.topicId) {
          return {...material, topicId};
        }
        return material;
      });
    }

    const getResourceIcon = (type) => {
      const icons = {
        pdf: 'pi-file-pdf',
        video: 'pi-video',
        document: 'pi-file',
        default: 'pi-file'
      }
      return `pi ${icons[type] || icons.default}`
    }

    // Modal operations
    const openAddMaterialModal = () => {
      showAddMaterialModal.value = true
    }

    const closeAddMaterialModal = () => {
      showAddMaterialModal.value = false
      // Reset form
      newMaterial.title = ''
      newMaterial.description = ''
      newMaterial.content = ''
      newMaterial.topicId = ''
    }

    const confirmDelete = (material, topicId) => {
      // Make sure the material object has topicId property
      if (!material.topicId && topicId) {
        material.topicId = topicId;
      }
      
      console.log('Preparing to delete material:', material, 'Topic ID:', topicId);
      materialToDelete.value = material;
      showDeleteModal.value = true;
    }

    const closeDeleteModal = () => {
      showDeleteModal.value = false;
      materialToDelete.value = null;
    }

    // Remove deleted material from view
    const removeDeletedMaterialFromView = (materialId, topicId) => {
      console.log(`Removing material from view: topic=${topicId}, material=${materialId}`);
      
      // Remove from local cache
      if (materialsStore.materialsByTopic[topicId]) {
        materialsStore.materialsByTopic[topicId] = materialsStore.materialsByTopic[topicId].filter(
          m => m.id !== materialId && m._id !== materialId
        );
        console.log('Material removed from local cache');
      }
    }

    const openEditMaterial = (material, topicId) => {
      // Make sure the material object has topicId property
      if (!material.topicId && topicId) {
        material.topicId = topicId;
      }
      
      // Set edit data
      editingMaterial.id = material.id || material._id;
      editingMaterial.title = material.title;
      editingMaterial.description = material.description;
      editingMaterial.content = material.content;
      editingMaterial.type = material.type || 'Document';
      editingMaterial.topicId = material.topicId;
      
      // Open edit dialog
      showEditModal.value = true;
    }

    const closeEditModal = () => {
      showEditModal.value = false
      // Reset form
      editingMaterial.id = ''
      editingMaterial.title = ''
      editingMaterial.description = ''
      editingMaterial.content = ''
    }

    const submitEditMaterial = async () => {
      if (!editingMaterial.id) {
        console.error('Material ID for editing not found')
        return
      }
      
      if (!editingMaterial.topicId) {
        console.error('Topic ID for the material not found')
        return
      }
      
      try {
        await materialsStore.updateMaterial(
          editingMaterial.id,
          editingMaterial
        )
        
        // Close modal
        closeEditModal()
        
        // Refresh page data
        refreshData()
      } catch (error) {
        console.error('Failed to update material:', error)
        alert(`Failed to update material: ${error.message}`)
      }
    }

    // Material operations
    const deleteMaterial = async () => {
      if (!materialToDelete.value) return;
      
      try {
        // Get material ID and topic ID
        let materialId = materialToDelete.value.id || materialToDelete.value._id;
        
        console.log('Preparing to delete material:', materialToDelete.value);
        console.log('Material ID:', materialId);
        
        if (!materialId) {
          console.error('Material ID is empty or undefined');
          throw new Error('Invalid material ID');
        }
        
        // Check ID format
        console.log('Material ID format check:', {
          id: materialId,
          length: materialId?.length,
          isValidObjectId: /^[0-9a-fA-F]{24}$/.test(materialId)
        });
        
        // Get topicId directly from the material
        let topicId = materialToDelete.value.topicId;
        
        // If no topicId on the material object, try to find it
        if (!topicId) {
          console.log('No topicId on material object, searching in cache or topics');
          
          // First check in cache
          const cachedMaterials = localStorage.getItem('cachedMaterials');
          if (cachedMaterials) {
            const materialsObj = JSON.parse(cachedMaterials);
            console.log('Cached materials data:', materialsObj);
            
            for (const [tId, materials] of Object.entries(materialsObj)) {
              if (materials.some(m => {
                const match = m.id === materialId || m._id === materialId;
                if (match) console.log(`Found match in cache: topic=${tId}, materialId=${m.id || m._id}`);
                return match;
              })) {
                topicId = tId;
                console.log(`Found material's topic in cache: ${topicId}`);
                break;
              }
            }
          }
          
          // If not found in cache, search in all topics
          if (!topicId) {
            console.log('Material not found in cache, searching in topic list...');
            
            for (const topic of topicsStore.topics) {
              // Check topic's materials array
              const materials = topicsStore.getMaterialsByTopicId(topic.id);
              console.log(`Checking materials for topic ${topic.id}:`, materials);
              
              if (materials && materials.some(m => {
                const match = m.id === materialId || m._id === materialId;
                if (match) console.log(`Found material in topic ${topic.id} with ID=${m.id || m._id}`);
                return match;
              })) {
                topicId = topic.id;
                console.log(`Found material in topic ${topicId}`);
                break;
              }
              
              // Check topic's items array
              if (topic.items && Array.isArray(topic.items)) {
                console.log(`Checking items array for topic ${topic.id}:`, topic.items);
                if (topic.items.some(item => {
                  const match = item.id === materialId || item._id === materialId;
                  if (match) console.log(`Found material in topic ${topic.id} items with ID=${item.id || item._id}`);
                  return match;
                })) {
                  topicId = topic.id;
                  console.log(`Found material in topic ${topicId} items array`);
                  break;
                }
              }
            }
          }
        } else {
          console.log(`Found topicId directly on material object: ${topicId}`);
        }

        if (!topicId) {
          console.error('Could not find the topic for this material, please ensure material is properly associated with a topic');
          throw new Error('Material\'s topic does not exist');
        }

        // Check topic ID format
        console.log('Topic ID format check:', {
          id: topicId,
          length: topicId?.length,
          isValidObjectId: /^[0-9a-fA-F]{24}$/.test(topicId)
        });
        
        // Try alternative IDs
        const alternateTopicId = materialToDelete.value.topicId || topicId;
        // MongoDB's ObjectId might be stored in _id field
        const alternateMaterialId = materialToDelete.value._id || materialId;
        
        console.log('Trying alternative IDs - Topic:', alternateTopicId, 'Material:', alternateMaterialId);
        
        // Final check before making the request
        if (!topicId.match(/^[0-9a-fA-F]{24}$/)) {
          console.warn('Topic ID format might be incorrect, checking other formats:', materialToDelete.value);
        }
        
        if (!materialId.match(/^[0-9a-fA-F]{24}$/)) {
          console.warn('Material ID format might be incorrect, checking other formats:', materialToDelete.value);
        }

        // Use TopicController's delete endpoint
        const deleteUrl = `http://localhost:8080/topics/${topicId}/${materialId}`;
        console.log(`Complete delete URL: ${deleteUrl}`);
        console.log(`Attempting to delete - Topic ID(${topicId.length} chars): ${topicId}, Material ID(${materialId.length} chars): ${materialId}`);
        console.log('Complete material object:', materialToDelete.value);

        // Try different delete methods - using complete URL
        try {
          // Use our most accurate IDs to construct the URL
          const bestDeleteUrl = `http://localhost:8080/topics/${topicId}/${materialId}`;
          console.log(`Sending delete request with most accurate IDs: ${bestDeleteUrl}`);
          
          const response = await fetch(bestDeleteUrl, {
            method: 'DELETE',
            headers: {
              'Content-Type': 'application/json',
              'Accept': 'application/json',
              'Origin': 'http://localhost:3000'
            },
            credentials: 'include',
            mode: 'cors'
          });

          // Handle response
          if (!response.ok) {
            let errorText = '';
            try {
              errorText = await response.text();
            } catch (e) {
              errorText = 'Could not get error details';
            }
            
            console.error(`Delete failed: Status code ${response.status}, Error: ${errorText}`);
            
            if (response.status === 401 || response.status === 403) {
              window.location.href = 'http://localhost:8080/login/oauth2/code/switch-edu-id';
              return;
            }
            
            // If 404 error, could be a path issue, try alternative API formats or IDs
            if (response.status === 404) {
              console.log('Received 404 error, trying alternative API paths...');
              
              // Try using alternative ID combinations
              console.log('Trying alternative ID combinations...');
              const altUrls = [
                `http://localhost:8080/topics/${topicId}/${alternateMaterialId}`,
                `http://localhost:8080/topics/${alternateTopicId}/${materialId}`,
                `http://localhost:8080/topics/${alternateTopicId}/${alternateMaterialId}`
              ];
              
              for (let i = 0; i < altUrls.length; i++) {
                console.log(`Trying alternative URL ${i+1}: ${altUrls[i]}`);
                
                const altResponse = await fetch(altUrls[i], {
                  method: 'DELETE',
                  headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json',
                    'Origin': 'http://localhost:3000'
                  },
                  credentials: 'include',
                  mode: 'cors'
                });
                
                if (altResponse.ok) {
                  console.log(`Alternative URL ${i+1} successfully deleted material`);
                  removeDeletedMaterialFromView(materialId, topicId);
                  closeDeleteModal();
                  await loadInitialData();
                  updateCache();
                  return;
                }
                
                console.log(`Alternative URL ${i+1} failed: ${altResponse.status}`);
              }
              
              // If alternative ID combinations still fail, try different API format
              // Try alternative path 2: /topics/{topicId}/materials/{materialId}
              const altResponse2 = await fetch(`http://localhost:8080/topics/${topicId}/materials/${materialId}`, {
                method: 'DELETE',
                headers: {
                  'Content-Type': 'application/json',
                  'Accept': 'application/json',
                  'Origin': 'http://localhost:3000'
                },
                credentials: 'include',
                mode: 'cors'
              });
              
              if (altResponse2.ok) {
                console.log('Alternative path 2 successfully deleted material');
                removeDeletedMaterialFromView(materialId, topicId);
                closeDeleteModal();
                await loadInitialData();
                updateCache();
                return;
              }
              
              console.log(`Alternative path 2 failed: ${altResponse2.status}`);
              
              // Finally, try directly checking material existence to help debug
              console.log('Trying to check material existence to help debug...');
              const checkMaterialUrl = `http://localhost:8080/materials/${materialId}`;
              const checkResponse = await fetch(checkMaterialUrl, {
                method: 'GET',
                headers: {
                  'Accept': 'application/json',
                  'Origin': 'http://localhost:3000'
                },
                credentials: 'include',
                mode: 'cors'
              });
              
              console.log(`Material check result: ${checkResponse.status}`);
              if (checkResponse.ok) {
                const materialData = await checkResponse.json();
                console.log('Material exists but cannot be deleted:', materialData);
              }
            }
            
            throw new Error(`Delete failed: ${response.status}`);
          }

          console.log('Delete successful');
          // Remove deleted material from view
          removeDeletedMaterialFromView(materialId, topicId);
          closeDeleteModal();
          // Reload all data to ensure latest state is displayed
          await loadInitialData();
          // Update cache
          updateCache();
        } catch (error) {
          console.error('Failed to delete material:', error);
          // Show user-friendly error message
          alert(`Delete failed: ${error.message}`);
        }
      } catch (error) {
        console.error('Failed to delete material:', error);
        // Show user-friendly error message
        alert(`Delete failed: ${error.message}`);
      }
    };

    const submitNewMaterial = async () => {
      if (!newMaterial.title || !newMaterial.content || !newMaterial.topicId) {
        console.error('Required fields are incomplete')
        return
      }

      try {
        console.log(`Preparing to add new material to topic ${newMaterial.topicId}:`, newMaterial);
        
        // Add new material
        const addedMaterial = await materialsStore.addMaterial(newMaterial);
        
        console.log('Material added successfully, returned material object:', addedMaterial);
        
        // Close modal and reset form
        closeAddMaterialModal();
        
        // Immediately refresh data to show the newly added material
        await refreshData();
        
        console.log('New material addition completed, refreshed topic list:', topicsStore.topics);
      } catch (error) {
        console.error('Failed to add material:', error);
        // Show error message
        alert(`Failed to add material: ${error.message}`);
      }
    }

    // Update cache helper function
    const updateCache = () => {
      localStorage.setItem('cachedTopics', JSON.stringify(topicsStore.topics))
      localStorage.setItem('cachedMaterials', JSON.stringify(topicsStore.materials))
      localStorage.setItem('topicsCacheTimestamp', Date.now().toString())
      console.log('Cache updated')
    }

    // Computed property: materials organized by topic
    const topicsWithMaterials = computed(() => {
      return topicsStore.topics || []
    })

    // Update refresh data method to ensure topic data is retrieved
    const refreshData = async () => {
      try {
        console.log('Starting to refresh data...');
        
        // Clear cache
        localStorage.removeItem('cachedTopics');
        localStorage.removeItem('cachedMaterials');
        localStorage.removeItem('topicsCacheTimestamp');
        
        // Reload topic data - call API directly instead of using local cache
        console.log('Refreshing topic data...');
        await topicsStore.fetchTopics();
        
        // Get materials for each topic
        for (const topic of topicsStore.topics) {
          console.log(`Fetching materials for topic ${topic.id}...`);
          await materialsStore.fetchMaterialsByTopicId(topic.id);
        }
        
        console.log('Data refresh completed! Current topic list:', topicsStore.topics);
        console.log('Topic materials:', materialsStore.materialsByTopic);
      } catch (error) {
        console.error('Failed to refresh data:', error);
      }
    }

    const deleteExistingMaterial = async () => {
      if (!materialToDelete.value) return;
      
      const materialId = materialToDelete.value.id || materialToDelete.value._id;
      const topicId = materialToDelete.value.topicId;
      
      if (!topicId) {
        console.error('Unable to determine the topic of the material, please ensure the material is correctly associated with a topic');
        closeDeleteModal();
        return;
      }
      
      try {
        console.log(`Starting to delete material: topicId=${topicId}, materialId=${materialId}`);
        
        // Call delete API
        await materialsStore.deleteMaterial(topicId, materialId);
        
        console.log('Material deleted successfully, updating view');
        
        // Remove deleted material from view
        removeDeletedMaterialFromView(materialId, topicId);
        
        // Close delete confirmation dialog
        closeDeleteModal();
      } catch (error) {
        console.error('Failed to delete material:', error);
        // Show error message
      }
    }

    // Retry fetching data
    const retryFetch = async () => {
      try {
        await loadInitialData();
      } catch (error) {
        console.error('Failed to retry fetching data:', error);
      }
    }

    const formatContent = (content) => {
      if (!content) return '';
      
      // URL regex, match http and https links
      const urlRegex = /(https?:\/\/[^\s]+)/g;
      
        // Convert links to HTML links
      return content.replace(urlRegex, (url) => {
        // Ensure URL starts with http or https
        const fullUrl = url.startsWith('http') ? url : `https://${url}`;
        return `<a href="${fullUrl}" target="_blank" rel="noopener noreferrer" class="content-link">${url}</a>`;
      });
    }

    const viewMaterial = (material) => {
      selectedMaterial.value = material
      showViewModal.value = true
      // Prevent scrolling of background content
      document.body.style.overflow = 'hidden'
    }

    const closeViewModal = () => {
      showViewModal.value = false
      selectedMaterial.value = null
      // Restore scrolling
      document.body.style.overflow = 'auto'
    }

    // Modify template part
    return {
      materialsStore,
      topicsStore,
      showAddMaterialModal,
      showDeleteModal,
      showEditModal,
      showViewModal,
      newMaterial,
      editingMaterial,
      loadingTopics,
      loadingMaterials,
      materialToDelete,
      topicsWithMaterials,
      
      // methods
      openAddMaterialModal,
      closeAddMaterialModal,
      submitNewMaterial,
      getMaterialsByTopic,
      getResourceIcon,
      confirmDelete,
      closeDeleteModal,
      deleteExistingMaterial,
      openEditMaterial,
      closeEditModal,
      submitEditMaterial,
      removeDeletedMaterialFromView,
      refreshData,
      retryFetch,
      formatContent,
      viewMaterial,
      closeViewModal,
      selectedMaterial
    }
  }
}
</script>

<style scoped>
.teacher-materials-page {
  display: flex;
  min-height: 100vh;
  background-color: #f8f9fa;
  background-image: linear-gradient(to bottom right, #f8f9fa, #e9ecef);
  font-family: 'Helvetica Neue', Arial, sans-serif;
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
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 40px;
}

.page-title {
  font-size: 36px;
  margin: 0;
  color: #2c3e50;
  font-weight: 700;
  letter-spacing: 0.5px;
  display: flex;
  align-items: center;
  gap: 15px;
}

.page-title i {
  color: #0066cc;
  font-size: 32px;
}

.header-actions {
  display: flex;
  justify-content: flex-end;
}

.action-button {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 8px;
  border: none;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 15px;
}

.refresh-button {
  background-color: #6c757d;
  color: white;
  margin-right: 10px;
}

.refresh-button:hover {
  background-color: #5a6268;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(108, 117, 125, 0.2);
}

.refresh-button i {
  font-size: 16px;
}

.add-button {
  background-color: #0066cc;
  color: white;
}

.add-button:hover {
  background-color: #0055aa;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 102, 204, 0.2);
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  min-height: 100px;
}

.loading-spinner {
  width: 30px;
  height: 30px;
  border: 3px solid rgba(0, 102, 204, 0.1);
  border-radius: 50%;
  border-top-color: #0066cc;
  animation: spin 1s ease-in-out infinite;
  margin-bottom: 10px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px;
  color: #dc3545;
  text-align: center;
}

.error-container i {
  font-size: 48px;
  margin-bottom: 15px;
}

.retry-button {
  margin-top: 15px;
  padding: 8px 20px;
  background-color: #dc3545;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.retry-button:hover {
  background-color: #c82333;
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

.material-section {
  background-color: white;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  margin-bottom: 30px;
}

.material-section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 22px;
  padding: 24px 30px;
  margin: 0;
  color: #2c3e50;
  border-bottom: 1px solid #e0e0e0;
  background: linear-gradient(to right, #f8f9fa, white);
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.material-table {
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

.material-name {
  display: flex;
  align-items: center;
  gap: 12px;
  font-weight: 500;
  color: #0066cc;
}

.material-name i {
  color: #0066cc;
  font-size: 20px;
  width: 32px;
  height: 32px;
  background-color: rgba(0, 102, 204, 0.1);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.material-name:hover i {
  background-color: #0066cc;
  color: white;
  transform: scale(1.1);
}

.actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.action-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 16px;
  color: white;
}

.view-button {
  background-color: #0066cc;
  box-shadow: 0 2px 6px rgba(0, 102, 204, 0.2);
}

.view-button:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(0, 102, 204, 0.3);
}

.edit-button {
  background-color: #ffc107;
  box-shadow: 0 2px 6px rgba(255, 193, 7, 0.2);
}

.edit-button:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(255, 193, 7, 0.3);
}

.delete-button {
  background-color: #dc3545;
  box-shadow: 0 2px 6px rgba(220, 53, 69, 0.2);
}

.delete-button:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(220, 53, 69, 0.3);
}

.empty-message {
  text-align: center;
  color: #6c757d;
  font-style: italic;
  padding: 30px !important;
}

/* Modal styles */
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
  animation: fadeIn 0.3s ease-out;
}

.modal-content {
  background-color: white;
  border-radius: 16px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  animation: slideIn 0.3s ease-out;
  padding: 0;
}

@keyframes slideIn {
  from {
    transform: translateY(-20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 30px;
  border-bottom: 1px solid #e0e0e0;
}

.modal-header h2 {
  margin: 0;
  font-size: 24px;
  color: #2c3e50;
}

.close-button {
  background: none;
  border: none;
  font-size: 20px;
  color: #6c757d;
  cursor: pointer;
  transition: color 0.3s;
}

.close-button:hover {
  color: #dc3545;
}

.modal-body {
  padding: 30px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #2c3e50;
}

.form-group input,
.form-group textarea,
.form-group select {
  width: 100%;
  padding: 12px;
  border: 1px solid #ced4da;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s;
  margin: 0;
  box-sizing: border-box;
}

.form-group input:focus,
.form-group textarea:focus,
.form-group select:focus {
  border-color: #0066cc;
  outline: none;
  box-shadow: 0 0 0 3px rgba(0, 102, 204, 0.1);
}

.file-hint {
  display: block;
  margin-top: 8px;
  color: #6c757d;
  font-size: 14px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 30px;
}

.cancel-button {
  padding: 10px 20px;
  background-color: #6c757d;
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.3s;
}

.cancel-button:hover {
  background-color: #5a6268;
}

.submit-button {
  padding: 10px 20px;
  background-color: #0066cc;
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.3s;
}

.submit-button:hover {
  background-color: #0055aa;
}

.submit-button:disabled {
  background-color: #a0c4ff;
  cursor: not-allowed;
}

.delete-confirm-button {
  background-color: #dc3545;
}

.delete-confirm-button:hover {
  background-color: #c82333;
}

.info-value {
  padding: 12px;
  background-color: #f8f9fa;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  color: #2c3e50;
}

@media (max-width: 768px) {
  .content-wrapper {
    padding: 20px;
  }

  .header-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 20px;
  }

  .page-title {
    font-size: 28px;
  }

  .section-title {
    font-size: 20px;
    padding: 20px;
  }

  .material-table {
    overflow-x: auto;
  }

  th, td {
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

  th, td {
    padding: 12px;
    font-size: 13px;
  }

  .material-name {
    gap: 8px;
  }

  .material-name i {
    width: 28px;
    height: 28px;
    font-size: 16px;
  }

  .action-icon {
    width: 32px;
    height: 32px;
    font-size: 14px;
  }

  .modal-content {
    width: 95%;
  }

  .modal-header h2 {
    font-size: 20px;
  }

  .form-group input,
  .form-group textarea,
  .form-group select {
    padding: 10px;
    font-size: 14px;
  }
}

.form-select {
  width: 100%;
  padding: 12px;
  border: 1px solid #ced4da;
  border-radius: 8px;
  font-size: 16px;
  background-color: white;
  transition: border-color 0.3s, box-shadow 0.3s;
}

.form-select:focus {
  border-color: #0066cc;
  outline: none;
  box-shadow: 0 0 0 3px rgba(0, 102, 204, 0.1);
}

.form-select option {
  padding: 8px;
}

.form-select option:first-child {
  color: #6c757d;
}

.delete-warning {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding: 15px;
  background-color: rgba(220, 53, 69, 0.1);
  border-left: 4px solid #dc3545;
  border-radius: 8px;
}

.warning-icon {
  font-size: 24px;
  color: #dc3545;
  margin-right: 15px;
}

.delete-message {
  margin: 0;
  color: #2c3e50;
  font-size: 16px;
  line-height: 1.5;
}

.delete-emphasis {
  font-weight: 700;
  color: #dc3545;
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