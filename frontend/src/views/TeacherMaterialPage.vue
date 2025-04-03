<template>
  <div class="topic-page">
    <main class="main-content">
      <div class="content-wrapper">
        <div class="subtopics-container">
          <div class="header-section">
            <h1 class="topic-title">
              <i class="pi pi-book"></i> {{ topicTitle }}
            </h1>
            <div class="breadcrumb">
              <span>Courses</span> 
              <i class="pi pi-angle-right"></i> 
              <span>{{ topicTitle }}</span>
            </div>
          </div>

          <!-- Teacher Controls -->
          <div class="teacher-controls">
            <button class="action-button primary" @click="showAddMaterialModal = true">
              <i class="pi pi-plus"></i> Add New Material
            </button>
            <button class="action-button secondary" @click="showBulkUploadModal = true">
              <i class="pi pi-upload"></i> Bulk Upload
            </button>
          </div>

          <div class="controls">
            <div class="sort-control">
              <span>Sort by</span>
              <select class="sort-select" v-model="sortBy">
                <option value="progress">Progress</option>
                <option value="name">Name</option>
                <option value="date">Date</option>
                <option value="views">Views</option>
              </select>
            </div>
            <div class="search-control">
              <input type="text" placeholder="Search materials..." v-model="searchQuery" class="search-input">
              <i class="pi pi-search search-icon"></i>
            </div>
          </div>

          <div class="subtopics-list">
            <Subtopic
              v-for="subtopic in filteredSubtopics"
              :key="subtopic.id"
              :title="subtopic.title"
              :type="subtopic.type"
              :category="subtopic.category"
              :progress="getSubtopicProgress(subtopic.id)"
              :isTeacher="true"
              @click="selectSubtopic(subtopic)"
              @edit="editSubtopic(subtopic)"
              @delete="confirmDeleteSubtopic(subtopic)"
            />
          </div>
          
          <div v-if="filteredSubtopics.length === 0" class="no-results">
            <i class="pi pi-search"></i>
            <p>No matching materials found</p>
          </div>
        </div>

        <div class="sidebar">
          <div class="sidebar-content">
            <div class="progress-circle" v-if="selectedSubtopic">
              <svg width="120" height="120" viewBox="0 0 120 120">
                <circle cx="60" cy="60" r="54" stroke="#e0e0e0" stroke-width="8" fill="none" />
                <circle
                  cx="60"
                  cy="60"
                  r="54"
                  stroke="#0066cc"
                  stroke-width="8"
                  fill="none"
                  :stroke-dasharray="circumference"
                  :stroke-dashoffset="dashOffset"
                  transform="rotate(-90 60 60)"
                />
              </svg>
              <span class="progress-text">{{ progress }}%</span>
              <p class="progress-label">Average Completion</p>
            </div>
            
            <div class="selected-info" v-if="selectedSubtopic">
              <h3>{{ selectedSubtopic.title }}</h3>
              <div class="info-item">
                <span class="label">Type:</span>
                <span class="value">{{ selectedSubtopic.type }}</span>
              </div>
              <div class="info-item">
                <span class="label">Category:</span>
                <span class="value">{{ selectedSubtopic.category }}</span>
              </div>
              <div class="info-item">
                <span class="label">Views:</span>
                <span class="value">{{ selectedSubtopic.views || 0 }}</span>
              </div>
              <div class="info-item">
                <span class="label">Avg. Progress:</span>
                <span class="value">{{ getSubtopicProgress(selectedSubtopic.id) }}%</span>
              </div>
              <div class="info-item" v-if="selectedSubtopic.dateAdded">
                <span class="label">Added:</span>
                <span class="value">{{ selectedSubtopic.dateAdded }}</span>
              </div>
              
              <!-- Teacher Actions -->
              <div class="teacher-action-buttons">
                <button class="action-button secondary" @click="editSubtopic(selectedSubtopic)">
                  <i class="pi pi-pencil"></i> Edit Material
                </button>
                <button class="action-button danger" @click="confirmDeleteSubtopic(selectedSubtopic)">
                  <i class="pi pi-trash"></i> Delete
                </button>
              </div>
              
              <button class="action-button primary" @click="previewMaterial">
                <i class="pi pi-eye"></i> Preview Material
              </button>
            </div>
            
            <div class="view-options">
              <button 
                class="view-option" 
                :class="{ active: activeView === 'analytics' }"
                @click="activeView = 'analytics'"
              >
                <i class="pi pi-chart-bar"></i> Analytics
              </button>
              <button 
                class="view-option" 
                :class="{ active: activeView === 'materials' }"
                @click="activeView = 'materials'"
              >
                <i class="pi pi-file"></i> All Materials
              </button>
            </div>
            
            <!-- Analytics Section -->
            <div v-if="activeView === 'analytics' && selectedSubtopic" class="analytics-section">
              <h3>Student Engagement</h3>
              <div class="analytics-item">
                <span class="label">Total Students:</span>
                <span class="value">{{ totalStudents }}</span>
              </div>
              <div class="analytics-item">
                <span class="label">Completed:</span>
                <span class="value">{{ completedCount }} ({{ completedPercentage }}%)</span>
              </div>
              <div class="analytics-item">
                <span class="label">In Progress:</span>
                <span class="value">{{ inProgressCount }} ({{ inProgressPercentage }}%)</span>
              </div>
              <div class="analytics-item">
                <span class="label">Not Started:</span>
                <span class="value">{{ notStartedCount }} ({{ notStartedPercentage }}%)</span>
              </div>
              
              <h3 class="mt-4">Time Spent</h3>
              <div class="analytics-chart">
                <div class="chart-bar" style="height: 150px; background-color: #f0f0f0;">
                  <!-- Placeholder for actual chart -->
                  <div class="chart-placeholder">Chart visualization would go here</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
    
    <!-- Add Material Modal -->
    <div class="modal-overlay" v-if="showAddMaterialModal" @click="showAddMaterialModal = false">
      <div class="modal-content" @click.stop>
        <h2>Add New Material</h2>
        <form @submit.prevent="addNewMaterial">
          <div class="form-group">
            <label for="title">Title</label>
            <input type="text" id="title" v-model="newMaterial.title" required>
          </div>
          <div class="form-group">
            <label for="type">Type</label>
            <select id="type" v-model="newMaterial.type" required>
              <option value="PDF">PDF</option>
              <option value="Video">Video</option>
              <option value="Interactive">Interactive</option>
              <option value="Exercise">Exercise</option>
            </select>
          </div>
          <div class="form-group">
            <label for="category">Category</label>
            <input type="text" id="category" v-model="newMaterial.category" required>
          </div>
          <div class="form-group">
            <label for="file">Upload File</label>
            <input type="file" id="file" @change="handleFileUpload">
          </div>
          <div class="modal-actions">
            <button type="button" class="action-button secondary" @click="showAddMaterialModal = false">Cancel</button>
            <button type="submit" class="action-button primary">Add Material</button>
          </div>
        </form>
      </div>
    </div>
    
    <!-- Bulk Upload Modal -->
    <div class="modal-overlay" v-if="showBulkUploadModal" @click="showBulkUploadModal = false">
      <div class="modal-content" @click.stop>
        <h2>Bulk Upload Materials</h2>
        <div class="upload-area">
          <i class="pi pi-cloud-upload" style="font-size: 3rem;"></i>
          <p>Drag and drop files here or click to browse</p>
          <input type="file" multiple @change="handleBulkUpload" style="display: none;" ref="bulkUploadInput">
          <button type="button" class="action-button secondary" @click="$refs.bulkUploadInput.click()">Browse Files</button>
        </div>
        <div class="upload-list" v-if="uploadFiles.length > 0">
          <h3>Files to upload ({{ uploadFiles.length }})</h3>
          <ul>
            <li v-for="(file, index) in uploadFiles" :key="index">
              {{ file.name }} ({{ formatFileSize(file.size) }})
            </li>
          </ul>
        </div>
        <div class="modal-actions">
          <button type="button" class="action-button secondary" @click="showBulkUploadModal = false">Cancel</button>
          <button type="button" class="action-button primary" @click="processBulkUpload" :disabled="uploadFiles.length === 0">
            Upload All
          </button>
        </div>
      </div>
    </div>
    
    <!-- Delete Confirmation Modal -->
    <div class="modal-overlay" v-if="showDeleteModal" @click="showDeleteModal = false">
      <div class="modal-content" @click.stop>
        <h2>Confirm Deletion</h2>
        <p>Are you sure you want to delete "{{ materialToDelete?.title }}"? This action cannot be undone.</p>
        <div class="modal-actions">
          <button type="button" class="action-button secondary" @click="showDeleteModal = false">Cancel</button>
          <button type="button" class="action-button danger" @click="deleteSubtopic">Delete</button>
        </div>
      </div>
    </div>

    <div class="view-options">
              <button 
                class="view-option" 
                :class="{ active: activeView === 'analytics' }"
                @click="activeView = 'analytics'"
              >
                <i class="pi pi-chart-bar"></i> Analytics
              </button>
              <button 
                class="view-option" 
                :class="{ active: activeView === 'materials' }"
                @click="activeView = 'materials'"
              >
                <i class="pi pi-file"></i> All Materials
              </button>
            </div>
  </div>
