import request from '@/utils/request'

// 查询任务列表
export function listTask(query) {
  return request({
    url: '/task/task/list',
    method: 'get',
    params: query
  })
}

// 查询任务详情
export function getTask(taskId) {
  return request({
    url: '/task/task/' + taskId,
    method: 'get'
  })
}

// 新增任务
export function addTask(data) {
  return request({
    url: '/task/task',
    method: 'post',
    data: data
  })
}

// 修改任务
export function updateTask(data) {
  return request({
    url: '/task/task',
    method: 'put',
    data: data
  })
}

// 删除任务
export function delTask(taskId) {
  return request({
    url: '/task/task/' + taskId,
    method: 'delete'
  })
}

// 待提醒任务
export function pendingTaskReminder(limit) {
  return request({
    url: '/task/task/reminder/pending',
    method: 'get',
    params: { limit }
  })
}

// 确认提醒
export function ackTaskReminder(taskId) {
  return request({
    url: '/task/task/reminder/ack/' + taskId,
    method: 'post'
  })
}

