import request from '@/utils/request'

// 登录
export function login(username, password, code, uuid) {
  const data = { username, password, code, uuid }
  return request.post('/login', data, { isToken: false })
}

// 注册
export function register(data) {
  return request.post('/register', data, { isToken: false })
}

// 获取用户信息
export function getInfo() {
  return request.get('/getInfo')
}

// 退出登录
export function logout() {
  return request.post('/logout')
}

// 获取验证码
export function getCodeImg() {
  return request.get('/captchaImage', {}, { isToken: false })
}
