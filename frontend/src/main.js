import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'

const app = createApp(App)
app.config.globalProperties.$env = {
    frontendUrl: import.meta.env.VITE_FRONTEND_BASE_URL,
    backendUrl: import.meta.env.VITE_BACKEND_BASE_URL,
}
app.use(createPinia())
app.use(router)
app.config.globalProperties.$env = {
    frontendUrl: import.meta.env.VITE_FRONTEND_BASE_URL,
    backendUrl: import.meta.env.VITE_BACKEND_BASE_URL,
}
app.mount('#app')
