<template>
  <main class="main-content">
    <div class="content-wrapper">
      <div class="header-section">
        <h1 class="page-title"><i class="pi pi-search"></i> Search</h1>
        <div class="search-container">
          <div class="search-type-selector">
            <button 
              v-for="type in searchTypes" 
              :key="type.value"
              :class="['type-btn', { active: selectedType === type.value }]"
              @click="selectedType = type.value"
            >
              {{ type.label }}
            </button>
          </div>
          <div class="search-bar">
            <input
              v-model="keyword"
              @keyup.enter="search"
              placeholder="Enter keyword"
              ref="searchInput"
            />
            <button @click="search"><i class="pi pi-search"></i></button>
          </div>
        </div>
        <div v-if="loading">Loading...</div>
        <div v-if="error" class="error">{{ error }}</div>
      </div>
      <div v-if="results" class="sections-container">
        <section v-if="selectedType === 'all' || selectedType === 'topics'" class="resource-section">
          <h2 class="section-title"><i class="pi pi-book"></i> Topics</h2>
          <ul>
            <a
              v-for="topic in results.topics"
              :key="topic.id"
              :href="`http://localhost:3000/topics/${topic.id}`"
              class="result-link"
            >
              <li>{{ topic.name }}</li>
            </a>
          </ul>
          <div v-if="results.topics.length === 0" class="no-results">No topics found.</div>
        </section>
        <section v-if="selectedType === 'all' || selectedType === 'exercises'" class="resource-section">
          <h2 class="section-title"><i class="pi pi-pencil"></i> Exercises</h2>
          <ul>
            <a
              v-for="exercise in results.exercises"
              :key="exercise.id"
              class="result-link"
            >
              <li>
                <div class="exercise-content">
                  <a :href="`http://localhost:3000/exercises/${exercise.id}/attempts`" class="exercise-info">
                    <span class="result-title">{{ exercise.title }}</span><br />
                    <span class="result-description">{{ exercise.description }}</span>
                  </a>
                  <a :href="`http://localhost:3000/topics/${exercise.topicid}`" class="topic-tag">
                    <i class="pi pi-book"></i>
                    {{ topicNames[exercise.topicid] || 'Unknown Topic' }}
                  </a>
                </div>
              </li>
            </a>
          </ul>
          <div v-if="results.exercises.length === 0" class="no-results">No exercises found.</div>
        </section>
        <section v-if="selectedType === 'all' || selectedType === 'materials'" class="resource-section">
          <h2 class="section-title"><i class="pi pi-file"></i> Materials</h2>
          <ul>
            <a
              v-for="material in results.materials"
              :key="material.id"
              :href="`http://localhost:3000/material/${material.id}`"
              class="result-link"
            >
              <li>
                <div class="material-content">
                  <a :href="`http://localhost:3000/material/${material.id}`" class="material-info">
                    <span class="result-title">{{ material.title }}</span><br />
                    <span class="result-description">{{ material.description }}</span>
                  </a>
                  <a :href="`http://localhost:3000/topics/${material.topicid}`" class="topic-tag">
                    <i class="pi pi-book"></i>
                    {{ topicNames[material.topicid] || 'Unknown Topic' }}
                  </a>
                </div>
              </li>
            </a>
          </ul>
          <div v-if="results.materials.length === 0" class="no-results">No materials found.</div>
        </section>
      </div>
    </div>
  </main>
</template>

<script>
import { onMounted, watch, ref, nextTick } from 'vue';
import { useRoute } from 'vue-router';
import { useTopicsStore } from '../stores/topics';

export default {
  name: "SearchView",
  data() {
    return {
      keyword: "",
      results: null,
      loading: false,
      error: null,
      selectedType: 'all',
      searchTypes: [
        { label: 'All', value: 'all' },
        { label: 'Topics', value: 'topics' },
        { label: 'Exercises', value: 'exercises' },
        { label: 'Materials', value: 'materials' }
      ],
      topicNames: {}
    };
  },
  methods: {
    async search() {
      if (!this.keyword) return;
      if (this.$route.query.value !== this.keyword || this.$route.query.type !== this.selectedType) {
        const newUrl = `${this.$route.path}?value=${encodeURIComponent(this.keyword)}&type=${this.selectedType}`;
        window.history.pushState({}, '', newUrl);
      }
      this.loading = true;
      this.error = null;
      this.results = null;
      try {
        const encodedKeyword = encodeURIComponent(this.keyword);
        const res = await fetch(`http://localhost:8080/search/${encodedKeyword}?type=${this.selectedType}`, {
          headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json'
          },
          credentials: 'include'
        });
        if (!res.ok) throw new Error("Failed to fetch search results");
        const data = await res.json();
        console.log('Search results from server:', data);
        this.results = {
          topics: data.topics || [],
          exercises: data.exercises || [],
          materials: data.materials || [],
        };
        
        // Get names of all related topics
        const topicsStore = useTopicsStore();
        await topicsStore.fetchTopics();
        this.topicNames = {};
        topicsStore.topics.forEach(topic => {
          this.topicNames[topic.id] = topic.name;
        });
      } catch (e) {
        this.error = e.message;
      } finally {
        this.loading = false;
      }
    },
  },
  setup(_, { expose }) {
    const route = useRoute();
    const searchInput = ref(null);
    const focusInput = () => {
      nextTick(() => {
        if (searchInput.value) searchInput.value.focus();
      });
    };
    expose();
    return { route, searchInput, focusInput };
  },
  mounted() {
    this.focusInput();
    if (this.route.query.value) {
      this.keyword = this.route.query.value;
      this.selectedType = this.route.query.type || 'all';
      this.search();
    }
  },
  watch: {
    'route.query.value'(newVal) {
      if (newVal !== this.keyword) {
        this.keyword = newVal;
        this.selectedType = this.route.query.type || 'all';
        this.search();
      }
      this.focusInput();
    },
    selectedType(newType, oldType) {
      if (newType !== oldType) {
        // update the URL
        const newUrl = `${this.$route.path}?value=${encodeURIComponent(this.keyword)}&type=${newType}`;
        window.history.pushState({}, '', newUrl);
      }
    }
  }
};
</script>

