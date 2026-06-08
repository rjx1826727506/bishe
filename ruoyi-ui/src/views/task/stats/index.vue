<template>
  <div class="app-container">
    <el-row :gutter="10">
      <el-col :span="24" class="mb8">
        <el-card>
          <div slot="header" class="clearfix">
            <span><i class="el-icon-data-analysis"></i> 任务统计分析</span>
            <div style="float: right">
              <el-select v-model="days" size="mini" style="width: 120px" @change="getSummary">
                <el-option :value="7" label="近7天" />
                <el-option :value="30" label="近30天" />
                <el-option :value="90" label="近90天" />
              </el-select>
              <el-button size="mini" type="primary" icon="el-icon-refresh" style="margin-left: 8px" @click="getSummary">刷新</el-button>
            </div>
          </div>
          <div>
            <el-descriptions :column="4" border>
              <el-descriptions-item label="任务总数">{{ summary.total || 0 }}</el-descriptions-item>
              <el-descriptions-item label="ToDo">{{ countByStatus('ToDo') }}</el-descriptions-item>
              <el-descriptions-item label="Doing">{{ countByStatus('Doing') }}</el-descriptions-item>
              <el-descriptions-item label="Done">{{ countByStatus('Done') }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12" class="card-box">
        <el-card>
          <div slot="header"><span><i class="el-icon-pie-chart"></i> 按状态统计</span></div>
          <div ref="statusChart" style="height: 420px" />
        </el-card>
      </el-col>

      <el-col :span="12" class="card-box">
        <el-card>
          <div slot="header"><span><i class="el-icon-trend-charts"></i> 按时间统计</span></div>
          <div ref="dateChart" style="height: 420px" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { getTaskStatsSummary } from '@/api/task/stats'

export default {
  name: 'BizTaskStats',
  data() {
    return {
      days: 30,
      summary: {
        total: 0,
        byStatus: [],
        byDate: []
      },
      statusChart: null,
      dateChart: null
    }
  },
  mounted() {
    this.getSummary()
    window.addEventListener('resize', this.resizeCharts)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeCharts)
    if (this.statusChart) this.statusChart.dispose()
    if (this.dateChart) this.dateChart.dispose()
  },
  methods: {
    getSummary() {
      this.$modal.loading('正在加载统计数据...')
      getTaskStatsSummary(this.days).then(res => {
        this.summary = res.data || { total: 0, byStatus: [], byDate: [] }
        this.$modal.closeLoading()
        this.renderCharts()
      }).catch(() => {
        this.$modal.closeLoading()
      })
    },
    countByStatus(status) {
      const hit = (this.summary.byStatus || []).find(x => x.status === status)
      return hit ? hit.total : 0
    },
    renderCharts() {
      const statusData = (this.summary.byStatus || []).map(x => ({ name: x.status, value: x.total }))
      const dateData = this.summary.byDate || []
      const xAxis = dateData.map(x => x.statDate)
      const series = dateData.map(x => x.total)

      if (!this.statusChart) {
        this.statusChart = echarts.init(this.$refs.statusChart, 'macarons')
      }
      if (!this.dateChart) {
        this.dateChart = echarts.init(this.$refs.dateChart, 'macarons')
      }

      this.statusChart.setOption({
        tooltip: { trigger: 'item' },
        series: [{
          name: '状态',
          type: 'pie',
          radius: '70%',
          data: statusData,
          label: { formatter: '{b}: {c}' }
        }]
      })

      this.dateChart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: xAxis },
        yAxis: { type: 'value' },
        series: [{
          name: '任务数',
          type: 'line',
          data: series,
          smooth: true
        }]
      })
    },
    resizeCharts() {
      if (this.statusChart) this.statusChart.resize()
      if (this.dateChart) this.dateChart.resize()
    }
  }
}
</script>

