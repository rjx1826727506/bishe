<template>
  <div class="checkin-detail">
    <!-- 头部导航 -->
    <header class="detail-header">
      <el-button icon="el-icon-back" circle size="mini" @click="$router.back()"></el-button>
      <h2>打卡详情</h2>
      <div style="width: 40px;"></div>
    </header>

    <div v-if="loading" class="loading-state">
      <i class="el-icon-loading"></i>
      <span>加载中...</span>
    </div>

    <div v-else class="detail-container">
      <div class="detail-card">
        <div class="detail-task">{{ checkin.taskName }}</div>
        <div class="detail-time">
          <i class="el-icon-time"></i>
          {{ formatDateTime(checkin.checkinTime) }}
        </div>

        <div class="detail-type">
          <i :class="getTypeIcon(checkin.checkinType)"></i>
          <span>{{ getTypeText(checkin.checkinType) }}</span>
        </div>

        <div v-if="checkin.address" class="detail-section">
          <div class="section-title">打卡位置</div>
          <div class="section-content">
            <i class="el-icon-location"></i>
            {{ checkin.address }}
          </div>
        </div>

        <div v-if="checkin.photoUrl" class="detail-section">
          <div class="section-title">打卡照片</div>
          <div class="section-photo">
            <img :src="checkin.photoUrl" @click="previewImage" />
          </div>
        </div>

        <div v-if="checkin.remark" class="detail-section">
          <div class="section-title">打卡备注</div>
          <div class="section-content">{{ checkin.remark }}</div>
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
import { getCheckin } from '@/api/task/checkin'

export default {
  name: 'CheckinDetail',
  data() {
    return {
      loading: false,
      checkin: {},
      previewVisible: false,
      previewUrl: ''
    }
  },
  created() {
    this.loadDetail()
  },
  methods: {
    loadDetail() {
      const checkinId = this.$route.params.checkinId
      if (!checkinId) return
      this.loading = true
      getCheckin(checkinId).then(res => {
        this.loading = false
        if (res.code === 200) {
          this.checkin = res.data || {}
        }
      }).catch(err => {
        this.loading = false
        console.error('加载打卡详情失败', err)
      })
    },
    formatDateTime(time) {
      if (!time) return ''
      const date = new Date(time)
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
    },
    getTypeIcon(type) {
      const icons = { 0: 'el-icon-camera', 1: 'el-icon-location', 2: 'el-icon-check' }
      return icons[type] || 'el-icon-check'
    },
    getTypeText(type) {
      const texts = { 0: '拍照打卡', 1: '位置打卡', 2: '全部打卡' }
      return texts[type] || '打卡'
    },
    previewImage() {
      this.previewUrl = this.checkin.photoUrl
      this.previewVisible = true
    }
  }
}
</script>

<style scoped>
.checkin-detail {
  min-height: 100vh;
  background: #f5f5f5;
}

.detail-header {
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

.detail-header h2 {
  margin: 0;
  font-size: 17px;
  font-weight: 500;
}

.detail-header .el-button {
  background: transparent;
  border-color: rgba(255, 255, 255, 0.6);
  color: #fff;
}

.loading-state {
  text-align: center;
  padding: 60px 0;
  color: #999;
}

.loading-state i {
  font-size: 40px;
  display: block;
  margin-bottom: 16px;
}

.detail-container {
  padding: 16px;
}

.detail-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.detail-task {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
}

.detail-time {
  font-size: 13px;
  color: #999;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.detail-type {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  background: #e6f7ff;
  color: #1890ff;
  border-radius: 16px;
  font-size: 13px;
  margin-bottom: 20px;
}

.detail-section {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.section-title {
  font-size: 13px;
  color: #999;
  margin-bottom: 8px;
}

.section-content {
  font-size: 14px;
  color: #333;
  display: flex;
  align-items: flex-start;
  gap: 6px;
}

.section-photo {
  border-radius: 8px;
  overflow: hidden;
}

.section-photo img {
  width: 100%;
  max-height: 300px;
  object-fit: cover;
  cursor: pointer;
}
</style>
