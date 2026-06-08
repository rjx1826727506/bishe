<template>
  <div class="app-container">
    <el-row :gutter="10">
      <el-col :span="12">
        <el-card>
          <div slot="header"><span><i class="el-icon-star-on"></i> 常做任务推荐</span></div>
          <div class="mb8">
            <el-button size="mini" type="primary" icon="el-icon-refresh" @click="loadTop" v-hasPermi="['task:recommend:query']">刷新</el-button>
          </div>
          <el-table :data="topList" size="mini">
            <el-table-column label="任务名称" prop="taskName" />
            <el-table-column label="频次" prop="total" width="90" align="center" />
            <el-table-column label="操作" width="110" align="center">
              <template slot-scope="scope">
                <el-button size="mini" type="text" @click="fillTaskName(scope.row.taskName)">用于生成</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <div slot="header"><span><i class="el-icon-refresh"></i> 周期任务生成</span></div>
          <el-form label-width="100px">
            <el-form-item label="任务名称">
              <el-input v-model="form.taskName" placeholder="请输入任务名称" />
            </el-form-item>
            <el-form-item label="周期">
              <el-radio-group v-model="form.cycleType">
                <el-radio label="daily">每日</el-radio>
                <el-radio label="weekly">每周</el-radio>
                <el-radio label="monthly">每月</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="生成数量">
              <el-input-number v-model="form.count" :min="1" :max="50" />
            </el-form-item>
            <el-form-item label="首次开始时间">
              <el-date-picker
                v-model="form.firstStartTime"
                type="datetime"
                value-format="yyyy-MM-dd HH:mm:ss"
                placeholder="可选，默认当前时间"
                style="width: 100%"
                clearable
              />
            </el-form-item>
            <el-form-item>
              <el-button type="success" icon="el-icon-plus" @click="handleGenerate" v-hasPermi="['task:recommend:gen']">生成</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getTaskRecommendTop, generatePeriodicTask } from '@/api/task/recommend'

export default {
  name: 'BizTaskRecommend',
  data() {
    return {
      topList: [],
      form: {
        taskName: '',
        cycleType: 'weekly',
        count: 5,
        firstStartTime: undefined
      }
    }
  },
  created() {
    this.loadTop()
  },
  methods: {
    loadTop() {
      getTaskRecommendTop(10).then(res => {
        this.topList = res.data || []
      })
    },
    fillTaskName(name) {
      this.form.taskName = name
    },
    handleGenerate() {
      this.$modal.confirm('确认生成周期任务吗？').then(() => {
        return generatePeriodicTask(this.form)
      }).then(res => {
        this.$modal.msgSuccess(res.msg || '生成成功')
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.mb8 { margin-bottom: 8px; }
</style>

