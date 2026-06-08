<template>
  <div class="mobile-checkin">
    <!-- 头部导航 -->
    <header class="checkin-header">
      <el-button icon="el-icon-back" circle size="mini" @click="$router.back()"></el-button>
      <h2>任务打卡</h2>
      <div style="width: 40px;"></div>
    </header>

    <div class="checkin-container">
      <div class="task-info-card">
        <h2>{{ taskInfo.taskName || '任务打卡' }}</h2>
        <p>{{ taskInfo.taskContent || '请完成任务打卡' }}</p>
      </div>

      <div class="checkin-form">
        <div class="form-group" v-if="checkinType === '0' || checkinType === '2'">
          <label class="form-label">拍照打卡</label>
          <div class="photo-upload" @click="takePhoto">
            <img v-if="photoUrl" :src="photoUrl" class="photo-preview" />
            <div v-else class="photo-placeholder">
              <i class="el-icon-camera"></i>
              <span>点击拍照</span>
            </div>
          </div>
        </div>

        <div class="form-group" v-if="checkinType === '1' || checkinType === '2'">
          <label class="form-label">位置打卡</label>
          <div class="location-info" @click="getLocation">
            <i class="el-icon-location"></i>
            <span>{{ currentAddress || '点击获取位置' }}</span>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">打卡备注</label>
          <textarea class="form-textarea" v-model="checkinRemark" placeholder="请输入打卡备注（选填）" rows="3"></textarea>
        </div>

        <button class="submit-btn" @click="submitCheckin">
          <i class="el-icon-check"></i>
          确认打卡
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { getTask } from '@/api/task/task'
import { addCheckin } from '@/api/task/checkin'

export default {
  name: 'MobileTaskCheckin',
  data() {
    return {
      taskId: null,
      taskInfo: {},
      checkinType: 0,
      photoUrl: '',
      latitude: '',
      longitude: '',
      address: '',
      checkinRemark: '',
      submitting: false
    }
  },
  created() {
    this.taskId = this.$route.params.taskId
    this.loadTask()
  },
  methods: {
    loadTask() {
      if (!this.taskId) return
      getTask(this.taskId).then(res => {
        if (res.code === 200) {
          this.taskInfo = res.data || {}
          // 根据任务设置打卡类型
          this.checkinType = res.data.checkinType || 2
        }
      }).catch(err => {
        console.error('加载任务失败', err)
      })
    },
    takePhoto() {
      const input = document.createElement('input')
      input.type = 'file'
      input.accept = 'image/*'
      input.capture = 'environment'
      input.onchange = (e) => {
        const file = e.target.files[0]
        if (file) {
          // 直接使用文件对象，后续可以上传到服务器获取URL
          this.photoUrl = URL.createObjectURL(file)
          this.photoFile = file
        }
      }
      input.click()
    },
    getLocation() {
      if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
          (position) => {
            this.latitude = position.coords.latitude.toFixed(6)
            this.longitude = position.coords.longitude.toFixed(6)
            this.address = `位置: ${this.latitude}, ${this.longitude}`
          },
          () => {
            this.$message.error('获取位置失败，请开启位置权限')
          }
        )
      } else {
        this.$message.error('浏览器不支持定位功能')
      }
    },
    submitCheckin() {
      if (this.submitting) return
      this.submitting = true

      // 构造打卡数据
      const data = {
        taskId: parseInt(this.taskId),
        checkinType: this.checkinType,
        photoUrl: this.photoUrl || '',
        latitude: this.latitude || '',
        longitude: this.longitude || '',
        address: this.address || '',
        remark: this.checkinRemark || ''
      }

      // 调用打卡API
      addCheckin(data).then(res => {
        this.submitting = false
        if (res.code === 200) {
          this.$message.success('打卡成功！')
          this.$router.push('/')
        } else {
          this.$message.error(res.msg || '打卡失败')
        }
      }).catch(err => {
        this.submitting = false
        this.$message.error('打卡失败，请重试')
        console.error(err)
      })
    }
  }
}
</script>

<style scoped>
.mobile-checkin {
  min-height: 100vh;
  background: #f5f5f5;
}

.checkin-header {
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

.checkin-header h2 {
  margin: 0;
  font-size: 17px;
  font-weight: 500;
}

.checkin-header .el-button {
  background: transparent;
  border-color: rgba(255, 255, 255, 0.6);
  color: #fff;
}

.checkin-container {
  padding: 16px;
}

.task-info-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 16px;
}

.task-info-card h2 {
  font-size: 18px;
  margin: 0 0 8px 0;
}

.checkin-form {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  font-size: 14px;
  color: #333;
  margin-bottom: 10px;
}

.photo-upload {
  width: 100%;
  height: 200px;
  border: 2px dashed #ddd;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.photo-placeholder {
  text-align: center;
  color: #999;
}

.photo-placeholder i {
  font-size: 48px;
  display: block;
  margin-bottom: 8px;
}

.photo-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.location-info {
  background: #f9f9f9;
  border-radius: 12px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.location-info i {
  font-size: 20px;
  color: #667eea;
}

.form-textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 14px;
  resize: none;
  box-sizing: border-box;
}

.submit-btn {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 24px;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
}
</style>
