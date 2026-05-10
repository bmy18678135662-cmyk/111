<template>
  <div class="app-container">
    <el-card title="订单详情">
      <div class="detail-content">
        <div class="detail-section">
          <h3>基本信息</h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form :model="detail" label-width="100px">
                <el-form-item label="订单编号">{{ detail.orderNo }}</el-form-item>
                <el-form-item label="订单状态">
                  <el-tag :type="getStatusType(detail.orderStatus)">{{ detail.orderStatus }}</el-tag>
                </el-form-item>
                <el-form-item label="贷款金额">¥{{ formatMoney(detail.loanAmount) }}</el-form-item>
                <el-form-item label="贷款期限">{{ detail.loanTerm }} 个月</el-form-item>
                <el-form-item label="利率">{{ detail.interestRate }}%</el-form-item>
              </el-form>
            </el-col>
            <el-col :span="12">
              <el-form :model="detail" label-width="100px">
                <el-form-item label="风险等级">
                  <el-tag :type="getRiskType(detail.riskLevel)">{{ formatRiskLevel(detail.riskLevel) }}</el-tag>
                </el-form-item>
                <el-form-item label="风险评分">{{ detail.riskScore }}</el-form-item>
                <el-form-item label="阶段">{{ detail.stage }}</el-form-item>
                <el-form-item label="申请时间">{{ formatDate(detail.applyTime) }}</el-form-item>
                <el-form-item label="备注">{{ detail.remark || '-' }}</el-form-item>
              </el-form>
            </el-col>
          </el-row>
        </div>

        <div class="detail-section" v-if="detail.borrower">
          <h3>借款人信息</h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form :model="detail.borrower" label-width="100px">
                <el-form-item label="姓名">{{ detail.borrower.name }}</el-form-item>
                <el-form-item label="身份证号">{{ maskIdCard(detail.borrower.idCard) }}</el-form-item>
                <el-form-item label="联系方式">{{ maskPhone(detail.borrower.phone) }}</el-form-item>
              </el-form>
            </el-col>
            <el-col :span="12">
              <el-form :model="detail.borrower" label-width="100px">
                <el-form-item label="年收入">¥{{ formatMoney(detail.borrower.annualIncome) }}</el-form-item>
                <el-form-item label="负债总额">¥{{ formatMoney(detail.borrower.totalDebt) }}</el-form-item>
                <el-form-item label="职业类型">{{ detail.borrower.occupation }}</el-form-item>
              </el-form>
            </el-col>
          </el-row>
        </div>

        <div class="detail-section" v-if="detail.materials && detail.materials.length > 0">
          <h3>风控材料</h3>
          <el-table :data="detail.materials" border>
            <el-table-column prop="fileName" label="文件名" />
            <el-table-column prop="fileType" label="文件类型" />
            <el-table-column prop="parseStatus" label="解析状态">
              <template slot-scope="scope">
                <el-tag :type="scope.row.parseStatus === '已解析' ? 'success' : 'warning'">
                  {{ scope.row.parseStatus }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="上传时间" :formatter="formatDate" />
          </el-table>
        </div>

        <div class="detail-section" v-if="detail.riskRecords && detail.riskRecords.length > 0">
          <h3>风控记录</h3>
          <el-table :data="detail.riskRecords" border>
            <el-table-column prop="sceneType" label="场景类型">
              <template slot-scope="scope">{{ getSceneTypeLabel(scope.row.sceneType) }}</template>
            </el-table-column>
            <el-table-column prop="riskScore" label="风险评分" />
            <el-table-column prop="riskLevel" label="风险等级">
              <template slot-scope="scope">
                <el-tag :type="getRiskType(scope.row.riskLevel)">
                  {{ formatRiskLevel(scope.row.riskLevel) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="reviewStatus" label="审核状态">
              <template slot-scope="scope">
                <el-tag :type="getReviewStatusType(scope.row.reviewStatus)">
                  {{ getReviewStatusLabel(scope.row.reviewStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" :formatter="formatDate" />
          </el-table>
        </div>
      </div>

      <div class="btn-container">
        <el-button size="small" @click="goBack">返回列表</el-button>
        <el-button size="small" type="primary" @click="goUpdate">修改订单</el-button>
        <el-button size="small" type="danger" @click="handleWriteoff" v-if="detail.orderStatus === '已放款'">核销申请</el-button>
      </div>
    </el-card>

    <el-dialog title="核销申请" :visible.sync="writeoffVisible">
      <el-form :model="writeoffForm" label-width="100px">
        <el-form-item label="核销原因" required>
          <el-input type="textarea" v-model="writeoffForm.reason" rows="3" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="writeoffVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="submitWriteoff">确认提交</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getOrderDetail, applyWriteoff } from '@/api/credit'

export default {
  name: 'CreditOrderDetail',
  data() {
    return {
      detail: {},
      writeoffVisible: false,
      writeoffForm: {
        orderId: '',
        reason: ''
      }
    }
  },
  mounted() {
    this.loadDetail()
  },
  methods: {
    loadDetail() {
      const id = this.$route.params.id
      getOrderDetail(id).then(res => {
        this.detail = res.data
      })
    },
    formatMoney(val) {
      return val ? Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) : '-'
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
    formatRiskLevel(level) {
      const map = {
        'low': '低风险',
        'medium': '中风险',
        'high': '高风险',
        'low': '低风险',
        'medium': '中风险',
        'high': '高风险'
      }
      return map[level] || level
    },
    maskIdCard(idCard) {
      if (!idCard) return '-'
      return idCard.replace(/(\d{4})\d{10}(\d{4})/, '$1**********$2')
    },
    maskPhone(phone) {
      if (!phone) return '-'
      return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
    },
    getStatusType(status) {
      const types = {
        '待风控': 'warning',
        '风控中': 'info',
        '已放款': 'success',
        '已驳回': 'danger',
        '核销待审': 'warning',
        '已核销': 'info'
      }
      return types[status] || 'default'
    },
    getRiskType(level) {
      const types = {
        '低': 'success',
        '中': 'warning',
        '高': 'danger',
        'low': 'success',
        'medium': 'warning',
        'high': 'danger',
        '未知': 'default'
      }
      return types[level] || 'default'
    },
    getSceneTypeLabel(type) {
      const map = { 'pre-loan': '贷前', 'in-loan': '贷中', 'post-loan': '贷后', '贷前': '贷前', '贷中': '贷中', '贷后': '贷后' }
      return map[type] || type
    },
    getReviewStatusType(status) {
      const map = { 'pending': 'warning', 'approved': 'success', 'rejected': 'danger', '通过': 'success', '驳回': 'danger' }
      return map[status] || 'info'
    },
    getReviewStatusLabel(status) {
      const map = { 'pending': '待审核', 'approved': '已通过', 'rejected': '已驳回', '通过': '已通过', '驳回': '已驳回' }
      return map[status] || status
    },
    goBack() {
      this.$router.push('/credit/order/list')
    },
    goUpdate() {
      this.$router.push(`/credit/order/create?id=${this.detail.orderId}`)
    },
    handleWriteoff() {
      this.writeoffForm.orderId = this.detail.orderId
      this.writeoffForm.reason = ''
      this.writeoffVisible = true
    },
    submitWriteoff() {
      if (!this.writeoffForm.reason.trim()) {
        this.$message.warning('请填写核销原因')
        return
      }
      this.$confirm('确定提交核销申请吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        applyWriteoff(this.writeoffForm).then(() => {
          this.writeoffVisible = false
          this.$message.success('核销申请提交成功')
          this.loadDetail()
        }).catch(() => {
          this.$message.error('提交失败')
        })
      })
    }
  }
}
</script>

<style scoped>
.detail-content {
  padding: 20px 0;
}

.detail-section {
  margin-bottom: 30px;
}

.detail-section h3 {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.btn-container {
  margin-top: 20px;
  text-align: right;
}
</style>