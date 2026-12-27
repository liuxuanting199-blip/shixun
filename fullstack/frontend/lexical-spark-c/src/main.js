import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import { imgErrorDirective } from './composables/useImageFallback'
import './assets/styles.css'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.directive('img-error', imgErrorDirective)
app.mount('#app')