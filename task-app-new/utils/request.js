// 请求封装
const BASE_URL = 'http://192.168.10.8:8080'  // 后端API地址，根据实际情况修改

// 是否正在刷新token的标记
let isRefreshing = false
// 重试请求队列
let retryQueue = []

// 封装 uni.request
const request = (config) => {
  return new Promise((resolve, reject) => {
    const { url, method = 'GET', data, header = {}, customConfig = {} } = config
    
    // 判断是否需要携带token（默认需要，登录/注册/验证码不需要）
    const isToken = customConfig.isToken !== false
    if (isToken) {
      const token = uni.getStorageSync('token')
      if (token) {
        header['Authorization'] = 'Bearer ' + token
      }
    }
    
    // Content-Type - DELETE请求不需要设置Content-Type
    if (method.toUpperCase() === 'POST' && !header['Content-Type']) {
      header['Content-Type'] = 'application/json'
    }
    if (method.toUpperCase() === 'PUT' && !header['Content-Type']) {
      header['Content-Type'] = 'application/json'
    }
    
    uni.request({
      url: BASE_URL + url,
      method: method,
      data: data,
      header: header,
      success: (res) => {
        if (res.statusCode === 200) {
          // RuoYi返回两种格式：
          // AjaxResult: {code: 200, msg: '操作成功', data: {...}}
          // TableDataInfo: {code: 0, msg: '查询成功', total: N, rows: [...]}
          const respData = res.data
          if (respData.code === 200 || respData.code === 0) {
            // TableDataInfo 格式（有 rows 字段）→ 返回 {total, rows}
            if (respData.rows !== undefined) {
              resolve({ total: respData.total, rows: respData.rows })
            }
            // AjaxResult 格式（有 data 字段）→ 返回 data 内容
            else if (respData.data !== undefined) {
              resolve(respData.data)
            }
            // 无 data 也无 rows（如 captchaImage 返回 {code:200, img, uuid, captchaEnabled}，
            // 或 toAjax 返回 {code:200, msg:'操作成功'}）→ 返回完整响应体
            else {
              resolve(respData)
            }
          } else if (respData.code === 401) {
            // Token过期
            handleTokenExpired()
            reject(new Error(res.data.msg || '登录已过期'))
          } else {
            // 业务错误
            const errMsg = res.data.msg || '请求失败'
            reject(new Error(errMsg))
          }
        } else {
          reject(new Error('网络请求失败'))
        }
      },
      fail: (err) => {
        reject(new Error('网络连接失败'))
      }
    })
  })
}

// 处理token过期
function handleTokenExpired() {
  if (!isRefreshing) {
    isRefreshing = true
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
    uni.showToast({
      title: '登录已过期，请重新登录',
      icon: 'none'
    })
    setTimeout(() => {
      uni.reLaunch({
        url: '/pages/login/login'
      })
      isRefreshing = false
    }, 1500)
  }
}

// 导出方法
export default {
  get(url, params = {}, customConfig = {}) {
    return request({
      url: url,
      method: 'GET',
      data: params,
      customConfig
    })
  },
  
  post(url, data = {}, customConfig = {}) {
    return request({
      url: url,
      method: 'POST',
      data: data,
      customConfig
    })
  },
  
  put(url, data = {}, customConfig = {}) {
    return request({
      url: url,
      method: 'PUT',
      data: data,
      customConfig
    })
  },
  
  delete(url, params = {}, customConfig = {}) {
    const config = {
      url: url,
      method: 'DELETE',
      customConfig
    }
    // DELETE请求如果有参数则传递，否则不传data
    if (params && Object.keys(params).length > 0) {
      config.data = params
    }
    return request(config)
  }
}
