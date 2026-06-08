<template>
  <view class="page-container">
    <view class="form-container">
      <!-- 任务标题 -->
      <view class="form-item">
        <text class="label">任务标题 <text class="required">*</text></text>
        <input 
          class="input" 
          v-model="taskForm.taskName" 
          placeholder="请输入任务标题"
          placeholder-class="placeholder"
        />
      </view>
      
      <!-- 任务内容 -->
      <view class="form-item">
        <text class="label">任务内容</text>
        <textarea 
          class="textarea" 
          v-model="taskForm.taskContent" 
          placeholder="请输入任务内容（可选）"
          placeholder-class="placeholder"
          maxlength="500"
        />
      </view>
      
      <!-- 开始时间 -->
      <view class="form-item">
        <text class="label">开始时间</text>
        <view class="datetime-row">
          <picker 
            mode="date" 
            :value="taskForm.startDate" 
            :start="todayStr"
            @change="onStartDateChange"
            class="datetime-picker"
          >
            <view class="picker">
              {{ taskForm.startDate || '选择日期' }}
            </view>
          </picker>
          <picker 
            mode="time" 
            :value="taskForm.startTime" 
            @change="onStartTimeChange"
            class="datetime-picker"
          >
            <view class="picker">
              {{ taskForm.startTime || '选择时间' }}
            </view>
          </picker>
        </view>
      </view>
      
      <!-- 截止时间 -->
      <view class="form-item">
        <text class="label">截止时间（可选）</text>
        <view class="datetime-row">
          <picker 
            mode="date" 
            :value="taskForm.endDate" 
            :start="taskForm.startDate || todayStr"
            @change="onEndDateChange"
            class="datetime-picker"
          >
            <view class="picker">
              {{ taskForm.endDate || '选择日期' }}
            </view>
          </picker>
          <picker 
            mode="time" 
            :value="taskForm.endTime" 
            @change="onEndTimeChange"
            class="datetime-picker"
          >
            <view class="picker">
              {{ taskForm.endTime || '选择时间' }}
            </view>
          </picker>
        </view>
        <text class="hint" v-if="taskForm.endDate">截止：{{ taskForm.endDate }} {{ taskForm.endTime || '23:59' }}</text>
      </view>
      
      <!-- 状态提示 -->
      <view class="form-item">
        <text class="label">任务状态</text>
        <view class="status-tip">
          <text class="status-text">{{ computedStatusText }}</text>
          <text class="status-hint">（根据时间自动判定）</text>
        </view>
      </view>
      
      <!-- 是否开启打卡 -->
      <view class="form-item switch-item">
        <text class="label">开启打卡</text>
        <switch 
          :checked="taskForm.enableCheckin" 
          @change="onCheckinChange"
          color="#667eea"
        />
      </view>
      
      <!-- 打卡类型（如果开启打卡） -->
      <view class="form-item" v-if="taskForm.enableCheckin">
        <text class="label">打卡类型</text>
        <view class="checkin-options">
          <view 
            class="checkin-btn" 
            :class="{ active: taskForm.checkinType === 0 }"
            @click="taskForm.checkinType = 0"
          >
            <text>📷 拍照</text>
          </view>
          <view 
            class="checkin-btn" 
            :class="{ active: taskForm.checkinType === 1 }"
            @click="taskForm.checkinType = 1"
          >
            <text>📍 定位</text>
          </view>
          <view 
            class="checkin-btn" 
            :class="{ active: taskForm.checkinType === 2 }"
            @click="taskForm.checkinType = 2"
          >
            <text>📷📍 全部</text>
          </view>
        </view>
      </view>
      
      <!-- 周期任务设置 -->
      <view class="form-item switch-item">
        <text class="label">周期任务</text>
        <switch 
          :checked="taskForm.enableRecurring" 
          @change="onRecurringChange"
          color="#E6A23C"
        />
      </view>
      
      <!-- 周期类型（如果开启周期） -->
      <view class="form-item" v-if="taskForm.enableRecurring">
        <text class="label">重复频率</text>
        <view class="checkin-options">
          <view 
            class="checkin-btn recurring-btn" 
            :class="{ active: taskForm.recurringType === 1 }"
            @click="taskForm.recurringType = 1"
          >
            <text>每天</text>
          </view>
          <view 
            class="checkin-btn recurring-btn" 
            :class="{ active: taskForm.recurringType === 2 }"
            @click="taskForm.recurringType = 2"
          >
            <text>每周</text>
          </view>
          <view 
            class="checkin-btn recurring-btn" 
            :class="{ active: taskForm.recurringType === 3 }"
            @click="taskForm.recurringType = 3"
          >
            <text>每月</text>
          </view>
        </view>
        <text class="hint">周期任务将按重复频率自动生成新任务</text>
      </view>
      
      <!-- 周期结束日期（可选，不选则无限期） -->
      <view class="form-item" v-if="taskForm.enableRecurring">
        <text class="label">周期结束日期（可选，不选则无限期）</text>
        <picker 
          mode="date" 
          :value="taskForm.recurringEndDate"
          :start="todayStr"
          @change="onRecurringEndDateChange"
        >
          <view class="picker">
            {{ taskForm.recurringEndDate || '不设限（无限期）' }}
          </view>
        </picker>
      </view>
      
      <!-- 提交按钮 -->
      <button class="submit-btn" @click="handleSubmit" :loading="loading">
        {{ isEdit ? '保存修改' : '创建任务' }}
      </button>
    </view>
  </view>
