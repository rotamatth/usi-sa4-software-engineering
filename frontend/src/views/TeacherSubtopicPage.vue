<template>
    <div class="topic-page">
      <main class="main-content">
        <div class="content-wrapper">
          <div class="subtopics-container">
            <div class="header-section">
              <h1 class="topic-title">
                <i class="pi pi-book"></i> {{ topicTitle }}
              </h1>
              <div class="header-actions">
                <button class="action-button refresh-button" @click="loadResources" title="刷新">
                  <i class="pi pi-refresh"></i>
                </button>
                <button class="action-button add-button" @click="openAddMaterialModal">
                  <i class="pi pi-plus"></i> 添加学习材料
                </button>
                <button class="action-button add-exercise-button" @click="openAddExerciseModal">
                  <i class="pi pi-plus"></i> 添加练习
                </button>
              </div>
            </div>
  
            <div v-if="loading" class="loading-message">
              <div class="loading-spinner"></div>
              <p>加载中...</p>
            </div>
  
            <div v-else-if="error" class="error-message">
              <p>{{ error }}</p>
              <button @click="loadResources" class="retry-button">重试</button>
            </div>
  
            <div v-else class="subtopics-list">
              <Subtopic
                v-for="item in items"
                :key="item.id"
                :id="item.id"
                :title="item.title"
                :type="item.type"
                :category="item.category"
                :progress="item.progress"
                :draft="item.draft"
                :description="item.description"
                :content="item.content"
                @click="selectSubtopic(item)"
              />
            </div>
            
            <div v-if="!loading && !error && items.length === 0" class="no-results">
              <i class="pi pi-search"></i>
              <p>此主题下暂无内容，请添加学习材料或练习</p>
            </div>
          </div>
        </div>
      </main>

      <!-- 添加学习材料模态框 -->
      <div v-if="showAddMaterialModal" class="modal-overlay">
        <div class="modal-content">
          <div class="modal-header">
            <h2>添加学习材料</h2>
            <button class="close-button" @click="closeAddMaterialModal">
              <i class="pi pi-times"></i>
            </button>
          </div>
          <div class="modal-body">
            <form @submit.prevent="submitNewMaterial">
              <div class="form-group">
                <label for="title">标题</label>
                <input 
                  id="title" 
                  v-model="newMaterial.title" 
                  type="text" 
                  required
                  placeholder="输入材料标题"
                >
              </div>
              <div class="form-group">
                <label for="description">描述</label>
                <textarea 
                  id="description" 
                  v-model="newMaterial.description" 
                  rows="3"
                  placeholder="输入材料描述"
                ></textarea>
              </div>
              <div class="form-group">
                <label for="content">内容</label>
                <input 
                  id="content" 
                  v-model="newMaterial.content" 
                  type="text" 
                  required
                  placeholder="输入材料内容或URL"
                >
              </div>
              <div class="form-actions">
                <button type="button" class="cancel-button" @click="closeAddMaterialModal">取消</button>
                <button 
                  type="submit" 
                  class="submit-button" 
                  :disabled="!newMaterial.title || !newMaterial.content || loading"
                >
                  {{ loading ? '添加中...' : '添加' }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>

      <!-- 添加练习模态框 -->
      <div v-if="showAddExerciseModal" class="modal-overlay">
        <div class="modal-content">
          <div class="modal-header">
            <h2>添加练习</h2>
            <button class="close-button" @click="closeAddExerciseModal">
              <i class="pi pi-times"></i>
            </button>
          </div>
          <div class="modal-body">
            <form @submit.prevent="submitNewExercise">
              <div class="form-group">
                <label for="exercise-title">标题</label>
                <input 
                  id="exercise-title" 
                  v-model="newExercise.title" 
                  type="text" 
                  required
                  placeholder="输入练习标题"
                >
              </div>
              <div class="form-group">
                <label for="exercise-description">描述</label>
                <textarea 
                  id="exercise-description" 
                  v-model="newExercise.description" 
                  rows="3"
                  placeholder="输入练习描述"
                ></textarea>
              </div>
              <div class="form-actions">
                <button type="button" class="cancel-button" @click="closeAddExerciseModal">取消</button>
                <button 
                  type="submit" 
                  class="submit-button" 
                  :disabled="!newExercise.title || loading"
                >
                  {{ loading ? '添加中...' : '添加' }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </template>
  
  <script>
  import NavigationBar from '../components/NavigationBar.vue';
  import Subtopic from '../components/Subtopic.vue';
  import { useTopicsStore } from '@/stores/topics'
  import { useTeacherMaterialStore } from '@/stores/teacherMaterial'
  import { useUsersStore } from '@/stores/users'
  import { onMounted, ref, reactive, computed } from 'vue'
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
      const topicsStore = useTopicsStore()
      const materialsStore = useTeacherMaterialStore()
      const topicTitle = ref('')
      const items = ref([])
      const loading = ref(true)
      const error = ref(null)
      const currentUserId = ref(null)
      
      // 模态框状态
      const showAddMaterialModal = ref(false)
      const showAddExerciseModal = ref(false)
      
      // 表单数据
      const newMaterial = reactive({
        title: '',
        description: '',
        content: ''
      })
      
      const newExercise = reactive({
        title: '',
        description: ''
      })
  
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
  
          // 6. Fetch completed exercises
          const completedRes = await fetch(
            `http://localhost:8080/exercises/completed/${currentUserId.value}`,
            { credentials: 'include' }
          )
          const completedExercises = completedRes.ok 
            ? await completedRes.json()
            : []
  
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
            ...rawExercises.map(exercise => ({
              id: exercise.id,
              title: exercise.title,
              description: exercise.description,
              type: 'exercise',
              progress: completedExercises.some(ce => ce.id === exercise.id) ? 100 : 0
            }))
          ]
  
        } catch (err) {
          error.value = `加载失败: ${err.message}`
          console.error('Data loading error:', err)
        } finally {
          loading.value = false
        }
      }
  
      const handleItemSelection = (item) => {
        // if the exercise is a draft, do not execute the jump
        if (item.type === 'exercise' && item.draft) {
          return;
        }
        
        if (item.type === 'exercise') {
          router.push(`/teacher/exercises/${item.id}/edit`);
        } else if (item.type === 'material') {
          router.push(`/materials/${item.id}`);
        }
      }
      
      // 打开添加材料模态框
      const openAddMaterialModal = () => {
        showAddMaterialModal.value = true
      }
      
      // 关闭添加材料模态框
      const closeAddMaterialModal = () => {
        showAddMaterialModal.value = false
        // 重置表单
        newMaterial.title = ''
        newMaterial.description = ''
        newMaterial.content = ''
      }
      
      // 提交新材料
      const submitNewMaterial = async () => {
        if (!newMaterial.title || !newMaterial.content) {
          return
        }
        
        try {
          loading.value = true
          
          // 使用 TeacherMaterialStore 添加材料
          await materialsStore.addMaterial({
            title: newMaterial.title,
            description: newMaterial.description,
            content: newMaterial.content,
            topicId: topicId
          })
          
          // 关闭模态框
          closeAddMaterialModal()
          
          // 重新加载数据
          await loadResources()
          
        } catch (err) {
          console.error('添加材料失败:', err)
          error.value = `添加材料失败: ${err.message}`
        } finally {
          loading.value = false
        }
      }
      
      // 打开添加练习模态框
      const openAddExerciseModal = () => {
        showAddExerciseModal.value = true
      }
      
      // 关闭添加练习模态框
      const closeAddExerciseModal = () => {
        showAddExerciseModal.value = false
        // 重置表单
        newExercise.title = ''
        newExercise.description = ''
      }
      
      // 提交新练习
      const submitNewExercise = async () => {
        if (!newExercise.title) {
          return
        }
        
        try {
          loading.value = true
          
          // 创建空练习，根据API文档需要传递title、description和draft
          const createdExercise = await topicsStore.createEmptyExercise(topicId, {
            title: newExercise.title,
            description: newExercise.description,
            draft: true  // 根据API文档，draft字段默认设为true
          })
          
          // 如果成功创建了练习，导航到练习编辑页面
          if (createdExercise && createdExercise.id) {
            // 关闭模态框
            closeAddExerciseModal()
            
            // 导航到练习编辑页面
            router.push(`/teacher/exercises/${createdExercise.id}/edit`)
          } else {
            throw new Error('创建练习失败，未返回练习ID')
          }
          
        } catch (err) {
          console.error('添加练习失败:', err)
          error.value = `添加练习失败: ${err.message}`
          loading.value = false
        }
      }
  
      onMounted(loadResources)
  
      return { 
        topicTitle, 
        items, 
        loading, 
        error,
        topicId,
        // 模态框状态
        showAddMaterialModal,
        showAddExerciseModal,
        // 表单数据
        newMaterial,
        newExercise,
        // 方法
        loadResources,
        selectSubtopic: handleItemSelection,
        openAddMaterialModal,
        closeAddMaterialModal,
        submitNewMaterial,
        openAddExerciseModal,
        closeAddExerciseModal,
        submitNewExercise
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
    display: flex;
    flex-direction: column;
    align-items: center;
  }
  
  .topic-title {
    font-size: 36px;
    margin-bottom: 25px;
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
  
  .header-actions {
    display: flex;
    justify-content: center;
    gap: 15px;
    margin-top: 10px;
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
  }
  
  .refresh-button:hover {
    background-color: #5a6268;
    transform: translateY(-2px);
    box-shadow: 0 4px 8px rgba(108, 117, 125, 0.2);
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
  
  .add-exercise-button {
    background-color: #28a745;
    color: white;
  }
  
  .add-exercise-button:hover {
    background-color: #218838;
    transform: translateY(-2px);
    box-shadow: 0 4px 8px rgba(40, 167, 69, 0.2);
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
  
  .loading-message {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 60px;
    margin: 30px auto;
    max-width: 600px;
  }
  
  .loading-spinner {
    width: 60px;
    height: 60px;
    border: 5px solid rgba(0, 102, 204, 0.1);
    border-radius: 50%;
    border-top-color: #4361ee;
    animation: spin 1s linear infinite;
    margin-bottom: 30px;
  }
  
  @keyframes spin {
    to { transform: rotate(360deg); }
  }
  
  .error-message {
    background-color: rgba(255, 99, 71, 0.1);
    color: #e63946;
    padding: 30px;
    border-radius: 12px;
    margin: 30px auto;
    max-width: 600px;
    border: 1px solid rgba(230, 57, 70, 0.2);
  }
  
  .retry-button {
    background-color: #e63946;
    color: white;
    border: none;
    padding: 12px 24px;
    border-radius: 8px;
    margin-top: 20px;
    cursor: pointer;
    transition: all 0.3s ease;
    font-weight: 600;
    letter-spacing: 0.5px;
  }
  
  .retry-button:hover {
    background-color: #d00000;
    transform: translateY(-2px);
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
  
  /* 模态框样式 */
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
    
    .header-actions {
      flex-direction: column;
      gap: 10px;
    }
    
    .action-button {
      width: 100%;
      justify-content: center;
    }
    
    .modal-content {
      width: 95%;
      max-width: none;
    }
  }
  </style>