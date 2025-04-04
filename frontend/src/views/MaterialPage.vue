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

          <div class="controls">
            <div class="sort-control">
              <span>Sort by</span>
              <select class="sort-select" v-model="sortBy">
                <option value="progress">Progress</option>
                <option value="name">Name</option>
                <option value="date">Date</option>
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
              @click="selectSubtopic(subtopic)"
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
              <p class="progress-label">Completion Progress</p>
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
                <span class="label">Progress:</span>
                <span class="value">{{ getSubtopicProgress(selectedSubtopic.id) }}%</span>
              </div>
              <div class="info-item" v-if="userProgress.lastAccessed[selectedSubtopic.id]">
                <span class="label">Last Access:</span>
                <span class="value">{{ new Date(userProgress.lastAccessed[selectedSubtopic.id]).toLocaleString() }}</span>
              </div>
              <button class="action-button primary" @click="simulateProgress">
                <i class="pi pi-play"></i> Start Learning
              </button>
            </div>
            
            <div class="view-options">
              <button 
                class="view-option" 
                :class="{ active: activeView === 'material' }"
                @click="activeView = 'material'"
              >
                <i class="pi pi-book"></i> All Material
              </button>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import NavigationBar from '../components/NavigationBar.vue';
import Subtopic from '../components/Subtopic.vue';

export default {
  name: 'TopicPage',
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
      activeView: "material", // Changed default value to 'material' instead of 'materials'
      selectedSubtopic: null,
      // User progress data
      userProgress: {
        // Store completion progress for each material, key is material ID, value is completion percentage
        materialProgress: {},
        // Store last access time
        lastAccessed: {}
      },
      subtopics: [
        { id: 1, title: 'Lecture.pdf', type: 'Domain Properties', category: 'Software Requirements', totalPages: 20, currentPage: 0 },
        { id: 2, title: 'Something.mp4', type: 'Youtube.com/Requirements-engineering', category: 'Exercise', duration: 600, currentTime: 0 },
        { id: 3, title: 'Lecture.pdf', type: 'Domain Properties', category: 'Software Requirements', totalPages: 15, currentPage: 0 },
        { id: 4, title: 'Subtopic 4', type: 'Type 4', category: 'Category 4', totalPages: 10, currentPage: 0 },
        { id: 5, title: 'Subtopic 5', type: 'Type 5', category: 'Category 5', totalPages: 8, currentPage: 0 },
        { id: 6, title: 'Subtopic 6', type: 'Type 6', category: 'Category 6', duration: 450, currentTime: 0 },
        { id: 7, title: 'Subtopic 7', type: 'Type 7', category: 'Category 7', totalPages: 12, currentPage: 0 },
        { id: 8, title: 'Subtopic 8', type: 'Type 8', category: 'Category 8', duration: 300, currentTime: 0 },
      ],
    };
  },
  computed: {
    filteredSubtopics() {
      // Keep existing code unchanged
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
    // Simulate learning progress update
    simulateProgress() {
      if (!this.selectedSubtopic) return;
      
      const id = this.selectedSubtopic.id;
      let currentProgress = this.getSubtopicProgress(id);
      
      // Increase progress by 10%, max 100%
      currentProgress = Math.min(100, currentProgress + 10);
      this.updateProgress(id, currentProgress);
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
  overflow: hidden; /* Change this */
  font-family: 'Helvetica Neue', Arial, sans-serif;
}

.main-content {
  flex: 1;
  height: calc(100vh - 80px);
  overflow-y: auto; /* Modified to allow vertical scrolling */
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
  overflow-y: visible; /* Changed to visible to allow content overflow */
  height: auto; /* Changed to auto to adapt height to content */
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
  gap: 40px; /* Increase spacing between cards */
  margin-bottom: 50px; /* Increase bottom margin */
  padding: 10px; /* Add padding */
}

:deep(.subtopic-wrapper) {
  width: calc(33.333% - 30px);
  box-sizing: border-box;
  /* Removed margin-bottom here because we're using the gap property */
}

:deep(.subtopic-card) {
  padding: 28px;
  border-radius: 16px; /* Increase border radius */
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1); /* Enhance shadow effect */
  transition: transform 0.3s, box-shadow 0.3s; /* Smooth transition effect */
  background-color: white;
  height: 100%;
  display: flex;
  flex-direction: column;
}

:deep(.subtopic-card:hover) {
  transform: translateY(-8px); /* Increase upward movement on hover */
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15); /* Enhance shadow on hover */
}

:deep(.subtopic-title) {
  font-size: 18px;
  margin-bottom: 12px; /* Increase spacing below title */
  font-weight: 600;
  color: #2c3e50;
}

:deep(.subtopic-type),
:deep(.subtopic-category) {
  margin-bottom: 10px; /* Increase spacing between type and category */
  color: #6c757d;
  display: flex;
  align-items: center;
  gap: 8px;
}

:deep(.subtopic-progress) {
  margin-top: 15px; /* Increase spacing above progress bar */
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
  height: 90%;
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

.action-button.primary:hover {
  background-color: #0055aa;
  box-shadow: 0 4px 8px rgba(0,102,204,0.2);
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

/* Responsive styles */
@media (max-width: 1024px) {
  .subtopics-container {
    margin-right: 280px;
  }
  
  .sidebar {
    width: 280px;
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
    margin-top: 20px;
  }
  
  .view-option {
    flex: 1;
  }
}

@media (max-width: 480px) {
  .subtopics-container {
    padding: 15px;
  }
  
  .subtopics-list {
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 25px; /* Slightly reduce spacing on medium screens */
  }
  
  .view-options {
    flex-direction: column;
  }
  
  .topic-title {
    font-size: 22px;
  }
}

/* 添加 All Material 视图样式 */
.material-view {
  background-color: #f8f9fa;
  padding: 20px;
  border-radius: 10px;
  margin-bottom: 20px;
}

.material-view h3 {
  font-size: 18px;
  margin-bottom: 15px;
  color: #2c3e50;
}

.material-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 400px;
  overflow-y: auto;
}

.material-item {
  display: flex;
  align-items: center;
  padding: 12px 15px;
  background-color: white;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}

.material-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.material-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background-color: #e6f0fa;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  color: #0066cc;
  font-size: 18px;
}

.material-info {
  flex: 1;
}

.material-title {
  font-weight: 500;
  margin-bottom: 5px;
  color: #2c3e50;
}

.material-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #6c757d;
}

.material-progress {
  color: #0066cc;
  font-weight: 500;
}
</style>