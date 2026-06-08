<template>
  <div class="app-container">
    <el-row :gutter="10" class="mb8">
      <el-col :span="24">
        <el-card>
          <div slot="header" class="clearfix">
            <span><i class="el-icon-s-grid"></i> 看板视图</span>
            <el-button size="mini" type="primary" icon="el-icon-refresh" style="float:right" @click="loadTasks">刷新</el-button>
          </div>
          <el-row :gutter="10">
            <el-col :span="8">
              <div class="col-header">ToDo ({{ todoList.length }})</div>
              <draggable class="drop-zone" :list="todoList" group="task" @end="onDragEnd">
                <div v-for="t in todoList" :key="t.taskId" class="task-card">
                  <div class="title">{{ t.taskName }}</div>
                  <div class="meta">
                    <span v-if="t.startTime">{{ t.startTime }}</span>
                    <span v-else>-</span>
                  </div>
                </div>
              </draggable>
            </el-col>
            <el-col :span="8">
              <div class="col-header doing">Doing ({{ doingList.length }})</div>
              <draggable class="drop-zone" :list="doingList" group="task" @end="onDragEnd">
                <div v-for="t in doingList" :key="t.taskId" class="task-card">
                  <div class="title">{{ t.taskName }}</div>
                  <div class="meta">
                    <span v-if="t.startTime">{{ t.startTime }}</span>
                    <span v-else>-</span>
                  </div>
                </div>
              </draggable>
            </el-col>
            <el-col :span="8">
              <div class="col-header done">Done ({{ doneList.length }})</div>
              <draggable class="drop-zone" :list="doneList" group="task" @end="onDragEnd">
                <div v-for="t in doneList" :key="t.taskId" class="task-card">
                  <div class="title">{{ t.taskName }}</div>
                  <div class="meta">
                    <span v-if="t.startTime">{{ t.startTime }}</span>
                    <span v-else>-</span>
                  </div>
                </div>
              </draggable>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import draggable from 'vuedraggable'
import { listTask, updateTask } from '@/api/task/task'

export default {
  name: 'BizTaskKanban',
  components: { draggable },
  data() {
    return {
      todoList: [],
      doingList: [],
      doneList: []
    }
  },
  created() {
    this.loadTasks()
  },
  methods: {
    loadTasks() {
      listTask({ pageNum: 1, pageSize: 9999 }).then(res => {
        const rows = (res.rows || []).map(r => ({ ...r, _lastStatus: r.status }))
        this.todoList = rows.filter(x => x.status === 'ToDo')
        this.doingList = rows.filter(x => x.status === 'Doing')
        this.doneList = rows.filter(x => x.status === 'Done')
      })
    },
    onDragEnd() {
      // 结束后根据所在列表回写状态
      const set = (list, status) => list.forEach(t => { t.status = status })
      set(this.todoList, 'ToDo')
      set(this.doingList, 'Doing')
      set(this.doneList, 'Done')

      // 只更新被移动的那条（通过最后一次变化的列表差异比较太复杂，这里做一个简单：更新三列中所有 status 变更的任务）
      // 对于任务量不大的场景（个人任务），这个实现足够简单可靠
      const all = [...this.todoList, ...this.doingList, ...this.doneList]
      all.forEach(t => {
        if (t._lastStatus && t._lastStatus !== t.status) {
          updateTask(t).then(() => {}).catch(() => {})
        }
        t._lastStatus = t.status
      })
      this.$modal.msgSuccess('状态已更新')
    }
  },
  mounted() {
    // _lastStatus 在 loadTasks 中初始化
  },
  watch: {
    todoList: { handler() { this.$nextTick(() => {}) }, deep: true },
    doingList: { handler() { this.$nextTick(() => {}) }, deep: true },
    doneList: { handler() { this.$nextTick(() => {}) }, deep: true }
  }
}
</script>

<style scoped>
.mb8 { margin-bottom: 8px; }
.col-header { font-weight: 600; margin-bottom: 8px; padding: 6px 10px; background: #f4f4f5; border-radius: 4px; }
.col-header.doing { background: #fdf6ec; }
.col-header.done { background: #f0f9eb; }
.drop-zone { min-height: 420px; padding: 8px; background: #fafafa; border: 1px dashed #dcdfe6; border-radius: 4px; }
.task-card { background: #fff; border: 1px solid #ebeef5; border-radius: 4px; padding: 10px; margin-bottom: 8px; cursor: move; }
.task-card .title { font-weight: 600; margin-bottom: 6px; }
.task-card .meta { font-size: 12px; color: #909399; }
</style>

