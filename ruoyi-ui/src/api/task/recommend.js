import request from '@/utils/request'

// 推荐常做任务
export function getTaskRecommendTop(limit) {
  return request({
    url: '/task/recommend/top',
    method: 'get',
    params: { limit }
  })
}

// 生成周期任务
export function generatePeriodicTask(data) {
  return request({
    url: '/task/recommend/generatePeriodic',
    method: 'post',
    data: data
  })
}

