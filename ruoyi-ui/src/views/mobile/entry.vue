<template>
  <div class="mobile-app">
    <!-- 顶部导航 -->
    <header class="mobile-header">
      <h1 class="header-title">任务打卡</h1>
    </header>

    <!-- 主内容区域 -->
    <main class="mobile-content">
      <div class="home-content">
        <!-- 欢迎卡片 -->
        <div class="welcome-card">
          <div class="welcome-info">
            <h2>早上好，{{ userName }}</h2>
            <p>{{ greeting }}</p>
          </div>
          <div class="welcome-date">
            <span class="date">{{ currentDate }}</span>
            <span class="weekday">{{ weekday }}</span>
          </div>
        </div>

        <!-- 今日打卡统计 -->
        <div class="stats-card">
          <div class="stats-header">
            <span class="stats-title">今日打卡</span>
            <span class="stats-more" @click="goRecords">查看全部</span>
          </div>
          <div class="stats-grid">
            <div class="stats-item">
              <span class="stats-num">{{ todayStats.completed }}</span>
              <span class="stats-label">已完成</span>
            </div>
            <div class="stats-item">
              <span class="stats-num">{{ todayStats.pending }}</span>
              <span class="stats-label">待打卡</span>
            </div>
            <div class="stats-item">
              <span class="stats-num">{{ todayStats.total }}</span>
              <span class="stats-label">总任务</span>
            </div>
          </div>
        </div>

        <!-- 待打卡任务列表 -->
        <div class="task-section">
          <div class="section-header">
            <span class="section-title">待打卡任务</span>
            <span class="section-more" @click="goTaskList">更多</span>
          </div>
          <div class="task-list">
            <div v-if="pendingTasks.length === 0" class="empty-tip">
              <i class="el-icon-check-circle"></i>
              <span>今日所有任务已打卡！</span>
            </div>
            <div
              v-for="task in pendingTasks"
              :key="task.taskId"
              class="task-item"
              @click="goCheckin(task)"
            >
              <div class="task-info">
                <h3>{{ task.taskName }}</h3>
                <p>截止时间：{{ task.endTime }}</p>
              </div>
              <div class="task-action">
                <span class="checkin-btn">打卡</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 快捷操作 -->
        <div class="quick-actions">
          <div class="action-item" @click="goTaskList">
            <i class="el-icon-tickets"></i>
            <span>全部任务</span>
          </div>
          <div class="action-item" @click="goAddTask">
            <i class="el-icon-plus"></i>
            <span>添加任务</span>
          </div>
          <div class="action-item" @click="goRecords">
            <i class="el-icon-document"></i>
            <span>打卡记录</span>
          </div>
        </div>
      </div>
    </main>

    <!-- 底部导航 -->
    <footer class="mobile-footer">
      <div class="tab-bar">
        <div class="tab-item active">
          <i class="el-icon-home"></i>
          <span>首页</span>
        </div>
        <div class="tab-item" @click="goTaskList">
          <i class="el-icon-tickets"></i>
          <span>任务</span>
        </div>
        <div class="tab-item center-tab" @click="goAddTask">
          <div class="center-btn">
            <i class="el-icon-plus"></i>
          </div>
        </div>
        <div class="tab-item" @click="goRecords">
          <i class="el-icon-document"></i>
          <span>记录</span>
        </div>
        <div class="tab-item" @click="goProfile">
          <i class="el-icon-user"></i>
          <span>我的</span>
        </div>
      </div>
    </footer>
  </div>
</template>

<script>
export default {
  name: 'MobileEntry',
  data() {
    return {
      userName: '用户',
      todayStats: {
        completed: 0,
        pending: 3,
        total: 5
      },
      pendingTasks: []
    }
  },
  computed: {
    greeting() {
      const hour = new Date().getHours()
      if (hour < 6) return '凌晨好，注意休息'
      if (hour < 9) return '早上好，记得吃早餐'
      if (hour < 12) return '上午好，工作顺利'
      if (hour < 14) return '中午好，休息一下'
      if (hour < 18) return '下午好，效率满满'
      if (hour < 22) return '晚上好，辛苦了'
      return '夜深了，早点休息'
    },
    currentDate() {
      const date = new Date()
      const month = (date.getMonth() + 1).toString().padStart(2, '0')
      const day = date.getDate().toString().padStart(2, '0')
      return `${month}-${day}`
    },
    weekday() {
      const weeks = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
      return weeks[new Date().getDay()]
    }
  },
  created() {
    this.getUserInfo()
  },
  methods: {
    getUserInfo() {
      const user = this.$store.getters.name
      if (user) this.userName = user
    },
    goTaskList() {
      this.$router.push('/mobile/task')
    },
    goAddTask() {
      this.$router.push('/mobile/task/add')
    },
    goRecords() {
      this.$router.push('/mobile/checkin/records')
    },
    goProfile() {
      this.$router.push('/user/profile')
    },
    goCheckin(task) {
      this.$router.push(`/mobile/task/checkin/${task.taskId}`)
    }
  }
}
</script>

<style scoped>
.mobile-app {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f5f5f5;
}

.mobile-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 44px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-title {
  font-size: 17px;
  font-weight: 500;
  margin: 0;
}

.mobile-content {
  flex: 1;
  margin-top: 44px;
  margin-bottom: 60px;
  overflow-y: auto;
}

.home-content {
  padding: 12px;
}

.welcome-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 20px;
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.welcome-info h2 {
  font-size: 18px;
  margin: 0 0 4px 0;
}

.welcome-info p {
  font-size: 12px;
  margin: 0;
  opacity: 0.9;
}

.welcome-date .date {
  display: block;
  font-size: 24px;
  font-weight: 500;
}

.stats-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
}

.stats-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.stats-more {
  font-size: 12px;
  color: #667eea;
  cursor: pointer;
}

.stats-grid {
  display: flex;
  justify-content: space-around;
}

.stats-num {
  display: block;
  font-size: 28px;
  font-weight: 600;
  color: #667eea;
}

.stats-label {
  font-size: 12px;
  color: #999;
}

.task-list {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
}

.empty-tip {
  padding: 30px;
  text-align: center;
  color: #52c41a;
}

.task-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
}

.task-info h3 {
  font-size: 14px;
  font-weight: 500;
  margin: 0 0 4px 0;
}

.task-info p {
  font-size: 12px;
  color: #999;
  margin: 0;
}

.checkin-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 6px 16px;
  border-radius: 16px;
  font-size: 12px;
}

.quick-actions {
  display: flex;
  justify-content: space-around;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
}

.action-item i {
  font-size: 24px;
  color: #667eea;
  margin-bottom: 6px;
}

.action-item span {
  font-size: 12px;
  color: #666;
}

.mobile-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: #fff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.1);
  z-index: 1000;
}

.tab-bar {
  display: flex;
  height: 100%;
  align-items: center;
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 10px;
}

.tab-item i {
  font-size: 22px;
  margin-bottom: 2px;
}

.tab-item.active {
  color: #667eea;
}

.center-btn {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
  transform: translateY(-10px);
}
</style>
