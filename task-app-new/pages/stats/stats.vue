<template>
  <view class="page-container">
    <!-- 顶部栏 -->
    <view class="header">
      <text class="header-title">任务统计</text>
    </view>

    <!-- 总览卡片 -->
    <view class="summary-card">
      <view class="summary-item">
        <text class="summary-num">{{ stats.total }}</text>
        <text class="summary-label">总任务</text>
      </view>
      <view class="summary-item">
        <text class="summary-num text-info">{{ getStatusCount('ToDo') }}</text>
        <text class="summary-label">待开始</text>
      </view>
      <view class="summary-item">
        <text class="summary-num text-warning">{{ getStatusCount('Doing') }}</text>
        <text class="summary-label">待完成</text>
      </view>
      <view class="summary-item">
        <text class="summary-num text-danger">{{ getStatusCount('OverDue') }}</text>
        <text class="summary-label">未完成</text>
      </view>
      <view class="summary-item">
        <text class="summary-num text-success">{{ getStatusCount('Done') }}</text>
        <text class="summary-label">已完成</text>
      </view>
    </view>

    <!-- 智能推荐任务 -->
    <view class="card">
      <view class="card-title-row">
        <text class="card-title">智能推荐</text>
        <text class="card-subtitle">根据你的历史任务推荐</text>
      </view>
      <view v-if="recommendList.length > 0">
        <view class="recommend-item" v-for="(item, idx) in recommendList" :key="idx" @click="onRecommendClick(item)">
          <view class="recommend-info">
            <text class="recommend-name">{{ item.taskName }}</text>
            <text class="recommend-count">已做{{ item.total }}次</text>
          </view>
          <view class="recommend-actions">
            <view class="recommend-btn" @click.stop="onQuickCreate(item)">
              <text class="recommend-btn-text">快速创建</text>
            </view>
            <view class="recommend-btn recommend-btn-cycle" @click.stop="onCycleCreate(item)">
              <text class="recommend-btn-text">周期创建</text>
            </view>
          </view>
        </view>
      </view>
      <view class="empty-hint" v-else>
        <text>暂无推荐，完成任务后会智能推荐</text>
      </view>
    </view>

    <!-- 完成率 -->
    <view class="card">
      <text class="card-title">完成率</text>
      <view class="progress-wrap">
        <view class="progress-bar">
          <view class="progress-fill" :style="{ width: doneRate + '%' }"></view>
        </view>
        <text class="progress-text">{{ doneRate }}%</text>
      </view>
    </view>

    <!-- 状态分布 -->
    <view class="card">
      <text class="card-title">状态分布</text>
      <view class="bar-chart">
        <view class="bar-row" v-for="item in statusBars" :key="item.label">
          <text class="bar-label">{{ item.label }}</text>
          <view class="bar-track">
            <view class="bar-fill" :style="{ width: item.percent + '%', backgroundColor: item.color }"></view>
          </view>
          <text class="bar-num">{{ item.count }}</text>
        </view>
      </view>
    </view>

    <!-- 近7天任务创建趋势 -->
    <view class="card">
      <text class="card-title">近7天创建趋势</text>
      <view class="trend-chart" v-if="dateList.length > 0">
        <view class="trend-row" v-for="item in dateList" :key="item.date">
          <text class="trend-date">{{ item.shortDate }}</text>
          <view class="trend-bar-wrap">
            <view class="trend-bar" :style="{ height: item.height + 'rpx', backgroundColor: '#667eea' }"></view>
          </view>
          <text class="trend-num">{{ item.count }}</text>
        </view>
      </view>
      <view class="empty-hint" v-else>
        <text>暂无数据</text>
      </view>
    </view>

    <!-- 周期创建弹窗 -->
    <view class="modal-mask" v-if="showCycleModal" @click="showCycleModal = false">
      <view class="modal-content" @click.stop>
        <text class="modal-title">设置周期任务</text>
        <text class="modal-task-name">{{ cycleTaskName }}</text>
        <view class="cycle-options">
          <view class="cycle-option" :class="{ active: cycleType === 1 }" @click="cycleType = 1">
            <text class="cycle-option-text">每天</text>
          </view>
          <view class="cycle-option" :class="{ active: cycleType === 2 }" @click="cycleType = 2">
            <text class="cycle-option-text">每周</text>
          </view>
          <view class="cycle-option" :class="{ active: cycleType === 3 }" @click="cycleType = 3">
            <text class="cycle-option-text">每月</text>
          </view>
        </view>
        <view class="modal-time-row">
          <text class="modal-time-label">开始时间</text>
          <picker mode="time" :value="cycleTime" @change="onCycleTimeChange">
            <text class="modal-time-value">{{ cycleTime }}</text>
          </picker>
        </view>
        <view class="modal-time-row">
          <text class="modal-time-label">结束日期</text>
          <picker mode="date" :value="cycleEndDate" :start="todayStr" @change="onCycleEndDateChange">
            <text class="modal-time-value">{{ cycleEndDate || '无限期' }}</text>
          </picker>
        </view>
        <view class="modal-btns">
          <view class="modal-btn modal-btn-cancel" @click="showCycleModal = false">
            <text class="modal-btn-text">取消</text>
          </view>
          <view class="modal-btn modal-btn-confirm" @click="onConfirmCycle">
            <text class="modal-btn-text">确认创建</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getTaskStats, getRecommendTasks, createTask } from '@/api/task'

