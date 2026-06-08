<template>
  <view class="page-container">
    <!-- 任务信息 -->
    <view class="task-info">
      <text class="task-title">{{ taskName }}</text>
      <text class="checkin-type">打卡类型：{{ checkinTypeText }}</text>
    </view>
    
    <!-- 拍照打卡 -->
    <view class="checkin-section" v-if="checkinType === 0 || checkinType === 2">
      <text class="section-title">📷 拍照打卡</text>
      <view class="photo-area" @click="takePhoto">
        <image 
          v-if="photoUrl" 
          :src="photoUrl" 
          mode="aspectFill" 
          class="photo-preview"
        />
        <view v-else class="photo-placeholder">
          <text class="photo-icon">📷</text>
          <text class="photo-text">点击拍照</text>
        </view>
      </view>
    </view>
    
    <!-- 定位打卡 -->
    <view class="checkin-section" v-if="checkinType === 1 || checkinType === 2">
      <text class="section-title">📍 定位打卡</text>
      <view class="location-info" v-if="location">
        <text class="location-text">{{ location.address }}</text>
        <text class="location-coord">{{ location.latitude }}, {{ location.longitude }}</text>
      </view>
      <button class="location-btn" @click="getLocation" :loading="locationLoading">
        {{ location ? '重新定位' : '获取位置' }}
      </button>
      <view class="manual-location">
        <text class="manual-tip">定位失败？手动输入：</text>
        <input class="manual-input" v-model="manualAddress" placeholder="输入当前位置" />
      </view>
    </view>
    
    <!-- 打卡备注 -->
    <view class="checkin-section">
      <text class="section-title">📝 打卡备注</text>
      <textarea 
        class="remark-input" 
        v-model="remark" 
        placeholder="添加备注（可选）"
        maxlength="200"
      />
    </view>
    
    <!-- 提交按钮 -->
    <button class="submit-btn" @click="handleCheckin" :loading="loading">
      ✅ 确认打卡
    </button>
  </view>
</template>

<script>
import { checkin } from '@/api/task'

