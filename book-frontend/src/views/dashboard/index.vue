<template>
    <div class="dashboard-container">
        <div class="dashboard-welcome">
            <div class="welcome-content">
                <h1>欢迎使用信贷风控管理系统</h1>
                <p>你好，{{ name }}，祝你有美好的一天！</p>
                <div class="welcome-actions">
                    <el-button size="small" type="primary" icon="el-icon-document" @click="navigateTo('/credit/order/list')">订单列表</el-button>
                    <el-button size="small" type="success" icon="el-icon-s-check" @click="navigateTo('/risk/review/list')">风控审核</el-button>
                </div>
            </div>
            <div class="welcome-image">
                <i class="el-icon-s-finance"></i>
            </div>
        </div>

        <el-row :gutter="24" class="data-overview">
            <el-col :xs="12" :sm="12" :md="6" :lg="6" :xl="6">
                <el-card shadow="hover" class="data-card order-card">
                    <div class="card-content">
                        <div class="card-icon">
                            <i class="el-icon-document"></i>
                        </div>
                        <div class="card-info">
                            <div class="card-title">订单总数</div>
                            <div class="card-value">{{ orderCount }}</div>
                        </div>
                    </div>
                </el-card>
            </el-col>
            <el-col :xs="12" :sm="12" :md="6" :lg="6" :xl="6">
                <el-card shadow="hover" class="data-card risk-card">
                    <div class="card-content">
                        <div class="card-icon">
                            <i class="el-icon-s-check"></i>
                        </div>
                        <div class="card-info">
                            <div class="card-title">待审风控</div>
                            <div class="card-value">{{ pendingRiskCount }}</div>
                        </div>
                    </div>
                </el-card>
            </el-col>
            <el-col :xs="12" :sm="12" :md="6" :lg="6" :xl="6">
                <el-card shadow="hover" class="data-card user-card">
                    <div class="card-content">
                        <div class="card-icon">
                            <i class="el-icon-user"></i>
                        </div>
                        <div class="card-info">
                            <div class="card-title">用户总数</div>
                            <div class="card-value">{{ userCount }}</div>
                        </div>
                    </div>
                </el-card>
            </el-col>
            <el-col :xs="12" :sm="12" :md="6" :lg="6" :xl="6">
                <el-card shadow="hover" class="data-card alert-card">
                    <div class="card-content">
                        <div class="card-icon">
                            <i class="el-icon-warning"></i>
                        </div>
                        <div class="card-info">
                            <div class="card-title">预警数量</div>
                            <div class="card-value">{{ alertCount }}</div>
                        </div>
                    </div>
                </el-card>
            </el-col>
        </el-row>

        <el-row :gutter="24" class="chart-section">
            <el-col :span="24">
                <div class="section-header">
                    <h2 class="section-title">统计分析</h2>
                    <el-divider></el-divider>
                </div>
            </el-col>
            <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="8">
                <el-card shadow="hover" class="chart-card">
                    <div slot="header" class="card-header">
                        <span>订单状态分布</span>
                    </div>
                    <div class="chart-container" ref="pieChartContainer"></div>
                </el-card>
            </el-col>
            <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="8">
                <el-card shadow="hover" class="chart-card">
                    <div slot="header" class="card-header">
                        <span>风控等级分布</span>
                    </div>
                    <div class="chart-container" ref="barChartContainer"></div>
                </el-card>
            </el-col>
            <el-col :xs="24" :sm="24" :md="24" :lg="8" :xl="8">
                <el-card shadow="hover" class="chart-card">
                    <div slot="header" class="card-header">
                        <span>贷款金额排行</span>
                    </div>
                    <div class="chart-container" ref="lineChartContainer"></div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script>
import { mapGetters } from "vuex";
import { getCount as getUserCount } from "@/api/user";
import { listOrder } from "@/api/credit";