export default {
  data() {
    return {
      stats: {
        total: 0,
        byStatus: [],
        byDate: [],
        days: 7
      },
      recommendList: [],
      showCycleModal: false,
      cycleTaskName: '',
      cycleType: 1,
      cycleTime: '09:00',
      cycleEndDate: '',
      todayStr: ''
    }
  },
  computed: {
    statusMap() {
      const map = {}
      if (this.stats.byStatus && Array.isArray(this.stats.byStatus)) {
        this.stats.byStatus.forEach(item => {
          map[item.status] = item.total
        })
      }
      return map
    },
    doneRate() {
      if (this.stats.total === 0) return 0
      return Math.round((this.getStatusCount('Done') / this.stats.total) * 100)
    },
    statusBars() {
      const total = this.stats.total || 1
      return [
        { label: '待开始', count: this.getStatusCount('ToDo'), color: '#909399', percent: Math.round(this.getStatusCount('ToDo') / total * 100) },
        { label: '待完成', count: this.getStatusCount('Doing'), color: '#E6A23C', percent: Math.round(this.getStatusCount('Doing') / total * 100) },
        { label: '未完成', count: this.getStatusCount('OverDue'), color: '#F56C6C', percent: Math.round(this.getStatusCount('OverDue') / total * 100) },
        { label: '已完成', count: this.getStatusCount('Done'), color: '#67C23A', percent: Math.round(this.getStatusCount('Done') / total * 100) }
      ]
    },
    dateList() {
      if (!this.stats.byDate || !Array.isArray(this.stats.byDate)) return []
      const maxCount = Math.max(...this.stats.byDate.map(d => d.total || 0), 1)
      return this.stats.byDate.map(item => {
        const dateStr = item.statDate || ''
        const parts = dateStr.split('-')
        return {
          date: dateStr,
          shortDate: parts.length >= 3 ? (parts[1] + '/' + parts[2]) : dateStr,
          count: item.total || 0,
          height: Math.round((item.total || 0) / maxCount * 200)
        }
      })
    }
  },
  onShow() {
    const token = uni.getStorageSync('token')
    if (!token) {
      uni.reLaunch({ url: '/pages/login/login' })
      return
    }
    this.loadStats()
    this.loadRecommend()
    const now = new Date()
    this.todayStr = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
  },
  methods: {
    getStatusCount(status) {
      return this.statusMap[status] || 0
    },
    async loadStats() {
      try {
        const res = await getTaskStats(7)
        this.stats = {
          total: res.total || 0,
          byStatus: res.byStatus || [],
          byDate: res.byDate || [],
          days: res.days || 7
        }
      } catch (err) {
        console.error('加载统计失败', err)
        uni.showToast({ title: '加载统计失败', icon: 'none' })
      }
    },
    async loadRecommend() {
      try {
        const res = await getRecommendTasks(5)
        this.recommendList = res || []
      } catch (err) {
        console.error('加载推荐失败', err)
      }
    },
    onRecommendClick(item) {
      // 点击推荐项，跳转到创建页面并预填
      uni.navigateTo({
        url: `/pages/task/create?taskName=${encodeURIComponent(item.taskName)}`
      })
    },
    async onQuickCreate(item) {
      // 快速创建一次性任务
      const now = new Date()
      const startTime = this.formatDateTime(now)
      try {
        await createTask({
          taskName: item.taskName,
          taskContent: '',
          startTime: startTime,
          endTime: null,
          status: 'ToDo',
          remindEnabled: 1,
          remindTime: startTime,
          remindAdvanceMinutes: 0,
          recurringType: 0,
          recurringEnabled: 0
        })
        uni.showToast({ title: '创建成功', icon: 'success' })
      } catch (err) {
        uni.showToast({ title: '创建失败', icon: 'none' })
      }
    },
    onCycleCreate(item) {
      // 打开周期创建弹窗
      this.cycleTaskName = item.taskName
      this.cycleType = 1
      this.cycleTime = '09:00'
      this.cycleEndDate = ''
      this.showCycleModal = true
    },
    onCycleTimeChange(e) {
      this.cycleTime = e.detail.value
    },
    onCycleEndDateChange(e) {
      this.cycleEndDate = e.detail.value
    },
    async onConfirmCycle() {
      // 创建周期任务
      const today = new Date()
      const dateStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
      const startTime = `${dateStr} ${this.cycleTime}:00`
      try {
        await createTask({
          taskName: this.cycleTaskName,
          taskContent: '',
          startTime: startTime,
          endTime: null,
          status: 'ToDo',
          remindEnabled: 1,
          remindTime: startTime,
          remindAdvanceMinutes: 0,
          recurringType: this.cycleType,
          recurringEnabled: 1,
          recurringEndDate: this.cycleEndDate || null
        })
        this.showCycleModal = false
        uni.showToast({ title: '周期任务创建成功', icon: 'success' })
      } catch (err) {
        uni.showToast({ title: '创建失败', icon: 'none' })
      }
    },
    formatDateTime(date) {
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, '0')
      const d = String(date.getDate()).padStart(2, '0')
      const h = String(date.getHours()).padStart(2, '0')
      const min = String(date.getMinutes()).padStart(2, '0')
      return `${y}-${m}-${d} ${h}:${min}:00`
    }
  }
}
</script>

