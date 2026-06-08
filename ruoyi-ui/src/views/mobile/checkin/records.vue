<template>
  <div class="checkin-records">
    <!-- 头部导航 -->
    <header class="records-header">
      <el-button icon="el-icon-back" circle size="mini" @click="$router.back()"></el-button>
      <h2>打卡记录</h2>
      <div style="width: 40px;"></div>
    </header>

    <div class="records-container">
      <div v-if="loading" class="loading-state">
        <i class="el-icon-loading"></i>
        <span>加载中...</span>
      </div>

      <div v-else-if="records.length === 0" class="empty-state">
        <i class="el-icon-folder-opened"></i>
        <p>暂无打卡记录</p>
      </div>

      <div v-else class="records-list">
        <div v-for="record in records" :key="record.checkinId" class="record-card">
          <div class="record-header">
            <span class="record-task">{{ record.taskName || '任务打卡' }}</span>
            <span class="record-time">{{ formatTime(record.checkinTime) }}</span>
          </div>
          <div class="record-body">
            <div class="record-type">
              <i :class="getTypeIcon(record.checkinType)"></i>
              <span>{{ getTypeText(record.checkinType) }}</span>
            </div>
            <p v-if="record.remark" class="record-remark">{{ record.remark }}</p>
            <p v-if="record.address" class="record-address">
              <i class="el-icon-location"></i>
              {{ record.address }}
            </p>
          </div>
          <div v-if="record.photoUrl" class="record-photo">
            <img :src="record.photoUrl" @click="previewImage(record.photoUrl)" />
          </div>
        </div>
      </div>
    </div>

    <!-- 图片预览 -->
    <el-dialog :visible.sync="previewVisible" title="打卡照片" width="90%">
      <img :src="previewUrl" style="width: 100%;" />
    </el-dialog>
  </div>
</template>

<script>
import { myCheckin } from '@/api/task/checkin'

export default {
  name: 'CheckinRecords',
  data() {
    return {
      loading: false,
      records: [],
      previewVisible: false,
      previewUrl: ''
    }
  },
  created() {
    this.loadRecords()
  },
  methods: {
    loadRecords() {
      this.loading = true
      myCheckin().then(res => {
        this.loading = false
        if (res.code === 200) {
          this.records = res.data || []
        }
      }).catch(err => {
        this.loading = false
        console.error('加载打卡记录失败', err)
      })
    },
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
    },
    getTypeIcon(type) {
      const icons = { 0: 'el-icon-camera', 1: 'el-icon-location', 2: 'el-icon-check' }
      return icons[type] || 'el-icon-check'
    },
    getTypeText(type) {
      const texts = { 0: '拍照打卡', 1: '位置打卡', 2: '全部打卡' }
      return texts[type] || '打卡'
    },
    previewImage(url) {
      this.previewUrl = url
      this.previewVisible = true
    }
  }
}
</script>

<style scoped>
.checkin-records {
  min-height: 100vh;
  background: #f5f5f5;
}

.records-header {
  position: sticky;
  top: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 12px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 100;
}

.records-header h2 {
  margin: 0;
  font-size: 17px;
  font-weight: 500;
}

.records-header .el-button {
  background: transparent;
  border-color: rgba(255, 255, 255, 0.6);
  color: #fff;
}

.records-container {
  padding: 16px;
}

.loading-state, .empty-state {
  text-align: center;
  padding: 60px 0;
  color: #999;
}

.loading-state i, .empty-state i {
  font-size: 60px;
  color: #ddd;
  display: block;
  margin-bottom: 16px;
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.record-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.record-task {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

.record-time {
  font-size: 12px;
  color: #999;
}

.record-body {
  margin-bottom: 8px;
}

.record-type {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: #e6f7ff;
  color: #1890ff;
  border-radius: 12px;
  font-size: 12px;
  margin-bottom: 8px;
}

.record-remark {
  font-size: 13px;
  color: #666;
  margin: 8px 0;
}

.record-address {
  font-size: 12px;
  color: #999;
  margin: 4px 0;
  display: flex;
  align-items: center;
  gap: 4px;
}

.record-photo {
  margin-top: 12px;
  border-radius: 8px;
  overflow: hidden;
}

.record-photo img {
  width: 100%;
  height: 150px;
  object-fit: cover;
  cursor: pointer;
}
</style>
