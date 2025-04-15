<template>
  <div class="material-detail-page">
    <main class="main-content">
      <div class="content-wrapper">
        <div class="material-container">
          <div class="header-section">
            <h1 class="page-title">
              <i :class="getResourceIcon(material?.icon)"></i>
              {{ material?.title }}
            </h1>
            <p class="material-description">{{ material?.description }}</p>
          </div>

          <div class="content-section">
            <div class="material-content">
              <div v-if="loading" class="loading-container">
                <i class="pi pi-spin pi-spinner"></i>
                <span>Loading content...</span>
              </div>
              <div v-else-if="error" class="error-container">
                <i class="pi pi-exclamation-triangle"></i>
                <span>{{ error }}</span>
              </div>
              <div v-else class="content-display">
                <pre v-if="isTextContent">{{ material?.content }}</pre>
                <video v-else-if="isVideoContent" controls>
                  <source :src="material.content" type="video/mp4">
                  Your browser does not support the video tag.
                </video>
                <iframe v-else-if="isPdfContent" :src="material?.content" width="100%" height="600px"></iframe>
                <div v-else class="unsupported-content">
                  <i class="pi pi-exclamation-circle"></i>
                  <span>This content type is not supported for preview.</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import { useTopicsStore } from '@/stores/topics'
import { onMounted, ref, computed } from 'vue'
import { useRoute } from 'vue-router'

export default {
  name: 'MaterialDetailView',
  setup() {
    const topicsStore = useTopicsStore()
    const route = useRoute()
    const loading = ref(false)
    const error = ref(null)
    const material = ref(null)

    const getResourceIcon = (icon) => {
      const icons = {
        pdf: 'pi-file-pdf',
        video: 'pi-video',
        document: 'pi-file',
        default: 'pi-file'
      }
      return `pi ${icons[icon] || icons.default}`
    }

    const isTextContent = computed(() => {
      return material.value?.content?.startsWith('text:')
    })

    const isVideoContent = computed(() => {
      return material.value?.content?.startsWith('video:')
    })

    const isPdfContent = computed(() => {
      return material.value?.content?.startsWith('pdf:')
    })

    onMounted(async () => {
      loading.value = true
      try {
        const materialId = route.params.materialId
        
        // Fetch material details from the backend
        const response = await fetch(`http://localhost:8080/materials/${materialId}`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            'Origin': 'http://localhost:3000'
          },
          credentials: 'include',
          mode: 'cors'
        })
        if (!response.ok) {
          console.log('Response not ok:', response)
          throw new Error(`HTTP error! status: ${response.status}`)
        }

        material.value = await response.json()
        console.log("MATERIAL VALUE!",material.value)
        console.log("Material ICON!:", material.icon)
        if (!material.value) {
          throw new Error('Material not found')
        }
      } catch (err) {
        error.value = err.message
        console.error('Error loading material:', err)
      } finally {
        loading.value = false
      }
    })

    return {
      material,
      loading,
      error,
      getResourceIcon,
      isTextContent,
      isVideoContent,
      isPdfContent
    }
  }
}
</script>

<style scoped>
.material-detail-page {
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

.material-container {
  background-color: white;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

.header-section {
  padding: 30px;
  border-bottom: 1px solid #e0e0e0;
}

.page-title {
  font-size: 32px;
  margin-bottom: 15px;
  color: #2c3e50;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 15px;
}

.page-title i {
  font-size: 28px;
  color: #0066cc;
}

.material-description {
  font-size: 16px;
  color: #666;
  line-height: 1.6;
}

.content-section {
  padding: 30px;
}

.material-content {
  min-height: 400px;
  background-color: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
}

.loading-container,
.error-container,
.unsupported-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  gap: 15px;
  color: #666;
}

.loading-container i,
.error-container i,
.unsupported-content i {
  font-size: 48px;
  color: #0066cc;
}

.error-container i {
  color: #dc3545;
}

.unsupported-content i {
  color: #ffc107;
}

.content-display {
  height: 100%;
}

.content-display pre {
  white-space: pre-wrap;
  word-wrap: break-word;
  font-family: 'Courier New', Courier, monospace;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .content-wrapper {
    padding: 20px;
  }

  .header-section,
  .content-section {
    padding: 20px;
  }

  .page-title {
    font-size: 24px;
  }
}

@media (max-width: 480px) {
  .content-wrapper {
    padding: 15px;
  }

  .header-section,
  .content-section {
    padding: 15px;
  }

  .page-title {
    font-size: 20px;
  }
}
</style> 