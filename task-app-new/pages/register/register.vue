<template>
  <view class="register-container">
    <view class="register-header">
      <text class="title">用户注册</text>
    </view>
    
    <view class="register-form">
      <view class="form-item">
        <text class="icon">👤</text>
        <input 
          class="input" 
          type="text" 
          v-model="registerForm.username" 
          placeholder="请输入用户名（2-20位）"
          placeholder-class="placeholder"
        />
      </view>
      
      <view class="form-item">
        <text class="icon">🔒</text>
        <input 
          class="input" 
          :type="passwordVisible ? 'text' : 'password'" 
          v-model="registerForm.password" 
          placeholder="请输入密码（5-20位）"
          placeholder-class="placeholder"
        />
        <text class="icon eye-icon" @click="togglePassword">{{ passwordVisible ? '🙈' : '👁️' }}</text>
      </view>
      
      <view class="form-item">
        <text class="icon">🔒</text>
        <input 
          class="input" 
          :type="passwordVisible ? 'text' : 'password'" 
          v-model="registerForm.confirmPassword" 
          placeholder="请再次输入密码"
          placeholder-class="placeholder"
        />
      </view>
      
      <!-- 验证码 -->
      <view class="form-item" v-if="captchaEnabled">
        <input 
          class="input captcha-input" 
          type="text" 
          v-model="registerForm.code" 
          placeholder="请输入验证码"
          placeholder-class="placeholder"
          maxlength="6"
        />
        <view class="captcha-box" @click="getCodeImg">
          <image v-if="codeUrl" :src="codeUrl" mode="scaleToFill" class="captcha-img"></image>
          <text v-else class="captcha-loading">获取验证码</text>
        </view>
      </view>
      
      <button class="register-btn" @click="handleRegister" :loading="loading">注 册</button>
      
      <view class="login-link">
        <text>已有账号？</text>
        <text class="link" @click="goLogin">立即登录</text>
      </view>
    </view>
  </view>
</template>

<script>
import { getCodeImg } from '@/api/user'

export default {
  data() {
    return {
      registerForm: {
        username: '',
        password: '',
        confirmPassword: '',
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
        this.registerForm.uuid = res.uuid
      } catch (err) {
        this.captchaEnabled = false
      }
    },
    
    // 切换密码显示
    togglePassword() {
      this.passwordVisible = !this.passwordVisible
    },
    
    // 处理注册
    async handleRegister() {
      if (this.loading) return
      
      // 表单验证
      if (!this.registerForm.username || this.registerForm.username.length < 2) {
        uni.showToast({ title: '用户名至少2位', icon: 'none' })
        return
      }
      
      if (this.registerForm.username.length > 20) {
        uni.showToast({ title: '用户名不能超过20位', icon: 'none' })
        return
      }
      
      if (!this.registerForm.password || this.registerForm.password.length < 5) {
        uni.showToast({ title: '密码至少5位', icon: 'none' })
        return
      }
      
      if (this.registerForm.password.length > 20) {
        uni.showToast({ title: '密码不能超过20位', icon: 'none' })
        return
      }
      
      if (this.registerForm.password !== this.registerForm.confirmPassword) {
        uni.showToast({ title: '两次密码不一致', icon: 'none' })
        return
      }
      
      if (this.captchaEnabled && !this.registerForm.code) {
        uni.showToast({ title: '请输入验证码', icon: 'none' })
        return
      }
      
      this.loading = true
      
      try {
        await this.$store.dispatch('user/Register', {
          username: this.registerForm.username,
          password: this.registerForm.password,
          code: this.registerForm.code,
          uuid: this.registerForm.uuid
        })
        uni.showToast({ title: '注册成功', icon: 'success' })
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      } catch (err) {
        uni.showToast({
          title: err.message || '注册失败',
          icon: 'none'
        })
        // 注册失败刷新验证码
        this.getCodeImg()
      } finally {
        this.loading = false
      }
    },
    
    // 跳转到登录页
    goLogin() {
      uni.navigateBack()
    }
  }
}
</script>

<style>
.register-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 150rpx;
}

.register-header {
  margin-bottom: 60rpx;
}

.title {
  font-size: 48rpx;
  font-weight: bold;
  color: #fff;
}

.register-form {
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

.register-btn {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 32rpx;
  border-radius: 44rpx;
  margin-top: 40rpx;
  border: none;
}

.register-btn::after {
  border: none;
}

.login-link {
  margin-top: 40rpx;
  text-align: center;
  font-size: 26rpx;
  color: #606266;
}

.login-link .link {
  color: #667eea;
  margin-left: 10rpx;
  font-weight: bold;
}
</style>
