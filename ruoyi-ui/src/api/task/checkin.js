import request from '@/utils/request'

// 查询打卡记录列表
export function listCheckin(query) {
  return request({
    url: '/task/checkin/list',
    method: 'get',
    params: query
  })
}

// 查询我的打卡记录
export function myCheckin() {
  return request({
    url: '/task/checkin/my',
    method: 'get'
  })
}

// 根据任务查询打卡记录
export function getCheckinByTask(taskId) {
  return request({
    url: '/task/checkin/task/' + taskId,
    method: 'get'
  })
}

// 查询打卡记录详情
export function getCheckin(checkinId) {
  return request({
    url: '/task/checkin/' + checkinId,
    method: 'get'
  })
}

// 新增打卡记录
export function addCheckin(data) {
  return request({
    url: '/task/checkin',
    method: 'post',
    data: data
  })
}

// 修改打卡记录
export function updateCheckin(data) {
  return request({
    url: '/task/checkin',
    method: 'put',
    data: data
  })
}

// 删除打卡记录
export function delCheckin(checkinId) {
  return request({
    url: '/task/checkin/' + checkinId,
    method: 'delete'
  })
}
