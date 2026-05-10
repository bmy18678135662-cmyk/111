<template>
  <div class="app-container">
    <div class="filter-container">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="风险等级">
          <el-select v-model="queryParams.riskLevel" placeholder="请选择">
            <el-option label="高风险" value="high" />
            <el-option label="中风险" value="medium" />
            <el-option label="低风险" value="low" />
          </el-select>
        </el-form-item>
        <el-form-item label="场景类型">
          <el-select v-model="queryParams.sceneType" placeholder="请选择">
            <el-option label="贷前" value="pre-loan" />
            <el-option label="贷中" value="in-loan" />
            <el-option label="贷后" value="post-loan" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button size="small" type="primary" @click="getList">搜索</el-button>
          <el-button size="small" @click="resetQuery">重置</el-button>
          <el-button size="small" type="warning" @click="exportExcel">导出Excel</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="dataList" border v-loading="loading">
      <el-table-column label="ID" prop="recordId" width="80" />
      <el-table-column label="订单ID" prop="orderId" width="100" />
      <el-table-column label="场景类型" prop="sceneType" width="100">
        <template slot-scope="scope">{{ getSceneTypeLabel(scope.row.sceneType) }}</template>
      </el-table-column>
      <el-table-column label="风险评分" prop="riskScore" width="100" />
      <el-table-column label="风险等级" prop="riskLevel" width="100">
        <template slot-scope="scope">
          <el-tag :type="getRiskLevelType(scope.row.riskLevel)">{{ getRiskLevelLabel(scope.row.riskLevel) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="审核状态" prop="reviewStatus" width="100">
        <template slot-scope="scope">
          <el-tag :type="getReviewStatusType(scope.row.reviewStatus)">{{ getReviewStatusLabel(scope.row.reviewStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="评估时间" prop="createTime" width="180" />
    </el-table>

    <pagination :total="total" :page.sync="queryParams.page" :limit.sync="queryParams.limit" @pagination="getList" />
  </div>
</template>

<script>
import { listRiskLedger } from '@/api/risk'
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
        sceneType: ''
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listRiskLedger(this.queryParams).then(res => {
        this.dataList = (res.data && res.data.data) || []
        this.total = (res.data && res.data.count) || 0
        this.loading = false
      })
    },
    resetQuery() {
      this.queryParams = {
        page: 1,
        limit: 10,
        riskLevel: '',
        sceneType: ''
      }
      this.getList()
    },
    exportExcel() {
      this.$message.info('导出功能开发中')
    },
    getSceneTypeLabel(type) {
      const map = { 'pre-loan': '贷前', 'in-loan': '贷中', 'post-loan': '贷后' }
      return map[type] || type
    },
    getRiskLevelType(level) {
      const map = { 'high': 'danger', 'medium': 'warning', 'low': 'success' }
      return map[level] || 'info'
    },
    getRiskLevelLabel(level) {
      const map = { 'high': '高风险', 'medium': '中风险', 'low': '低风险' }
      return map[level] || level
    },
    getReviewStatusType(status) {
      const map = { 'pending': 'warning', 'approved': 'success', 'rejected': 'danger' }
      return map[status] || 'info'
    },
    getReviewStatusLabel(status) {
      const map = { 'pending': '待审核', 'approved': '已通过', 'rejected': '已驳回' }
      return map[status] || status
    }
  }
}
</script>