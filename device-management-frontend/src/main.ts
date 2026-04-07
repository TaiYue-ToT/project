import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

import App from './App.vue'
import router from './router'

const app = createApp(App)
const pinia = createPinia()

import { 
  User, Odometer, Monitor, Document, Setting, Tools,
  Plus, Search, Check, Warning, Clock
} from '@element-plus/icons-vue'
app.component('Tools', Tools)
app.component('User', User)
app.component('Odometer', Odometer)
app.component('Monitor', Monitor)  // 用 Monitor 替代 CPU
app.component('Document', Document)
app.component('Setting', Setting)
app.component('Plus', Plus)
app.component('Search', Search)
app.component('Check', Check)
app.component('Warning', Warning)
app.component('Clock', Clock)

app.use(pinia)
app.use(router)
app.use(ElementPlus)

app.mount('#app')