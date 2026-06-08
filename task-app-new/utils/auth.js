// Token 和用户信息管理

const TOKEN_KEY = 'token'
const USER_KEY = 'userInfo'

// 获取 Token
export function getToken() {
  return uni.getStorageSync(TOKEN_KEY)
}

// 设置 Token
export function setToken(token) {
  return uni.setStorageSync(TOKEN_KEY, token)
}

// 移除 Token
export function removeToken() {
  return uni.removeStorageSync(TOKEN_KEY)
}

// 获取用户信息
export function getUserInfo() {
  return uni.getStorageSync(USER_KEY)
}

// 设置用户信息
export function setUserInfo(userInfo) {
  return uni.setStorageSync(USER_KEY, userInfo)
}

// 移除用户信息
export function removeUserInfo() {
  return uni.removeStorageSync(USER_KEY)
}

// 清空所有缓存
export function clearAll() {
  removeToken()
  removeUserInfo()
}
