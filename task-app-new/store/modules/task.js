const state = {
  taskList: [],
  currentTask: null
}

const mutations = {
  SET_TASK_LIST: (state, list) => {
    state.taskList = list
  },
  SET_CURRENT_TASK: (state, task) => {
    state.currentTask = task
  },
  ADD_TASK: (state, task) => {
    state.taskList.unshift(task)
  },
  UPDATE_TASK: (state, task) => {
    const index = state.taskList.findIndex(t => t.id === task.id)
    if (index !== -1) {
      state.taskList.splice(index, 1, task)
    }
  },
  DELETE_TASK: (state, taskId) => {
    const index = state.taskList.findIndex(t => t.id === taskId)
    if (index !== -1) {
      state.taskList.splice(index, 1)
    }
  }
}

const actions = {
  // 设置任务列表
  setTaskList({ commit }, list) {
    commit('SET_TASK_LIST', list)
  },
  
  // 设置当前任务
  setCurrentTask({ commit }, task) {
    commit('SET_CURRENT_TASK', task)
  },
  
  // 添加任务
  addTask({ commit }, task) {
    commit('ADD_TASK', task)
  },
  
  // 更新任务
  updateTask({ commit }, task) {
    commit('UPDATE_TASK', task)
  },
  
  // 删除任务
  deleteTask({ commit }, taskId) {
    commit('DELETE_TASK', taskId)
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
