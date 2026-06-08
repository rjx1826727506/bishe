<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="任务名称" prop="taskName">
        <el-input v-model="queryParams.taskName" placeholder="请输入任务名称" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="任务状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 160px">
          <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="任务分类" prop="categoryId">
        <el-select v-model="queryParams.categoryId" placeholder="请选择分类" clearable style="width: 180px">
          <el-option v-for="c in categoryOptions" :key="c.categoryId" :label="c.categoryName" :value="c.categoryId" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['task:task:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['task:task:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['task:task:remove']">删除</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="taskList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="ID" align="center" prop="taskId" width="90" />
      <el-table-column label="任务名称" align="left" prop="taskName" :show-overflow-tooltip="true" min-width="180" />
      <el-table-column label="状态" align="center" prop="status" width="110">
        <template slot-scope="scope">
          <el-tag :type="statusTagType(scope.row.status)" size="mini">{{ statusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="分类" align="center" prop="categoryId" width="140">
        <template slot-scope="scope">
          <span>{{ categoryName(scope.row.categoryId) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="开始时间" align="center" prop="startTime" width="160">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.startTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="结束时间" align="center" prop="endTime" width="160">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.endTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="提醒" align="center" width="120">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.remindEnabled === 1" type="warning" size="mini">开启</el-tag>
          <span v-else>关闭</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="150">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['task:task:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['task:task:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改任务 -->
    <el-dialog :title="title" :visible.sync="open" width="760px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="任务名称" prop="taskName">
              <el-input v-model="form.taskName" placeholder="请输入任务名称" maxlength="200" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="任务状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态">
                <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="任务分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" clearable>
                <el-option v-for="c in categoryOptions" :key="c.categoryId" :label="c.categoryName" :value="c.categoryId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                value-format="yyyy-MM-dd HH:mm:ss"
                placeholder="选择开始时间"
                style="width: 100%"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="form.endTime"
                type="datetime"
                value-format="yyyy-MM-dd HH:mm:ss"
                placeholder="选择结束时间"
                style="width: 100%"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="启用提醒" prop="remindEnabled">
              <el-switch v-model="form.remindEnabled" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="提前提醒(分钟)" prop="remindAdvanceMinutes">
              <el-input-number v-model="form.remindAdvanceMinutes" :min="0" :max="1440" :disabled="form.remindEnabled !== 1" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="提醒时间" prop="remindTime">
              <el-date-picker
                v-model="form.remindTime"
                type="datetime"
                value-format="yyyy-MM-dd HH:mm:ss"
                placeholder="选择提醒时间（一般与开始时间一致）"
                style="width: 100%"
                clearable
                :disabled="form.remindEnabled !== 1"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="任务内容" prop="taskContent">
              <el-input v-model="form.taskContent" type="textarea" :rows="5" placeholder="请输入任务内容" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listTask, getTask, delTask, addTask, updateTask } from '@/api/task/task'
import { listCategory } from '@/api/task/category'

export default {
  name: 'BizTask',
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      taskList: [],
      categoryOptions: [],
      title: '',
      open: false,
      statusOptions: [
        { label: 'ToDo', value: 'ToDo' },
        { label: 'Doing', value: 'Doing' },
        { label: 'Done', value: 'Done' }
      ],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        taskName: undefined,
        status: undefined,
        categoryId: undefined
      },
      form: {},
      rules: {
        taskName: [{ required: true, message: '任务名称不能为空', trigger: 'blur' }],
        status: [{ required: true, message: '任务状态不能为空', trigger: 'change' }],
        remindTime: [{
          validator: (rule, value, callback) => {
            if (this.form.remindEnabled === 1 && !value) {
              callback(new Error('启用提醒时，提醒时间不能为空'))
            } else {
              callback()
            }
          },
          trigger: 'change'
        }]
      }
    }
  },
  created() {
    this.getCategoryOptions()
    this.getList()
  },
  methods: {
    getCategoryOptions() {
      listCategory({ pageNum: 1, pageSize: 9999 }).then(res => {
        this.categoryOptions = (res.rows || [])
      })
    },
    /** 查询任务列表 */
    getList() {
      this.loading = true
      listTask(this.queryParams).then(response => {
        this.taskList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.taskId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增任务'
    },
    handleUpdate(row) {
      this.reset()
      const taskId = row.taskId || this.ids[0]
      getTask(taskId).then(response => {
        this.form = response.data
        if (this.form.remindEnabled === null || this.form.remindEnabled === undefined) this.form.remindEnabled = 0
        if (this.form.remindAdvanceMinutes === null || this.form.remindAdvanceMinutes === undefined) this.form.remindAdvanceMinutes = 0
        this.open = true
        this.title = '修改任务'
      })
    },
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (!valid) return
        const api = this.form.taskId ? updateTask : addTask
        api(this.form).then(() => {
          this.$modal.msgSuccess(this.form.taskId ? '修改成功' : '新增成功')
          this.open = false
          this.getList()
        })
      })
    },
    handleDelete(row) {
      const taskIds = row.taskId || this.ids
      this.$modal.confirm('是否确认删除任务编号为"' + taskIds + '"的数据项？').then(() => {
        return delTask(taskIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    cancel() {
      this.open = false
      this.reset()
    },
    reset() {
      this.form = {
        taskId: undefined,
        taskName: undefined,
        taskContent: undefined,
        startTime: undefined,
        endTime: undefined,
        status: 'ToDo',
        categoryId: undefined,
        remindEnabled: 0,
        remindTime: undefined,
        remindAdvanceMinutes: 0,
        remindSent: 0
      }
      this.resetForm('form')
    },
    statusLabel(v) {
      const hit = this.statusOptions.find(x => x.value === v)
      return hit ? hit.label : (v || '-')
    },
    statusTagType(v) {
      if (v === 'Done') return 'success'
      if (v === 'Doing') return 'warning'
      return ''
    },
    categoryName(id) {
      if (!id) return '-'
      const hit = this.categoryOptions.find(x => x.categoryId === id)
      return hit ? hit.categoryName : id
    }
  }
}
</script>