</template>

<script>
import NavigationBar from '../components/NavigationBar.vue';
import Subtopic from '../components/Subtopic.vue';
import { useMaterialsStore } from '../stores/materials';

export default {
  name: 'TeacherMaterialPage',
  components: {
    Subtopic,
    NavigationBar,
  },
  props: {
    id: {
      type: [String, Number],
      default: null
    }
  },
  data() {
    return {
      topicTitle: "Requirements Engineering",
      sortBy: "name",
      searchQuery: "",
      activeView: "materials",
      selectedSubtopic: null,
      showAddMaterialModal: false,
      showBulkUploadModal: false,
      showDeleteModal: false,
      materialToDelete: null,
      uploadFiles: [],
      newMaterial: {
        title: '',
        type: 'PDF',
        category: '',
        file: null
      },
      // User progress data
      userProgress: {
        // Store completion progress for each material, key is material ID, value is completion percentage
        materialProgress: {},
        // Store last access time
        lastAccessed: {}
      },
      subtopics: [
        { id: 1, title: 'Lecture.pdf', type: 'Domain Properties', category: 'Software Requirements', totalPages: 20, currentPage: 0, views: 42, dateAdded: '2 days ago' },
        { id: 2, title: 'Something.mp4', type: 'Youtube.com/Requirements-engineering', category: 'Exercise', duration: 600, currentTime: 0, views: 28, dateAdded: 'Yesterday' },
        { id: 3, title: 'Lecture.pdf', type: 'Domain Properties', category: 'Software Requirements', totalPages: 15, currentPage: 0, views: 35, dateAdded: '3 days ago' },
        { id: 4, title: 'Subtopic 4', type: 'Type 4', category: 'Category 4', totalPages: 10, currentPage: 0, views: 19, dateAdded: 'Today' },
        { id: 5, title: 'Subtopic 5', type: 'Type 5', category: 'Category 5', totalPages: 8, currentPage: 0, views: 12, dateAdded: '1 week ago' },
        { id: 6, title: 'Subtopic 6', type: 'Type 6', category: 'Category 6', duration: 450, currentTime: 0, views: 8, dateAdded: '2 days ago' },
        { id: 7, title: 'Subtopic 7', type: 'Type 7', category: 'Category 7', totalPages: 12, currentPage: 0, views: 15, dateAdded: 'Yesterday' },
        { id: 8, title: 'Subtopic 8', type: 'Type 8', category: 'Category 8', duration: 300, currentTime: 0, views: 22, dateAdded: '4 days ago' },
      ],
      // Analytics data
      totalStudents: 87,
      studentProgress: {
        // Simulated student progress data
        1: { completed: 35, inProgress: 42, notStarted: 10 },
        2: { completed: 28, inProgress: 35, notStarted: 24 },
        3: { completed: 40, inProgress: 30, notStarted: 17 },
        4: { completed: 15, inProgress: 45, notStarted: 27 },
        5: { completed: 22, inProgress: 38, notStarted: 27 },
        6: { completed: 18, inProgress: 32, notStarted: 37 },
        7: { completed: 25, inProgress: 40, notStarted: 22 },
        8: { completed: 30, inProgress: 35, notStarted: 22 },
      }
    };
  },
  computed: {
    filteredSubtopics() {
      let result = [...this.subtopics];
      
      // Search filtering
      if (this.searchQuery) {
        const query = this.searchQuery.toLowerCase();
        result = result.filter(item => 
          item.title.toLowerCase().includes(query) || 
          item.type.toLowerCase().includes(query) || 
          item.category.toLowerCase().includes(query)
        );
      }
      
      // Sorting
      switch(this.sortBy) {
        case 'name':
          result.sort((a, b) => a.title.localeCompare(b.title));
          break;
        case 'date':
          // Sort by last access time
          result.sort((a, b) => {
            const timeA = this.userProgress.lastAccessed[a.id] || 0;
            const timeB = this.userProgress.lastAccessed[b.id] || 0;
            return timeB - timeA;
          });
          break;
        case 'progress':
          // Sort by progress
          result.sort((a, b) => {
            const progressA = this.getSubtopicProgress(a.id);
            const progressB = this.getSubtopicProgress(b.id);
            return progressB - progressA;
          });
          break;
        case 'views':
          // Sort by views
          result.sort((a, b) => {
            const viewsA = a.views || 0;
            const viewsB = b.views || 0;
            return viewsB - viewsA;
          });
          break;
      }
      
      return result;
    },
    progress() {
      // If a material is selected, return its progress
      if (this.selectedSubtopic) {
        return this.getSubtopicProgress(this.selectedSubtopic.id);
      }
      // Otherwise return average progress of all materials
      return this.getOverallProgress();
    },
    circumference() {
      return 2 * Math.PI * 54;
    },
    dashOffset() {
      return this.circumference * (1 - this.progress / 100);
    },
    // Analytics computed properties
    completedCount() {
      if (!this.selectedSubtopic) return 0;
      return this.studentProgress[this.selectedSubtopic.id]?.completed || 0;
    },
    inProgressCount() {
      if (!this.selectedSubtopic) return 0;
      return this.studentProgress[this.selectedSubtopic.id]?.inProgress || 0;
    },
    notStartedCount() {
      if (!this.selectedSubtopic) return 0;
      return this.studentProgress[this.selectedSubtopic.id]?.notStarted || 0;
    },
    completedPercentage() {
      return Math.round((this.completedCount / this.totalStudents) * 100);
    },
    inProgressPercentage() {
      return Math.round((this.inProgressCount / this.totalStudents) * 100);
    },
    notStartedPercentage() {
      return Math.round((this.notStartedCount / this.totalStudents) * 100);
    }
  },
  methods: {
    selectSubtopic(subtopic) {
      this.selectedSubtopic = subtopic;
      // Record last access time
      this.userProgress.lastAccessed[subtopic.id] = Date.now();
      this.saveProgress();
    },
    // Get progress for a single material
    getSubtopicProgress(subtopicId) {
      // If progress data exists in local storage, use it
      if (this.userProgress.materialProgress[subtopicId] !== undefined) {
        return this.userProgress.materialProgress[subtopicId];
      }
      
      // Otherwise calculate default progress
      const subtopic = this.subtopics.find(s => s.id === subtopicId);
      if (!subtopic) return 0;
      
      let progress = 0;
      if (subtopic.totalPages && subtopic.currentPage) {
        progress = Math.round((subtopic.currentPage / subtopic.totalPages) * 100);
      } else if (subtopic.duration && subtopic.currentTime) {
        progress = Math.round((subtopic.currentTime / subtopic.duration) * 100);
      }
      
      return progress;
    },
    // Get overall progress
    getOverallProgress() {
      if (this.subtopics.length === 0) return 0;
      
      let totalProgress = 0;
      this.subtopics.forEach(subtopic => {
        totalProgress += this.getSubtopicProgress(subtopic.id);
      });
      
      return Math.round(totalProgress / this.subtopics.length);
    },
    // Update material progress
    updateProgress(subtopicId, value) {
      this.userProgress.materialProgress[subtopicId] = value;
      this.userProgress.lastAccessed[subtopicId] = Date.now();
      this.saveProgress();
    },
    // Save progress to local storage
    saveProgress() {
      localStorage.setItem('userProgress', JSON.stringify(this.userProgress));
    },
    // Load progress from local storage
    loadProgress() {
      const savedProgress = localStorage.getItem('userProgress');
      if (savedProgress) {
        this.userProgress = JSON.parse(savedProgress);
      }
    },
    // Teacher specific methods
    editSubtopic(subtopic) {
      // In a real app, this would open an edit form or navigate to an edit page
      console.log('Edit subtopic:', subtopic);
      alert(`Editing ${subtopic.title} - This would open an edit form in a real application`);
    },
    confirmDeleteSubtopic(subtopic) {
      this.materialToDelete = subtopic;
      this.showDeleteModal = true;
    },
    deleteSubtopic() {
      if (!this.materialToDelete) return;
      
      // In a real app, this would call an API to delete the material
      this.subtopics = this.subtopics.filter(s => s.id !== this.materialToDelete.id);
      
      // If the deleted material was selected, clear selection
      if (this.selectedSubtopic && this.selectedSubtopic.id === this.materialToDelete.id) {
        this.selectedSubtopic = null;
      }
      
      this.showDeleteModal = false;
      this.materialToDelete = null;
    },
    previewMaterial() {
      if (!this.selectedSubtopic) return;
      // In a real app, this would open a preview of the material
      alert(`Previewing ${this.selectedSubtopic.title} - This would open the material in a preview mode`);
    },
    handleFileUpload(event) {
      this.newMaterial.file = event.target.files[0];
    },
    addNewMaterial() {
      // In a real app, this would call an API to add the material
      const newId = Math.max(...this.subtopics.map(s => s.id)) + 1;
      
      const newMaterial = {
        id: newId,
        title: this.newMaterial.title,
        type: this.newMaterial.type,
        category: this.newMaterial.category,
        dateAdded: 'Just now',
        views: 0
      };
      
      // Add appropriate properties based on type
      if (this.newMaterial.type === 'PDF') {
        newMaterial.totalPages = 10;
        newMaterial.currentPage = 0;
      } else if (this.newMaterial.type === 'Video') {
        newMaterial.duration = 300;
        newMaterial.currentTime = 0;
      }
      
      this.subtopics.push(newMaterial);
      this.showAddMaterialModal = false;
      
      // Reset form
      this.newMaterial = {
        title: '',
        type: 'PDF',
        category: '',
        file: null
      };
    },
    handleBulkUpload(event) {
      this.uploadFiles = Array.from(event.target.files);
    },
    processBulkUpload() {
      // In a real app, this would process all files for upload
      alert(`Uploading ${this.uploadFiles.length} files - This would process the upload in a real application`);
      this.uploadFiles = [];
      this.showBulkUploadModal = false;
    },
    formatFileSize(bytes) {
      if (bytes < 1024) return bytes + ' bytes';
      else if (bytes < 1048576) return (bytes / 1024).toFixed(1) + ' KB';
      else return (bytes / 1048576).toFixed(1) + ' MB';
    }
  },
  mounted() {
    // Load saved progress
    this.loadProgress();
    
    // If ID parameter exists, find corresponding subtopic
    if (this.id) {
      const found = this.subtopics.find(s => s.id.toString() === this.id.toString());
      if (found) {
        this.selectedSubtopic = found;
        // Record access time
        this.userProgress.lastAccessed[found.id] = Date.now();
        this.saveProgress();
      }
    } else if (this.subtopics.length > 0) {
      // Default to first one
      this.selectedSubtopic = this.subtopics[0];
      // Record access time
      this.userProgress.lastAccessed[this.subtopics[0].id] = Date.now();
      this.saveProgress();
    }
  }
};
</script>

