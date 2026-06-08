import Vue from 'vue'
import App from './App.vue'

// 引入全局方法
import './utils/prototype'

// 引入 store
import store from './store'

Vue.config.productionTip = false

App.mpType = 'app'

const app = new Vue({
  store,
  ...App
})

app.$mount()
