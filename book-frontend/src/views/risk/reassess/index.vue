<template>
  <div class="app-container">
    <el-card>
      <el-form :model="reassessForm" label-width="120px">
        <el-form-item label="订单ID" prop="orderId" :rules="[{ required: true, message: '请输入订单ID' }]">
          <el-input v-model="reassessForm.orderId" placeholder="请输入要重新评估的订单ID"></el-input>
        </el-form-item>
        <el-form-item label="评估场景">
          <el-select v-model="reassessForm.sceneType">
            <el-option label="贷前" value="pre-loan" />
            <el-option label="贷中" value="in-loan" />
            <el-option label="贷后" value="post-loan" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button size="small" type="primary" @click="submitReassess">发起二次评估</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card title="评估历史记录" style="margin-top: 20px;">
      <el-table :data="historyList" border v-loading="loading">
        <el-table-column label="记录ID" prop="recordId" width="100" />
        <el-table-column label="订单ID" prop="orderId" width="100" />
        <el-table-column label="评估时间" prop="createTime" width="180" />
        <el-table-column label="场景类型" prop="sceneType" width="100">
          <template slot-scope="scope">{{ getSceneTypeLabel(scope.row.sceneType) }}</template>
        </el-table-column>
        <el-table-column label="风险评分" prop="riskScore" width="100" />
        <el-table-column label="风险等级" prop="riskLevel" width="100">
          <template slot-scope="scope">
            <el-tag :type="getRiskLevelType(scope.row.riskLevel)">{{ getRiskLevelLabel(scope.row.riskLevel) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审核状态" prop="reviewStatus" width="120">
          <template slot-scope="scope">
            <el-tag :type="getReviewStatusType(scope.row.reviewStatus)">{{ getReviewStatusLabel(scope.row.reviewStatus) }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <pagination v-if="!reassessForm.orderId" :total="total" :page.sync="queryParams.page" :limit.sync="queryParams.limit" @pagination="getAllHistory" />
    </el-card>
  </div>
</template>

<script>
import { reassessRisk, getRiskHistory, getAllRiskHistory } from '@/api/risk'
import Pagination from '@/components/Pagination'

export default {
  name: 'RiskReassess',
  components: { Pagination },
  data() {
    return {
      loading: false,
      reassessForm: {
        orderId: '',
        sceneType: 'in-loan'
      },
      historyList: [],
      total: 0,
      queryParams: {
        page: 1,
        limit: 10
      }
    }
  },
  created() {
    this.getAllHistory()
  },
  methods: {
    submitReassess() {
      if (!this.reassessForm.orderId) {
        this.$message.error('请输入订单ID')
        return
      }
      reassessRisk(this.reassessForm).then(res => {
        this.$message.success('二次评估已发起')
        this.loadHistory(this.reassessForm.orderId)
      })
    },
    loadHistory(orderId) {
      this.loading = true
      getRiskHistory(orderId).then(res => {
        this.historyList = (res.data && res.data.data) || []
        this.loading = false
      })
    },
    getAllHistory() {
      this.loading = true
      getAllRiskHistory(this.queryParams).then(res => {
        this.historyList = (res.data && res.data.data) || []
        this.total = (res.data && res.data.count) || 0
        this.loading = false
      })
    },
    getSceneTypeLabel(type) {
      const map = { 'pre-loan': '贷前', 'in-loan': '贷中', 'post-loan': '贷后', '贷前': '贷前', '贷中': '贷中', '贷后': '贷后' }
      return map[type] || type
    },
    getRiskLevelType(level) {
      const map = { 'high': 'danger', 'medium': 'warning', 'low': 'success', '高': 'danger', '中': 'warning', '低': 'success' }
      return map[level] || 'info'
    },
    getRiskLevelLabel(level) {
      const map = { 'high': '高风险', 'medium': '中风险', 'low': '低风险', '高': '高风险', '中': '中风险', '低': '低风险' }
      return map[level] || level
    },
    getReviewStatusType(status) {
      const map = { 'pending': 'warning', 'approved': 'success', 'rejected': 'danger', '待审': 'warning', '通过': 'success', '驳回': 'danger' }
      return map[status] || 'info'
    },
    getReviewStatusLabel(status) {
      const map = { 'pending': '待审核', 'approved': '已通过', 'rejected': '已驳回', '待审': '待审核', '通过': '已通过', '驳回': '已驳回' }
      return map[status] || status
    }
  },
  watch: {
    'reassessForm.orderId'(newVal) {
      if (newVal) {
        this.loadHistory(newVal)
      } else {
        this.getAllHistory()
      }
    }
  }
}
</script>
