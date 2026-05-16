<template>
  <div class="report-container">
    <div class="report-header">
      <div class="header-title">
        <h2>风控报表</h2>
        <p>风控评估数据统计分析</p>
      </div>
      <div class="header-actions">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="handleDateChange"
        />
        <el-select v-model="period" placeholder="选择周期" @change="handlePeriodChange">
          <el-option label="按日" value="day" />
          <el-option label="按周" value="week" />
          <el-option label="按月" value="month" />
        </el-select>
        <el-button type="primary" icon="el-icon-download" @click="exportExcel">
          导出Excel
        </el-button>
      </div>
    </div>

    <el-row :gutter="24" class="statistics-row">
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon blue">
            <i class="el-icon-shield" />
          </div>
          <div class="stat-content">
            <div class="stat-label">风控评估总次数</div>
            <div class="stat-value">{{ statistics.totalRiskRecords }}</div>
            <div class="stat-change positive">
              <i class="el-icon-arrow-up" />
              <span>8.7%</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon green">
            <i class="el-icon-score" />
          </div>
          <div class="stat-content">
            <div class="stat-label">平均风险评分</div>
            <div class="stat-value">{{ statistics.avgRiskScore.toFixed(1) }}</div>
            <div class="stat-change negative">
              <i class="el-icon-arrow-down" />
              <span>3.2%</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon orange">
            <i class="el-icon-warning" />
          </div>
          <div class="stat-content">
            <div class="stat-label">高风险订单占比</div>
            <div class="stat-value">{{ statistics.highRiskRate }}%</div>
            <div class="stat-change negative">
              <i class="el-icon-arrow-down" />
              <span>1.5%</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon red">
            <i class="el-icon-bell" />
          </div>
          <div class="stat-content">
            <div class="stat-label">预警触发次数</div>
            <div class="stat-value">{{ statistics.alertCount }}</div>
            <div class="stat-change positive">
              <i class="el-icon-arrow-up" />
              <span>12.3%</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="24" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="card-header">
            <span>风险等级分布</span>
          </div>
          <div class="chart-container" ref="riskLevelPieChart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="card-header">
            <span>风控评分趋势</span>
          </div>
          <div class="chart-container" ref="scoreTrendChart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="24" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="card-header">
            <span>预警触发频次</span>
          </div>
          <div class="chart-container" ref="alertBarChart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="card-header">
            <span>预警处置效率</span>
          </div>
          <div class="chart-container" ref="disposalEfficiencyChart"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import {
  getRiskOverview,
  getRiskLevelDistribution,
  getScoreTrend,
  getAlertStatistics,
  getDisposalEfficiency
} from '@/api/report'
import { export_json_to_excel } from '@/vendor/Export2Excel'