<style scoped>
.topic-page {
  display: flex;
  min-height: 100vh;
  background-color: #f8f9fa;
  overflow: hidden;
  font-family: 'Helvetica Neue', Arial, sans-serif;
}

.main-content {
  flex: 1;
  height: calc(100vh - 80px);
  overflow-y: auto;
  position: relative;
}

.content-wrapper {
  display: flex;
  min-height: 100%;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
  position: relative;
}

.subtopics-container {
  flex: 1;
  padding: 30px 40px;
  margin-right: 320px;
  overflow-y: visible;
  height: auto;
}

.header-section {
  margin-bottom: 25px;
}

.topic-title {
  font-size: 28px;
  margin-bottom: 10px;
  color: #2c3e50;
  font-weight: 600;
  letter-spacing: 0.5px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #6c757d;
}

/* Teacher specific styles */
.teacher-controls {
  display: flex;
  gap: 15px;
  margin-bottom: 25px;
}

.controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  background-color: white;
  padding: 15px 20px;
  border-radius: 10px;
  box-shadow: 0 3px 10px rgba(0,0,0,0.05);
}

.sort-control {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #555;
}

.sort-select {
  padding: 8px 12px;
  border-radius: 8px;
  border: 1px solid #ddd;
  background-color: #f8f9fa;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  min-width: 120px;
}

