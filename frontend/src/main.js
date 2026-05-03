import { createApp } from 'vue'
import ElementPlus from 'element-plus/dist/index.full.mjs'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'

const app = createApp(App)
app.use(ElementPlus)
app.use(router)
app.mount('#app')
