<template>
  <div class="app-container">
    <div class="filter-container">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="订单编号">
          <el-input v-model="queryParams.orderNo" placeholder="请输入订单编号" style="width: 180px" />
        </el-form-item>
        <el-form-item label="借款人姓名">
          <el-input v-model="queryParams.borrowerName" placeholder="请输入借款人姓名" style="width: 180px" />
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="queryParams.riskLevel" placeholder="请选择">
            <el-option label="全部" value="" />
            <el-option label="低风险" value="low" />
            <el-option label="中低风险" value="medium-low" />
            <el-option label="高风险" value="high" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="queryParams.orderStatus" placeholder="请选择">
            <el-option label="全部" value="" />
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已驳回" value="rejected" />
            <el-option label="已放款" value="disbursed" />
          </el-select>
        </el-form-item>
        <el-form-item label="评估时间">
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 300px"
          />
        </el-form-item>
        <el-form-item>
          <el-button size="small" type="primary" @click="getList">搜索</el-button>
          <el-button size="small" @click="resetQuery">重置</el-button>
          <el-button size="small" type="warning" @click="exportExcel">导出Excel</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="dataList" border v-loading="loading">
      <el-table-column label="订单编号" prop="orderNo" width="120" />
      <el-table-column label="借款人姓名" prop="borrowerName" width="120" />
      <el-table-column label="贷款金额(元)" prop="loanAmount" width="120">
        <template slot-scope="scope">{{ formatMoney(scope.row.loanAmount) }}</template>
      </el-table-column>
      <el-table-column label="风险评分" prop="riskScore" width="100" />
      <el-table-column label="风险等级" prop="riskLevel" width="120">
        <template slot-scope="scope">
          <el-tag :type="getRiskLevelType(scope.row.riskLevel)">{{ getRiskLevelLabel(scope.row.riskLevel) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="当前状态" prop="orderStatus" width="120">
        <template slot-scope="scope">
          <el-tag :type="getOrderStatusType(scope.row.orderStatus)">{{ getOrderStatusLabel(scope.row.orderStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="评估时间" prop="createTime" width="180" />
      <el-table-column label="操作" width="180">
        <template slot-scope="scope">
          <el-button size="small" type="text" @click="viewDetail(scope.row)">查看详情</el-button>
          <el-button size="small" type="primary" @click="reassess(scope.row)">重新评估</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination :total="total" :page.sync="queryParams.page" :limit.sync="queryParams.limit" @pagination="getList" />

    <el-dialog title="风控评估详情" :visible.sync="detailDialogVisible" width="800px">
      <el-card v-if="detailInfo">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form label-width="120px">
              <el-form-item label="订单编号">
                {{ detailInfo.orderNo || '-' }}
              </el-form-item>
              <el-form-item label="借款人姓名">
                {{ detailInfo.borrowerName || '-' }}
              </el-form-item>
              <el-form-item label="贷款金额">
                {{ formatMoney(detailInfo.loanAmount) }}
              </el-form-item>
              <el-form-item label="风险评分">
                {{ detailInfo.riskScore || '-' }}
              </el-form-item>
              <el-form-item label="风险等级">
                <el-tag :type="getRiskLevelType(detailInfo.riskLevel)">{{ getRiskLevelLabel(detailInfo.riskLevel) }}</el-tag>
              </el-form-item>
            </el-form>
          </el-col>
          <el-col :span="12">
            <el-form label-width="120px">
              <el-form-item label="评估时间">
                {{ detailInfo.createTime || '-' }}
              </el-form-item>
              <el-form-item label="审核状态">
                <el-tag :type="getOrderStatusType(detailInfo.orderStatus)">{{ getOrderStatusLabel(detailInfo.orderStatus) }}</el-tag>
              </el-form-item>
              <el-form-item label="评分依据">
                <div style="max-height: 150px; overflow-y: auto;">{{ detailInfo.riskDetail || '-' }}</div>
              </el-form-item>
            </el-form>
          </el-col>
        </el-row>
      </el-card>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" @click="detailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listRiskLedger, getRiskHistory, reassessRisk } from '@/api/risk'
import { getOrderDetail } from '@/api/credit'
import Pagination from '@/components/Pagination'

export default {
  name: 'RiskLedgerList',
  components: { Pagination },
  data() {
    return {
      loading: false,
      dataList: [],
      total: 0,
      queryParams: {
        page: 1,
        limit: 10,
        riskLevel: '',
        orderStatus: '',
        orderNo: '',
        borrowerName: '',
        dateRange: ''
      },
      detailDialogVisible: false,
      detailInfo: {}
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      const params = {
        ...this.queryParams,
        startTime: this.queryParams.dateRange ? this.queryParams.dateRange[0] : '',
        endTime: this.queryParams.dateRange ? this.queryParams.dateRange[1] : ''
      }
      delete params.dateRange
      
      listRiskLedger(params).then(res => {
        const records = (res.data && res.data.data) || []
        this.total = (res.data && res.data.count) || 0
        
        const promises = records.map(record => this.fetchOrderInfo(record))
        Promise.all(promises).then(() => {
          this.dataList = records
          this.loading = false
        })
      })
    },
    
    fetchOrderInfo(record) {
      return new Promise(resolve => {
        if (record.orderId) {
          getOrderDetail(record.orderId).then(res => {
            const order = res.data
            if (order) {
              record.orderNo = order.orderNo
              record.loanAmount = order.loanAmount
              record.orderStatus = order.orderStatus
              if (order.borrowerId) {
                record.borrowerName = order.borrowerName || '未知'
              }
            }
            resolve()
          }).catch(() => resolve())
        } else {
          resolve()
        }
      })
    },
    
    resetQuery() {
      this.queryParams = {
        page: 1,
        limit: 10,
        riskLevel: '',
        orderStatus: '',
        orderNo: '',
        borrowerName: '',
        dateRange: ''
      }
      this.getList()
    },
    
    exportExcel() {
      this.$message.info('导出功能开发中')
    },
    
    viewDetail(row) {
      this.detailInfo = { ...row }
      getRiskHistory(row.orderId).then(res => {
        const history = res.data || []
        if (history.length > 0) {
          this.detailInfo.riskDetail = history[0].riskDetail
        }
      })
      this.detailDialogVisible = true
    },
    
    reassess(row) {
      this.$confirm('确定要对该订单进行重新评估吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        reassessRisk({ orderId: row.orderId, sceneType: '贷中' }).then(res => {
          this.$message.success('重新评估已发起')
          this.getList()
        })
      }).catch(() => {
        this.$message.info('已取消操作')
      })
    },
    
    formatMoney(amount) {
      if (!amount) return '-'
      return Number(amount).toLocaleString('zh-CN', { minimumFractionDigits: 2 })
    },
    
    getRiskLevelType(level) {
      const map = { 'high': 'danger', 'medium-low': 'warning', 'low': 'success' }
      return map[level] || 'info'
    },
    
    getRiskLevelLabel(level) {
      const map = { 'high': '高风险', 'medium-low': '中低风险', 'low': '低风险' }
      return map[level] || level
    },
    
    getOrderStatusType(status) {
      const map = { 
        'pending': 'warning', 
        'approved': 'success', 
        'rejected': 'danger',
        'disbursed': 'primary'
      }
      return map[status] || 'info'
    },
    
    getOrderStatusLabel(status) {
      const map = { 
        'pending': '待审核', 
        'approved': '已通过', 
        'rejected': '已驳回',
        'disbursed': '已放款'
      }
      return map[status] || status
    }
  }
}
</script>

<style scoped>
.dialog-footer {
  text-align: center;
}
</style>