.sort-select:hover, .sort-select:focus {
  border-color: #0066cc;
  outline: none;
  box-shadow: 0 0 0 2px rgba(0,102,204,0.1);
}

.search-control {
  position: relative;
  width: 250px;
}

.search-input {
  width: 80%;
  padding: 8px 12px 8px 35px;
  border-radius: 8px;
  border: 1px solid #ddd;
  background-color: #f8f9fa;
  font-size: 14px;
  transition: all 0.2s;
}

.search-input:hover, .search-input:focus {
  border-color: #0066cc;
  outline: none;
  box-shadow: 0 0 0 2px rgba(0,102,204,0.1);
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #6c757d;
}

.subtopics-list {
  display: flex;
  flex-wrap: wrap;
  gap: 40px;
  margin-bottom: 50px;
  padding: 10px;
}

:deep(.subtopic-wrapper) {
  width: calc(33.333% - 30px);
  box-sizing: border-box;
}

:deep(.subtopic-card) {
  padding: 28px;
  border-radius: 16px;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
  background-color: white;
  height: 100%;
  display: flex;
  flex-direction: column;
}

:deep(.subtopic-card:hover) {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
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
}

.no-results i {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

/* Sidebar styles */
.sidebar {
  position: fixed;
  right: 0;
  width: 320px;
  height: 100%;
  background-color: white;
  border-left: 1px solid #e0e0e0;
  box-shadow: -2px 0 10px rgba(0,0,0,0.05);
  overflow-y: auto;
}

.sidebar-content {
  padding: 30px 20px;
  display: flex;
  flex-direction: column;
  gap: 30px;
  height: 100%;
}

.progress-circle {
  position: relative;
  width: 120px;
  height: 120px;
  margin: 0 auto 20px;
  text-align: center;
}

.progress-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 24px;
  font-weight: bold;
  color: #0066cc;
}

