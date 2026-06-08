import request from '@/utils/request'

// AI解析任务（规则版）
export function aiParseTask(text) {
  return request({
    url: '/task/ai/parse',
    method: 'post',
    data: { text }
  })
}

// AI生成任务（规则版）
export function aiGenerateTask(text) {
  return request({
    url: '/task/ai/generate',
    method: 'post',
    data: { text }
  })
}

