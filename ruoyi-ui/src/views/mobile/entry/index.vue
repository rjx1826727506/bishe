<template>
  <div class="mobile-entry">
    <header class="entry-header">
      <h1>任务打卡</h1>
    </header>

    <main class="entry-content">
      <div class="menu-grid">
        <div class="menu-item" @click="$router.push('/')">
          <i class="el-icon-s-home"></i>
          <span>首页</span>
        </div>
        <div class="menu-item" @click="$router.push('/mobile/task/add')">
          <i class="el-icon-plus"></i>
          <span>新建任务</span>
        </div>
        <div class="menu-item" @click="$router.push('/mobile/checkin/records')">
          <i class="el-icon-document"></i>
          <span>打卡记录</span>
        </div>
        <div class="menu-item" @click="$router.push('/user/profile')">
          <i class="el-icon-user"></i>
          <span>个人中心</span>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
export default {
  name: 'MobileEntry'
}
</script>

<style scoped>
.mobile-entry {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding-bottom: 60px;
}

.entry-header {
  padding: 40px 20px;
  text-align: center;
  color: #fff;
}

.entry-header h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 500;
}

.entry-content {
  padding: 20px;
}

.menu-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.menu-item {
  background: #fff;
  border-radius: 16px;
  padding: 30px 20px;
  text-align: center;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.menu-item:active {
  transform: scale(0.95);
}

.menu-item i {
  font-size: 36px;
  color: #667eea;
  margin-bottom: 10px;
}

.menu-item span {
  display: block;
  font-size: 14px;
  color: #333;
}
</style>