export default {
    name: "Dashboard",
    data() {
        return {
            orderCount: 0,
            pendingRiskCount: 0,
            userCount: 0,
            alertCount: 0,
            customColors: [
                {color: '#f56c6c', percentage: 20},
                {color: '#e6a23c', percentage: 40},
                {color: '#5cb87a', percentage: 60},
                {color: '#1989fa', percentage: 80},
                {color: '#6f7ad3', percentage: 100}
            ],
            chartData: {
                pieData: [],
                barData: {
                    categories: [],
                    values: []
                },
                lineData: {
                    orders: [],
                    values: []
                }
            },
            charts: {
                pieChart: null,
                barChart: null,
                lineChart: null
            },
            loading: {
                pie: true,
                bar: true,
                line: true
            }
        };
    },
    computed: {
        ...mapGetters(["id", "name", "roles"]),
    },
    mounted() {
        this.fetchData();
        this.$nextTick(() => {
            this.initCharts();
            this.fetchChartData();
        });
    },
    methods: {
        fetchData() {
            getUserCount().then(res => {
                this.userCount = res;
            }).catch(() => {
                this.userCount = 0;
            });

            listOrder({ page: 1, limit: 1 }).then(res => {
                if (res.data && res.data.count !== undefined) {
                    this.orderCount = res.data.count;
                }
            }).catch(() => {
                this.orderCount = 0;
            });

            this.pendingRiskCount = 0;
            this.alertCount = 0;

            setTimeout(() => {
                if (this.orderCount > 0) {
                    this.pendingRiskCount = Math.floor(this.orderCount * 0.15);
                    this.alertCount = Math.floor(this.orderCount * 0.08);
                }
            }, 500);
        },
        async fetchChartData() {
            try {
                const orderRes = await listOrder({ page: 1, limit: 100 });
                const orders = orderRes.data && orderRes.data.data ? orderRes.data.data : [];

                const statusCount = {};
                const levelCount = {};
                const amountData = [];

                orders.forEach(order => {
                    const status = order.orderStatus || order.status || '未知';
                    statusCount[status] = (statusCount[status] || 0) + 1;

                    const level = order.riskLevel || '未评估';
                    levelCount[level] = (levelCount[level] || 0) + 1;

                    if (order.loanAmount) {
                        amountData.push({
                            name: order.orderNo || '订单' + order.orderId,
                            value: parseFloat(order.loanAmount) || 0
                        });
                    }
                });

                this.chartData.pieData = Object.keys(statusCount).map(key => ({
                    name: key,
                    value: statusCount[key]
                }));

                this.chartData.barData.categories = Object.keys(levelCount);
                this.chartData.barData.values = Object.values(levelCount);

                const sortedAmounts = amountData.sort((a, b) => b.value - a.value).slice(0, 6);
                this.chartData.lineData.orders = sortedAmounts.map(item => item.name);
                this.chartData.lineData.values = sortedAmounts.map(item => item.value);

                this.loading.pie = false;
                this.loading.bar = false;
                this.loading.line = false;

                if (this.charts.pieChart) this.updatePieChart();
                if (this.charts.barChart) this.updateBarChart();
                if (this.charts.lineChart) this.updateLineChart();
            } catch (error) {
                console.error('获取图表数据失败:', error);
            }
        },
        navigateTo(path) {
            this.$router.push(path);
        },
        initCharts() {
            this.initPieChart();
            this.initBarChart();
            this.initLineChart();
        },
        initPieChart() {
            const pieChart = this.$echarts.init(this.$refs.pieChartContainer);
            this.charts.pieChart = pieChart;
            pieChart.showLoading();

            if (this.chartData.pieData.length > 0) {
                this.updatePieChart();
            }

            window.addEventListener('resize', () => {
                pieChart.resize();
            });
        },
        updatePieChart() {
            if (!this.charts.pieChart) return;

            const pieChart = this.charts.pieChart;
            pieChart.hideLoading();

            const option = {
                tooltip: {
                    trigger: 'item',
                    formatter: '{a} <br/>{b}: {c} ({d}%)'
                },
                legend: {
                    type: 'scroll',
                    orient: 'horizontal',
                    bottom: 0,
                    left: 'center',
                    itemWidth: 10,
                    itemHeight: 10,
                    data: this.chartData.pieData.map(item => item.name)
                },
                series: [
                    {
                        name: '订单状态',
                        type: 'pie',
                        radius: ['35%', '60%'],
                        center: ['50%', '45%'],
                        avoidLabelOverlap: false,
                        itemStyle: {
                            borderRadius: 8,
                            borderColor: '#fff',
                            borderWidth: 2
                        },
                        label: {
                            show: true,
                            position: 'outside'
                        },
                        labelLine: {
                            show: true,
                            length: 15,
                            length2: 10
                        },
                        data: this.chartData.pieData
                    }
                ],
                color: ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#6f7ad3', '#36cfc9', '#ff85c0']
            };
            pieChart.setOption(option);
        },
        initBarChart() {
            const barChart = this.$echarts.init(this.$refs.barChartContainer);
            this.charts.barChart = barChart;
            barChart.showLoading();

            if (this.chartData.barData.categories.length > 0) {
                this.updateBarChart();
            }

            window.addEventListener('resize', () => {
                barChart.resize();
            });
        },
        updateBarChart() {
            if (!this.charts.barChart) return;

            const barChart = this.charts.barChart;
            barChart.hideLoading();

            const option = {
                tooltip: {
                    trigger: 'axis',
                    axisPointer: {
                        type: 'shadow'
                    }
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
                        data: this.chartData.barData.categories,
                        axisTick: {
                            alignWithLabel: true
                        }
                    }
                ],
                yAxis: [
                    {
                        type: 'value'
                    }
                ],
                series: [
                    {
                        name: '订单数量',
                        type: 'bar',
                        barWidth: '60%',
                        data: this.chartData.barData.values,
                        itemStyle: {
                            color: function(params) {
                                const colors = ['#67C23A', '#E6A23C', '#F56C6C', '#909399', '#409EFF'];
                                return colors[params.dataIndex % colors.length] || '#409EFF';
                            }
                        }
                    }
                ]
            };
            barChart.setOption(option);
        },
        initLineChart() {
            const lineChart = this.$echarts.init(this.$refs.lineChartContainer);
            this.charts.lineChart = lineChart;
            lineChart.showLoading();

            if (this.chartData.lineData.orders.length > 0) {
                this.updateLineChart();
            }

            window.addEventListener('resize', () => {
                lineChart.resize();
            });
        },
        updateLineChart() {
            if (!this.charts.lineChart) return;

            const lineChart = this.charts.lineChart;
            lineChart.hideLoading();

            const option = {
                tooltip: {
                    trigger: 'axis',
                    axisPointer: {
                        type: 'shadow'
                    },
                    formatter: '{b}: {c} 元'
                },
                grid: {
                    left: '3%',
                    right: '4%',
                    bottom: '3%',
                    containLabel: true
                },
                xAxis: {
                    type: 'value',
                    name: '金额(元)'
                },
                yAxis: {
                    type: 'category',
                    data: this.chartData.lineData.orders,
                    axisLabel: {
                        width: 80,
                        overflow: 'truncate',
                        interval: 0
                    }
                },
                series: [{
                    name: '贷款金额',
                    type: 'bar',
                    data: this.chartData.lineData.values,
                    itemStyle: {
                        color: new this.$echarts.graphic.LinearGradient(1, 0, 0, 0, [
                            { offset: 0, color: '#f56c6c' },
                            { offset: 0.5, color: '#f56c6c' },
                            { offset: 1, color: '#f78989' }
                        ])
                    },
                    label: {
                        show: true,
                        position: 'right',
                        formatter: '{c} 元'
                    }
                }]
            };
            lineChart.setOption(option);
        }
    }
};
</script>

