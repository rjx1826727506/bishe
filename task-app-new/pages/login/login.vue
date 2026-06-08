<template>
  <view class="login-container">
    <view class="login-header">
      <image src="/static/logo.png" mode="aspectFit" class="logo"></image>
      <text class="title">个人任务管理</text>
    </view>
    
    <view class="login-form">
      <view class="form-item">
        <text class="icon">👤</text>
        <input 
          class="input" 
          type="text" 
          v-model="loginForm.username" 
          placeholder="请输入用户名"
          placeholder-class="placeholder"
        />
      </view>
      
      <view class="form-item">
        <text class="icon">🔒</text>
        <input 
          class="input" 
          :type="passwordVisible ? 'text' : 'password'" 
          v-model="loginForm.password" 
          placeholder="请输入密码"
          placeholder-class="placeholder"
        />
        <text class="icon eye-icon" @click="togglePassword">{{ passwordVisible ? '🙈' : '👁️' }}</text>
      </view>
      
      <!-- 验证码 -->
      <view class="form-item" v-if="captchaEnabled">
        <input 
          class="input captcha-input" 
          type="text" 
          v-model="loginForm.code" 
          placeholder="请输入验证码"
          placeholder-class="placeholder"
          maxlength="6"
        />
        <view class="captcha-box" @click="getCodeImg">
          <image v-if="codeUrl" :src="codeUrl" mode="scaleToFill" class="captcha-img"></image>
          <text v-else class="captcha-loading">获取验证码</text>
        </view>
      </view>
      
      <button class="login-btn" @click="handleLogin" :loading="loading">登 录</button>
      
      <view class="register-link">
        <text>还没有账号？</text>
        <text class="link" @click="goRegister">立即注册</text>
      </view>
    </view>
  </view>
</template>

<script>
import { getCodeImg } from '@/api/user'

export default {
  data() {
    return {
      loginForm: {
        username: '',
        password: '',
        code: '',
        uuid: ''
      },
      loading: false,
      passwordVisible: false,
      captchaEnabled: true,
      codeUrl: ''
    }
  },
  onLoad() {
    this.getCodeImg()
  },
  methods: {
    // 获取验证码
    async getCodeImg() {
      try {
        const res = await getCodeImg()
        if (res.captchaEnabled === false) {
          this.captchaEnabled = false
          return
        }
        this.captchaEnabled = true
        this.codeUrl = 'data:image/gif;base64,' + res.img
        this.loginForm.uuid = res.uuid
      } catch (err) {
        this.captchaEnabled = false
      }
    },
    
    // 切换密码显示
    togglePassword() {
      this.passwordVisible = !this.passwordVisible
    },
    
    // 处理登录
    async handleLogin() {
      if (this.loading) return
      
      if (!this.loginForm.username) {
        uni.showToast({ title: '请输入用户名', icon: 'none' })
        return
      }
      
      if (!this.loginForm.password) {
        uni.showToast({ title: '请输入密码', icon: 'none' })
        return
      }
      
      if (this.captchaEnabled && !this.loginForm.code) {
        uni.showToast({ title: '请输入验证码', icon: 'none' })
        return
      }
      
      this.loading = true
      
      try {
        await this.$store.dispatch('user/Login', this.loginForm)
        uni.showToast({ title: '登录成功', icon: 'success' })
        setTimeout(() => {
          uni.switchTab({
            url: '/pages/index/index'
          })
        }, 1000)
      } catch (err) {
        uni.showToast({
          title: err.message || '登录失败',
          icon: 'none'
        })
        // 登录失败刷新验证码
        this.getCodeImg()
      } finally {
        this.loading = false
      }
    },
    
    // 跳转到注册页
    goRegister() {
      uni.navigateTo({
        url: '/pages/register/register'
      })
    }
  }
}
</script>

<style>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;
}

.login-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 80rpx;
}

.logo {
  width: 160rpx;
  height: 160rpx;
  border-radius: 20rpx;
  margin-bottom: 30rpx;
}

.title {
  font-size: 44rpx;
  font-weight: bold;
  color: #fff;
}

.login-form {
  width: 85%;
  max-width: 680rpx;
  background: #fff;
  border-radius: 20rpx;
  padding: 60rpx 50rpx;
  box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.15);
}

.form-item {
  display: flex;
  align-items: center;
  border-bottom: 2rpx solid #eee;
  padding: 20rpx 0;
  margin-bottom: 30rpx;
}

.icon {
  font-size: 36rpx;
  margin-right: 20rpx;
  width: 50rpx;
  text-align: center;
}

.eye-icon {
  width: 60rpx;
  text-align: center;
}

.input {
  flex: 1;
  height: 60rpx;
  font-size: 28rpx;
  color: #333;
}

.captcha-input {
  flex: 1;
}

.captcha-box {
  width: 200rpx;
  height: 70rpx;
  margin-left: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  border-radius: 8rpx;
  overflow: hidden;
}

.captcha-img {
  width: 200rpx;
  height: 70rpx;
}

.captcha-loading {
  font-size: 22rpx;
  color: #909399;
}

.placeholder {
  color: #c0c4cc;
}

.login-btn {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 32rpx;
  border-radius: 44rpx;
  margin-top: 40rpx;
  border: none;
}

.login-btn::after {
  border: none;
}

.register-link {
  margin-top: 40rpx;
  text-align: center;
  font-size: 26rpx;
  color: #606266;
}

.register-link .link {
  color: #667eea;
  margin-left: 10rpx;
  font-weight: bold;
}
</style>
