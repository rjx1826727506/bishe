import Vue from 'vue'

/**
 * 全局方法挂载到 Vue 原型上
 * 在任何组件中可通过 this.$xxx 调用
 */

// 格式化日期
Vue.prototype.$formatDate = function(date, fmt = 'yyyy-MM-dd HH:mm:ss') {
  if (!date) return ''
  if (typeof date === 'string') {
    date = new Date(date.replace(/-/g, '/'))
  }
  if (!(date instanceof Date) || isNaN(date.getTime())) return ''
  const o = {
    'M+': date.getMonth() + 1,
    'd+': date.getDate(),
    'H+': date.getHours(),
    'm+': date.getMinutes(),
    's+': date.getSeconds(),
    'S': date.getMilliseconds()
  }
  if (/(y+)/.test(fmt)) {
    fmt = fmt.replace(RegExp.$1, (date.getFullYear() + '').substr(4 - RegExp.$1.length))
  }
  for (const k in o) {
    if (new RegExp('(' + k + ')').test(fmt)) {
      fmt = fmt.replace(RegExp.$1, (RegExp.$1.length === 1) ? (o[k]) : (('00' + o[k]).substr(('' + o[k]).length)))
    }
  }
  return fmt
}

// 获取优先级文本
Vue.prototype.$priorityText = function(priority) {
  const map = { '0': '低', '1': '中', '2': '高', '3': '紧急' }
  return map[String(priority)] || '未知'
}

// 获取优先级颜色
Vue.prototype.$priorityColor = function(priority) {
  const map = { '0': '#909399', '1': '#409EFF', '2': '#E6A23C', '3': '#F56C6C' }
  return map[String(priority)] || '#909399'
}

// 获取状态文本
Vue.prototype.$statusText = function(status) {
  const map = { 'ToDo': '待开始', 'Doing': '进行中', 'OverDue': '未完成', 'Done': '已完成' }
  return map[status] || '未知'
}

// 获取打卡类型文本
Vue.prototype.$checkinTypeText = function(type) {
  const map = { '0': '拍照打卡', '1': '定位打卡', '2': '拍照+定位' }
  return map[String(type)] || '未设置'
}

// 格式化时间（简短格式）
Vue.prototype.$formatTime = function(time) {
  if (!time) return ''
  const date = new Date(time.replace(/-/g, '/'))
  if (isNaN(date.getTime())) return ''
  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  const hour = date.getHours().toString().padStart(2, '0')
  const minute = date.getMinutes().toString().padStart(2, '0')
  return `${month}-${day} ${hour}:${minute}`
}

// 确认弹窗
Vue.prototype.$confirm = function(content, title = '提示') {
  return new Promise((resolve, reject) => {
    uni.showModal({
      title: title,
      content: content,
      success: (res) => {
        if (res.confirm) {
          resolve(true)
        } else {
          resolve(false)
        }
      },
      fail: () => {
        resolve(false)
      }
    })
  })
}

// Toast 提示
Vue.prototype.$toast = function(title, icon = 'none', duration = 1500) {
  uni.showToast({ title, icon, duration })
}

// 获取后端基础地址
Vue.prototype.$getBaseUrl = function() {
  return 'http://192.168.10.7:8080'
}

// 判断是否已登录
Vue.prototype.$isLogin = function() {
  return !!uni.getStorageSync('token')
}

// 跳转到登录页
Vue.prototype.$goLogin = function() {
  uni.reLaunch({ url: '/pages/login/login' })
}
