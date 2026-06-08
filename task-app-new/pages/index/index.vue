<template>
  <view class="page-container">
    <!-- 顶部栏 -->
    <view class="header">
      <view class="header-left">
        <text class="header-title">我的任务</text>
        <text class="header-user" v-if="nickName">{{ nickName }}，你好</text>
      </view>
      <view class="header-actions">
        <text class="icon-btn" @click="goToAI">🤖</text>
        <text class="icon-btn" @click="goToCreate">＋</text>
      </view>
    </view>
    
    <!-- 统计卡片 -->
    <view class="stats-card">
      <view class="stat-item">
        <text class="stat-num">{{ totalTasks }}</text>
        <text class="stat-label">总任务</text>
      </view>
      <view class="stat-item">
        <text class="stat-num text-info">{{ pendingTasks }}</text>
        <text class="stat-label">待开始</text>
      </view>
      <view class="stat-item">
        <text class="stat-num text-warning">{{ todoTasks }}</text>
        <text class="stat-label">待完成</text>
      </view>
      <view class="stat-item">
        <text class="stat-num text-danger">{{ overdueTasks }}</text>
        <text class="stat-label">未完成</text>
      </view>
      <view class="stat-item">
        <text class="stat-num text-success">{{ doneTasks }}</text>
        <text class="stat-label">已完成</text>
      </view>
    </view>
    
    <!-- 选项卡 -->
    <view class="tabs">
      <view class="tab-item" :class="{ active: currentTab === 'pending' }" @click="currentTab = 'pending'">
        <text class="tab-text">待开始</text>
        <text class="tab-badge badge-pending" v-if="pendingTasks > 0">{{ pendingTasks }}</text>
      </view>
      <view class="tab-item" :class="{ active: currentTab === 'todo' }" @click="currentTab = 'todo'">
        <text class="tab-text">待完成</text>
        <text class="tab-badge" v-if="todoTasks > 0">{{ todoTasks }}</text>
      </view>
      <view class="tab-item" :class="{ active: currentTab === 'overdue' }" @click="currentTab = 'overdue'">
        <text class="tab-text">未完成</text>
        <text class="tab-badge badge-overdue" v-if="overdueTasks > 0">{{ overdueTasks }}</text>
      </view>
      <view class="tab-item" :class="{ active: currentTab === 'done' }" @click="currentTab = 'done'">
        <text class="tab-text">已完成</text>
        <text class="tab-badge badge-done" v-if="doneTasks > 0">{{ doneTasks }}</text>
      </view>
    </view>
    
    <!-- 待开始列表 (未到开始时间) -->
    <view class="task-list" v-if="currentTab === 'pending'">
      <view 
        class="task-card task-card-pending" 
        v-for="task in pendingList" 
        :key="task.taskId"
      >
        <view class="task-card-main" @click="goToDetail(task.taskId)">
          <view class="task-header">
            <view class="task-priority" :style="{ backgroundColor: getStatusColor('ToDo') }">
              待开始
            </view>
            <text class="task-checkin" v-if="task.checkinType !== null && task.checkinType !== undefined && task.checkinType >= 0">📍 需打卡</text>
          </view>
          
          <text class="task-title">{{ task.taskName }}</text>
          <text class="task-content" v-if="task.taskContent">{{ task.taskContent }}</text>
          
          <view class="task-footer">
            <text class="task-time" v-if="task.startTime">
              🕐 {{ formatTime(task.startTime) }}
            </text>
            <text class="task-time" v-if="task.endTime">
              📅 {{ formatTime(task.endTime) }}
            </text>
          </view>
        </view>
        <view class="task-delete" @click.stop="deletePendingTask(task)">
          <text class="delete-icon">×</text>
        </view>
      </view>
      
      <view class="empty-small" v-if="pendingList.length === 0">
        <text class="empty-icon-sm">⏳</text>
        <text class="empty-text-sm">暂无待开始任务</text>
      </view>
    </view>
    
    <!-- 待完成列表 (已到开始时间，未超期) -->
    <view class="task-list" v-if="currentTab === 'todo'">
      <view 
        class="task-card" 
        v-for="task in todoList" 
        :key="task.taskId"
      >
        <view class="task-card-main" @click="goToDetail(task.taskId)">
          <view class="task-header">
            <view class="task-priority" style="backgroundColor: #E6A23C">
              进行中
            </view>
            <text class="task-checkin" v-if="task.checkinType !== null && task.checkinType !== undefined && task.checkinType >= 0">📍 需打卡</text>
          </view>
          
          <text class="task-title">{{ task.taskName }}</text>
          <text class="task-content" v-if="task.taskContent">{{ task.taskContent }}</text>
          
          <view class="task-footer">
            <text class="task-time" v-if="task.startTime">
              🕐 {{ formatTime(task.startTime) }}
            </text>
            <text class="task-time" v-if="task.endTime">
              📅 {{ formatTime(task.endTime) }}
            </text>
          </view>
        </view>
        <view class="task-checkbox" @click.stop="toggleTask(task)">
          <text class="checkbox-unchecked">○</text>
        </view>
      </view>
      
      <view class="empty-small" v-if="todoList.length === 0">
        <text class="empty-icon-sm">📋</text>
        <text class="empty-text-sm">暂无待完成任务</text>
      </view>
    </view>
    
    <!-- 未完成列表 (OverDue) -->
    <view class="task-list" v-if="currentTab === 'overdue'">
      <view 
        class="task-card task-card-overdue" 
        v-for="task in overdueList" 
        :key="task.taskId"
      >
        <view class="task-card-main" @click="goToDetail(task.taskId)">
          <view class="task-header">
            <view class="task-priority" style="backgroundColor: #F56C6C">
              未完成
            </view>
            <text class="task-checkin" v-if="task.checkinType !== null && task.checkinType !== undefined && task.checkinType >= 0">📍 需打卡</text>
          </view>
          
          <text class="task-title">{{ task.taskName }}</text>
          <text class="task-content" v-if="task.taskContent">{{ task.taskContent }}</text>
          
          <view class="task-footer">
            <text class="task-time text-danger" v-if="task.endTime">
              ⚠️ 已超期：{{ formatTime(task.endTime) }}
            </text>
          </view>
        </view>
        <view class="task-checkbox" @click.stop="toggleTask(task)">
          <text class="checkbox-unchecked">○</text>
        </view>
      </view>
      
      <view class="empty-small" v-if="overdueList.length === 0">
        <text class="empty-icon-sm">✅</text>
        <text class="empty-text-sm">没有超期未完成的任务</text>
      </view>
    </view>
    
    <!-- 已完成列表 (Done) -->
    <view class="task-list" v-if="currentTab === 'done'">
      <view 
        class="task-card task-card-done" 
        v-for="task in doneList" 
        :key="task.taskId"
      >
        <view class="task-card-main" @click="goToDetail(task.taskId)">
          <view class="task-header">
            <view class="task-priority" style="backgroundColor: #67C23A">
              已完成
            </view>
            <text class="task-checkin" v-if="task.checkinType !== null && task.checkinType !== undefined && task.checkinType >= 0">📍 需打卡</text>
          </view>
          
          <text class="task-title task-title-done">{{ task.taskName }}</text>
          <text class="task-content task-content-done" v-if="task.taskContent">{{ task.taskContent }}</text>
          
          <view class="task-footer">
            <text class="task-time" v-if="task.endTime">
              📅 {{ formatTime(task.endTime) }}
            </text>
          </view>
        </view>
        <view class="task-checkbox" @click.stop="toggleTask(task)">
          <text class="checkbox-checked">●</text>
        </view>
      </view>
      
      <view class="empty-small" v-if="doneList.length === 0">
        <text class="empty-icon-sm">🎉</text>
        <text class="empty-text-sm">暂无已完成任务</text>
      </view>
    </view>
    
    <!-- 浮动按钮 -->
    <view class="fab" @click="goToCreate">
      <text class="fab-icon">＋</text>
    </view>
  </view>
