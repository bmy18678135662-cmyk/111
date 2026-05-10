<template>
  <div class="app-container">
    <el-card v-loading="loading">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form label-width="120px">
            <el-form-item label="预警ID">
              {{ alertInfo.alertId }}
            </el-form-item>
            <el-form-item label="订单ID">
              {{ alertInfo.orderId }}
            </el-form-item>
            <el-form-item label="预警类型">
              {{ getAlertTypeLabel(alertInfo.alertType) }}
            </el-form-item>
            <el-form-item label="预警等级">
              <el-tag :type="getAlertLevelType(alertInfo.alertLevel)">{{ getAlertLevelLabel(alertInfo.alertLevel) }}</el-tag>
            </el-form-item>
            <el-form-item label="触发条件">
              {{ alertInfo.triggerCondition }}
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="12">
          <el-form label-width="120px">
            <el-form-item label="预警状态">
              <el-tag :type="getAlertStatusType(alertInfo.alertStatus)">{{ getAlertStatusLabel(alertInfo.alertStatus) }}</el-tag>
            </el-form-item>
            <el-form-item label="处置人">
              {{ alertInfo.handlerId || '-' }}
            </el-form-item>
            <el-form-item label="处置意见">
              {{ alertInfo.handleOpinion || '-' }}
            </el-form-item>
            <el-form-item label="触发时间">
              {{ alertInfo.triggerTime || '-' }}
            </el-form-item>
            <el-form-item label="处置时间">
              {{ alertInfo.handleTime || '-' }}
            </el-form-item>
          </el-form>
        </el-col>
      </el-row>
    </el-card>
    <div class="btn-container">
      <el-button size="small" @click="goBack">返回</el-button>
      <el-button size="small" v-if="alertInfo.alertStatus === 'triggered'" type="primary" @click="handleAlert">处置</el-button>
    </div>
  </div>
</template>

<script>
import { getAlertDetail, handleAlert } from '@/api/risk'

export default {
  name: 'RiskAlertDetail',
  data() {
    return {
      loading: false,
      alertInfo: {}
    }
  },
  created() {
    this.getDetail()
  },
  methods: {
    getDetail() {
      this.loading = true
      getAlertDetail(this.$route.params.id).then(res => {
        this.alertInfo = res.data
        this.loading = false
      })
    },
    goBack() {
      this.$router.push('/risk/alert/list')
    },
    handleAlert() {
      const params = {
        alertId: this.alertInfo.alertId,
        status: 'processing',
        handlerId: this.$store.getters.userId,
        opinion: ''
      }
      handleAlert(params).then(res => {
        this.$message.success('已开始处置')
        this.goBack()
      })
    },
    getAlertTypeLabel(type) {
      const map = { 'overdue': '逾期', 'score_drop': '评分骤降', 'multi-loan': '多头借贷' }
      return map[type] || type
    },
    getAlertLevelType(level) {
      const map = { 'high': 'danger', 'medium': 'warning', 'low': 'info' }
      return map[level] || 'info'
    },
    getAlertLevelLabel(level) {
      const map = { 'high': '高', 'medium': '中', 'low': '低' }
      return map[level] || level
    },
    getAlertStatusType(status) {
      const map = { 'triggered': 'warning', 'processing': 'primary', 'resolved': 'success' }
      return map[status] || 'info'
    },
    getAlertStatusLabel(status) {
      const map = { 'triggered': '已触发', 'processing': '处置中', 'resolved': '已处置' }
      return map[status] || status
    }
  }
}
</script>

<style scoped>
.btn-container {
  margin-top: 20px;
  text-align: center;
}
</style>