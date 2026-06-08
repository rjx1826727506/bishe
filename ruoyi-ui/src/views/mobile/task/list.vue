<template>
  <div class="mobile-list">
    <div class="search-bar">
      <div class="search-input">
        <i class="el-icon-search"></i>
        <input type="text" v-model="queryParams.taskName" placeholder="搜索任务名称" @keyup.enter="handleQuery" />
      </div>
    </div>

    <div class="task-container">
      <div v-if="taskList.length === 0" class="empty-state">
        <i class="el-icon-document"></i>
        <p>暂无任务</p>
        <button class="add-btn" @click="$router.push('/mobile/task/add')">创建任务</button>
      </div>

      <div v-for="task in taskList" :key="task.taskId" class="task-card" @click="goDetail(task)">
        <div class="task-header">
          <span class="task-name">{{ task.taskName }}</span>
          <span class="task-status" :class="'status-' + task.status">
            {{ getStatusText(task.status) }}
          </span>
        </div>
        <div class="task-body">
          <p class="task-desc">{{ task.taskDesc || '暂无描述' }}</p>
          <div class="task-meta">
            <span><i class="el-icon-time"></i>{{ task.endTime }}</span>
          </div>
        </div>
        <div class="task-footer">
          <span class="checkin-count">打卡: {{ task.checkinCount || 0 }}</span>
          <span class="action-btn checkin" @click.stop="goCheckin(task)">打卡</span>
        </div>
      </div>
    </div>

    <div class="fab" @click="$router.push('/mobile/task/add')">
      <i class="el-icon-plus"></i>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MobileTaskList',
  data() {
    return {
      taskList: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        taskName: ''
      }
    }
  },
  created() {
    // 模拟数据
    this.taskList = []
  },
  methods: {
    handleQuery() {},
    getStatusText(status) {
      const map = { '0': '待开始', '1': '进行中', '2': '已完成', '3': '已取消' }
      return map[status] || '未知'
    },
    goDetail(task) {
      this.$router.push(`/mobile/task/edit/${task.taskId}`)
    },
    goCheckin(task) {
      this.$router.push(`/mobile/task/checkin/${task.taskId}`)
    }
  }
}
</script>

<style scoped>
.mobile-list {
  padding: 12px;
  padding-bottom: 80px;
}

.search-bar {
  display: flex;
  padding: 12px;
  background: #fff;
}

.search-input {
  flex: 1;
  display: flex;
  align-items: center;
  background: #f5f5f5;
  border-radius: 20px;
  padding: 8px 12px;
}

.search-input input {
  flex: 1;
  border: none;
  background: none;
  outline: none;
  font-size: 14px;
}

.task-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
}

.task-name {
  font-size: 15px;
  font-weight: 500;
}

.task-status {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
}

.status-0 { background: #fff7e6; color: #faad14; }
.status-1 { background: #e6f7ff; color: #1890ff; }
.status-2 { background: #f6ffed; color: #52c41a; }

.task-desc {
  font-size: 13px;
  color: #666;
  margin: 8px 0;
}

.task-meta {
  font-size: 12px;
  color: #999;
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
}

.checkin-count {
  font-size: 12px;
  color: #999;
}

.action-btn {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}

.action-btn.checkin {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.fab {
  position: fixed;
  right: 20px;
  bottom: 80px;
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
  cursor: pointer;
}
</style>