.progress-label {
  text-align: center;
  font-size: 14px;
  color: #6c757d;
  margin-top: 10px;
}

.selected-info {
  background-color: #f8f9fa;
  padding: 20px;
  border-radius: 10px;
  margin-bottom: 20px;
}

.selected-info h3 {
  font-size: 18px;
  margin-bottom: 15px;
  color: #2c3e50;
}

.info-item {
  display: flex;
  margin-bottom: 10px;
}

.info-item .label {
  width: 80px;
  color: #6c757d;
  font-size: 14px;
}

.info-item .value {
  flex: 1;
  font-size: 14px;
  color: #2c3e50;
}

.action-button {
  width: 100%;
  padding: 10px 0;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 15px;
  transition: all 0.2s;
}

.action-button.primary {
  background-color: #0066cc;
  color: white;
}

.action-button.secondary {
  background-color: #f0f2f5;
  color: #2c3e50;
}

.action-button.danger {
  background-color: #dc3545;
  color: white;
}

.action-button.primary:hover {
  background-color: #0055aa;
  box-shadow: 0 4px 8px rgba(0,102,204,0.2);
}

.action-button.secondary:hover {
  background-color: #e1e4e8;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.action-button.danger:hover {
  background-color: #c82333;
  box-shadow: 0 4px 8px rgba(220,53,69,0.2);
}

