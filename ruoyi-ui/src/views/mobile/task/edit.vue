<template>
  <div class="mobile-edit">
    <!-- 头部导航 -->
    <header class="edit-header">
      <el-button icon="el-icon-back" circle size="mini" @click="$router.back()"></el-button>
      <h2>编辑任务</h2>
      <el-button icon="el-icon-check" circle size="mini" type="primary" @click="submitForm"></el-button>
    </header>

    <div class="form-container">
      <div class="form-group">
        <label class="form-label">任务名称</label>
        <input type="text" class="form-input" v-model="form.taskName" placeholder="请输入任务名称" />
      </div>

      <div class="form-group">
        <label class="form-label">任务描述</label>
        <textarea class="form-textarea" v-model="form.taskContent" placeholder="请输入任务描述" rows="4"></textarea>
      </div>

      <div class="form-group">
        <label class="form-label">开始时间</label>
        <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" style="width: 100%"></el-date-picker>
      </div>

      <div class="form-group">
        <label class="form-label">结束时间</label>
        <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" style="width: 100%"></el-date-picker>
      </div>

      <div class="form-group">
        <label class="form-label">任务状态</label>
        <el-select v-model="form.status" size="small" style="width: 100%">
          <el-option label="待开始" value="0"></el-option>
          <el-option label="进行中" value="1"></el-option>
          <el-option label="已完成" value="2"></el-option>
          <el-option label="已取消" value="3"></el-option>
        </el-select>
      </div>

      <div class="form-actions">
        <button class="btn btn-delete" @click="deleteTask">删除任务</button>
      </div>
    </div>
  </div>
</template>

<script>
import { getTask, updateTask, delTask } from '@/api/task/task'

export default {
  name: 'MobileTaskEdit',
  data() {
    return {
      taskId: null,
      form: {
        taskName: '',
        taskContent: '',
        startTime: null,
        endTime: null,
        status: '0'
      }
    }
  },
  created() {
    this.taskId = this.$route.params.taskId
    if (this.taskId) {
      this.loadTask()
    }
  },
  methods: {
    loadTask() {
      getTask(this.taskId).then(res => {
        if (res.code === 200) {
          this.form = {
            taskName: res.data.taskName || '',
            taskContent: res.data.taskContent || '',
            startTime: res.data.startTime || null,
            endTime: res.data.endTime || null,
            status: String(res.data.status || '0')
          }
        }
      }).catch(err => {
        this.$message.error('加载任务失败')
        console.error(err)
      })
    },
    submitForm() {
      if (!this.form.taskName) {
        this.$message.warning('请输入任务名称')
        return
      }
      // 转换状态：前端值转为后端期望的ToDo/Doing/Done
      const statusMap = { '0': 'ToDo', '1': 'Doing', '2': 'Done', '3': 'Done' }
      const data = {
        taskId: this.taskId,
        taskName: this.form.taskName,
        taskContent: this.form.taskContent,
        startTime: this.form.startTime,
        endTime: this.form.endTime,
        status: statusMap[this.form.status] || 'ToDo'
      }
      updateTask(data).then(res => {
        if (res.code === 200) {
          this.$message.success('保存成功')
          this.$router.push('/')
        } else {
          this.$message.error(res.msg || '保存失败')
        }
      }).catch(err => {
        this.$message.error('保存失败')
        console.error(err)
      })
    },
    deleteTask() {
      this.$confirm('确定要删除该任务吗？').then(() => {
        delTask(this.taskId).then(res => {
          if (res.code === 200) {
            this.$message.success('删除成功')
            this.$router.push('/')
          } else {
            this.$message.error(res.msg || '删除失败')
          }
        }).catch(err => {
          this.$message.error('删除失败')
          console.error(err)
        })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.mobile-edit {
  min-height: 100vh;
  background: #f5f5f5;
}

.edit-header {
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

.edit-header h2 {
  margin: 0;
  font-size: 17px;
  font-weight: 500;
}

.edit-header .el-button {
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

.form-input, .form-textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 14px;
  box-sizing: border-box;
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

.btn-delete {
  background: #fff1f0;
  color: #ff4d4f;
  border: 1px solid #ff4d4f;
}

.btn-submit {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}
</style>
