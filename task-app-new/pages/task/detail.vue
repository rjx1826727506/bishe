<template>
  <view class="page-container">
    <!-- 任务信息 -->
    <view class="task-card">
      <view class="task-header">
        <view class="priority-tag" :style="{ backgroundColor: getStatusColor() }">
          {{ getStatusText() }}
        </view>
      </view>
      
      <text class="task-title">{{ task.taskName }}</text>
      
      <text class="task-content" v-if="task.taskContent">{{ task.taskContent }}</text>
      
      <view class="task-meta">
        <view class="meta-item" v-if="task.startTime">
          <text class="meta-label">开始时间：</text>
          <text class="meta-value">{{ formatTime(task.startTime) }}</text>
        </view>
        <view class="meta-item" v-if="task.endTime">
          <text class="meta-label">截止时间：</text>
          <text class="meta-value">{{ formatTime(task.endTime) }}</text>
        </view>
        <view class="meta-item" v-if="task.checkinType !== null && task.checkinType !== undefined && task.checkinType >= 0">
          <text class="meta-label">打卡类型：</text>
          <text class="meta-value">{{ getCheckinTypeText(task.checkinType) }}</text>
        </view>
        <view class="meta-item" v-if="task.createTime">
          <text class="meta-label">创建时间：</text>
          <text class="meta-value">{{ formatTime(task.createTime) }}</text>
        </view>
      </view>
    </view>
    
    <!-- 操作按钮 -->
    <view class="actions">
      <button class="action-btn edit-btn" @click="handleEdit">✏️ 编辑</button>
      <button 
        class="action-btn checkin-btn" 
        v-if="task.checkinType !== null && task.checkinType !== undefined && task.checkinType >= 0 && task.status !== 'Done'" 
        @click="handleCheckin"
      >
        📍 打卡
      </button>
      <button class="action-btn delete-btn" @click="handleDelete">🗑️ 删除</button>
    </view>
    
    <!-- 打卡记录 -->
    <view class="checkin-list" v-if="checkinList.length > 0">
      <text class="section-title">打卡记录</text>
      <view class="checkin-item" v-for="(item, index) in checkinList" :key="index">
        <view class="checkin-info">
          <text class="checkin-time">{{ formatTime(item.checkinTime) }}</text>
          <text class="checkin-type-text">{{ getCheckinTypeText(item.checkinType) }}</text>
        </view>
        <text class="checkin-remark" v-if="item.remark">{{ item.remark }}</text>
        <image v-if="item.photoUrl" :src="item.photoUrl" mode="aspectFill" class="checkin-photo" />
      </view>
    </view>
  </view>
</template>

<script>
import { getTaskDetail, deleteTask, getCheckinListByTask } from '@/api/task'

