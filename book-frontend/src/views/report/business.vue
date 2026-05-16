<template>
  <div class="report-container">
    <div class="report-header">
      <div class="header-title">
        <h2>业务报表</h2>
        <p>信贷业务核心经营数据统计分析</p>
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
            <i class="el-icon-document" />
          </div>
          <div class="stat-content">
            <div class="stat-label">订单总量</div>
            <div class="stat-value">{{ statistics.totalOrders }}</div>
            <div class="stat-change positive">
              <i class="el-icon-arrow-up" />
              <span>12.5%</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon green">
            <i class="el-icon-wallet" />
          </div>
          <div class="stat-content">
            <div class="stat-label">放款总金额</div>
            <div class="stat-value">¥{{ formatAmount(statistics.totalLoanAmount) }}</div>
            <div class="stat-change positive">
              <i class="el-icon-arrow-up" />
              <span>8.3%</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon orange">
            <i class="el-icon-trending-up" />
          </div>
          <div class="stat-content">
            <div class="stat-label">还款总金额</div>
            <div class="stat-value">¥{{ formatAmount(statistics.totalRepayAmount) }}</div>
            <div class="stat-change positive">
              <i class="el-icon-arrow-up" />
              <span>15.2%</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon red">
            <i class="el-icon-alert" />
          </div>
          <div class="stat-content">
            <div class="stat-label">逾期率</div>
            <div class="stat-value">{{ statistics.overdueRate }}%</div>
            <div class="stat-change negative">
              <i class="el-icon-arrow-down" />
              <span>2.1%</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="24" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="card-header">
            <span>订单量趋势</span>
          </div>
          <div class="chart-container" ref="orderTrendChart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="card-header">
            <span>放款金额变化</span>
          </div>
          <div class="chart-container" ref="amountTrendChart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="24" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="card-header">
            <span>订单状态分布</span>
          </div>
          <div class="chart-container" ref="statusPieChart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="card-header">
            <span>逾期率变化</span>
          </div>
          <div class="chart-container" ref="overdueRateChart"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import {
  getBusinessOverview,
  getOrderTrend,
  getAmountTrend,
  getStatusDistribution,
  getOverdueRateTrend
} from '@/api/report'
import { export_json_to_excel } from '@/vendor/Export2Excel'