</template>

<script>
import { createTask, updateTask, getTaskDetail } from '@/api/task'

export default {
  data() {
    return {
      isEdit: false,
      taskId: null,
      taskForm: {
        taskName: '',
        taskContent: '',
        startDate: '',
        startTime: '',
        endDate: '',
        endTime: '',
        enableCheckin: false,
        checkinType: 0,
        enableRecurring: false,
        recurringType: 1,
        recurringEndDate: ''
      },
      todayStr: '',
      loading: false
    }
  },
  computed: {
    // 根据时间自动计算状态
    computedStatus() {
      const now = new Date()
      const startStr = this.taskForm.startDate ? (this.taskForm.startDate + ' ' + (this.taskForm.startTime || '00:00') + ':00') : ''
      const endStr = this.taskForm.endDate ? (this.taskForm.endDate + ' ' + (this.taskForm.endTime || '23:59') + ':59') : ''
      
      if (startStr) {
        const startDate = new Date(startStr.replace(/-/g, '/'))
        if (now < startDate) return 'ToDo'
      }
      
      if (endStr) {
        const endDate = new Date(endStr.replace(/-/g, '/'))
        if (now >= endDate) return 'OverDue'
      }
      
      return 'Doing'
    },
    computedStatusText() {
      const map = { 'ToDo': '待开始', 'Doing': '进行中', 'OverDue': '未完成' }
      return map[this.computedStatus] || '进行中'
    }
  },
  onLoad(options) {
    const now = new Date()
    this.todayStr = this.formatDate(now, 'yyyy-MM-dd')
    this.taskForm.startDate = this.formatDate(now, 'yyyy-MM-dd')
    this.taskForm.startTime = this.formatDate(now, 'HH:mm')
    
    // 支持从推荐页预填任务名称
    if (options.taskName) {
      this.taskForm.taskName = decodeURIComponent(options.taskName)
    }
    
    if (options.id) {
      this.isEdit = true
      this.taskId = options.id
      this.loadTaskDetail()
    }
  },
  methods: {
    async loadTaskDetail() {
      try {
        const res = await getTaskDetail(this.taskId)
        const task = res
        this.taskForm = {
          taskName: task.taskName || '',
          taskContent: task.taskContent || '',
          startDate: task.startTime ? this.formatDate(new Date(task.startTime.replace(/-/g, '/')), 'yyyy-MM-dd') : this.todayStr,
          startTime: task.startTime ? this.formatDate(new Date(task.startTime.replace(/-/g, '/')), 'HH:mm') : '',
          endDate: task.endTime ? this.formatDate(new Date(task.endTime.replace(/-/g, '/')), 'yyyy-MM-dd') : '',
          endTime: task.endTime ? this.formatDate(new Date(task.endTime.replace(/-/g, '/')), 'HH:mm') : '',
          enableCheckin: task.checkinType !== null && task.checkinType !== undefined && task.checkinType >= 0,
          checkinType: task.checkinType !== null && task.checkinType !== undefined ? task.checkinType : 0,
          enableRecurring: task.recurringEnabled === 1,
          recurringType: task.recurringType || 1,
          recurringEndDate: task.recurringEndDate ? task.recurringEndDate.substring(0, 10) : ''
        }
      } catch (err) {
        uni.showToast({ title: '加载失败', icon: 'none' })
        setTimeout(() => { uni.navigateBack() }, 1500)
      }
    },
    
    onStartDateChange(e) {
      this.taskForm.startDate = e.detail.value
    },
    
    onStartTimeChange(e) {
      this.taskForm.startTime = e.detail.value
    },
    
    onEndDateChange(e) {
      this.taskForm.endDate = e.detail.value
    },
    
    onEndTimeChange(e) {
      this.taskForm.endTime = e.detail.value
    },
    
    onCheckinChange(e) {
      this.taskForm.enableCheckin = e.detail.value
      if (!e.detail.value) {
        this.taskForm.checkinType = 0
      }
    },
    
    onRecurringChange(e) {
      this.taskForm.enableRecurring = e.detail.value
      if (e.detail.value) {
        this.taskForm.recurringType = this.taskForm.recurringType || 1
      }
    },
    
    onRecurringEndDateChange(e) {
      this.taskForm.recurringEndDate = e.detail.value
    },
    
    async handleSubmit() {
      if (this.loading) return
      
      if (!this.taskForm.taskName.trim()) {
        uni.showToast({ title: '请输入任务标题', icon: 'none' })
        return
      }
      
      this.loading = true
      
      const data = {
        taskName: this.taskForm.taskName.trim(),
        taskContent: this.taskForm.taskContent.trim(),
        status: this.computedStatus,
        startTime: this.taskForm.startDate ? (this.taskForm.startDate + ' ' + (this.taskForm.startTime || '00:00') + ':00') : null,
        endTime: this.taskForm.endDate ? (this.taskForm.endDate + ' ' + (this.taskForm.endTime || '23:59') + ':59') : null,
        checkinType: this.taskForm.enableCheckin ? this.taskForm.checkinType : null,
        remindEnabled: 1,
        remindTime: this.taskForm.startDate ? (this.taskForm.startDate + ' ' + (this.taskForm.startTime || '00:00') + ':00') : null,
        remindAdvanceMinutes: 0,
        recurringType: this.taskForm.enableRecurring ? this.taskForm.recurringType : 0,
        recurringEnabled: this.taskForm.enableRecurring ? 1 : 0,
        recurringEndDate: this.taskForm.enableRecurring && this.taskForm.recurringEndDate ? this.taskForm.recurringEndDate : null
      }
      
      if (this.isEdit) {
        data.taskId = this.taskId
      }
      
      try {
        if (this.isEdit) {
          await updateTask(data)
          uni.showToast({ title: '修改成功', icon: 'success' })
        } else {
          await createTask(data)
          uni.showToast({ title: '创建成功', icon: 'success' })
        }
        setTimeout(() => { uni.navigateBack() }, 1000)
      } catch (err) {
        uni.showToast({ title: err.message || '操作失败', icon: 'none' })
      } finally {
        this.loading = false
      }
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
}

.form-container {
  background: #fff;
  border-radius: 16rpx;
  padding: 40rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.form-item {
  margin-bottom: 40rpx;
}

.label {
  font-size: 28rpx;
  color: #303133;
  font-weight: bold;
  margin-bottom: 20rpx;
  display: block;
}

.required {
  color: #F56C6C;
}

.input {
  width: 100%;
  height: 80rpx;
  border: 2rpx solid #DCDFE6;
  border-radius: 12rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
  color: #333;
  box-sizing: border-box;
}

.textarea {
  width: 100%;
  min-height: 200rpx;
  border: 2rpx solid #DCDFE6;
  border-radius: 12rpx;
  padding: 20rpx;
  font-size: 28rpx;
  color: #333;
  box-sizing: border-box;
}

.placeholder {
  color: #C0C4CC;
}

.picker {
  width: 100%;
  height: 80rpx;
  line-height: 80rpx;
  border: 2rpx solid #DCDFE6;
  border-radius: 12rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
  color: #333;
  box-sizing: border-box;
}

.datetime-row {
  display: flex;
}

.datetime-row .datetime-picker + .datetime-picker {
  margin-left: 20rpx;
}

.datetime-picker {
  flex: 1;
}

.hint {
  font-size: 22rpx;
  color: #909399;
  margin-top: 10rpx;
  display: block;
}

.status-tip {
  display: flex;
  align-items: center;
}

.status-text {
  font-size: 28rpx;
  color: #303133;
  font-weight: bold;
  padding: 10rpx 24rpx;
  background: #f0f2f5;
  border-radius: 12rpx;
}

.status-hint {
  font-size: 24rpx;
  color: #909399;
  margin-left: 16rpx;
}

.switch-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.checkin-options {
  display: flex;
}

.checkin-options .checkin-btn + .checkin-btn {
  margin-left: 20rpx;
}

.checkin-btn {
  flex: 1;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2rpx solid #DCDFE6;
  border-radius: 12rpx;
  font-size: 24rpx;
  color: #606266;
}

.checkin-btn.active {
  background: #667eea;
  color: #fff;
  border-color: #667eea;
}

.recurring-btn.active {
  background: #E6A23C;
  border-color: #E6A23C;
  color: #fff;
}

.submit-btn {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 32rpx;
  border-radius: 44rpx;
  margin-top: 60rpx;
  border: none;
}

.submit-btn::after {
  border: none;
}
</style>
