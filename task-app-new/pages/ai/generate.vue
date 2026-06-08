<template>
  <view class="page-container">
    <!-- 顶部栏 -->
    <view class="header">
      <text class="title">🤖 AI 任务助手</text>
      <text class="subtitle">输入自然语言，AI帮你生成任务</text>
    </view>
    
    <!-- 输入区域 -->
    <view class="input-section">
      <textarea 
        class="input-area" 
        v-model="userInput" 
        placeholder="例如：明天下午3点和张三讨论项目进度，需要准备PPT"
        placeholder-class="placeholder"
        maxlength="500"
      />
      <view class="input-tips">
        <text class="tips-text">💡 提示：描述越详细，生成的任务越准确</text>
        <text class="char-count">{{ userInput.length }}/500</text>
      </view>
    </view>
    
    <!-- 生成按钮 -->
    <button class="generate-btn" @click="handleGenerate" :loading="loading">
      ✨ 生成任务
    </button>
    
    <!-- 生成结果 -->
    <view class="result-section" v-if="generatedTask">
      <text class="result-title">生成结果</text>
      
      <view class="result-card">
        <view class="result-item">
          <text class="result-label">任务标题</text>
          <text class="result-value">{{ generatedTask.taskName }}</text>
        </view>
        
        <view class="result-item">
          <text class="result-label">任务内容</text>
          <text class="result-value">{{ generatedTask.taskContent }}</text>
        </view>
        
        <view class="result-item">
          <text class="result-label">状态</text>
          <text class="result-value">{{ getStatusText(generatedTask.status) }}</text>
        </view>
        
        <view class="result-item" v-if="generatedTask.startTime">
          <text class="result-label">开始时间</text>
          <text class="result-value">{{ generatedTask.startTime }}</text>
        </view>
        
        <view class="result-item" v-if="generatedTask.endTime">
          <text class="result-label">截止时间</text>
          <text class="result-value">{{ generatedTask.endTime }}</text>
        </view>
        
        <view class="result-item" v-if="generatedTask.checkinType !== null && generatedTask.checkinType !== undefined && generatedTask.checkinType >= 0">
          <text class="result-label">打卡类型</text>
          <text class="result-value">{{ getCheckinTypeText(generatedTask.checkinType) }}</text>
        </view>
        
        <view class="result-item" v-if="generatedTask.recurringEnabled === 1">
          <text class="result-label">周期类型</text>
          <text class="result-value recurring-tag">{{ getRecurringTypeText(generatedTask.recurringType) }}</text>
        </view>
        
        <view class="result-item" v-if="generatedTask.recurringEnabled === 1 && generatedTask.recurringEndDate">
          <text class="result-label">周期结束</text>
          <text class="result-value recurring-tag">{{ generatedTask.recurringEndDate }}</text>
        </view>
      </view>
      
      <view class="result-actions">
        <button class="action-btn save-btn" @click="handleSave">💾 保存任务</button>
        <button class="action-btn regenerate-btn" @click="handleGenerate">🔄 重新生成</button>
      </view>
    </view>
    
    <!-- 历史记录 -->
    <view class="history-section" v-if="historyList.length > 0">
      <text class="history-title">历史记录</text>
      <view class="history-item" v-for="(item, index) in historyList" :key="index" @click="loadHistory(item)">
        <text class="history-text">{{ item.input }}</text>
        <text class="history-time">{{ item.time }}</text>
      </view>
    </view>
  </view>
</template>

<script>
import { aiParseTask, createTask } from '@/api/task'

