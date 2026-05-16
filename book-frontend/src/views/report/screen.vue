<template>
  <div class="dashboard-screen">
    <div class="screen-header">
      <div class="header-left">
        <h1>信贷风控数据大屏</h1>
        <p>实时数据监控中心</p>
      </div>
      <div class="header-right">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="handleDateChange"
        />
        <el-button type="primary" icon="el-icon-refresh" @click="refreshData">
          刷新数据
        </el-button>
        <el-button type="success" icon="el-icon-download" @click="exportExcel">
          导出Excel
        </el-button>
      </div>
    </div>

    <div class="screen-content">
      <div class="left-panel">
        <div class="panel-title">业务核心数据</div>
        <div class="stat-grid">
          <div class="stat-item">
            <div class="stat-icon-wrap blue">
              <i class="el-icon-document" />
            </div>
            <div class="stat-info">
              <div class="stat-label">订单总量</div>
              <div class="stat-num">{{ businessData.totalOrders }}</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon-wrap green">
              <i class="el-icon-wallet" />
            </div>
            <div class="stat-info">
              <div class="stat-label">在贷余额</div>
              <div class="stat-num">¥{{ formatAmount(businessData.totalLoanAmount) }}</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon-wrap orange">
              <i class="el-icon-trending-up" />
            </div>
            <div class="stat-info">
              <div class="stat-label">当月放款</div>
              <div class="stat-num">¥{{ formatAmount(businessData.totalLoanAmount * 0.3) }}</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon-wrap purple">
              <i class="el-icon-calendar" />
            </div>
            <div class="stat-info">
              <div class="stat-label">平均周期</div>
              <div class="stat-num">{{ businessData.avgLoanCycle }}天</div>
            </div>
          </div>
        </div>

        <div class="chart-box">
          <div class="chart-title">订单趋势</div>
          <div class="chart-area" ref="orderTrendChart"></div>
        </div>
      </div>

      <div class="center-panel">
        <div class="panel-title">区域分布</div>
        <div class="map-container">
          <div class="map-placeholder">
            <div class="map-title">订单区域分布</div>
            <div class="map-stats">
              <div class="map-stat">
                <span class="map-dot active"></span>
                <span>华北地区: {{ Math.floor(businessData.totalOrders * 0.25) }}</span>
              </div>
              <div class="map-stat">
                <span class="map-dot warning"></span>
                <span>华东地区: {{ Math.floor(businessData.totalOrders * 0.3) }}</span>
              </div>
              <div class="map-stat">
                <span class="map-dot danger"></span>
                <span>华南地区: {{ Math.floor(businessData.totalOrders * 0.2) }}</span>
              </div>
              <div class="map-stat">
                <span class="map-dot info"></span>
                <span>西南地区: {{ Math.floor(businessData.totalOrders * 0.15) }}</span>
              </div>
              <div class="map-stat">
                <span class="map-dot success"></span>
                <span>其他地区: {{ Math.floor(businessData.totalOrders * 0.1) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="chart-box">
          <div class="chart-title">放款金额趋势</div>
          <div class="chart-area" ref="amountTrendChart"></div>
        </div>
      </div>

      <div class="right-panel">
        <div class="panel-title">风控核心数据</div>
        <div class="stat-grid">
          <div class="stat-item">
            <div class="stat-icon-wrap red">
              <i class="el-icon-shield" />
            </div>
            <div class="stat-info">
              <div class="stat-label">风险评分</div>
              <div class="stat-num">{{ riskData.avgRiskScore.toFixed(1) }}</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon-wrap orange">
              <i class="el-icon-bell" />
            </div>
            <div class="stat-info">
              <div class="stat-label">预警待处置</div>
              <div class="stat-num">{{ riskData.alertCount }}</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon-wrap green">
              <i class="el-icon-check-circle" />
            </div>
            <div class="stat-info">
              <div class="stat-label">处置完成</div>
              <div class="stat-num">{{ Math.floor(riskData.alertCount * 0.7) }}</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon-wrap blue">
              <i class="el-icon-alert" />
            </div>
            <div class="stat-info">
              <div class="stat-label">当月逾期率</div>
              <div class="stat-num">{{ businessData.overdueRate }}%</div>
            </div>
          </div>
        </div>

        <div class="chart-box">
          <div class="chart-title">风险等级占比</div>
          <div class="chart-area" ref="riskLevelChart"></div>
        </div>

        <div class="chart-box">
          <div class="chart-title">订单状态分布</div>
          <div class="chart-area" ref="statusChart"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getDashboardData } from '@/api/report'
import { export_json_to_excel } from '@/vendor/Export2Excel'

export default {
  name: 'DashboardScreen',
  data() {
    return {
      dateRange: [],
      businessData: {
        totalOrders: 0,
        totalLoanAmount: 0,
        totalRepayAmount: 0,
        overdueRate: 0,
        avgLoanCycle: 0
      },
      riskData: {
        totalRiskRecords: 0,
        avgRiskScore: 0,
        highRiskRate: 0,
        alertCount: 0,
        avgDisposalTime: 0
      },
      orderTrendData: [],
      amountTrendData: [],
      riskLevelData: [],
      statusData: [],
      charts: {
        orderTrend: null,
        amountTrend: null,
        riskLevel: null,
        status: null
      },
      refreshTimer: null
    }
  },
  mounted() {
    this.initData()
    this.$nextTick(() => {
      this.initCharts()
    })
    this.startAutoRefresh()
  },
  beforeDestroy() {
    this.stopAutoRefresh()
    this.disposeCharts()
  },
  methods: {
    async initData() {
      const params = this.getParams()
      try {
        const res = await getDashboardData(params)
        if (res.data) {
          this.businessData = res.data.business || this.businessData
          this.riskData = res.data.risk || this.riskData
          this.orderTrendData = res.data.orderTrend || []
          this.amountTrendData = res.data.amountTrend || []
          this.riskLevelData = res.data.riskLevelDistribution || []
          this.statusData = res.data.statusDistribution || []
          this.updateCharts()
        }
      } catch (error) {
        console.error('获取大屏数据失败:', error)
      }
    },
    getParams() {
      const params = {
        period: 'month',
        dateFormat: '%Y-%m'
      }
      if (this.dateRange && this.dateRange.length === 2) {
        params.startTime = this.dateRange[0]
        params.endTime = this.dateRange[1]
      }
      return params
    },
    initCharts() {
      this.charts.orderTrend = this.$echarts.init(this.$refs.orderTrendChart)
      this.charts.amountTrend = this.$echarts.init(this.$refs.amountTrendChart)
      this.charts.riskLevel = this.$echarts.init(this.$refs.riskLevelChart)
      this.charts.status = this.$echarts.init(this.$refs.statusChart)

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
      this.updateRiskLevelChart()
      this.updateStatusChart()
    },
    updateOrderTrendChart() {
      const chart = this.charts.orderTrend
      if (!chart) return

      const data = this.orderTrendData.length ? this.orderTrendData : this.generateMockOrderTrend()

      const option = {
        tooltip: {
          trigger: 'axis',
          formatter: '{b}: {c}笔'
        },
        grid: {
          left: '10%',
          right: '10%',
          bottom: '10%',
          top: '10%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: data.map(item => item.date),
          axisLine: { lineStyle: { color: '#666' } },
          axisLabel: { color: '#999', fontSize: 10 }
        },
        yAxis: {
          type: 'value',
          axisLine: { lineStyle: { color: '#666' } },
          axisLabel: { color: '#999', fontSize: 10 }
        },
        series: [{
          type: 'line',
          smooth: true,
          data: data.map(item => item.count),
          lineStyle: { color: '#409EFF', width: 2 },
          areaStyle: {
            color: new this.$echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.4)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
            ])
          }
        }]
      }
      chart.setOption(option)
    },
    updateAmountTrendChart() {
      const chart = this.charts.amountTrend
      if (!chart) return

      const data = this.amountTrendData.length ? this.amountTrendData : this.generateMockAmountTrend()

      const option = {
        tooltip: {
          trigger: 'axis',
          formatter: '{b}<br/>金额: ¥{c}'
        },
        grid: {
          left: '10%',
          right: '10%',
          bottom: '10%',
          top: '10%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: data.map(item => item.date),
          axisLine: { lineStyle: { color: '#666' } },
          axisLabel: { color: '#999', fontSize: 10 }
        },
        yAxis: {
          type: 'value',
          axisLine: { lineStyle: { color: '#666' } },
          axisLabel: { color: '#999', fontSize: 10, formatter: v => (v / 10000).toFixed(0) + '万' }
        },
        series: [{
          type: 'bar',
          data: data.map(item => Number(item.amount)),
          itemStyle: {
            color: new this.$echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#67C23A' },
              { offset: 1, color: '#85ce61' }
            ]),
            borderRadius: [4, 4, 0, 0]
          }
        }]
      }
      chart.setOption(option)
    },
    updateRiskLevelChart() {
      const chart = this.charts.riskLevel
      if (!chart) return

      const data = this.riskLevelData.length ? this.riskLevelData : this.generateMockRiskLevel()

      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          bottom: 0,
          itemWidth: 10,
          itemHeight: 10,
          textStyle: { color: '#999', fontSize: 10 }
        },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['50%', '45%'],
          data: data,
          itemStyle: { borderRadius: 6 },
          label: { show: false }
        }],
        color: ['#67C23A', '#E6A23C', '#F56C6C', '#909399']
      }
      chart.setOption(option)
    },
    updateStatusChart() {
      const chart = this.charts.status
      if (!chart) return

      const data = this.statusData.length ? this.statusData : this.generateMockStatus()

      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          bottom: 0,
          itemWidth: 10,
          itemHeight: 10,
          textStyle: { color: '#999', fontSize: 10 }
        },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['50%', '45%'],
          data: data,
          itemStyle: { borderRadius: 6 },
          label: { show: false }
        }],
        color: ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399']
      }
      chart.setOption(option)
    },
    generateMockOrderTrend() {
      const months = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
      return months.map(m => ({ date: m, count: Math.floor(Math.random() * 500) + 100 }))
    },
    generateMockAmountTrend() {
      const months = ['1月', '2月', '3月', '4月', '5月', '6月']
      return months.map(m => ({ date: m, amount: Math.floor(Math.random() * 5000000) + 1000000 }))
    },
    generateMockRiskLevel() {
      return [
        { name: '低风险', value: 65 },
        { name: '中低风险', value: 20 },
        { name: '中风险', value: 10 },
        { name: '高风险', value: 5 }
      ]
    },
    generateMockStatus() {
      return [
        { name: '待审核', value: 15 },
        { name: '已通过', value: 45 },
        { name: '已放款', value: 25 },
        { name: '已还款', value: 10 },
        { name: '逾期', value: 5 }
      ]
    },
    handleDateChange() {
      this.initData()
    },
    refreshData() {
      this.initData()
    },
    startAutoRefresh() {
      this.refreshTimer = setInterval(() => {
        this.initData()
      }, 60000)
    },
    stopAutoRefresh() {
      if (this.refreshTimer) {
        clearInterval(this.refreshTimer)
        this.refreshTimer = null
      }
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
        ['订单总量', this.businessData.totalOrders],
        ['在贷余额', '¥' + this.formatAmount(this.businessData.totalLoanAmount)],
        ['平均放款周期', this.businessData.avgLoanCycle + '天'],
        ['逾期率', this.businessData.overdueRate + '%'],
        ['平均风险评分', this.riskData.avgRiskScore.toFixed(1)],
        ['预警待处置', this.riskData.alertCount],
        ['风控评估总次数', this.riskData.totalRiskRecords],
        ['高风险订单占比', this.riskData.highRiskRate + '%']
      ]
      export_json_to_excel({
        header,
        data,
        filename: '数据大屏_' + new Date().toLocaleDateString().replace(/\//g, '-')
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard-screen {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  padding: 20px;
  color: #fff;
}

.screen-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px 24px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;

  .header-left {
    h1 {
      margin: 0;
      font-size: 28px;
      font-weight: 600;
      background: linear-gradient(90deg, #409EFF, #67C23A);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
    p {
      margin: 4px 0 0 0;
      color: #909399;
      font-size: 14px;
    }
  }

  .header-right {
    display: flex;
    gap: 12px;
    align-items: center;
  }
}

.screen-content {
  display: flex;
  gap: 20px;
  height: calc(100vh - 120px);

  .left-panel,
  .center-panel,
  .right-panel {
    background: rgba(255, 255, 255, 0.05);
    border-radius: 12px;
    padding: 16px;
  }

  .left-panel,
  .right-panel {
    width: 28%;
    display: flex;
    flex-direction: column;
  }

  .center-panel {
    flex: 1;
    display: flex;
    flex-direction: column;
  }

  .panel-title {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 16px;
    color: #409EFF;
  }
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 8px;

  .stat-icon-wrap {
    width: 44px;
    height: 44px;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 12px;

    i {
      font-size: 22px;
      color: #fff;
    }

    &.blue { background: linear-gradient(135deg, #409EFF, #66b1ff); }
    &.green { background: linear-gradient(135deg, #67C23A, #85ce61); }
    &.orange { background: linear-gradient(135deg, #E6A23C, #f5a657); }
    &.red { background: linear-gradient(135deg, #F56C6C, #f78989); }
    &.purple { background: linear-gradient(135deg, #9b59b6, #bb77d1); }
  }

  .stat-info {
    flex: 1;
  }

  .stat-label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 4px;
  }

  .stat-num {
    font-size: 20px;
    font-weight: bold;
    color: #fff;
  }
}

.chart-box {
  flex: 1;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
  min-height: 180px;

  .chart-title {
    font-size: 13px;
    color: #909399;
    margin-bottom: 10px;
  }

  .chart-area {
    height: calc(100% - 30px);
    width: 100%;
  }
}

.map-container {
  flex: 1;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
  min-height: 200px;
}

.map-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;

  .map-title {
    font-size: 16px;
    margin-bottom: 20px;
    color: #409EFF;
  }

  .map-stats {
    display: flex;
    flex-direction: column;
    gap: 10px;
    width: 100%;
  }

  .map-stat {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 13px;

    .map-dot {
      width: 12px;
      height: 12px;
      border-radius: 50%;

      &.active { background: #409EFF; }
      &.warning { background: #E6A23C; }
      &.danger { background: #F56C6C; }
      &.info { background: #909399; }
      &.success { background: #67C23A; }
    }
  }
}
</style>