</template>

<script>
import { getTaskList, updateTask, deleteTask, getCheckinListByTask, getPendingReminder, ackReminder } from '@/api/task'

export default {
  data() {
    return {
      taskList: [],
      totalTasks: 0,
      pendingTasks: 0,
      todoTasks: 0,
      overdueTasks: 0,
      doneTasks: 0,
      loading: false,
      nickName: '',
      currentTab: 'pending',
      reminderTimer: null
    }
  },
  computed: {
    pendingList() {
      const now = new Date()
      return this.taskList.filter(t => {
        if (t.status === 'Done') return false
        if (t.status === 'OverDue') return false
        // 有开始时间且未到 → 待开始
        if (t.startTime && new Date(t.startTime.replace(/-/g, '/')) > now) return true
        return false
      })
    },
    todoList() {
      const now = new Date()
      return this.taskList.filter(t => {
        if (t.status === 'Done') return false
        if (t.status === 'OverDue') return false
        // 未到开始时间的放在待开始
        if (t.startTime && new Date(t.startTime.replace(/-/g, '/')) > now) return false
        // 已超期的放在未完成
        if (t.endTime && new Date(t.endTime.replace(/-/g, '/')) <= now) return false
        return true
      })
    },
    overdueList() {
      const now = new Date()
      return this.taskList.filter(t => {
        if (t.status === 'Done') return false
        if (t.status === 'OverDue') return true
        if (t.endTime && new Date(t.endTime.replace(/-/g, '/')) <= now) return true
        return false
      })
    },
    doneList() {
      return this.taskList.filter(t => t.status === 'Done')
    }
  },
  onShow() {
    const token = uni.getStorageSync('token')
    if (!token) {
      uni.reLaunch({ url: '/pages/login/login' })
      return
    }
    this.loadUserInfo()
    this.loadTaskList()
    this.startReminderPoll()
  },
  onHide() {
    this.stopReminderPoll()
  },
  methods: {
    loadUserInfo() {
      const userInfo = uni.getStorageSync('userInfo')
      if (userInfo) {
        this.nickName = userInfo.nickName || userInfo.userName || ''
      }
    },
    
    async loadTaskList() {
      this.loading = true
      try {
        // 加载全部任务（设置大pageSize确保不分页丢失）
        const res = await getTaskList({ pageSize: 9999 })
        this.taskList = res.rows || []
        this.totalTasks = res.total || this.taskList.length
        // 前端按时间动态分类统计
        this.pendingTasks = this.pendingList.length
        this.todoTasks = this.todoList.length
        this.overdueTasks = this.overdueList.length
        this.doneTasks = this.doneList.length
      } catch (err) {
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    
    async toggleTask(task) {
      // 取消完成 -> 根据时间判断恢复为ToDo还是Doing
      if (task.status === 'Done') {
        const now = new Date()
        let newStatus = 'Doing'
        if (task.startTime && new Date(task.startTime.replace(/-/g, '/')) > now) {
          newStatus = 'ToDo'
        }
        try {
          await updateTask({
            taskId: task.taskId,
            taskName: task.taskName,
            taskContent: task.taskContent,
            status: newStatus,
            checkinType: task.checkinType,
            startTime: task.startTime,
            endTime: task.endTime
          })
          uni.showToast({ title: newStatus === 'ToDo' ? '已恢复为待开始' : '已恢复进行中', icon: 'success' })
          this.loadTaskList()
        } catch (err) {
          uni.showToast({ title: '操作失败', icon: 'none' })
        }
        return
      }

      // 标记完成 -> 需检查打卡
      if (task.checkinType !== null && task.checkinType !== undefined && task.checkinType >= 0) {
        try {
          const res = await getCheckinListByTask(task.taskId)
          const records = res.data || res.rows || []
          if (records.length === 0) {
            uni.showModal({
              title: '未打卡',
              content: '该任务需要先完成打卡才能标记为已完成，是否前往打卡？',
              confirmText: '去打卡',
              cancelText: '取消',
              success: (modalRes) => {
                if (modalRes.confirm) {
                  uni.navigateTo({
                    url: `/pages/task/checkin?taskId=${task.taskId}&taskName=${encodeURIComponent(task.taskName)}&checkinType=${task.checkinType}`
                  })
                }
              }
            })
            return
          }
        } catch (err) {
          uni.showToast({ title: '检查打卡记录失败', icon: 'none' })
          return
        }
      }

      try {
        await updateTask({
          taskId: task.taskId,
          taskName: task.taskName,
          taskContent: task.taskContent,
          status: 'Done',
          checkinType: task.checkinType,
          startTime: task.startTime,
          endTime: task.endTime
        })
        uni.showToast({ title: '已标记为完成', icon: 'success' })
        this.loadTaskList()
      } catch (err) {
        uni.showToast({ title: '操作失败', icon: 'none' })
      }
    },
    
    getStatusText(status) {
      const map = { 'ToDo': '待开始', 'Doing': '进行中', 'OverDue': '未完成', 'Done': '已完成' }
      return map[status] || '未知'
    },
    
    getStatusColor(status) {
      const map = { 'ToDo': '#909399', 'Doing': '#E6A23C', 'OverDue': '#F56C6C', 'Done': '#67C23A' }
      return map[status] || '#909399'
    },
    
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time.replace(/-/g, '/'))
      const month = (date.getMonth() + 1).toString().padStart(2, '0')
      const day = date.getDate().toString().padStart(2, '0')
      const hour = date.getHours().toString().padStart(2, '0')
      const minute = date.getMinutes().toString().padStart(2, '0')
      return `${month}-${day} ${hour}:${minute}`
    },
    
    goToCreate() {
      uni.navigateTo({ url: '/pages/task/create' })
    },
    
    goToDetail(taskId) {
      uni.navigateTo({ url: `/pages/task/detail?id=${taskId}` })
    },
    
    goToAI() {
      uni.navigateTo({ url: '/pages/ai/generate' })
    },
    
    deletePendingTask(task) {
      uni.showModal({
        title: '提示',
        content: '确定要删除这个待开始任务吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await deleteTask(task.taskId)
              uni.showToast({ title: '删除成功', icon: 'success' })
              this.loadTaskList()
            } catch (err) {
              uni.showToast({ title: err.message || '删除失败', icon: 'none' })
            }
          }
        }
      })
    },
    
    // 开始轮询提醒
    startReminderPoll() {
      this.checkReminder()
      this.reminderTimer = setInterval(() => {
        this.checkReminder()
      }, 30000) // 每30秒检查一次
    },
    
    stopReminderPoll() {
      if (this.reminderTimer) {
        clearInterval(this.reminderTimer)
        this.reminderTimer = null
      }
    },
    
    // 检查待提醒任务
    async checkReminder() {
      try {
        const res = await getPendingReminder(5)
        const list = Array.isArray(res) ? res : (res.data || res.rows || [])
        if (list.length > 0) {
          const task = list[0]
          uni.showModal({
            title: '任务提醒',
            content: task.taskName || '您有一个任务即将开始',
            showCancel: false,
            confirmText: '知道了',
            success: () => {
              ackReminder(task.taskId)
            }
          })
        }
      } catch (err) {
        // 提醒接口失败不影响主流程
      }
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
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  flex-direction: column;
}

