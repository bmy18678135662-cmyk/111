<template>
  <div class="app-container">
    <el-card v-loading="loading">
      <div class="dashboard-section">
        <div class="score-gauge">
          <div class="gauge-container">
            <svg :width="200" :height="200" viewBox="0 0 200 200">
              <defs>
                <linearGradient id="gaugeGradient" x1="0%" y1="0%" x2="100%" y2="0%">
                  <stop offset="0%" stop-color="#52c41a" />
                  <stop offset="50%" stop-color="#faad14" />
                  <stop offset="100%" stop-color="#f5222d" />
                </linearGradient>
              </defs>
              <circle cx="100" cy="100" r="80" fill="none" stroke="#e0e0e0" stroke-width="15" />
              <circle
                cx="100"
                cy="100"
                r="80"
                fill="none"
                stroke="url(#gaugeGradient)"
                stroke-width="15"
                :stroke-dasharray="circumference"
                :stroke-dashoffset="dashOffset"
                stroke-linecap="round"
                transform="rotate(-90 100 100)"
              />
              <text x="100" y="95" text-anchor="middle" class="score-value">{{ recordInfo.riskScore || 0 }}</text>
              <text x="100" y="115" text-anchor="middle" class="score-label">风险评分</text>
            </svg>
          </div>
        </div>
        
        <div class="info-cards">
          <div class="info-card" :class="getRiskLevelClass(recordInfo.riskLevel)">
            <div class="info-label">风险等级</div>
            <div class="info-value">{{ getRiskLevelLabel(recordInfo.riskLevel) }}</div>
          </div>
          <div class="info-card">
            <div class="info-label">评估场景</div>
            <div class="info-value">{{ getSceneTypeLabel(recordInfo.sceneType) }}</div>
          </div>
          <div class="info-card">
            <div class="info-label">审核状态</div>
            <div class="info-value" :class="getReviewStatusClass(recordInfo.reviewStatus)">{{ getReviewStatusLabel(recordInfo.reviewStatus) }}</div>
          </div>
        </div>
      </div>

      <el-divider />

      <el-row :gutter="20" class="detail-section">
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

      <div class="risk-details-section">
        <h3>风险明细</h3>
        <div v-if="riskDetails && riskDetails.length > 0" class="risk-detail-list">
          <div
            v-for="(detail, index) in riskDetails"
            :key="index"
            class="risk-detail-item"
            :class="getRiskLevelClass(detail.level)"
          >
            <div class="risk-category">
              <i class="el-icon-warning"></i>
              {{ detail.category }}
            </div>
            <div class="risk-description">{{ detail.description }}</div>
            <div class="risk-severity">
              <span :class="getSeverityClass(detail.level)">{{ getSeverityLabel(detail.level) }}</span>
            </div>
          </div>
        </div>
        <div v-else class="empty-risk-details">
          <el-empty description="暂无风险明细数据" />
        </div>
      </div>
    </el-card>

    <div class="btn-container">
      <el-button size="small" @click="goBack">返回</el-button>
      <el-button size="small" v-if="recordInfo.reviewStatus === 'pending' || recordInfo.reviewStatus === '待审'" type="success" @click="reviewPass">通过</el-button>
      <el-button size="small" v-if="recordInfo.reviewStatus === 'pending' || recordInfo.reviewStatus === '待审'" type="danger" @click="reviewReject">驳回</el-button>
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
      recordInfo: {},
      riskDetails: []
    }
  },
  computed: {
    circumference() {
      return 2 * Math.PI * 80
    },
    dashOffset() {
      const score = this.recordInfo.riskScore || 0
      return this.circumference - (score / 100) * this.circumference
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
        this.parseRiskDetails()
        this.loading = false
      })
    },
    parseRiskDetails() {
      if (this.recordInfo.riskDetail) {
        try {
          const parsed = typeof this.recordInfo.riskDetail === 'string' 
            ? JSON.parse(this.recordInfo.riskDetail) 
            : this.recordInfo.riskDetail
          this.riskDetails = Array.isArray(parsed) ? parsed : []
        } catch (e) {
          this.riskDetails = []
        }
      } else {
        this.riskDetails = []
      }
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
      const map = { 'pre-loan': '贷前', 'in-loan': '贷中', 'post-loan': '贷后', '贷前': '贷前', '贷中': '贷中', '贷后': '贷后' }
      return map[type] || type
    },
    getScoreType(score) {
      if (score >= 70) return 'success'
      if (score >= 50) return 'warning'
      return 'danger'
    },
    getRiskLevelType(level) {
      const map = { 'high': 'danger', 'medium': 'warning', 'low': 'success', '高风险': 'danger', '中风险': 'warning', '低风险': 'success' }
      return map[level] || 'info'
    },
    getRiskLevelLabel(level) {
      const map = { 'high': '高风险', 'medium': '中风险', 'low': '低风险', '未知': '未知' }
      return map[level] || level
    },
    getRiskLevelClass(level) {
      const map = { 'high': 'high-risk', 'medium': 'medium-risk', 'low': 'low-risk', '高风险': 'high-risk', '中风险': 'medium-risk', '低风险': 'low-risk' }
      return map[level] || 'default-risk'
    },
    getReviewStatusType(status) {
      const map = { 'pending': 'warning', 'approved': 'success', 'rejected': 'danger', '待审': 'warning', '通过': 'success', '驳回': 'danger' }
      return map[status] || 'info'
    },
    getReviewStatusLabel(status) {
      const map = { 'pending': '待审核', 'approved': '已通过', 'rejected': '已驳回', '待审': '待审核', '通过': '已通过', '驳回': '已驳回' }
      return map[status] || status
    },
    getReviewStatusClass(status) {
      const map = { 'pending': 'status-pending', 'approved': 'status-approved', 'rejected': 'status-rejected', '待审': 'status-pending', '通过': 'status-approved', '驳回': 'status-rejected' }
      return map[status] || ''
    },
    getSeverityLabel(level) {
      const map = { '高': '高', '中': '中', '低': '低', 'high': '高', 'medium': '中', 'low': '低' }
      return map[level] || level
    },
    getSeverityClass(level) {
      const map = { '高': 'severity-high', '中': 'severity-medium', '低': 'severity-low', 'high': 'severity-high', 'medium': 'severity-medium', 'low': 'severity-low' }
      return map[level] || 'severity-low'
    }
  }
}
</script>