<style>
.page-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 30rpx;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 30rpx 40rpx;
}

.header-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
}

.summary-card {
  display: flex;
  justify-content: space-around;
  background: #fff;
  margin: 30rpx;
  padding: 40rpx 10rpx;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.summary-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.summary-num {
  font-size: 44rpx;
  font-weight: bold;
  color: #303133;
}

.summary-label {
  font-size: 22rpx;
  color: #909399;
  margin-top: 8rpx;
}

.text-info { color: #909399; }
.text-warning { color: #E6A23C; }
.text-danger { color: #F56C6C; }
.text-success { color: #67C23A; }

.card {
  background: #fff;
  margin: 0 30rpx 30rpx;
  padding: 30rpx;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.card-title-row {
  display: flex;
  align-items: baseline;
  margin-bottom: 30rpx;
}

.card-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #303133;
  margin-bottom: 30rpx;
  display: block;
}

.card-title-row .card-title {
  margin-bottom: 0;
  margin-right: 16rpx;
}

.card-subtitle {
  font-size: 22rpx;
  color: #909399;
}

/* 智能推荐 */
.recommend-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f0f2f5;
}

.recommend-item:last-child {
  border-bottom: none;
}

.recommend-info {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.recommend-name {
  font-size: 28rpx;
  color: #303133;
  font-weight: 500;
}

.recommend-count {
  font-size: 22rpx;
  color: #909399;
  margin-top: 6rpx;
}

.recommend-actions {
  display: flex;
  gap: 16rpx;
}

.recommend-btn {
  padding: 10rpx 20rpx;
  border-radius: 20rpx;
  background: #667eea;
}

.recommend-btn-cycle {
  background: #E6A23C;
}

.recommend-btn-text {
  font-size: 22rpx;
  color: #fff;
}

/* 完成率进度条 */
.progress-wrap {
  display: flex;
  align-items: center;
}

.progress-bar {
  flex: 1;
  height: 24rpx;
  background: #f0f2f5;
  border-radius: 12rpx;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(135deg, #67C23A 0%, #85ce61 100%);
  border-radius: 12rpx;
}

.progress-text {
  font-size: 30rpx;
  font-weight: bold;
  color: #67C23A;
  margin-left: 20rpx;
  min-width: 80rpx;
  text-align: right;
}

/* 状态分布柱状图 */
.bar-chart {
  padding: 0 10rpx;
}

.bar-row {
  display: flex;
  align-items: center;
  margin-bottom: 24rpx;
}

.bar-label {
  font-size: 26rpx;
  color: #606266;
  width: 100rpx;
}

.bar-track {
  flex: 1;
  height: 28rpx;
  background: #f0f2f5;
  border-radius: 14rpx;
  overflow: hidden;
  margin: 0 20rpx;
}

.bar-fill {
  height: 100%;
  border-radius: 14rpx;
}

.bar-num {
  font-size: 26rpx;
  font-weight: bold;
  color: #303133;
  min-width: 50rpx;
  text-align: right;
}

/* 趋势图 */
.trend-chart {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  height: 300rpx;
  padding: 20rpx 0;
}

.trend-row {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
}

.trend-date {
  font-size: 20rpx;
  color: #909399;
  margin-top: 10rpx;
}

.trend-bar-wrap {
  width: 40rpx;
  display: flex;
  align-items: flex-end;
  justify-content: center;
}

.trend-bar {
  width: 100%;
  border-radius: 8rpx 8rpx 0 0;
  min-height: 4rpx;
}

.trend-num {
  font-size: 22rpx;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8rpx;
}

.empty-hint {
  text-align: center;
  padding: 40rpx 0;
  font-size: 28rpx;
  color: #909399;
}

/* 周期创建弹窗 */
.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 999;
}

.modal-content {
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx;
  width: 600rpx;
}

.modal-title {
  font-size: 34rpx;
  font-weight: bold;
  color: #303133;
  text-align: center;
  display: block;
  margin-bottom: 20rpx;
}

.modal-task-name {
  font-size: 28rpx;
  color: #667eea;
  text-align: center;
  display: block;
  margin-bottom: 30rpx;
  font-weight: 500;
}

.cycle-options {
  display: flex;
  justify-content: center;
  gap: 24rpx;
  margin-bottom: 30rpx;
}

.cycle-option {
  padding: 16rpx 36rpx;
  border-radius: 12rpx;
  background: #f0f2f5;
  border: 2rpx solid transparent;
}

.cycle-option.active {
  background: #ecf5ff;
  border-color: #667eea;
}

.cycle-option-text {
  font-size: 28rpx;
  color: #606266;
}

.cycle-option.active .cycle-option-text {
  color: #667eea;
  font-weight: bold;
}

.modal-time-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 0;
  border-top: 1rpx solid #f0f2f5;
  margin-bottom: 30rpx;
}

.modal-time-label {
  font-size: 28rpx;
  color: #606266;
}

.modal-time-value {
  font-size: 28rpx;
  color: #667eea;
  font-weight: 500;
}

.modal-btns {
  display: flex;
  gap: 24rpx;
}

.modal-btn {
  flex: 1;
  padding: 20rpx 0;
  border-radius: 12rpx;
  text-align: center;
}

.modal-btn-cancel {
  background: #f0f2f5;
}

.modal-btn-confirm {
  background: #667eea;
}

.modal-btn-text {
  font-size: 28rpx;
  font-weight: 500;
  color: #606266;
}

.modal-btn-confirm .modal-btn-text {
  color: #fff;
}
</style>
