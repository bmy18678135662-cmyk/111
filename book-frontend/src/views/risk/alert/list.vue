<template>
  <div class="app-container">
    <div class="filter-container">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="预警编号">
          <el-input v-model="queryParams.alertNo" placeholder="请输入预警编号" style="width: 180px" />
        </el-form-item>
        <el-form-item label="关联订单编号">
          <el-input v-model="queryParams.orderNo" placeholder="请输入订单编号" style="width: 180px" />
        </el-form-item>
        <el-form-item label="预警类型">
          <el-select v-model="queryParams.alertType" placeholder="请选择">
            <el-option label="全部" value="" />
            <el-option label="逾期" value="overdue" />
            <el-option label="评分骤降" value="score_drop" />
            <el-option label="多头借贷" value="multi-loan" />
          </el-select>
        </el-form-item>
        <el-form-item label="预警级别">
          <el-select v-model="queryParams.alertLevel" placeholder="请选择">
            <el-option label="全部" value="" />
            <el-option label="紧急" value="high" />
            <el-option label="重要" value="medium" />
            <el-option label="一般" value="low" />
          </el-select>
        </el-form-item>
        <el-form-item label="预警状态">
          <el-select v-model="queryParams.alertStatus" placeholder="请选择">
            <el-option label="全部" value="" />
            <el-option label="已触发" value="triggered" />
            <el-option label="处置中" value="processing" />
            <el-option label="已处置" value="resolved" />
          </el-select>
        </el-form-item>
        <el-form-item label="生成时间">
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
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="dataList" border v-loading="loading">
      <el-table-column label="预警编号" prop="alertNo" width="120" />
      <el-table-column label="预警级别" prop="alertLevel" width="100">
        <template slot-scope="scope">
          <el-tag :type="getAlertLevelType(scope.row.alertLevel)">{{ getAlertLevelLabel(scope.row.alertLevel) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="触发原因" prop="triggerCondition" width="180" />
      <el-table-column label="关联订单编号" prop="orderNo" width="120" />
      <el-table-column label="借款人姓名" prop="borrowerName" width="120" />
      <el-table-column label="风险评分" prop="riskScore" width="100" />
      <el-table-column label="预警状态" prop="alertStatus" width="120">
        <template slot-scope="scope">
          <el-tag :type="getAlertStatusType(scope.row.alertStatus)">{{ getAlertStatusLabel(scope.row.alertStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="生成时间" prop="triggerTime" width="180" />
      <el-table-column label="操作" width="250">
        <template slot-scope="scope">
          <el-button size="small" type="text" @click="viewDetail(scope.row)">查看详情</el-button>
          <el-button size="small" :disabled="scope.row.alertStatus !== 'triggered'" type="primary" @click="showHandleModal('pass', scope.row)">通过</el-button>
          <el-button size="small" :disabled="scope.row.alertStatus !== 'triggered'" type="warning" @click="showHandleModal('reject', scope.row)">退回</el-button>
          <el-button size="small" :disabled="scope.row.alertStatus !== 'triggered'" type="info" @click="showHandleModal('transfer', scope.row)">转人工复核</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination :total="total" :page.sync="queryParams.page" :limit.sync="queryParams.limit" @pagination="getList" />

    <el-dialog title="预警处置" :visible.sync="dialogVisible" width="550px">
      <el-form :model="handleForm" :rules="handleRules" ref="handleFormRef">
        <el-form-item label="处置方式" label-width="80px" prop="handleType">
          <el-select v-model="handleForm.handleType" placeholder="请选择处置方式" disabled>
            <el-option label="通过" value="pass" />
            <el-option label="退回" value="reject" />
            <el-option label="转人工复核" value="transfer" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="handleForm.handleType === 'reject'" label="退回原因" label-width="80px" prop="rejectReason">
          <el-select v-model="handleForm.rejectReason" placeholder="请选择退回原因">
            <el-option label="材料不全" value="material_incomplete" />
            <el-option label="信息不符" value="info_mismatch" />
            <el-option label="风险过高" value="high_risk" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="handleForm.handleType === 'reject'" label="补充说明" label-width="80px">
          <el-textarea v-model="handleForm.opinion" rows="3" placeholder="请输入补充说明（选填）"></el-textarea>
        </el-form-item>
        <el-form-item v-if="handleForm.handleType === 'transfer'" label="复核人员" label-width="80px" prop="reviewerId">
          <el-select v-model="handleForm.reviewerId" placeholder="请选择复核人员">
            <el-option label="上级主管" value="1" />
            <el-option label="资深风控专员" value="2" />
            <el-option label="风控经理" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="处置意见" label-width="80px" v-if="handleForm.handleType !== 'reject' || handleForm.rejectReason === 'other'">
          <el-textarea v-model="handleForm.opinion" rows="3" placeholder="请输入处置意见"></el-textarea>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="confirmHandle">确认处置</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listRiskAlert, handleAlert } from '@/api/risk'
import { getOrderDetail } from '@/api/credit'
import Pagination from '@/components/Pagination'

export default {
  name: 'RiskAlertList',
  components: { Pagination },
  data() {
    return {
      loading: false,
      dataList: [],
      total: 0,
      queryParams: {
        page: 1,
        limit: 10,
        alertType: '',
        alertStatus: '',
        alertNo: '',
        orderNo: '',
        alertLevel: '',
        dateRange: ''
      },
      dialogVisible: false,
      handleForm: {
        alertId: '',
        handleType: '',
        rejectReason: '',
        reviewerId: '',
        opinion: ''
      },
      handleRules: {
        handleType: [
          { required: true, message: '请选择处置方式', trigger: 'change' }
        ],
        rejectReason: [
          { required: true, message: '请选择退回原因', trigger: 'change' }
        ],
        reviewerId: [
          { required: true, message: '请选择复核人员', trigger: 'change' }
        ]
      }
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
      
      listRiskAlert(params).then(res => {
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
              record.riskScore = order.riskScore
              record.borrowerName = order.borrowerName || '未知'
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
        alertType: '',
        alertStatus: '',
        alertNo: '',
        orderNo: '',
        alertLevel: '',
        dateRange: ''
      }
      this.getList()
    },
    
    viewDetail(row) {
      this.$router.push({ path: `/risk/alert/detail/${row.alertId}` })
    },
    
    showHandleModal(type, row) {
      this.handleForm = {
        alertId: row.alertId,
        handleType: type,
        rejectReason: '',
        reviewerId: '',
        opinion: ''
      }
      this.dialogVisible = true
    },
    
    confirmHandle() {
      this.$refs.handleFormRef.validate((valid) => {
        if (!valid) {
          return
        }
        
        let status = ''
        let opinion = this.handleForm.opinion
        
        switch (this.handleForm.handleType) {
          case 'pass':
            status = 'resolved'
            opinion = opinion || '风险可控，予以通过'
            break
          case 'reject':
            status = 'triggered'
            const reasonMap = {
              'material_incomplete': '材料不全',
              'info_mismatch': '信息不符',
              'high_risk': '风险过高',
              'other': '其他'
            }
            opinion = `${reasonMap[this.handleForm.rejectReason]}${opinion ? '：' + opinion : ''}`
            break
          case 'transfer':
            status = 'processing'
            opinion = opinion || `已转人工复核，复核人员ID: ${this.handleForm.reviewerId}`
            break
        }
        
        const params = {
          alertId: this.handleForm.alertId,
          status: status,
          handlerId: this.$store.getters.userId,
          opinion: opinion
        }
        
        handleAlert(params).then(res => {
          this.$message.success('处置成功')
          this.dialogVisible = false
          this.getList()
        }).catch(() => {
          this.$message.error('处置失败')
        })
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
      const map = { 'high': '紧急', 'medium': '重要', 'low': '一般' }
      return map[level] || level
    },
    
    getAlertStatusType(status) {
      const map = { 'triggered': 'danger', 'processing': 'primary', 'resolved': 'success' }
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
.dialog-footer {
  text-align: center;
}
</style>