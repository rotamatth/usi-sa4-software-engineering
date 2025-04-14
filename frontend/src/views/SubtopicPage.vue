<template>
  <div class="topic-page">
    <main class="main-content">
      <div class="content-wrapper">
        <div class="subtopics-container">
          <div class="header-section">
            <h1 class="topic-title">
              <i class="pi pi-book"></i> {{ topicTitle }}
            </h1>
          </div>

          <div v-if="loading" class="loading-message">
            <div class="loading-spinner"></div>
            <p>Loading content...</p>
          </div>

          <div v-else-if="error" class="error-message">
            <p>{{ error }}</p>
            <button @click="loadItems" class="retry-button">Retry</button>
          </div>

          <div v-else class="subtopics-list">
            <Subtopic v-for="item in items" :key="item.id" :id="item.id" :title="item.title" :type="item.type"
              :category="item.category" :progress="item.progress" :draft="item.draft" :description="item.description"
              :content="item.content" @click="selectSubtopic(item)" />
          </div>

          <div v-if="!loading && !error && items.length === 0" class="no-results">
            <i class="pi pi-search"></i>
            <p>No content available for this topic</p>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import NavigationBar from '../components/NavigationBar.vue';
import Subtopic from '../components/Subtopic.vue';
import { useTopicsStore } from '@/stores/topics'
import { useUsersStore } from '@/stores/users'
import { onMounted, ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

export default {
  components: {
    NavigationBar,
    Subtopic
  },
  setup() {
    const route = useRoute()
    const router = useRouter()
    const topicId = route.params.topicId
    const topicTitle = ref('')
    const items = ref([])
    const loading = ref(true)
    const error = ref(null)
    const currentUserId = ref(null)

    const loadResources = async () => {
      try {
        loading.value = true
        error.value = null

        // 1. Fetch current user ID
        const userRes = await fetch('http://localhost:8080/users/login', {
          credentials: 'include'
        })
        if (!userRes.ok) throw new Error('Failed to fetch user data')
        const [userData] = await userRes.json()
        currentUserId.value = userData.id

        // 2. Parallel fetching of topic metadata, materials, and exercises
        const [topicRes, materialsRes, exercisesRes] = await Promise.all([
          fetch(`http://localhost:8080/topics/${topicId}`, { credentials: 'include' }),
          fetch(`http://localhost:8080/topics/${topicId}/materials`, { credentials: 'include' }),
          fetch(`http://localhost:8080/topics/${topicId}/exercises`, { credentials: 'include' })
        ])


        console.log('topicRes', topicRes)
        console.log('materialsRes', materialsRes)
        console.log('exercisesRes', exercisesRes)


        // 3. Handle topic metadata
        if (!topicRes.ok) throw new Error('Failed to load topic details')
        const topicData = await topicRes.json()
        topicTitle.value = topicData.name

        // 4. Process materials response
        const materials = materialsRes.ok
          ? await materialsRes.json()
          : []

        // 5. Process exercises response
        const rawExercises = exercisesRes.ok
          ? await exercisesRes.json()
          : []


        console.log('materials', materials)
        console.log('rawExercises', rawExercises)
        // 6. Fetch completed exercises
        const completedRes = await fetch(
          `http://localhost:8080/exercises/completed/${currentUserId.value}`,
          { credentials: 'include' }
        )
        const completedExercises = completedRes.ok
          ? await completedRes.json()
          : []

        console.log('completedExercises', completedExercises)

        // 7. Transform and merge data
        items.value = [
          ...materials.map(material => ({
            id: material.id,
            title: material.title,
            description: material.description,
            type: 'material',
            progress: 0,
            content: material.content
          })),
          ...rawExercises
            .filter(exercise => !exercise.draft)
            .map(exercise => ({
              id: exercise.id,
              title: exercise.title,
              description: exercise.description,
              type: 'exercise',
              draft: exercise.draft,
              progress: completedExercises.some(ce => ce.id === exercise.id) ? 100 : 0
            }))
        ]

      } catch (err) {
        error.value = `Loading failed: ${err.message}`
        console.error('Data loading error:', err)
      } finally {
        loading.value = false
      }
    }

    console.log('items', items.value)

    const handleItemSelection = async (item) => {
      // If the exercise is a draft, do not execute the jump
      if (item.type === 'exercise' && item.draft) {
        return;
      }

      if (item.type === 'exercise') {
        if (item.progress === 100) {
          try {
            // For completed exercises, we need to get the corresponding attempt ID
            // Directly fetch the user's most recent attempt for this exercise
            const response = await fetch(
              `http://localhost:8080/exercises/${currentUserId.value}/${item.id}/attempts`,
              { credentials: 'include' }
            );

            if (response.ok) {
              const attempts = await response.json();
              console.log('Fetched attempts:', attempts);

              if (attempts && attempts.length > 0) {
                // Get the most recent attempt (should be first if sorted by date)
                const mostRecentAttempt = attempts[0];

                // Navigate to the feedback view with the attempt ID
                router.push(`/exercises/${item.id}/attempts`);
                return;
              }
            }

            // Fallback - if we can't get the attempt ID, just go to the exercise
            console.warn('Could not fetch attempt ID, going to exercise page instead');
            router.push(`/exercises/${item.id}`);
          } catch (error) {
            console.error('Error fetching attempt ID:', error);
            router.push(`/exercise/${item.id}`);
          }
        } else {
          // For exercises not yet completed
          router.push(`/exercise/${item.id}`);
        }
      } else {
        // For materials
        router.push(`/materials/${item.id}`);
      }
    }

    onMounted(loadResources)

    return {
      topicTitle,
      items,
      loading,
      error,
      selectSubtopic: handleItemSelection
    }
  }
};
</script>

<style scoped>
.topic-page {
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
  content: '';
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

:deep(.subtopic-card:hover) {
  transform: translateY(-5px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.1);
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

@media (max-width: 768px) {
  .content-wrapper {
    padding: 20px;
  }

  .subtopics-list {
    gap: 25px;
  }

  .topic-title {
    font-size: 24px;
  }
}
</style>