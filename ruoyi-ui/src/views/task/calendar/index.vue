<template>
  <div class="app-container">
    <el-row :gutter="10">
      <el-col :span="16">
        <el-card>
          <div slot="header"><span><i class="el-icon-date"></i> 日历视图</span></div>
          <el-calendar v-model="calendarDate">
            <template slot="dateCell" slot-scope="{ date, data }">
              <div class="calendar-cell">
                <div class="calendar-date">{{ data.day.split('-').slice(2).join('-') }}</div>
                <div class="calendar-tasks">
                  <div v-for="t in (tasksByDay[data.day] || []).slice(0,3)" :key="t.taskId" class="calendar-task">
                    <span :class="['dot', t.status]"></span>
                    <span class="name" :title="t.taskName">{{ t.taskName }}</span>
                  </div>
                </div>
              </div>
            </template>
          </el-calendar>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card>
          <div slot="header"><span><i class="el-icon-document"></i> 当日任务</span></div>
          <div class="mb8">
            <el-button size="mini" type="primary" icon="el-icon-refresh" @click="loadTasks">刷新</el-button>
          </div>
          <el-table :data="selectedDayTasks" size="mini" :show-header="false">
            <el-table-column>
              <template slot-scope="scope">
                <el-tag :type="statusTagType(scope.row.status)" size="mini">{{ scope.row.status }}</el-tag>
                <span style="margin-left: 8px">{{ scope.row.taskName }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { listTask } from '@/api/task/task'

export default {
  name: 'BizTaskCalendar',
  data() {
    return {
      calendarDate: new Date(),
      allTasks: [],
      tasksByDay: {}
    }
  },
  created() {
    this.loadTasks()
  },
  watch: {
    calendarDate() {
      // 仅触发右侧列表更新（由 computed 计算）
    }
  },
  computed: {
    selectedDayKey() {
      const d = this.calendarDate
      const yyyy = d.getFullYear()
      const mm = String(d.getMonth() + 1).padStart(2, '0')
      const dd = String(d.getDate()).padStart(2, '0')
      return `${yyyy}-${mm}-${dd}`
    },
    selectedDayTasks() {
      return (this.tasksByDay[this.selectedDayKey] || [])
    }
  },
  methods: {
    loadTasks() {
      listTask({ pageNum: 1, pageSize: 9999 }).then(res => {
        this.allTasks = res.rows || []
        this.buildIndex()
      })
    },
    buildIndex() {
      const map = {}
      this.allTasks.forEach(t => {
        const key = this.pickDayKey(t)
        if (!key) return
        if (!map[key]) map[key] = []
        map[key].push(t)
      })
      Object.keys(map).forEach(k => {
        map[k].sort((a, b) => (a.startTime || '').localeCompare(b.startTime || ''))
      })
      this.tasksByDay = map
    },
    pickDayKey(task) {
      const v = task.startTime || task.createTime
      if (!v) return null
      // v 形如 yyyy-MM-dd HH:mm:ss
      return String(v).slice(0, 10)
    },
    statusTagType(v) {
      if (v === 'Done') return 'success'
      if (v === 'Doing') return 'warning'
      return ''
    }
  }
}
</script>

<style scoped>
.mb8 { margin-bottom: 8px; }
.calendar-cell { padding: 4px; }
.calendar-date { font-size: 12px; color: #606266; }
.calendar-task { display: flex; align-items: center; font-size: 12px; line-height: 18px; }
.calendar-task .name { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.dot { width: 6px; height: 6px; border-radius: 50%; margin-right: 6px; flex: 0 0 6px; }
.dot.ToDo { background: #909399; }
.dot.Doing { background: #E6A23C; }
.dot.Done { background: #67C23A; }
</style>

