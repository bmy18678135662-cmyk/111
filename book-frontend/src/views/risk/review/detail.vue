<template>
  <div class="app-container">
    <el-card v-loading="loading">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form label-width="120px">
            <el-form-item label="记录ID">
              {{ recordInfo.recordId }}
            </el-form-item>
            <el-form-item label="订单ID">
              {{ recordInfo.orderId }}
            </el-form-item>
            <el-form-item label="场景类型">
              {{ getSceneTypeLabel(recordInfo.sceneType) }}
            </el-form-item>
            <el-form-item label="风险评分">
              <el-tag :type="getScoreType(recordInfo.riskScore)">{{ recordInfo.riskScore }}分</el-tag>
            </el-form-item>
            <el-form-item label="风险等级">
              <el-tag :type="getRiskLevelType(recordInfo.riskLevel)">{{ getRiskLevelLabel(recordInfo.riskLevel) }}</el-tag>
            </el-form-item>
            <el-form-item label="审核状态">
              <el-tag :type="getReviewStatusType(recordInfo.reviewStatus)">{{ getReviewStatusLabel(recordInfo.reviewStatus) }}</el-tag>
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="12">
          <el-form label-width="120px">
            <el-form-item label="审核人">
              {{ recordInfo.reviewerId || '-' }}
            </el-form-item>
            <el-form-item label="审核意见">
              {{ recordInfo.reviewOpinion || '-' }}
            </el-form-item>
            <el-form-item label="评估时间">
              {{ recordInfo.createTime || '-' }}
            </el-form-item>
            <el-form-item label="更新时间">
              {{ recordInfo.updateTime || '-' }}
            </el-form-item>
          </el-form>
        </el-col>
      </el-row>
      <el-divider />
      <el-form-item label="风险明细">
        <pre class="risk-detail">{{ recordInfo.riskDetail }}</pre>
      </el-form-item>
    </el-card>
    <div class="btn-container">
      <el-button size="small" @click="goBack">返回</el-button>
      <el-button size="small" v-if="recordInfo.reviewStatus === 'pending'" type="success" @click="reviewPass">通过</el-button>
      <el-button size="small" v-if="recordInfo.reviewStatus === 'pending'" type="danger" @click="reviewReject">驳回</el-button>
    </div>
  </div>
</template>

<script>
import { getRiskReviewDetail, reviewPass, reviewReject } from '@/api/risk'

export default {
  name: 'RiskReviewDetail',
  data() {
    return {
      loading: false,
      recordInfo: {}
    }
  },
  created() {
    this.getDetail()
  },
  methods: {
    getDetail() {
      this.loading = true
      getRiskReviewDetail(this.$route.params.id).then(res => {
        this.recordInfo = res.data
        this.loading = false
      })
    },
    goBack() {
      this.$router.push('/risk/review/list')
    },
    reviewPass() {
      const params = {
        recordId: this.recordInfo.recordId,
        reviewerId: this.$store.getters.userId,
        opinion: ''
      }
      reviewPass(params).then(res => {
        this.$message.success('审核通过成功')
        this.goBack()
      })
    },
    reviewReject() {
      const params = {
        recordId: this.recordInfo.recordId,
        reviewerId: this.$store.getters.userId,
        opinion: ''
      }
      reviewReject(params).then(res => {
        this.$message.success('审核驳回成功')
        this.goBack()
      })
    },
    getSceneTypeLabel(type) {
      const map = { 'pre-loan': '贷前', 'in-loan': '贷中', 'post-loan': '贷后' }
      return map[type] || type
    },
    getScoreType(score) {
      if (score >= 70) return 'success'
      if (score >= 50) return 'warning'
      return 'danger'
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

<style scoped>
.risk-detail {
  background: #f5f5f5;
  padding: 15px;
  border-radius: 4px;
  max-height: 300px;
  overflow-y: auto;
}
.btn-container {
  margin-top: 20px;
  text-align: center;
}
</style>