<template>
  <div class="login">
    <div class="login__bg" aria-hidden="true"></div>
    <div class="login__container">
      <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-card">
        <div class="login-card__header">
          <div class="login-card__mark" aria-hidden="true"></div>
          <div class="login-card__titles">
            <h1 class="login-card__title">{{ title }}</h1>
            <p class="login-card__sub">欢迎回来，请登录继续</p>
          </div>
        </div>

        <el-form-item prop="username" class="login-card__item">
          <el-input
            v-model="loginForm.username"
            type="text"
            auto-complete="off"
            placeholder="账号"
          >
            <svg-icon slot="prefix" icon-class="user" class="el-input__icon input-icon" />
          </el-input>
        </el-form-item>

        <el-form-item prop="password" class="login-card__item">
          <el-input
            v-model="loginForm.password"
            type="password"
            auto-complete="off"
            placeholder="密码"
            @keyup.enter.native="handleLogin"
          >
            <svg-icon slot="prefix" icon-class="password" class="el-input__icon input-icon" />
          </el-input>
        </el-form-item>

        <el-form-item prop="code" v-if="captchaEnabled" class="login-card__item">
          <div class="login-code-row">
            <el-input
              v-model="loginForm.code"
              auto-complete="off"
              placeholder="验证码"
              @keyup.enter.native="handleLogin"
            >
              <svg-icon slot="prefix" icon-class="validCode" class="el-input__icon input-icon" />
            </el-input>
            <button class="login-code-imgBtn" type="button" @click="getCode" :aria-label="'刷新验证码'">
              <img :src="codeUrl" class="login-code-img" alt="验证码" />
            </button>
          </div>
        </el-form-item>

        <div class="login-card__options">
          <el-checkbox v-model="loginForm.rememberMe">记住密码</el-checkbox>
          <router-link v-if="register" class="login-card__link" :to="'/register'">立即注册</router-link>
        </div>

        <el-form-item class="login-card__actions">
          <el-button
            :loading="loading"
            size="medium"
            type="primary"
            class="login-card__submit"
            @click.native.prevent="handleLogin"
          >
            <span v-if="!loading">登录</span>
            <span v-else>登录中...</span>
          </el-button>
        </el-form-item>
      </el-form>

      <div v-if="footerContent" class="login-footer">
        <span>{{ footerContent }}</span>
      </div>
    </div>
  </div>
</template>

<script>
import { getCodeImg } from "@/api/login"
import Cookies from "js-cookie"
import { encrypt, decrypt } from '@/utils/jsencrypt'

export default {
  name: "Login",
  data() {
    return {
      title: "个人任务管理系统",
      footerContent: "© 2026 个人任务管理系统",
      codeUrl: "",
      loginForm: {
        username: "admin",
        password: "admin123",
        rememberMe: false,
        code: "",
        uuid: ""
      },
      loginRules: {
        username: [
          { required: true, trigger: "blur", message: "请输入您的账号" }
        ],
        password: [
          { required: true, trigger: "blur", message: "请输入您的密码" }
        ],
        code: [{ required: true, trigger: "change", message: "请输入验证码" }]
      },
      loading: false,
      // 验证码开关
      captchaEnabled: true,
      // 注册开关
      register: false,
      redirect: undefined
    }
  },
  watch: {
    $route: {
      handler: function(route) {
        this.redirect = route.query && route.query.redirect
      },
      immediate: true
    }
  },
  created() {
    this.getCode()
    this.getCookie()
  },
  methods: {
    getCode() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled === undefined ? true : res.captchaEnabled
        if (this.captchaEnabled) {
          this.codeUrl = "data:image/gif;base64," + res.img
          this.loginForm.uuid = res.uuid
        }
      })
    },
    getCookie() {
      const username = Cookies.get("username")
      const password = Cookies.get("password")
      const rememberMe = Cookies.get('rememberMe')
      this.loginForm = {
        username: username === undefined ? this.loginForm.username : username,
        password: password === undefined ? this.loginForm.password : decrypt(password),
        rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
      }
    },
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true
          if (this.loginForm.rememberMe) {
            Cookies.set("username", this.loginForm.username, { expires: 30 })
            Cookies.set("password", encrypt(this.loginForm.password), { expires: 30 })
            Cookies.set('rememberMe', this.loginForm.rememberMe, { expires: 30 })
          } else {
            Cookies.remove("username")
            Cookies.remove("password")
            Cookies.remove('rememberMe')
          }
          this.$store.dispatch("Login", this.loginForm).then(() => {
            this.$router.push({ path: this.redirect || "/" }).catch(()=>{})
          }).catch(() => {
            this.loading = false
            if (this.captchaEnabled) {
              this.getCode()
            }
          })
        }
      })
    }
  }
}
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
.login {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  overflow: hidden;
}

.login__bg {
  position: absolute;
  inset: 0;
  background: radial-gradient(1000px 600px at 20% 10%, rgba(99, 102, 241, 0.35), transparent 60%),
    radial-gradient(900px 500px at 80% 30%, rgba(16, 185, 129, 0.28), transparent 55%),
    linear-gradient(135deg, #0b1220 0%, #111827 50%, #0b1220 100%);
  transform: scale(1.02);
}

.login__bg::after {
  content: "";
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(255, 255, 255, 0.08) 1px, transparent 1px);
  background-size: 18px 18px;
  opacity: 0.25;
}

.login__container {
  position: relative;
  width: 100%;
  max-width: 420px;
  z-index: 1;
}

.login-card {
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 18px 60px rgba(0, 0, 0, 0.35);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.35);
  padding: 22px 22px 8px 22px;

  .login-card__header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin: 4px 0 18px 0;
  }

  .login-card__mark {
    width: 44px;
    height: 44px;
    border-radius: 12px;
    background: linear-gradient(135deg, #6366f1 0%, #22c55e 100%);
    box-shadow: 0 10px 25px rgba(99, 102, 241, 0.25);
  }

  .login-card__title {
    margin: 0;
    font-size: 18px;
    font-weight: 700;
    color: #0f172a;
    letter-spacing: 0.2px;
  }

  .login-card__sub {
    margin: 4px 0 0 0;
    font-size: 13px;
    color: rgba(15, 23, 42, 0.62);
  }

  .login-card__item {
    margin-bottom: 14px;
  }

  .el-input {
    height: 44px;
    input {
      height: 44px;
      border-radius: 10px;
    }
  }
  .input-icon {
    height: 44px;
    width: 14px;
    margin-left: 2px;
  }

  ::v-deep .el-input__inner {
    border-color: rgba(15, 23, 42, 0.12);
    transition: box-shadow 0.2s ease, border-color 0.2s ease;
  }
  ::v-deep .el-input__inner:focus {
    border-color: rgba(99, 102, 241, 0.55);
    box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.18);
  }
}

.login-code-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.login-code-imgBtn {
  padding: 0;
  border: 0;
  background: transparent;
  cursor: pointer;
  border-radius: 10px;
  overflow: hidden;
  flex: 0 0 auto;
}

.login-code-img {
  display: block;
  height: 44px;
  width: 120px;
  object-fit: cover;
}

.login-card__options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 2px 0 14px 0;
}

.login-card__link {
  font-size: 13px;
  color: #4f46e5;
}

.login-card__actions {
  margin-bottom: 10px;
}

.login-card__submit {
  width: 100%;
  border-radius: 10px;
  height: 44px;
  font-weight: 600;
}

.login-footer {
  margin-top: 14px;
  text-align: center;
  color: rgba(255, 255, 255, 0.72);
  font-family: Arial;
  font-size: 12px;
  letter-spacing: 1px;
}
</style>