export default {
  data() {
    return {
      taskId: null,
      taskName: '',
      checkinType: 0, // 0拍照 1定位 2全部
      checkinTypeText: '拍照打卡',
      photoUrl: '',
      photoFile: null,
      location: null,
      locationLoading: false,
      manualAddress: '',
      remark: '',
      loading: false
    }
  },
  onLoad(options) {
    if (options.taskId) {
      this.taskId = options.taskId
      this.taskName = decodeURIComponent(options.taskName || '任务打卡')
      this.checkinType = parseInt(options.checkinType)
      if (isNaN(this.checkinType)) this.checkinType = 0
      this.checkinTypeText = this.getCheckinTypeText(this.checkinType)
    }
  },
  methods: {
    getCheckinTypeText(type) {
      const map = {
        0: '拍照打卡',
        1: '定位打卡',
        2: '拍照+定位打卡'
      }
      return map[type] || '未知'
    },
    
    takePhoto() {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['camera', 'album'],
        success: (res) => {
          this.photoUrl = res.tempFilePaths[0]
          this.photoFile = res.tempFiles[0]
        },
        fail: () => {
          uni.showToast({ title: '拍照失败', icon: 'none' })
        }
      })
    },
    
    getLocation() {
      this.locationLoading = true
      // #ifdef H5
      if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
          (pos) => {
            this.location = {
              latitude: pos.coords.latitude.toFixed(6),
              longitude: pos.coords.longitude.toFixed(6),
              address: `纬度${pos.coords.latitude.toFixed(2)}, 经度${pos.coords.longitude.toFixed(2)}`
            }
            this.locationLoading = false
          },
          (err) => {
            console.error('H5定位失败：', err)
            let msg = '获取位置失败'
            if (err.code === 1) msg = '定位权限被拒绝，请在浏览器设置中允许定位'
            else if (err.code === 2) msg = '无法获取位置信息，请检查设备定位是否开启'
            else if (err.code === 3) msg = '定位超时，请重试'
            uni.showModal({
              title: '定位提示',
              content: msg + '。你也可以手动输入位置信息。',
              showCancel: false
            })
            this.locationLoading = false
          },
          { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
        )
      } else {
        uni.showToast({ title: '当前浏览器不支持定位', icon: 'none' })
        this.locationLoading = false
      }
      // #endif
      // #ifndef H5
      uni.getLocation({
        type: 'gcj02',
        success: (res) => {
          this.location = {
            latitude: res.latitude.toFixed(6),
            longitude: res.longitude.toFixed(6),
            address: `纬度${res.latitude.toFixed(2)}, 经度${res.longitude.toFixed(2)}`
          }
        },
        fail: (err) => {
          console.error('定位失败：', err)
          uni.showModal({
            title: '定位提示',
            content: '获取位置失败，请检查是否授予定位权限。你也可以手动输入位置信息。',
            showCancel: false
          })
        },
        complete: () => {
          this.locationLoading = false
        }
      })
      // #endif
    },
    
    async handleCheckin() {
      if (this.loading) return
      
      // 验证
      if (this.checkinType === 0 || this.checkinType === 2) {
        if (!this.photoUrl) {
          uni.showToast({ title: '请先拍照', icon: 'none' })
          return
        }
      }
      
      if (this.checkinType === 1 || this.checkinType === 2) {
        if (!this.location && !this.manualAddress.trim()) {
          uni.showToast({ title: '请获取位置或手动输入', icon: 'none' })
          return
        }
      }
      
      this.loading = true
      
      // 构建后端 BizCheckin 字段
      const formData = {
        taskId: this.taskId,
        checkinType: this.checkinType,
        remark: this.remark,
        latitude: this.location ? this.location.latitude : '',
        longitude: this.location ? this.location.longitude : '',
        address: this.location ? this.location.address : this.manualAddress.trim()
      }
      
      try {
        // 如果有照片，先上传
        if (this.photoUrl) {
          const uploadRes = await this.uploadPhoto()
          formData.photoUrl = uploadRes.url
        }
        
        // 提交打卡 - 后端自动设置userId/checkinTime/taskName，并自动将任务状态更新为Done
        await checkin(formData)
        uni.showToast({ title: '打卡成功', icon: 'success' })
        setTimeout(() => { uni.navigateBack() }, 1000)
      } catch (err) {
        uni.showToast({ title: err.message || '打卡失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    
    // 上传照片到RuoYi后端通用上传接口
    uploadPhoto() {
      return new Promise((resolve, reject) => {
        const baseUrl = this.$getBaseUrl ? this.$getBaseUrl() : 'http://localhost:8080'
        uni.uploadFile({
          url: baseUrl + '/common/upload',
          filePath: this.photoUrl,
          name: 'file',
          header: {
            'Authorization': 'Bearer ' + uni.getStorageSync('token')
          },
          success: (res) => {
            const data = JSON.parse(res.data)
            if (data.code === 200) {
              // RuoYi 上传返回 {code, msg, fileName, url, newFileName}
              resolve({ url: data.url, fileName: data.fileName })
            } else {
              reject(new Error(data.msg || '上传失败'))
            }
          },
          fail: (err) => {
            reject(err)
          }
        })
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

.task-info {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.task-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #303133;
  display: block;
  margin-bottom: 15rpx;
}

.checkin-type {
  font-size: 26rpx;
  color: #667eea;
  background: rgba(102, 126, 234, 0.1);
  padding: 8rpx 20rpx;
  border-radius: 20rpx;
}

.checkin-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.section-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #303133;
  margin-bottom: 20rpx;
  display: block;
}

.photo-area {
  width: 100%;
  height: 400rpx;
  border: 2rpx dashed #DCDFE6;
  border-radius: 12rpx;
  overflow: hidden;
}

.photo-preview {
  width: 100%;
  height: 100%;
}

.photo-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #FAFAFA;
}

.photo-icon {
  font-size: 80rpx;
  margin-bottom: 20rpx;
}

.photo-text {
  font-size: 26rpx;
  color: #909399;
}

.location-info {
  padding: 20rpx;
  background: #FAFAFA;
  border-radius: 12rpx;
  margin-bottom: 20rpx;
}

.location-text {
  font-size: 28rpx;
  color: #303133;
  display: block;
  margin-bottom: 10rpx;
}

.location-coord {
  font-size: 24rpx;
  color: #909399;
}

.location-btn {
  background: #667eea;
  color: #fff;
  border: none;
  border-radius: 44rpx;
  height: 80rpx;
  line-height: 80rpx;
  font-size: 28rpx;
}

.location-btn::after {
  border: none;
}

.manual-location {
  margin-top: 20rpx;
}

.manual-tip {
  font-size: 24rpx;
  color: #909399;
  margin-bottom: 10rpx;
  display: block;
}

.manual-input {
  width: 100%;
  height: 70rpx;
  border: 2rpx solid #DCDFE6;
  border-radius: 12rpx;
  padding: 0 20rpx;
  font-size: 26rpx;
  color: #333;
  box-sizing: border-box;
}

.remark-input {
  width: 100%;
  min-height: 150rpx;
  border: 2rpx solid #DCDFE6;
  border-radius: 12rpx;
  padding: 20rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.submit-btn {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 32rpx;
  border-radius: 44rpx;
  margin-top: 40rpx;
  border: none;
}

.submit-btn::after {
  border: none;
}
</style>