export default {
  name: 'BusinessReport',
  data() {
    return {
      dateRange: [],
      period: 'month',
      statistics: {
        totalOrders: 0,
        totalLoanAmount: 0,
        totalRepayAmount: 0,
        overdueRate: 0,
        avgLoanCycle: 0
      },
      charts: {
        orderTrend: null,
        amountTrend: null,
        statusPie: null,
        overdueRate: null
      },
      orderTrendData: [],
      amountTrendData: [],
      statusData: [],
      overdueRateData: []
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
        this.fetchOrderTrend(params),
        this.fetchAmountTrend(params),
        this.fetchStatusDistribution(params),
        this.fetchOverdueRateTrend(params)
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
        const res = await getBusinessOverview(params)
        if (res.data) {
          this.statistics = res.data
        }
      } catch (error) {
        console.error('获取统计数据失败:', error)
      }
    },
    async fetchOrderTrend(params) {
      try {
        const res = await getOrderTrend(params)
        this.orderTrendData = res.data || []
      } catch (error) {
        console.error('获取订单趋势失败:', error)
      }
    },
    async fetchAmountTrend(params) {
      try {
        const res = await getAmountTrend(params)
        this.amountTrendData = res.data || []
      } catch (error) {
        console.error('获取金额趋势失败:', error)
      }
    },
    async fetchStatusDistribution(params) {
      try {
        const res = await getStatusDistribution(params)
        this.statusData = res.data || []
      } catch (error) {
        console.error('获取状态分布失败:', error)
      }
    },
    async fetchOverdueRateTrend(params) {
      try {
        const res = await getOverdueRateTrend(params)
        this.overdueRateData = res.data || []
      } catch (error) {
        console.error('获取逾期率趋势失败:', error)
      }
    },
    initCharts() {
      this.charts.orderTrend = this.$echarts.init(this.$refs.orderTrendChart)
      this.charts.amountTrend = this.$echarts.init(this.$refs.amountTrendChart)
      this.charts.statusPie = this.$echarts.init(this.$refs.statusPieChart)
      this.charts.overdueRate = this.$echarts.init(this.$refs.overdueRateChart)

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
      this.updateOrderTrendChart()
      this.updateAmountTrendChart()
      this.updateStatusPieChart()
      this.updateOverdueRateChart()
    },
    updateOrderTrendChart() {
      const chart = this.charts.orderTrend
      if (!chart || !this.orderTrendData.length) return

      const option = {
        tooltip: {
          trigger: 'axis',
          formatter: '{b}: {c} 笔'
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: this.orderTrendData.map(item => item.date),
          axisLabel: {
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          name: '订单数'
        },
        series: [{
          name: '订单量',
          type: 'bar',
          data: this.orderTrendData.map(item => item.count),
          itemStyle: {
            color: new this.$echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#409EFF' },
              { offset: 1, color: '#53a8ff' }
            ])
          }
        }]
      }
      chart.setOption(option)
    },
    updateAmountTrendChart() {
      const chart = this.charts.amountTrend
      if (!chart || !this.amountTrendData.length) return

      const option = {
        tooltip: {
          trigger: 'axis',
          formatter: '{b}<br/>金额: ¥{c}'
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: this.amountTrendData.map(item => item.date),
          axisLabel: {
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          name: '金额(元)',
          axisLabel: {
            formatter: value => (value / 10000).toFixed(0) + '万'
          }
        },
        series: [{
          name: '放款金额',
          type: 'line',
          smooth: true,
          data: this.amountTrendData.map(item => Number(item.amount)),
          areaStyle: {
            color: new this.$echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(67, 181, 129, 0.3)' },
              { offset: 1, color: 'rgba(67, 181, 129, 0.05)' }
            ])
          },
          lineStyle: {
            color: '#67C23A',
            width: 3
          }
        }]
      }
      chart.setOption(option)
    },
    updateStatusPieChart() {
      const chart = this.charts.statusPie
      if (!chart || !this.statusData.length) return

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
          name: '订单状态',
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
          data: this.statusData
        }],
        color: ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399']
      }
      chart.setOption(option)
    },
    updateOverdueRateChart() {
      const chart = this.charts.overdueRate
      if (!chart || !this.overdueRateData.length) return

      const option = {
        tooltip: {
          trigger: 'axis',
          formatter: '{b}<br/>逾期率: {c}%'
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: this.overdueRateData.map(item => item.date),
          axisLabel: {
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          name: '逾期率(%)',
          max: 20
        },
        series: [{
          name: '逾期率',
          type: 'line',
          smooth: true,
          data: this.overdueRateData.map(item => item.rate),
          lineStyle: {
            color: '#F56C6C',
            width: 3
          },
          areaStyle: {
            color: new this.$echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(245, 108, 108, 0.3)' },
              { offset: 1, color: 'rgba(245, 108, 108, 0.05)' }
            ])
          }
        }]
      }
      chart.setOption(option)
    },
    handleDateChange() {
      this.initData()
    },
    handlePeriodChange() {
      this.initData()
    },
    formatAmount(value) {
      if (!value) return '0.00'
      const num = Number(value)
      if (num >= 100000000) {
        return (num / 100000000).toFixed(2) + '亿'
      } else if (num >= 10000) {
        return (num / 10000).toFixed(2) + '万'
      }
      return num.toFixed(2)
    },
    exportExcel() {
      const header = ['指标', '数值']
      const data = [
        ['订单总量', this.statistics.totalOrders],
        ['放款总金额', '¥' + this.formatAmount(this.statistics.totalLoanAmount)],
        ['还款总金额', '¥' + this.formatAmount(this.statistics.totalRepayAmount)],
        ['逾期率', this.statistics.overdueRate + '%'],
        ['平均放款周期', this.statistics.avgLoanCycle + '天']
      ]
      export_json_to_excel({
        header,
        data,
        filename: '业务报表_' + new Date().toLocaleDateString().replace(/\//g, '-')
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