.header-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
}

.header-user {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 6rpx;
}

.header-actions {
  display: flex;
}

.header-actions .icon-btn + .icon-btn {
  margin-left: 30rpx;
}

.icon-btn {
  font-size: 40rpx;
  color: #fff;
}

.stats-card {
  display: flex;
  justify-content: space-around;
  background: #fff;
  margin: 30rpx;
  padding: 30rpx 10rpx;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-num {
  font-size: 40rpx;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 22rpx;
  color: #909399;
  margin-top: 8rpx;
}

.text-info { color: #909399; }
.text-warning { color: #E6A23C; }
.text-danger { color: #F56C6C; }
.text-success { color: #67C23A; }

.tabs {
  display: flex;
  margin: 0 30rpx;
  background: #fff;
  border-radius: 16rpx;
  padding: 8rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 68rpx;
  border-radius: 12rpx;
}

.tab-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.tab-text {
  font-size: 26rpx;
  color: #606266;
}

.tab-item.active .tab-text {
  color: #fff;
  font-weight: bold;
}

.tab-badge {
  font-size: 20rpx;
  color: #fff;
  background: #E6A23C;
  border-radius: 20rpx;
  padding: 2rpx 12rpx;
  margin-left: 8rpx;
  min-width: 28rpx;
  text-align: center;
}

.tab-item.active .tab-badge {
  background: rgba(255, 255, 255, 0.3);
}

.badge-pending { background: #909399; }
.badge-overdue { background: #F56C6C; }
.badge-done { background: #67C23A; }

.task-list {
  padding: 20rpx 30rpx 0;
}

.task-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
  display: flex;
  flex-direction: row;
  align-items: flex-start;
}

.task-card-main {
  flex: 1;
  min-width: 0;
}

.task-checkbox {
  display: flex;
  align-items: center;
  justify-content: center;
  padding-left: 20rpx;
  padding-top: 10rpx;
}

.checkbox-unchecked { font-size: 40rpx; color: #dcdfe6; line-height: 1; }
.checkbox-checked { font-size: 40rpx; color: #67C23A; line-height: 1; }

.task-delete {
  display: flex;
  align-items: center;
  justify-content: center;
  padding-left: 20rpx;
  padding-top: 10rpx;
}

.delete-icon {
  font-size: 44rpx;
  color: #F56C6C;
  line-height: 1;
  font-weight: bold;
}

.task-card-pending { border-left: 6rpx solid #909399; }
.task-card-overdue { border-left: 6rpx solid #F56C6C; }
.task-card-done { opacity: 0.7; }
.task-title-done { text-decoration: line-through; color: #909399 !important; }
.task-content-done { text-decoration: line-through; color: #c0c4cc !important; }

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.task-priority {
  padding: 6rpx 20rpx;
  border-radius: 20rpx;
  font-size: 22rpx;
  color: #fff;
}

.task-checkin {
  font-size: 22rpx;
  color: #667eea;
  background: rgba(102, 126, 234, 0.1);
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
}

.task-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #303133;
  margin-bottom: 15rpx;
  display: block;
}

.task-content {
  font-size: 26rpx;
  color: #606266;
  margin-bottom: 20rpx;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.task-time { font-size: 24rpx; color: #909399; }

.empty-small {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 100rpx 0;
}

.empty-icon-sm { font-size: 80rpx; margin-bottom: 20rpx; }
.empty-text-sm { font-size: 28rpx; color: #909399; }

.fab {
  position: fixed;
  right: 50rpx;
  bottom: 180rpx;
  width: 100rpx;
  height: 100rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 16rpx rgba(102, 126, 234, 0.4);
  z-index: 999;
}

.fab-icon { font-size: 50rpx; color: #fff; font-weight: 300; }
</style>
