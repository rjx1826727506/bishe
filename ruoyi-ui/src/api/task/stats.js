import request from '@/utils/request'

// 任务统计汇总
export function getTaskStatsSummary(days) {
  return request({
    url: '/task/stats/summary',
    method: 'get',
    params: { days }
  })
}