<style scoped>
.dashboard-section {
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding: 20px 0;
}

.score-gauge {
  flex: 1;
  display: flex;
  justify-content: center;
}

.gauge-container {
  width: 200px;
  height: 200px;
}

.score-value {
  font-size: 36px;
  font-weight: bold;
  fill: #333;
}

.score-label {
  font-size: 14px;
  fill: #999;
}

.info-cards {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.info-card {
  background: #fafafa;
  border-radius: 8px;
  padding: 15px 20px;
  text-align: center;
  border-left: 4px solid #d9d9d9;
}

.info-card.high-risk {
  border-left-color: #f5222d;
  background: #fff1f0;
}

.info-card.medium-risk {
  border-left-color: #faad14;
  background: #fffbe6;
}

.info-card.low-risk {
  border-left-color: #52c41a;
  background: #f6ffed;
}

.info-label {
  font-size: 14px;
  color: #999;
  margin-bottom: 5px;
}

.info-value {
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

.info-value.status-pending {
  color: #faad14;
}

.info-value.status-approved {
  color: #52c41a;
}

.info-value.status-rejected {
  color: #f5222d;
}

.detail-section {
  margin-top: 20px;
}

.risk-details-section {
  margin-top: 20px;
}

.risk-details-section h3 {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.risk-detail-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.risk-detail-item {
  background: #fafafa;
  border-radius: 8px;
  padding: 15px;
  border-left: 4px solid #d9d9d9;
}

.risk-detail-item.high-risk {
  border-left-color: #f5222d;
  background: #fff1f0;
}

.risk-detail-item.medium-risk {
  border-left-color: #faad14;
  background: #fffbe6;
}

.risk-detail-item.low-risk {
  border-left-color: #52c41a;
  background: #f6ffed;
}

.risk-category {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.risk-category i {
  font-size: 14px;
}

.risk-description {
  color: #666;
  font-size: 14px;
  margin-bottom: 8px;
}

.risk-severity {
  display: flex;
  justify-content: flex-end;
}

.risk-severity span {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.severity-high {
  background: #ffccc7;
  color: #f5222d;
}

.severity-medium {
  background: #ffe58f;
  color: #d48806;
}

.severity-low {
  background: #b7eb8f;
  color: #52c41a;
}

.empty-risk-details {
  padding: 40px 0;
}

.btn-container {
  margin-top: 20px;
  text-align: center;
}

.btn-container .el-button {
  margin: 0 10px;
}
</style>