export default {
  name: 'RiskReport',
  data() {
    return {
      dateRange: [],
      period: 'month',
      statistics: {
        totalRiskRecords: 0,
        avgRiskScore: 0,
        highRiskRate: 0,
        alertCount: 0,
        avgDisposalTime: 0
      },
      charts: {
        riskLevelPie: null,
        scoreTrend: null,
        alertBar: null,
        disposalEfficiency: null
      },
      riskLevelData: [],
      scoreTrendData: [],
      alertData: [],
      disposalEfficiencyData: []
    }
  },
  mounted() {
    this.initData()
    this.$nextTick(() => {
      this.initCharts()
    })
  },
  beforeDestroy() {
    this.disposeCharts()
  },
  methods: {
    async initData() {
      const params = this.getParams()
      await Promise.all([
        this.fetchStatistics(params),
        this.fetchRiskLevelDistribution(params),
        this.fetchScoreTrend(params),
        this.fetchAlertStatistics(params),
        this.fetchDisposalEfficiency(params)
      ])
      this.updateCharts()
    },
    getParams() {
      const params = {
        period: this.period,
        dateFormat: this.period === 'day' ? '%Y-%m-%d' : this.period === 'week' ? '%Y-%u' : '%Y-%m'
      }
      if (this.dateRange && this.dateRange.length === 2) {
        params.startTime = this.dateRange[0]
        params.endTime = this.dateRange[1]
      }
      return params
    },
    async fetchStatistics(params) {
      try {
        const res = await getRiskOverview(params)
        if (res.data) {
          this.statistics = res.data
        }
      } catch (error) {
        console.error('获取风控统计数据失败:', error)
      }
    },
    async fetchRiskLevelDistribution(params) {
      try {
        const res = await getRiskLevelDistribution(params)
        this.riskLevelData = res.data || []
      } catch (error) {
        console.error('获取风险等级分布失败:', error)
      }
    },
    async fetchScoreTrend(params) {
      try {
        const res = await getScoreTrend(params)
        this.scoreTrendData = res.data || []
      } catch (error) {
        console.error('获取评分趋势失败:', error)
      }
    },
    async fetchAlertStatistics(params) {
      try {
        const res = await getAlertStatistics(params)
        this.alertData = res.data || []
      } catch (error) {
        console.error('获取预警统计失败:', error)
      }
    },
    async fetchDisposalEfficiency(params) {
      try {
        const res = await getDisposalEfficiency(params)
        this.disposalEfficiencyData = res.data || []
      } catch (error) {
        console.error('获取处置效率失败:', error)
      }
    },
    initCharts() {
      this.charts.riskLevelPie = this.$echarts.init(this.$refs.riskLevelPieChart)
      this.charts.scoreTrend = this.$echarts.init(this.$refs.scoreTrendChart)
      this.charts.alertBar = this.$echarts.init(this.$refs.alertBarChart)
      this.charts.disposalEfficiency = this.$echarts.init(this.$refs.disposalEfficiencyChart)

      window.addEventListener('resize', this.handleResize)
    },
    handleResize() {
      Object.values(this.charts).forEach(chart => {
        if (chart) chart.resize()
      })
    },
    disposeCharts() {
      window.removeEventListener('resize', this.handleResize)
      Object.values(this.charts).forEach(chart => {
        if (chart) chart.dispose()
      })
    },
    updateCharts() {
      this.updateRiskLevelPieChart()
      this.updateScoreTrendChart()
      this.updateAlertBarChart()
      this.updateDisposalEfficiencyChart()
    },
    updateRiskLevelPieChart() {
      const chart = this.charts.riskLevelPie
      if (!chart || !this.riskLevelData.length) return

      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [{
          name: '风险等级',
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['55%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 8,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: false
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 16,
              fontWeight: 'bold'
            }
          },
          labelLine: {
            show: false
          },
          data: this.riskLevelData
        }],
        color: ['#67C23A', '#E6A23C', '#F56C6C', '#909399']
      }
      chart.setOption(option)
    },
    updateScoreTrendChart() {
      const chart = this.charts.scoreTrend
      if (!chart || !this.scoreTrendData.length) return

      const option = {
        tooltip: {
          trigger: 'axis',
          formatter: '{b}<br/>评分: {c}'
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: this.scoreTrendData.map(item => item.date),
          axisLabel: {
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          name: '风险评分',
          min: 0,
          max: 100
        },
        series: [{
          name: '风险评分',
          type: 'line',
          smooth: true,
          data: this.scoreTrendData.map(item => item.score),
          lineStyle: {
            color: '#409EFF',
            width: 3
          },
          areaStyle: {
            color: new this.$echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
            ])
          }
        }]
      }
      chart.setOption(option)
    },
    updateAlertBarChart() {
      const chart = this.charts.alertBar
      if (!chart || !this.alertData.length) return

      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          },
          formatter: '{a} <br/>{b}: {c} 次'
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: this.alertData.map(item => item.name)
        },
        yAxis: {
          type: 'value',
          name: '次数'
        },
        series: [{
          name: '预警数量',
          type: 'bar',
          data: this.alertData.map(item => item.value),
          itemStyle: {
            color: function(params) {
              const colors = ['#F56C6C', '#E6A23C', '#67C23A', '#409EFF']
              return colors[params.dataIndex % colors.length]
            },
            borderRadius: [4, 4, 0, 0]
          }
        }]
      }
      chart.setOption(option)
    },
    updateDisposalEfficiencyChart() {
      const chart = this.charts.disposalEfficiency
      if (!chart || !this.disposalEfficiencyData.length) return

      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross',
            crossStyle: {
              color: '#999'
            }
          }
        },
        legend: {
          data: ['预警总数', '已处置', '平均处置天数']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: [
          {
            type: 'category',
            data: this.disposalEfficiencyData.map(item => item.date),
            axisPointer: {
              type: 'shadow'
            },
            axisLabel: {
              rotate: 45
            }
          }
        ],
        yAxis: [
          {
            type: 'value',
            name: '数量',
            axisLabel: {
              formatter: '{value}'
            }
          },
          {
            type: 'value',
            name: '天数',
            axisLabel: {
              formatter: '{value}天'
            }
          }
        ],
        series: [
          {
            name: '预警总数',
            type: 'bar',
            data: this.disposalEfficiencyData.map(item => item.total),
            itemStyle: {
              color: '#E6A23C'
            }
          },
          {
            name: '已处置',
            type: 'bar',
            data: this.disposalEfficiencyData.map(item => item.handled),
            itemStyle: {
              color: '#67C23A'
            }
          },
          {
            name: '平均处置天数',
            type: 'line',
            yAxisIndex: 1,
            data: this.disposalEfficiencyData.map(item => item.avg_days),
            lineStyle: {
              color: '#F56C6C',
              width: 2
            }
          }
        ]
      }
      chart.setOption(option)
    },
    handleDateChange() {
      this.initData()
    },
    handlePeriodChange() {
      this.initData()
    },
    exportExcel() {
      const header = ['指标', '数值']
      const data = [
        ['风控评估总次数', this.statistics.totalRiskRecords],
        ['平均风险评分', this.statistics.avgRiskScore.toFixed(1)],
        ['高风险订单占比', this.statistics.highRiskRate + '%'],
        ['预警触发次数', this.statistics.alertCount],
        ['平均处置时间', this.statistics.avgDisposalTime + '天']
      ]
      export_json_to_excel({
        header,
        data,
        filename: '风控报表_' + new Date().toLocaleDateString().replace(/\//g, '-')
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.report-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 50px);
}

.report-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;

  .header-title {
    h2 {
      margin: 0;
      font-size: 24px;
      font-weight: 600;
      color: #303133;
    }
    p {
      margin: 8px 0 0 0;
      color: #909399;
      font-size: 14px;
    }
  }

  .header-actions {
    display: flex;
    gap: 12px;
    align-items: center;
  }
}

.statistics-row {
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 8px;
  transition: all 0.3s;

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
  }

  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 16px;

    i {
      font-size: 28px;
      color: #fff;
    }

    &.blue {
      background: linear-gradient(135deg, #409EFF, #66b1ff);
    }
    &.green {
      background: linear-gradient(135deg, #67C23A, #85ce61);
    }
    &.orange {
      background: linear-gradient(135deg, #E6A23C, #f5a657);
    }
    &.red {
      background: linear-gradient(135deg, #F56C6C, #f78989);
    }
  }

  .stat-content {
    flex: 1;
  }

  .stat-label {
    font-size: 14px;
    color: #606266;
    margin-bottom: 8px;
  }

  .stat-value {
    font-size: 28px;
    font-weight: bold;
    color: #303133;
    margin-bottom: 4px;
  }

  .stat-change {
    font-size: 12px;
    display: flex;
    align-items: center;
    gap: 4px;

    &.positive {
      color: #67C23A;
    }
    &.negative {
      color: #F56C6C;
    }
  }
}

.chart-row {
  margin-bottom: 24px;
}

.chart-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
    color: #303133;
  }

  .chart-container {
    height: 300px;
    width: 100%;
  }
}
</style>