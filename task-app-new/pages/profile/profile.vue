<template>
  <view class="page-container">
    <!-- 顶部栏 -->
    <view class="header">
      <text class="header-title">我的</text>
    </view>

    <!-- 用户卡片 -->
    <view class="user-card">
      <view class="avatar">
        <text class="avatar-text">{{ avatarText }}</text>
      </view>
      <view class="user-info">
        <text class="user-name">{{ userInfo.nickName || userInfo.userName || '未登录' }}</text>
        <text class="user-account">账号：{{ userInfo.userName || '-' }}</text>
        <text class="user-role" v-if="roleText">角色：{{ roleText }}</text>
      </view>
    </view>

    <!-- 信息列表 -->
    <view class="info-card">
      <view class="info-item">
        <text class="info-label">用户昵称</text>
        <text class="info-value">{{ userInfo.nickName || '-' }}</text>
      </view>
      <view class="info-item">
        <text class="info-label">用户账号</text>
        <text class="info-value">{{ userInfo.userName || '-' }}</text>
      </view>
      <view class="info-item">
        <text class="info-label">手机号码</text>
        <text class="info-value">{{ userInfo.phonenumber || '-' }}</text>
      </view>
      <view class="info-item">
        <text class="info-label">用户邮箱</text>
        <text class="info-value">{{ userInfo.email || '-' }}</text>
      </view>
      <view class="info-item">
        <text class="info-label">注册时间</text>
        <text class="info-value">{{ userInfo.createTime || '-' }}</text>
      </view>
    </view>

    <!-- 操作列表 -->
    <view class="action-card">
      <view class="action-item" @click="goToAI">
        <text class="action-icon">🤖</text>
        <text class="action-text">AI 生成任务</text>
        <text class="action-arrow">›</text>
      </view>
      <view class="action-item" @click="handleRefreshInfo">
        <text class="action-icon">🔄</text>
        <text class="action-text">刷新用户信息</text>
        <text class="action-arrow">›</text>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-btn" @click="handleLogout">
      <text class="logout-text">退出登录</text>
    </view>
  </view>
</template>

<script>
import { getInfo } from '@/api/user'

export default {
  data() {
    return {
      userInfo: {}
    }
  },
  computed: {
    avatarText() {
      const name = this.userInfo.nickName || this.userInfo.userName || '?'
      return name.charAt(0).toUpperCase()
    },
    roleText() {
      if (this.userInfo.roles && Array.isArray(this.userInfo.roles)) {
        return this.userInfo.roles.join('、')
      }
      return ''
    }
  },
  onShow() {
    const token = uni.getStorageSync('token')
    if (!token) {
      uni.reLaunch({ url: '/pages/login/login' })
      return
    }
    this.loadUserInfo()
  },
  methods: {
    loadUserInfo() {
      const stored = uni.getStorageSync('userInfo')
      if (stored) {
        this.userInfo = stored
      }
    },

    async handleRefreshInfo() {
      try {
        const res = await getInfo()
        this.userInfo = res.user || {}
        uni.setStorageSync('userInfo', res.user || {})
        uni.showToast({ title: '刷新成功', icon: 'success' })
      } catch (err) {
        uni.showToast({ title: '刷新失败', icon: 'none' })
      }
    },

    async handleLogout() {
      const confirmed = await this.$confirm('确定要退出登录吗？')
      if (confirmed) {
        await this.$store.dispatch('user/LogOut')
        uni.reLaunch({ url: '/pages/login/login' })
      }
    },

    goToAI() {
      uni.navigateTo({ url: '/pages/ai/generate' })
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

.user-card {
  display: flex;
  align-items: center;
  background: #fff;
  margin: 30rpx;
  padding: 40rpx;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 60rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 30rpx;
}

.avatar-text {
  font-size: 48rpx;
  color: #fff;
  font-weight: bold;
}

.user-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 34rpx;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8rpx;
}

.user-account {
  font-size: 26rpx;
  color: #606266;
  margin-bottom: 6rpx;
}

.user-role {
  font-size: 24rpx;
  color: #909399;
}

.info-card {
  background: #fff;
  margin: 0 30rpx 30rpx;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
  overflow: hidden;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28rpx 30rpx;
  border-bottom: 2rpx solid #f5f5f5;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 28rpx;
  color: #909399;
}

.info-value {
  font-size: 28rpx;
  color: #303133;
}

.action-card {
  background: #fff;
  margin: 0 30rpx 30rpx;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
  overflow: hidden;
}

.action-item {
  display: flex;
  align-items: center;
  padding: 28rpx 30rpx;
  border-bottom: 2rpx solid #f5f5f5;
}

.action-item:last-child {
  border-bottom: none;
}

.action-icon {
  font-size: 36rpx;
  margin-right: 20rpx;
}

.action-text {
  flex: 1;
  font-size: 28rpx;
  color: #303133;
}

.action-arrow {
  font-size: 36rpx;
  color: #c0c4cc;
}

.logout-btn {
  margin: 60rpx 30rpx 0;
  height: 88rpx;
  background: #fff;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}

.logout-text {
  font-size: 30rpx;
  color: #F56C6C;
  font-weight: bold;
}
</style>