.teacher-action-buttons {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}

.teacher-action-buttons .action-button {
  margin-top: 0;
}

.view-options {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: auto;
}

.view-option {
  padding: 12px 20px;
  background-color: #f0f2f5;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.view-option:hover {
  background-color: #e1e4e8;
}

.view-option.active {
  background-color: #0066cc;
  color: white;
  box-shadow: 0 2px 6px rgba(0,102,204,0.2);
}

/* Analytics section styles */
.analytics-section {
  background-color: #f8f9fa;
  padding: 20px;
  border-radius: 10px;
  margin-bottom: 20px;
}

.analytics-section h3 {
  font-size: 16px;
  margin-bottom: 15px;
  color: #2c3e50;
}

.analytics-item {
  display: flex;
  margin-bottom: 10px;
}

.analytics-item .label {
  width: 100px;
  color: #6c757d;
  font-size: 14px;
}

.analytics-item .value {
  flex: 1;
  font-size: 14px;
  color: #2c3e50;
}

.analytics-chart {
  margin-top: 15px;
}

.chart-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #6c757d;
  font-style: italic;
}

.mt-4 {
  margin-top: 20px;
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
}

.modal-content {
  background-color: white;
  border-radius: 10px;
  padding: 30px;
  width: 500px;
  max-width: 90%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.2);
}

