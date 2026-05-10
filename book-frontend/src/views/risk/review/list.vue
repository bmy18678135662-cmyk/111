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
        <el-form-item label="审核状态">
          <el-select v-model="queryParams.reviewStatus" placeholder="请选择">
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已驳回" value="rejected" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button size="small" type="primary" @click="getList">搜索</el-button>
          <el-button size="small" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="dataList" border v-loading="loading" @row-click="handleRowClick">
      <el-table-column label="ID" prop="recordId" width="80" />
      <el-table-column label="订单ID" prop="orderId" width="100" />
      <el-table-column label="场景类型" prop="sceneType" width="100">
        <template slot-scope="scope">
          <span>{{ getSceneTypeLabel(scope.row.sceneType) }}</span>
        </template>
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
      <el-table-column label="评估时间" prop="createTime" width="180" :formatter="formatDate" />
      <el-table-column label="操作" width="200">
        <template slot-scope="scope">
          <el-button size="small" type="text" @click="viewDetail(scope.row)">详情</el-button>
          <el-button size="small" :disabled="scope.row.reviewStatus !== 'pending'" type="success" @click="reviewPass(scope.row)">通过</el-button>
          <el-button size="small" :disabled="scope.row.reviewStatus !== 'pending'" type="danger" @click="reviewReject(scope.row)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination :total="total" :page.sync="queryParams.page" :limit.sync="queryParams.limit" @pagination="getList" />

    <el-dialog title="审核处理" :visible.sync="dialogVisible" width="500px">
      <el-form :model="reviewForm">
        <el-form-item label="审核意见" label-width="80px">
          <el-textarea v-model="reviewForm.opinion" rows="4" placeholder="请输入审核意见"></el-textarea>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="confirmReview">{{ dialogTitle }}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listRiskReview, reviewPass, reviewReject } from '@/api/risk'
import Pagination from '@/components/Pagination'

export default {
  name: 'RiskReviewList',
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
        reviewStatus: ''
      },
      dialogVisible: false,
      dialogTitle: '',
      reviewForm: {
        recordId: '',
        opinion: '',
        action: ''
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listRiskReview(this.queryParams).then(res => {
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
        reviewStatus: ''
      }
      this.getList()
    },
    handleRowClick(row) {
      this.viewDetail(row)
    },
    viewDetail(row) {
      this.$router.push({ path: `/risk/review/detail/${row.recordId}` })
    },
    reviewPass(row) {
      this.reviewForm.recordId = row.recordId
      this.reviewForm.opinion = ''
      this.reviewForm.action = 'pass'
      this.dialogTitle = '审核通过'
      this.dialogVisible = true
    },
    reviewReject(row) {
      this.reviewForm.recordId = row.recordId
      this.reviewForm.opinion = ''
      this.reviewForm.action = 'reject'
      this.dialogTitle = '审核驳回'
      this.dialogVisible = true
    },
    confirmReview() {
      const params = {
        recordId: this.reviewForm.recordId,
        reviewerId: this.$store.getters.userId,
        opinion: this.reviewForm.opinion
      }
      if (this.reviewForm.action === 'pass') {
        reviewPass(params).then(res => {
          this.$message.success('审核通过成功')
          this.dialogVisible = false
          this.getList()
        })
      } else {
        reviewReject(params).then(res => {
          this.$message.success('审核驳回成功')
          this.dialogVisible = false
          this.getList()
        })
      }
    },
    formatDate(date) {
      if (!date) return '-'
      const d = new Date(date)
      if (isNaN(d.getTime())) return '-'
      return d.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    getSceneTypeLabel(type) {
      const map = { 'pre-loan': '贷前', 'in-loan': '贷中', 'post-loan': '贷后', '贷前': '贷前', '贷中': '贷中', '贷后': '贷后' }
      return map[type] || type
    },
    getRiskLevelType(level) {
      const map = { 'high': 'danger', 'medium': 'warning', 'low': 'success', 'high': 'danger', 'medium': 'warning', 'low': 'success' }
      return map[level] || 'info'
    },
    getRiskLevelLabel(level) {
      const map = { 'high': '高风险', 'medium': '中风险', 'low': '低风险', 'high': '高风险', 'medium': '中风险', 'low': '低风险' }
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