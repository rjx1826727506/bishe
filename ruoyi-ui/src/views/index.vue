<template>
  <div class="app-home">
    <!-- 顶部导航 -->
    <header class="home-header">
      <div class="header-left">
        <h1>任务打卡</h1>
      </div>
      <div class="header-right">
        <el-button circle size="mini" icon="el-icon-plus" @click="handleAdd"></el-button>
      </div>
    </header>

    <!-- 主内容 -->
    <main class="home-content">
      <!-- 统计卡片 -->
      <div class="stats-row">
        <div class="stat-card">
          <span class="stat-num">{{ stats.total }}</span>
          <span class="stat-label">总任务</span>
        </div>
        <div class="stat-card">
          <span class="stat-num pending">{{ stats.pending }}</span>
          <span class="stat-label">待打卡</span>
        </div>
        <div class="stat-card">
          <span class="stat-num completed">{{ stats.completed }}</span>
          <span class="stat-label">已完成</span>
        </div>
      </div>

      <!-- 筛选标签 -->
      <div class="filter-tabs">
        <span
          v-for="tab in filterTabs"
          :key="tab.value"
          :class="['filter-tab', { active: currentFilter === tab.value }]"
          @click="changeFilter(tab.value)"
        >
          {{ tab.label }}
        </span>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <i class="el-icon-loading"></i>
        <span>加载中...</span>
      </div>

      <!-- 任务列表 -->
      <div v-else class="task-list">
        <div
          v-for="task in filteredTasks"
          :key="task.taskId"
          class="task-card"
          @click="handleDetail(task)"
        >
          <div class="task-header">
            <span class="task-name">{{ task.taskName }}</span>
            <span class="task-status" :class="'status-' + getStatusValue(task.status)">
              {{ getStatusText(task.status) }}
            </span>
          </div>
          <div class="task-body">
            <p class="task-desc" v-if="task.taskDesc">{{ task.taskDesc }}</p>
            <p class="task-desc empty" v-else>暂无描述</p>
          </div>
          <div class="task-footer">
            <div class="task-meta">
              <span v-if="task.checkinType === 0">
                <i class="el-icon-camera"></i>拍照
              </span>
              <span v-else-if="task.checkinType === 1">
                <i class="el-icon-location"></i>位置
              </span>
              <span v-else>
                <i class="el-icon-check"></i>全部
              </span>
              <span>
                <i class="el-icon-time"></i>{{ formatTime(task.endTime) }}
              </span>
            </div>
            <el-button
              v-if="getStatusValue(task.status) !== '2' && getStatusValue(task.status) !== '3'"
              type="primary"
              size="mini"
              round
              @click.stop="handleCheckin(task)"
            >
              打卡
            </el-button>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="filteredTasks.length === 0" class="empty-state">
          <i class="el-icon-folder-opened"></i>
          <p>暂无{{ currentFilter === 'all' ? '' : (currentFilter === '1' ? '进行中' : '已完成') }}任务</p>
          <el-button v-if="currentFilter === 'all'" type="primary" size="small" @click="handleAdd">创建任务</el-button>
        </div>
      </div>
    </main>

    <!-- 底部导航 -->
    <footer class="home-footer">
      <div class="nav-item active">
        <i class="el-icon-s-home"></i>
        <span>首页</span>
      </div>
      <div class="nav-item" @click="$router.push('/task/task')">
        <i class="el-icon-s-grid"></i>
        <span>管理</span>
      </div>
      <div class="nav-item" @click="$router.push('/user/profile')">
        <i class="el-icon-user"></i>
        <span>我的</span>
      </div>
    </footer>
  </div>
</template>

<script>
import { listTask } from '@/api/task/task'

