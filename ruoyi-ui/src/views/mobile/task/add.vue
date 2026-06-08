<template>
  <div class="mobile-add">
    <!-- 头部导航 -->
    <header class="add-header">
      <el-button icon="el-icon-back" circle size="mini" @click="$router.back()"></el-button>
      <h2>新建任务</h2>
      <el-button icon="el-icon-check" circle size="mini" type="primary" @click="submitForm"></el-button>
    </header>

    <div class="form-container">
      <div class="form-group">
        <label class="form-label">任务名称 <span class="required">*</span></label>
        <input type="text" class="form-input" v-model="form.taskName" placeholder="请输入任务名称" />
      </div>

      <div class="form-group">
        <label class="form-label">任务描述</label>
        <textarea class="form-textarea" v-model="form.taskContent" placeholder="请输入任务描述" rows="4"></textarea>
      </div>

      <div class="form-group">
        <label class="form-label">开始时间</label>
        <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" value-format="yyyy-MM-dd HH:mm:ss" size="small" style="width: 100%" />
      </div>

      <div class="form-group">
        <label class="form-label">结束时间</label>
        <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" value-format="yyyy-MM-dd HH:mm:ss" size="small" style="width: 100%" />
      </div>

      <div class="form-group">
        <label class="form-label">打卡类型</label>
        <div class="checkin-type-selector">
          <div class="type-item" :class="{ active: form.checkinType === '0' }" @click="form.checkinType = '0'">
            <i class="el-icon-camera"></i>
            <span>拍照</span>
          </div>
          <div class="type-item" :class="{ active: form.checkinType === '1' }" @click="form.checkinType = '1'">
            <i class="el-icon-location"></i>
            <span>位置</span>
          </div>
          <div class="type-item" :class="{ active: form.checkinType === '2' }" @click="form.checkinType = '2'">
            <i class="el-icon-check"></i>
            <span>全部</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { addTask } from '@/api/task/task'

export default {
  name: 'MobileTaskAdd',
  data() {
    return {
      form: {
        taskName: '',
        taskContent: '',
        startTime: null,
        endTime: '',
        checkinType: '0'
      }
    }
  },
  methods: {
    submitForm() {
      if (!this.form.taskName) {
        this.$message.warning('请输入任务名称')
        return
      }
      const data = {
        taskName: this.form.taskName,
        taskContent: this.form.taskContent || '',
        startTime: this.form.startTime,
        endTime: this.form.endTime,
        status: 'ToDo'
      }
      addTask(data).then(res => {
        if (res.code === 200) {
          this.$message.success('创建成功')
          this.$router.push('/')
        } else {
          this.$message.error(res.msg || '创建失败')
        }
      }).catch(err => {
        this.$message.error('创建失败')
        console.error(err)
      })
    }
  }
}
</script>

<style scoped>
.mobile-add {
  min-height: 100vh;
  background: #f5f5f5;
}

.add-header {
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

.add-header h2 {
  margin: 0;
  font-size: 17px;
  font-weight: 500;
}

.add-header .el-button {
  background: transparent;
  border-color: rgba(255, 255, 255, 0.6);
  color: #fff;
}

.form-container {
  padding: 16px;
}

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
}

.required {
  color: #ff4d4f;
}

.form-input, .form-textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 14px;
  box-sizing: border-box;
}

.checkin-type-selector {
  display: flex;
  gap: 10px;
}

.type-item {
  flex: 1;
  padding: 12px 0;
  text-align: center;
  background: #f5f5f5;
  border-radius: 8px;
  cursor: pointer;
}

.type-item i {
  display: block;
  font-size: 24px;
  margin-bottom: 6px;
  color: #999;
}

.type-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 30px;
}

.btn {
  flex: 1;
  padding: 12px;
  border: none;
  border-radius: 24px;
  font-size: 15px;
}

.btn-cancel {
  background: #f5f5f5;
  color: #666;
}

.btn-submit {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}
</style>