.modal-content h2 {
  font-size: 20px;
  margin-bottom: 20px;
  color: #2c3e50;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #555;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 10px 12px;
  border-radius: 8px;
  border: 1px solid #ddd;
  background-color: #f8f9fa;
  font-size: 14px;
  transition: all 0.2s;
}

.form-group input:focus,
.form-group select:focus {
  border-color: #0066cc;
  outline: none;
  box-shadow: 0 0 0 2px rgba(0,102,204,0.1);
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 30px;
}

.upload-area {
  border: 2px dashed #ddd;
  border-radius: 10px;
  padding: 30px;
  text-align: center;
  margin-bottom: 20px;
  background-color: #f8f9fa;
  transition: all 0.2s;
}

.upload-area:hover {
  border-color: #0066cc;
  background-color: rgba(0,102,204,0.05);
}

.upload-area p {
  margin: 15px 0;
  color: #6c757d;
}

.upload-list {
  margin-top: 20px;
}

.upload-list h3 {
  font-size: 16px;
  margin-bottom: 10px;
  color: #2c3e50;
}

.upload-list ul {
  list-style: none;
  padding: 0;
  margin: 0;
  max-height: 200px;
  overflow-y: auto;
  border: 1px solid #eee;
  border-radius: 8px;
}

.upload-list li {
  padding: 10px 15px;
  border-bottom: 1px solid #eee;
  font-size: 14px;
  color: #2c3e50;
}

.upload-list li:last-child {
  border-bottom: none;
}

/* Responsive styles */
@media (max-width: 1024px) {
  .subtopics-container {
    margin-right: 280px;
  }
  
  .sidebar {
    width: 280px;
  }
  
  .teacher-controls {
    flex-direction: column;
  }
}

@media (max-width: 768px) {
  .content-wrapper {
    flex-direction: column;
  }
  
  .subtopics-container {
    margin-right: 0;
    padding: 20px;
    overflow-y: visible;
    height: auto;
  }
  
  .sidebar {
    position: static;
    width: 100%;
    height: auto;
    border-left: none;
    border-top: 1px solid #e0e0e0;
    box-shadow: 0 -2px 8px rgba(0,0,0,0.03);
  }
  
  .sidebar-content {
    padding: 20px;
    flex-direction: column;
  }
  
  .controls {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .search-control {
    width: 100%;
  }
  
  .view-options {
    flex-direction: row;
  }
  
  .teacher-action-buttons {
    flex-direction: column;
  }
  
  .modal-content {
    width: 95%;
    padding: 20px;
  }
}

@media (max-width: 480px) {
  .subtopics-container {
    padding: 15px;
  }
  
  :deep(.subtopic-wrapper) {
    width: 100%;
  }
  
  .subtopics-list {
    gap: 20px;
  }
  
  .topic-title {
    font-size: 22px;
  }
  
  .modal-actions {
    flex-direction: column;
  }
  
  .modal-content {
    padding: 15px;
  }
}
</style>