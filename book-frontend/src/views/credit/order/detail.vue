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

        <div class="detail-section" v-if="detail.repaymentPlans && detail.repaymentPlans.length > 0">
          <h3>还款计划</h3>
          <el-table :data="detail.repaymentPlans" border>
            <el-table-column prop="period" label="期数" width="80"></el-table-column>
            <el-table-column prop="dueDate" label="到期日" width="120"></el-table-column>
            <el-table-column prop="principal" label="本金(元)" width="120">
              <template slot-scope="scope">{{ formatMoney(scope.row.principal) }}</template>
            </el-table-column>
            <el-table-column prop="interest" label="利息(元)" width="120">
              <template slot-scope="scope">{{ formatMoney(scope.row.interest) }}</template>
            </el-table-column>
            <el-table-column prop="totalAmount" label="还款总额(元)" width="140">
              <template slot-scope="scope">{{ formatMoney(scope.row.totalAmount) }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template slot-scope="scope">
                <el-tag :type="getRepaymentStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="repayDate" label="实际还款日期" width="150"></el-table-column>
          </el-table>
        </div>

        <div class="detail-section" v-if="detail.materials && detail.materials.length > 0">
          <h3>风控材料</h3>
          <el-table :data="detail.materials" border>
            <el-table-column prop="fileName" label="文件名"></el-table-column>
            <el-table-column prop="fileType" label="文件类型" width="100"></el-table-column>
            <el-table-column prop="parseStatus" label="解析状态" width="100">
              <template slot-scope="scope">
                <el-tag :type="scope.row.parseStatus === '已解析' ? 'success' : 'warning'">
                  {{ scope.row.parseStatus }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="上传时间" width="180" :formatter="formatDate"></el-table-column>
          </el-table>
        </div>

        <div class="detail-section" v-if="detail.riskRecords && detail.riskRecords.length > 0">
          <h3>风控记录</h3>
          <el-table :data="detail.riskRecords" border>
            <el-table-column prop="sceneType" label="场景类型" width="100">
              <template slot-scope="scope">{{ getSceneTypeLabel(scope.row.sceneType) }}</template>
            </el-table-column>
            <el-table-column prop="riskScore" label="风险评分" width="100"></el-table-column>
            <el-table-column prop="riskLevel" label="风险等级" width="100">
              <template slot-scope="scope">
                <el-tag :type="getRiskType(scope.row.riskLevel)">
                  {{ formatRiskLevel(scope.row.riskLevel) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="reviewStatus" label="审核状态" width="100">
              <template slot-scope="scope">
                <el-tag :type="getReviewStatusType(scope.row.reviewStatus)">
                  {{ getReviewStatusLabel(scope.row.reviewStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180" :formatter="formatDate"></el-table-column>
          </el-table>
        </div>
      </div>

      <div class="btn-container">
        <el-button size="small" @click="goBack">返回列表</el-button>
        <el-button size="small" type="primary" @click="goUpdate">修改订单</el-button>
        <el-button size="small" type="success" @click="handleDisburse" v-if="['待审批', '审批中'].includes(detail.orderStatus)">放款</el-button>
        <el-button size="small" type="warning" @click="handleSettle" v-if="detail.orderStatus === '还款中'">结清</el-button>
        <el-button size="small" type="danger" @click="handleWriteoff" v-if="['已放款', '还款中'].includes(detail.orderStatus)">核销申请</el-button>
      </div>
    </el-card>

    <el-dialog title="核销申请" :visible.sync="writeoffVisible">
      <el-form :model="writeoffForm" label-width="100px">
        <el-form-item label="核销原因" required>
          <el-input type="textarea" v-model="writeoffForm.reason" rows="3"></el-input>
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
import { getOrderDetail, applyWriteoff, disburseOrder, settleOrder } from '@/api/credit'
import { mapGetters } from 'vuex'

export default {
  name: 'CreditOrderDetail',
  data() {
    return {
      detail: {},
      writeoffVisible: false,
      writeoffForm: {
        orderId: '',
        reason: '',
        userId: ''
      }
    }
  },
  computed: {
    ...mapGetters(['userId'])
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
        '待审批': 'warning',
        '审批中': 'info',
        '已放款': 'success',
        '还款中': 'primary',
        '已结清': 'success',
        '已逾期': 'danger',
        '核销待审': 'warning',
        '已核销': 'info',
        '已驳回': 'danger'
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
        '未知': 'info'
      }
      return types[level] || 'default'
    },
    getRepaymentStatusType(status) {
      const types = {
        '待还款': 'warning',
        '已还款': 'success',
        '已逾期': 'danger'
      }
      return types[status] || 'default'
    },
    getSceneTypeLabel(type) {
      const map = { 'pre-loan': '贷前', 'in-loan': '贷中', 'post-loan': '贷后', '贷前': '贷前', '贷中': '贷中', '贷后': '贷后' }
      return map[type] || type
    },
    getReviewStatusType(status) {
      const map = { 'pending': 'warning', 'approved': 'success', 'rejected': 'danger', '通过': 'success', '驳回': 'danger', '待审': 'warning' }
      return map[status] || 'info'
    },
    getReviewStatusLabel(status) {
      const map = { 'pending': '待审核', 'approved': '已通过', 'rejected': '已驳回', '通过': '已通过', '驳回': '已驳回', '待审': '待审核' }
      return map[status] || status
    },
    goBack() {
      this.$router.push('/credit/order/list')
    },
    goUpdate() {
      this.$router.push(`/credit/order/create?id=${this.detail.orderId}`)
    },
    handleDisburse() {
      this.$confirm('确定要放款吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        disburseOrder({ orderId: this.detail.orderId, userId: this.userId }).then(res => {
          this.$message.success('放款成功')
          this.loadDetail()
        }).catch(() => {
          this.$message.error('放款失败')
        })
      })
    },
    handleSettle() {
      this.$confirm('确定要结清订单吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        settleOrder({ orderId: this.detail.orderId, userId: this.userId }).then(res => {
          this.$message.success('结清成功')
          this.loadDetail()
        }).catch(() => {
          this.$message.error('结清失败')
        })
      })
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
      this.writeoffForm.userId = this.userId
      this.$confirm('确定提交核销申请吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        applyWriteoff(this.writeoffForm).then(res => {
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
