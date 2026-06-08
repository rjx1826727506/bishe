<template>
  <div class="app-container">
    <el-card>
      <div slot="header"><span><i class="el-icon-magic-stick"></i> AI 辅助生成任务</span></div>

      <el-form label-width="100px">
        <el-form-item label="自然语言描述">
          <el-input
            v-model="text"
            type="textarea"
            :rows="4"
            placeholder="例如：接下来一周每天早上8点跑步"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleParse" v-hasPermi="['task:ai:parse']">解析</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="mt16" v-if="parsed">
      <div slot="header"><span><i class="el-icon-document"></i> 解析结果预览（可修改后保存）</span></div>
      <el-form :model="form" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="任务名称">
              <el-input v-model="form.taskName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="任务状态">
              <el-select v-model="form.status" placeholder="请选择">
                <el-option label="待开始" value="ToDo" />
                <el-option label="进行中" value="Doing" />
                <el-option label="已完成" value="Done" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择日期时间" value-format="yyyy-MM-dd HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择日期时间" value-format="yyyy-MM-dd HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="任务内容">
          <el-input v-model="form.taskContent" type="textarea" :rows="2" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="打卡类型">
              <el-select v-model="form.checkinType" placeholder="不打卡" clearable>
                <el-option label="拍照打卡" :value="0" />
                <el-option label="定位打卡" :value="1" />
                <el-option label="拍照+定位" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="周期类型">
              <el-select v-model="form.recurringType" placeholder="非周期">
                <el-option label="非周期" :value="0" />
                <el-option label="每天" :value="1" />
                <el-option label="每周" :value="2" />
                <el-option label="每月" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="周期结束">
              <el-date-picker v-model="form.recurringEndDate" type="date" placeholder="无限期" value-format="yyyy-MM-dd" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item>
          <el-button type="success" icon="el-icon-check" @click="handleSave" v-hasPermi="['task:ai:generate']">确认保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { aiParseTask, aiGenerateTask } from '@/api/task/ai'
import { addTask } from '@/api/task/task'

export default {
  name: 'BizTaskAi',
  data() {
    return {
      text: '',
      parsed: false,
      form: {
        taskName: '',
        taskContent: '',
        status: 'ToDo',
        startTime: null,
        endTime: null,
        checkinType: null,
        recurringType: 0,
        recurringEnabled: 0,
        recurringEndDate: null
      }
    }
  },
  methods: {
    handleParse() {
      if (!this.text.trim()) {
        this.$modal.msgWarning('请输入自然语言描述')
        return
      }
      aiParseTask(this.text).then(res => {
        const data = res.data || {}
        this.form = {
          taskName: data.taskName || '',
          taskContent: data.taskContent || '',
          status: data.status || 'ToDo',
          startTime: data.startTime || null,
          endTime: data.endTime || null,
          checkinType: data.checkinType !== null && data.checkinType !== undefined ? data.checkinType : null,
          recurringType: data.recurringType || 0,
          recurringEnabled: data.recurringEnabled || 0,
          recurringEndDate: data.recurringEndDate || null
        }
        this.parsed = true
        this.$modal.msgSuccess('解析成功，可修改后保存')
      })
    },

    handleSave() {
      if (!this.form.taskName) {
        this.$modal.msgWarning('任务名称不能为空')
        return
      }
      // 周期类型大于0时自动设置recurringEnabled
      const submitData = { ...this.form }
      if (submitData.recurringType && submitData.recurringType > 0) {
        submitData.recurringEnabled = 1
      } else {
        submitData.recurringEnabled = 0
      }
      addTask(submitData).then(() => {
        this.$modal.msgSuccess('任务创建成功')
        this.parsed = false
        this.text = ''
        this.form = {
          taskName: '',
          taskContent: '',
          status: 'ToDo',
          startTime: null,
          endTime: null,
          checkinType: null,
          recurringType: 0,
          recurringEnabled: 0,
          recurringEndDate: null
        }
      })
    }
  }
}
</script>

<style scoped>
.mt16 { margin-top: 16px; }
</style>
