<template>
  <div class="app-container">
    <div class="filter-container">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="预警类型">
          <el-select v-model="queryParams.alertType" placeholder="请选择">
            <el-option label="逾期" value="overdue" />
            <el-option label="评分骤降" value="score_drop" />
            <el-option label="多头借贷" value="multi-loan" />
          </el-select>
        </el-form-item>
        <el-form-item label="预警状态">
          <el-select v-model="queryParams.alertStatus" placeholder="请选择">
            <el-option label="已触发" value="triggered" />
            <el-option label="处置中" value="processing" />
            <el-option label="已处置" value="resolved" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button size="small" type="primary" @click="getList">搜索</el-button>
          <el-button size="small" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="dataList" border v-loading="loading">
      <el-table-column label="ID" prop="alertId" width="80" />
      <el-table-column label="订单ID" prop="orderId" width="100" />
      <el-table-column label="预警类型" prop="alertType" width="120">
        <template slot-scope="scope">{{ getAlertTypeLabel(scope.row.alertType) }}</template>
      </el-table-column>
      <el-table-column label="预警等级" prop="alertLevel" width="100">
        <template slot-scope="scope">
          <el-tag :type="getAlertLevelType(scope.row.alertLevel)">{{ getAlertLevelLabel(scope.row.alertLevel) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="触发条件" prop="triggerCondition" width="200" />
      <el-table-column label="预警状态" prop="alertStatus" width="120">
        <template slot-scope="scope">
          <el-tag :type="getAlertStatusType(scope.row.alertStatus)">{{ getAlertStatusLabel(scope.row.alertStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="触发时间" prop="triggerTime" width="180" />
      <el-table-column label="操作" width="200">
        <template slot-scope="scope">
          <el-button size="small" type="text" @click="viewDetail(scope.row)">详情</el-button>
          <el-button size="small" :disabled="scope.row.alertStatus !== 'triggered'" type="primary" @click="handleAlert(scope.row)">处置</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination :total="total" :page.sync="queryParams.page" :limit.sync="queryParams.limit" @pagination="getList" />

    <el-dialog title="预警处置" :visible.sync="dialogVisible" width="500px">
      <el-form :model="handleForm">
        <el-form-item label="处置状态" label-width="80px">
          <el-select v-model="handleForm.status" placeholder="请选择处置状态">
            <el-option label="通过" value="resolved" />
            <el-option label="退回" value="triggered" />
            <el-option label="转人工复核" value="processing" />
          </el-select>
        </el-form-item>
        <el-form-item label="处置意见" label-width="80px">
          <el-textarea v-model="handleForm.opinion" rows="4" placeholder="请输入处置意见"></el-textarea>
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
        alertStatus: ''
      },
      dialogVisible: false,
      handleForm: {
        alertId: '',
        status: '',
        opinion: ''
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listRiskAlert(this.queryParams).then(res => {
        this.dataList = (res.data && res.data.data) || []
        this.total = (res.data && res.data.count) || 0
        this.loading = false
      })
    },
    resetQuery() {
      this.queryParams = {
        page: 1,
        limit: 10,
        alertType: '',
        alertStatus: ''
      }
      this.getList()
    },
    viewDetail(row) {
      this.$router.push({ path: `/risk/alert/detail/${row.alertId}` })
    },
    handleAlert(row) {
      this.handleForm.alertId = row.alertId
      this.handleForm.status = ''
      this.handleForm.opinion = ''
      this.dialogVisible = true
    },
    confirmHandle() {
      const params = {
        alertId: this.handleForm.alertId,
        status: this.handleForm.status,
        handlerId: this.$store.getters.userId,
        opinion: this.handleForm.opinion
      }
      handleAlert(params).then(res => {
        this.$message.success('处置成功')
        this.dialogVisible = false
        this.getList()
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