export default {
  data() {
    return {
      userInput: '',
      generatedTask: null,
      historyList: [],
      loading: false
    }
  },
  methods: {
    // AI解析生成任务 - 后端 POST /task/ai/parse 请求体 {text: "..."}
    async handleGenerate() {
      if (this.loading) return
      
      if (!this.userInput.trim()) {
        uni.showToast({ title: '请输入任务描述', icon: 'none' })
        return
      }
      
      this.loading = true
      
      try {
        // 调用AI解析接口（仅解析不创建，返回BizTask对象）
        const res = await aiParseTask({ text: this.userInput })
        // res 是 request.js 解析后的 data（即 BizTask 对象）
        this.generatedTask = res
        
        // 添加到历史记录
        this.historyList.unshift({
          input: this.userInput,
          time: this.formatDate(new Date(), 'MM-dd HH:mm')
        })
        
        // 只保留最近5条
        if (this.historyList.length > 5) {
          this.historyList.pop()
        }
        
      } catch (err) {
        // AI接口暂不可用时，使用模拟数据
        uni.showToast({ title: 'AI解析暂不可用，使用模拟数据', icon: 'none' })
        this.generatedTask = this.mockGenerate(this.userInput)
      } finally {
        this.loading = false
      }
    },
    
    // 模拟生成（AI接口不可用时使用）
    mockGenerate(input) {
      let taskName = input.substring(0, 20)
      let taskContent = input
      let status = 'ToDo'
      let endTime = ''
      let checkinType = null
      
      // 检测时间关键词 - 根据时间自动判定状态
      const now = new Date()
      if (input.includes('明天')) {
        const tomorrow = new Date(now)
        tomorrow.setDate(now.getDate() + 1)
        endTime = this.formatDate(tomorrow, 'yyyy-MM-dd') + ' 18:00:00'
      } else if (input.includes('后天')) {
        const afterTomorrow = new Date(now)
        afterTomorrow.setDate(now.getDate() + 2)
        endTime = this.formatDate(afterTomorrow, 'yyyy-MM-dd') + ' 18:00:00'
      }
      
      // 检测打卡关键词
      if (input.includes('打卡') || input.includes('拍照') || input.includes('定位')) {
        checkinType = 2
      }
      
      return {
        taskName: taskName,
        taskContent: taskContent,
        status: status,
        endTime: endTime,
        checkinType: checkinType
      }
    },
    
    // 保存任务 - 调用 POST /task/task 创建
    async handleSave() {
      if (!this.generatedTask) return
      
      try {
        const data = {
          taskName: this.generatedTask.taskName,
          taskContent: this.generatedTask.taskContent,
          status: this.generatedTask.status || 'ToDo',
          startTime: this.generatedTask.startTime || null,
          endTime: this.generatedTask.endTime || null,
          checkinType: this.generatedTask.checkinType,
          remindEnabled: 1,
          remindTime: this.generatedTask.startTime || null,
          remindAdvanceMinutes: 0,
          recurringType: this.generatedTask.recurringType || 0,
          recurringEnabled: this.generatedTask.recurringEnabled || 0,
          recurringEndDate: this.generatedTask.recurringEndDate || null
        }
        await createTask(data)
        uni.showToast({ title: '保存成功', icon: 'success' })
        setTimeout(() => {
          uni.switchTab({ url: '/pages/index/index' })
        }, 1000)
      } catch (err) {
        uni.showToast({ title: err.message || '保存失败', icon: 'none' })
      }
    },
    
    loadHistory(item) {
      this.userInput = item.input
    },
    
    getStatusText(status) {
      const map = {
        'ToDo': '待开始',
        'Doing': '进行中',
        'OverDue': '未完成',
        'Done': '已完成'
      }
      return map[status] || '未知'
    },
    
    getCheckinTypeText(type) {
      const map = {
        0: '拍照打卡',
        1: '定位打卡',
        2: '拍照+定位'
      }
      return map[type] || '未设置'
    },
    
    getRecurringTypeText(type) {
      const map = {
        1: '每天',
        2: '每周',
        3: '每月'
      }
      return map[type] || '非周期'
    },
    
    formatDate(date, fmt) {
      if (!date) return ''
      const o = {
        'M+': date.getMonth() + 1,
        'd+': date.getDate(),
        'H+': date.getHours(),
        'm+': date.getMinutes(),
        's+': date.getSeconds(),
        'S': date.getMilliseconds()
      }
      if (/(y+)/.test(fmt)) {
        fmt = fmt.replace(RegExp.$1, (date.getFullYear() + '').substr(4 - RegExp.$1.length))
      }
      for (const k in o) {
        if (new RegExp('(' + k + ')').test(fmt)) {
          fmt = fmt.replace(RegExp.$1, (RegExp.$1.length === 1) ? (o[k]) : (('00' + o[k]).substr(('' + o[k]).length)))
        }
      }
      return fmt
    }
  }
}
</script>

<style>
.page-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 30rpx;
  padding-bottom: 120rpx;
}

.header {
  margin-bottom: 40rpx;
}

.title {
  font-size: 40rpx;
  font-weight: bold;
  color: #303133;
  display: block;
  margin-bottom: 10rpx;
}

.subtitle {
  font-size: 26rpx;
  color: #909399;
}

.input-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.input-area {
  width: 100%;
  min-height: 200rpx;
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
}

.placeholder {
  color: #c0c4cc;
}

.input-tips {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 2rpx solid #EBEEF5;
}

.tips-text {
  font-size: 22rpx;
  color: #909399;
}

.char-count {
  font-size: 22rpx;
  color: #c0c4cc;
}

.generate-btn {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 32rpx;
  border-radius: 44rpx;
  margin-bottom: 40rpx;
  border: none;
}

.generate-btn::after {
  border: none;
}

.result-section {
  margin-bottom: 40rpx;
}

.result-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #303133;
  margin-bottom: 20rpx;
  display: block;
}

.result-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.result-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 2rpx solid #EBEEF5;
}

.result-item:last-child {
  border-bottom: none;
}

.result-label {
  font-size: 26rpx;
  color: #909399;
}

.result-value {
  font-size: 26rpx;
  color: #303133;
  flex: 1;
  text-align: right;
}

.result-actions {
  display: flex;
  margin-top: 30rpx;
}

.result-actions .action-btn + .action-btn {
  margin-left: 20rpx;
}

.action-btn {
  flex: 1;
  height: 80rpx;
  line-height: 80rpx;
  border-radius: 12rpx;
  font-size: 28rpx;
  border: none;
}

.action-btn::after {
  border: none;
}

.save-btn {
  background: #67C23A;
  color: #fff;
}

.regenerate-btn {
  background: #EBEEF5;
  color: #606266;
}

.history-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.history-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #303133;
  margin-bottom: 20rpx;
  display: block;
}

.history-item {
  padding: 20rpx 0;
  border-bottom: 2rpx solid #EBEEF5;
}

.history-item:last-child {
  border-bottom: none;
}

.history-text {
  font-size: 26rpx;
  color: #303133;
  display: block;
  margin-bottom: 10rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.history-time {
  font-size: 22rpx;
  color: #c0c4cc;
}

.recurring-tag {
  color: #E6A23C;
  font-weight: 500;
}
</style>
