import request from '@/utils/request'

// 获取任务列表（TableDataInfo格式：{total, rows}）
export function getTaskList(params) {
  return request.get('/task/task/list', params)
}

// 获取任务详情（AjaxResult格式：{code, msg, data}）
export function getTaskDetail(taskId) {
  return request.get(`/task/task/${taskId}`)
}

// 创建任务
export function createTask(data) {
  return request.post('/task/task', data)
}

// 更新任务
export function updateTask(data) {
  return request.put('/task/task', data)
}

// 删除任务（使用POST方式，兼容移动端）
export function deleteTask(taskId) {
  return request.post(`/task/task/delete/${taskId}`)
}

// 打卡（AjaxResult格式）
export function checkin(data) {
  return request.post('/task/checkin', data)
}

// 获取某任务的打卡记录（AjaxResult格式）
export function getCheckinListByTask(taskId) {
  return request.get(`/task/checkin/task/${taskId}`)
}

// AI解析自然语言返回任务建议（AjaxResult格式）
export function aiParseTask(data) {
  return request.post('/task/ai/parse', data)
}

// AI解析并自动生成任务（AjaxResult格式）
export function aiGenerateTask(data) {
  return request.post('/task/ai/generate', data)
}

// 任务统计汇总（AjaxResult格式：{total, byStatus, byDate, days}）
export function getTaskStats(days) {
  return request.get('/task/stats/summary', { days })
}

// 获取待提醒任务列表
export function getPendingReminder(limit) {
  return request.get('/task/task/reminder/pending', { limit })
}

// 确认提醒（标记已提醒，避免重复弹出）
export function ackReminder(taskId) {
  return request.post(`/task/task/reminder/ack/${taskId}`)
}

// 智能推荐任务（根据历史任务频次推荐）
export function getRecommendTasks(limit) {
  return request.get('/task/stats/recommend', { limit: limit || 5 })
}