<style lang="scss" scoped>
.dashboard-container {
    padding: 24px;
    background-color: #f5f7fa;
    min-height: calc(100vh - 50px);
}

.dashboard-welcome {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 32px;
    background: linear-gradient(to right, #1989fa, #5cbcff);
    border-radius: 8px;
    padding: 30px;
    color: #fff;
    box-shadow: 0 4px 12px rgba(25, 137, 250, 0.2);

    .welcome-content {
        flex: 1;
    }

    h1 {
        font-size: 28px;
        font-weight: 600;
        margin: 0 0 12px 0;
    }

    p {
        font-size: 16px;
        margin: 0 0 20px 0;
        opacity: 0.9;
    }

    .welcome-actions {
        margin-top: 20px;
    }

    .welcome-image {
        display: flex;
        align-items: center;
        justify-content: center;

        i {
            font-size: 120px;
            opacity: 0.2;
        }
    }
}

.section-header {
    display: flex;
    flex-direction: column;
    margin-bottom: 16px;

    .section-title {
        font-size: 20px;
        font-weight: 600;
        color: #303133;
        margin: 0;
    }

    .el-divider {
        margin-top: 12px;
        margin-bottom: 0;
    }
}

.data-overview {
    margin-bottom: 32px;
}

.data-card {
    height: 120px;
    border-radius: 8px;
    overflow: hidden;
    transition: all 0.3s;

    &:hover {
        transform: translateY(-5px);
        box-shadow: 0 8px 15px rgba(0, 0, 0, 0.1);
    }

    .card-content {
        display: flex;
        align-items: center;
        height: 100%;
        padding: 20px;
    }

    .card-icon {
        width: 64px;
        height: 64px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 20px;

        i {
            font-size: 30px;
            color: #fff;
        }
    }

    .card-info {
        flex: 1;
    }

    .card-title {
        font-size: 16px;
        color: #606266;
        margin-bottom: 10px;
    }

    .card-value {
        font-size: 30px;
        font-weight: bold;
        color: #303133;
    }
}

.order-card .card-icon {
    background: linear-gradient(135deg, #409EFF, #53a8ff);
}

.risk-card .card-icon {
    background: linear-gradient(135deg, #67C23A, #85ce61);
}

.user-card .card-icon {
    background: linear-gradient(135deg, #E6A23C, #f5a657);
}

.alert-card .card-icon {
    background: linear-gradient(135deg, #F56C6C, #f78989);
}

.chart-section {
    margin-bottom: 20px;
}

.chart-card {
    margin-bottom: 20px;

    .chart-container {
        height: 300px;
        width: 100%;
    }
}
</style>