export default {
  name: 'AppHome',
  data() {
    return {
      taskList: [],
      loading: false,
      stats: {
        total: 0,
        pending: 0,
        completed: 0
      },
      currentFilter: 'all',
      filterTabs: [
        { label: '全部', value: 'all' },
        { label: '进行中', value: '1' },
        { label: '已完成', value: '2' }
      ]
    }
  },
  computed: {
    filteredTasks() {
      if (this.currentFilter === 'all') {
        return this.taskList
      }
      return this.taskList.filter(task => {
        const status = this.getStatusValue(task.status)
        return status === this.currentFilter
      })
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listTask({}).then(res => {
        console.log('API返回数据:', res)
        // 处理API返回的数据
        if (res.rows && Array.isArray(res.rows)) {
          this.taskList = res.rows
        } else if (Array.isArray(res)) {
          this.taskList = res
        } else {
          this.taskList = []
        }
        this.calculateStats()
        this.loading = false
      }).catch(err => {
        console.error('获取任务列表失败:', err)
        this.taskList = []
        this.calculateStats()
        this.loading = false
      })
    },
    calculateStats() {
      this.stats.total = this.taskList.length
      this.stats.pending = this.taskList.filter(t => {
        const status = this.getStatusValue(t.status)
        return status === '0' || status === '1'
      }).length
      this.stats.completed = this.taskList.filter(t => {
        return this.getStatusValue(t.status) === '2'
      }).length
    },
    getStatusValue(status) {
      // 兼容处理：将后端字符串状态转为前端数字值
      // ToDo=0(待开始), Doing=1(进行中), Done=2(已完成)
      if (status === 'ToDo' || status === '0') return '0'
      if (status === 'Doing' || status === '1') return '1'
      if (status === 'Done' || status === '2') return '2'
      if (status === '3') return '3'
      return '0' // 默认为待开始
    },
    getStatusText(status) {
      const s = this.getStatusValue(status)
      const map = { '0': '待开始', '1': '进行中', '2': '已完成', '3': '已取消' }
      return map[s] || '未知'
    },
    changeFilter(value) {
      this.currentFilter = value
    },
    formatTime(time) {
      if (!time) return ''
      return time.split(' ')[0]
    },
    handleAdd() {
      this.$router.push('/mobile/task/add')
    },
    handleDetail(task) {
      this.$router.push(`/mobile/task/edit/${task.taskId}`)
    },
    handleCheckin(task) {
      this.$router.push(`/mobile/task/checkin/${task.taskId}`)
    }
  }
}
</script>

<style scoped>
.app-home {
  min-height: 100vh;
  background: #f5f5f5;
  display: flex;
  flex-direction: column;
  padding-bottom: 60px;
}

/* 顶部导航 */
.home-header {
  position: sticky;
  top: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 16px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 100;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.header-left h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 500;
}

/* 主内容 */
.home-content {
  flex: 1;
  padding: 16px;
}

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

.loading-state i {
  font-size: 30px;
  display: block;
  margin-bottom: 10px;
}

/* 统计卡片 */
.stats-row {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.stat-card {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.stat-num {
  display: block;
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

.stat-num.pending {
  color: #faad14;
}

.stat-num.completed {
  color: #52c41a;
}

.stat-label {
  font-size: 12px;
  color: #999;
}

/* 筛选标签 */
.filter-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.filter-tab {
  padding: 6px 16px;
  background: #fff;
  border-radius: 20px;
  font-size: 13px;
  color: #666;
  cursor: pointer;
  transition: all 0.2s;
}

.filter-tab.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

/* 任务列表 */
.task-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.task-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.task-card:active {
  transform: scale(0.98);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.task-name {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

.task-status {
  font-size: 11px;
  padding: 2px 10px;
  border-radius: 12px;
}

.status-0 {
  background: #fff7e6;
  color: #faad14;
}

.status-1 {
  background: #e6f7ff;
  color: #1890ff;
}

.status-2 {
  background: #f6ffed;
  color: #52c41a;
}

.status-3 {
  background: #f5f5f5;
  color: #999;
}

.task-body {
  margin-bottom: 12px;
}

.task-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.task-desc.empty {
  color: #ccc;
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.task-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #999;
}

.task-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 40px 0;
}

.empty-state i {
  font-size: 60px;
  color: #ddd;
  display: block;
  margin-bottom: 16px;
}

.empty-state p {
  color: #999;
  margin-bottom: 16px;
}

/* 底部导航 */
.home-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  display: flex;
  justify-content: space-around;
  padding: 10px 0;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.06);
  z-index: 100;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #999;
  cursor: pointer;
}

.nav-item i {
  font-size: 22px;
  margin-bottom: 4px;
}

.nav-item span {
  font-size: 11px;
}

.nav-item.active {
  color: #667eea;
}
</style>
