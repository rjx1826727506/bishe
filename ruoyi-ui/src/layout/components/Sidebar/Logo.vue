<template>
  <div class="sidebar-logo-container" :class="{'collapse': collapse}">
    <router-link v-if="collapse" key="collapse" class="sidebar-logo-link" to="/">
      <img v-if="logo" :src="logo" class="sidebar-logo" />
      <span v-else class="sidebar-icon">R</span>
    </router-link>
    <router-link v-else key="expand" class="sidebar-logo-link" to="/">
      <img v-if="logo" :src="logo" class="sidebar-logo" />
      <span class="sidebar-title">{{ title }}</span>
    </router-link>
  </div>
</template>

<script>
import logoImg from '@/assets/logo/logo.png'

export default {
  name: 'SidebarLogo',
  props: {
    collapse: {
      type: Boolean,
      required: true
    }
  },
  data() {
    return {
      title: '任务系统',
      logo: logoImg
    }
  }
}
</script>

<style scoped>
.sidebar-logo-container {
  height: 50px;
  line-height: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  text-align: center;
  overflow: hidden;
}

.sidebar-logo-link {
  height: 100%;
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  text-decoration: none;
}

.sidebar-logo {
  width: 28px;
  height: 28px;
  vertical-align: middle;
}

.sidebar-icon {
  font-size: 24px;
  font-weight: bold;
  color: #fff;
}

.sidebar-title {
  color: #fff;
  font-weight: 600;
  font-size: 14px;
  margin-left: 8px;
}

.collapse .sidebar-logo {
  margin-right: 0;
}
</style>
