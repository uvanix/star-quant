import {createApp} from 'vue'
import App from '@/App.vue'
import ElementPlus from 'element-plus'
import router from '@/router'

import '@/styles/index.scss'
// import 'element-plus/dist/index.css'
import 'uno.css'

const app = createApp(App)

app.use(ElementPlus)
app.use(router)
app.mount('#app')