export default {
  data() {
    return {
      taskId: null,
      task: {},
      checkinList: []
    }
  },
  onLoad(options) {
    if (options.id) {
      this.taskId = options.id
      this.loadTaskDetail()
      this.loadCheckinList()
    }
  },
  onShow() {
    if (this.taskId) {
      this.loadTaskDetail()
      this.loadCheckinList()
    }
  },
  methods: {
    // 加载任务详情 - 后端 AjaxResult 返回 BizTask 对象
    async loadTaskDetail() {
      try {
        const res = await getTaskDetail(this.taskId)
        this.task = res
      } catch (err) {
        uni.showToast({ title: '加载失败', icon: 'none' })
        setTimeout(() => { uni.navigateBack() }, 1500)
      }
    },
    
    // 加载打卡记录 - 后端 AjaxResult 返回列表
    async loadCheckinList() {
      try {
        const res = await getCheckinListByTask(this.taskId)
        this.checkinList = Array.isArray(res) ? res : (res.data || [])
      } catch (err) {
        // 打卡记录加载失败不影响主流程
        console.error('加载打卡记录失败', err)
      }
    },
    
    // 根据时间和数据库状态动态判断显示状态
    getDisplayStatus() {
      const task = this.task
      if (!task || !task.status) return 'ToDo'
      if (task.status === 'Done') return 'Done'
      if (task.status === 'OverDue') return 'OverDue'
      const now = new Date()
      const startTime = task.startTime ? new Date(task.startTime.replace(/-/g, '/')) : null
      const endTime = task.endTime ? new Date(task.endTime.replace(/-/g, '/')) : null
      // 未到开始时间 → 待开始
      if (startTime && startTime > now) return 'ToDo'
      // 已超期 → 未完成
      if (endTime && endTime <= now) return 'OverDue'
      // 已到开始时间且未超期 → 进行中
      return 'Doing'
    },
    
    // 状态文本
    getStatusText() {
      const map = {
        'ToDo': '待开始',
        'Doing': '进行中',
        'OverDue': '未完成',
        'Done': '已完成'
      }
      return map[this.getDisplayStatus()] || '未知'
    },
    
    // 状态颜色
    getStatusColor() {
      const map = {
        'ToDo': '#909399',
        'Doing': '#E6A23C',
        'OverDue': '#F56C6C',
        'Done': '#67C23A'
      }
      return map[this.getDisplayStatus()] || '#909399'
    },
    
    // 打卡类型文本（0拍照/1位置/2全部）
    getCheckinTypeText(type) {
      const map = {
        0: '拍照打卡',
        1: '定位打卡',
        2: '拍照+定位'
      }
      return map[type] || '未设置'
    },
    
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time.replace(/-/g, '/'))
      const year = date.getFullYear()
      const month = (date.getMonth() + 1).toString().padStart(2, '0')
      const day = date.getDate().toString().padStart(2, '0')
      const hour = date.getHours().toString().padStart(2, '0')
      const minute = date.getMinutes().toString().padStart(2, '0')
      return `${year}-${month}-${day} ${hour}:${minute}`
    },
    
    handleEdit() {
      uni.navigateTo({ url: `/pages/task/create?id=${this.taskId}` })
    },
    
    handleCheckin() {
      uni.navigateTo({
        url: `/pages/task/checkin?taskId=${this.taskId}&taskName=${encodeURIComponent(this.task.taskName || '')}&checkinType=${this.task.checkinType}`
      })
    },
    
    async handleDelete() {
      uni.showModal({
        title: '提示',
        content: '确定要删除这个任务吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await deleteTask(this.taskId)
              uni.showToast({ title: '删除成功', icon: 'success' })
              setTimeout(() => { uni.navigateBack() }, 1000)
            } catch (err) {
              uni.showToast({ title: err.message || '删除失败', icon: 'none' })
            }
          }
        }
      })
    }
  }
}
</script>

<style>
.page-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 30rpx;
}

.task-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 40rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
}

.priority-tag {
  padding: 6rpx 20rpx;
  border-radius: 20rpx;
  font-size: 22rpx;
  color: #fff;
}

.task-title {
  font-size: 40rpx;
  font-weight: bold;
  color: #303133;
  display: block;
  margin-bottom: 20rpx;
}

.task-content {
  font-size: 28rpx;
  color: #606266;
  display: block;
  margin-bottom: 30rpx;
  line-height: 1.6;
}

.task-meta {
  border-top: 2rpx solid #EBEEF5;
  padding-top: 30rpx;
}

.meta-item {
  display: flex;
  margin-bottom: 15rpx;
}

.meta-label {
  font-size: 26rpx;
  color: #909399;
}

.meta-value {
  font-size: 26rpx;
  color: #303133;
}

.actions {
  display: flex;
  margin-bottom: 30rpx;
}

.actions .action-btn + .action-btn {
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

.edit-btn {
  background: #409EFF;
  color: #fff;
}

.checkin-btn {
  background: #67C23A;
  color: #fff;
}

.delete-btn {
  background: #F56C6C;
  color: #fff;
}

.checkin-list {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #303133;
  margin-bottom: 20rpx;
  display: block;
}

.checkin-item {
  padding: 20rpx;
  border-bottom: 2rpx solid #EBEEF5;
}

.checkin-item:last-child {
  border-bottom: none;
}

.checkin-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10rpx;
}

.checkin-time {
  font-size: 26rpx;
  color: #303133;
}

.checkin-type-text {
  font-size: 24rpx;
  color: #667eea;
}

.checkin-remark {
  font-size: 24rpx;
  color: #606266;
  display: block;
  margin-bottom: 10rpx;
}

.checkin-photo {
  width: 200rpx;
  height: 200rpx;
  border-radius: 12rpx;
}
</style>