<style scoped>
@import url('https://unpkg.com/primeicons/primeicons.css');

.main-content {
  flex: 1;
  height: calc(100vh - 80px);
  overflow-y: auto;
  position: relative;
  padding: 20px 0;
  background-color: #f8f9fa;
  background-image: linear-gradient(to bottom right, #f8f9fa, #e9ecef);
  font-family: "Helvetica Neue", Arial, sans-serif;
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

.page-title i {
  font-size: 32px;
  color: #0066cc;
  margin-right: 12px;
  vertical-align: middle;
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

.search-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}

.search-type-selector {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.type-btn {
  padding: 8px 16px;
  border: 1px solid #0066cc;
  background: white;
  color: #0066cc;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
}

.type-btn:hover {
  background: #e9f3ff;
}

.type-btn.active {
  background: #0066cc;
  color: white;
}

.search-bar {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
}

.search-bar input {
  padding: 0.5rem;
  width: 300px;
  border-radius: 8px;
  border: 1px solid #ccc;
  font-size: 16px;
}

.search-bar button {
  padding: 0.5rem 1rem;
  border-radius: 8px;
  border: none;
  background: linear-gradient(to right, #0066cc, #0099ff);
  color: white;
  font-size: 18px;
  cursor: pointer;
  transition: background 0.2s;
}

.search-bar button:hover {
  background: linear-gradient(to right, #0055aa, #0077cc);
}

.sections-container {
  display: flex;
  flex-direction: column;
  gap: 40px;
  animation: fadeIn 0.5s ease-out;
  max-width: 800px;
  margin: 0 auto;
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
  padding: 0 0 10px 0;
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
  gap: 10px;
}

ul {
  list-style: none;
  padding: 10px 10px 0 10px;
  margin: 0;
}

li {
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
  font-size: 17px;
  color: #2c3e50;
}

li:last-child {
  border-bottom: none;
}

.error {
  color: red;
  margin-top: 1rem;
}

.no-results {
  padding: 24px 0;
  color: #888;
  text-align: center;
  font-size: 18px;
  font-style: italic;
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
  ul {
    padding: 0 10px;
  }
}

@media (max-width: 480px) {
  .content-wrapper {
    padding: 10px;
  }
  .sections-container {
    gap: 20px;
  }
  .page-title {
    font-size: 24px;
  }
  .section-title {
    font-size: 18px;
    padding: 14px;
  }
  li {
    font-size: 15px;
    padding: 10px 0;
  }
  .search-type-selector {
    flex-wrap: wrap;
    justify-content: center;
    width: 100%;
  }
  
  .type-btn {
    padding: 6px 12px;
    font-size: 13px;
  }

  .search-bar {
    width: 100%;
    justify-content: center;
    gap: 10px;
    min-width: 0;
  }

  .search-bar input {
    flex-grow: 1;
    min-width: 0;
    box-sizing: border-box;
    padding: 0.5rem;
  }

  .search-bar button {
    flex-shrink: 0;
    width: auto;
    padding: 0.5rem 0.8rem;
    font-size: 16px;
  }
}

.result-link {
  display: block;
  color: #0066cc;
  font-weight: 600;
  text-decoration: none;
  transition: color 0.2s, box-shadow 0.2s, background 0.2s;
  border-radius: 8px;
  margin: 4px 0;
}
.result-link li {
  padding: 16px 0 16px 16px;
  border-bottom: 1px solid #f0f0f0;
  font-size: 17px;
  color: #2c3e50;
  background: transparent;
  border-radius: 8px;
  transition: background 0.2s;
}
.result-link:hover,
.result-link:focus {
  color: #666666;
  background: #f5f5f5;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  text-decoration: none;
}
.result-link:hover li,
.result-link:focus li {
  background: #f5f5f5;
  color: #666666;
}

.exercise-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  width: 100%;
}

.exercise-info {
  flex: 1;
  text-decoration: none;
  color: inherit;
}

.topic-tag {
  background: #e9f3ff;
  color: #0066cc;
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 14px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
  margin-right: 24px;
  white-space: nowrap;
  text-decoration: none;
  transition: all 0.2s ease;
  align-self: center;
}

.topic-tag:hover {
  background: #d1e7ff;
}

.exercise-info:hover .result-title {
  color: #0066cc;
}

.result-title {
  transition: color 0.2s ease;
}

.result-description {
  font-size: 15px;
  color: #6c757d;
  font-weight: 400;
  margin-top: 2px;
  display: inline-block;
}

@media (max-width: 768px) {
  .topic-tag {
    margin-left: 0;
    margin-top: 8px;
    align-self: flex-start;
  }
}

.material-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  width: 100%;
}

.material-info {
  flex: 1;
  text-decoration: none;
  color: inherit;
}

.material-info:hover .result-title {
  color: #0066cc;
}

@media (max-width: 768px) {
  .material-content .topic-tag {
    margin-left: 0;
    margin-top: 8px;
  }
}
</style> 