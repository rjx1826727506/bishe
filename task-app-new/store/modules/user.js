import { login, register, getInfo, logout } from '@/api/user'
import { getToken, setToken, removeToken, setUserInfo, removeUserInfo } from '@/utils/auth'

const state = {
  token: getToken() || '',
  userInfo: null
}

const mutations = {
  SET_TOKEN: (state, token) => {
    state.token = token
  },
  SET_USER_INFO: (state, userInfo) => {
    state.userInfo = userInfo
  }
}

const actions = {
  // 登录 - 对接RuoYi后端
  Login({ commit }, loginData) {
    const { username, password, code, uuid } = loginData
    return new Promise((resolve, reject) => {
      login(username.trim(), password, code, uuid).then(res => {
        // RuoYi登录返回: { code: 200, msg: '操作成功', token: 'eyJ...' }
        const token = res.token
        commit('SET_TOKEN', token)
        setToken(token)
        // 登录成功后获取用户信息
        getInfo().then(infoRes => {
          const user = infoRes.user
          commit('SET_USER_INFO', user)
          setUserInfo(user)
          resolve(res)
        }).catch(err => {
          // 获取用户信息失败也允许登录成功
          resolve(res)
        })
      }).catch(error => {
        reject(error)
      })
    })
  },
  
  // 注册 - 对接RuoYi后端
  Register({ commit }, registerData) {
    return new Promise((resolve, reject) => {
      register(registerData).then(res => {
        resolve(res)
      }).catch(error => {
        reject(error)
      })
    })
  },
  
  // 获取用户信息
  GetInfo({ commit }) {
    return new Promise((resolve, reject) => {
      getInfo().then(res => {
        const user = res.user
        commit('SET_USER_INFO', user)
        setUserInfo(user)
        resolve(res)
      }).catch(error => {
        reject(error)
      })
    })
  },
  
  // 退出登录
  LogOut({ commit }) {
    return new Promise((resolve, reject) => {
      logout().then(() => {
        commit('SET_TOKEN', '')
        commit('SET_USER_INFO', null)
        removeToken()
        removeUserInfo()
        resolve()
      }).catch(() => {
        // 即使退出接口失败，也清除本地信息
        commit('SET_TOKEN', '')
        commit('SET_USER_INFO', null)
        removeToken()
        removeUserInfo()
        resolve()
      })
    })
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
