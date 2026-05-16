<template>
  <div class="app-container">
    <div class="search-container">
      <el-input v-model="searchForm.orderNo" placeholder="订单编号" class="search-item" @keyup.enter="handleSearch"></el-input>
      <el-input v-model="searchForm.borrowerName" placeholder="借款人姓名" class="search-item" @keyup.enter="handleSearch"></el-input>
      <el-select v-model="searchForm.orderStatus" placeholder="订单状态" class="search-item" clearable>
        <el-option label="全部" value=""></el-option>
        <el-option label="待审批" value="待审批"></el-option>
        <el-option label="审批中" value="审批中"></el-option>
        <el-option label="已放款" value="已放款"></el-option>
        <el-option label="还款中" value="还款中"></el-option>
      </el-select>
      <el-select v-model="searchForm.riskLevel" placeholder="风险等级" class="search-item" clearable>
        <el-option label="全部" value=""></el-option>
        <el-option label="低" value="low"></el-option>
        <el-option label="中" value="medium"></el-option>
        <el-option label="高" value="high"></el-option>
      </el-select>
      <el-date-picker v-model="searchForm.startTime" type="date" placeholder="开始时间" class="search-item"></el-date-picker>
      <el-date-picker v-model="searchForm.endTime" type="date" placeholder="结束时间" class="search-item"></el-date-picker>
      <el-button size="small" type="primary" @click="handleSearch">搜索</el-button>
      <el-button size="small" @click="resetSearch">重置</el-button>
    </div>

    <div class="btn-container">
      <el-button size="small" type="primary" icon="el-icon-plus" @click="handleCreate">新增订单</el-button>
    </div>

    <el-table :data="tableData" border v-loading="loading">
      <el-table-column prop="orderNo" label="订单编号" width="180"></el-table-column>
      <el-table-column label="借款人信息" width="180">
        <template slot-scope="scope">
          <div>{{ scope.row.borrowerName || '-' }}</div>
          <div style="color: #999; font-size: 12px;">{{ scope.row.borrowerIdCard || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="loanAmount" label="贷款金额" width="140">
        <template slot-scope="scope">{{ formatMoney(scope.row.loanAmount) }}</template>
      </el-table-column>
      <el-table-column prop="loanTerm" label="期限(月)" width="100"></el-table-column>
      <el-table-column prop="interestRate" label="利率(%)" width="100"></el-table-column>
      <el-table-column prop="orderStatus" label="订单状态" width="120">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.orderStatus)">{{ scope.row.orderStatus }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="riskLevel" label="风险等级" width="100">
        <template slot-scope="scope">
          <el-tag :type="getRiskLevelType(scope.row.riskLevel)" :closable="false">
            {{ formatRiskLevel(scope.row.riskLevel) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="disburseTime" label="放款时间" width="180" :formatter="formatDate"></el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="handleView(scope.row)">查看详情</el-button>
          <el-button size="mini" type="text" @click="handleUpdate(scope.row)" v-if="['待审批', '审批中'].includes(scope.row.orderStatus)">修改</el-button>
          <el-button size="mini" type="text" @click="handleDisburse(scope.row)" v-if="['待审批', '审批中'].includes(scope.row.orderStatus)">放款</el-button>
          <el-button size="mini" type="text" @click="handleWriteoff(scope.row)" v-if="['已放款', '还款中'].includes(scope.row.orderStatus)">核销申请</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      :current-page="pageInfo.pageNum"
      :page-size="pageInfo.pageSize"
      :total="pageInfo.total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      layout="total, sizes, prev, pager, next, jumper"
    ></el-pagination>

    <el-dialog title="核销申请" :visible.sync="writeoffVisible" width="500px">
      <el-form :model="writeoffForm" label-width="100px">
        <el-form-item label="核销原因" required>
          <el-input type="textarea" v-model="writeoffForm.reason" rows="4" placeholder="请填写核销原因"></el-input>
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
import { listOrder, applyWriteoff, disburseOrder } from '@/api/credit'
import { mapGetters } from 'vuex'

export default {
  name: 'CreditOrderList',
  data() {
    return {
      searchForm: {
        orderNo: '',
        borrowerName: '',
        orderStatus: '',
        riskLevel: '',
        startTime: '',
        endTime: ''
      },
      tableData: [],
      loading: false,
      pageInfo: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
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
    this.fetchData()
  },
  methods: {
    fetchData() {
      this.loading = true
      const params = {
        page: this.pageInfo.pageNum,
        limit: this.pageInfo.pageSize,
        stage: '贷前,贷中',
        ...this.searchForm
      }
      listOrder(params).then(res => {
        this.tableData = (res.data && res.data.data) || []
        this.pageInfo.total = (res.data && res.data.count) || 0
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    handleSearch() {
      this.pageInfo.pageNum = 1
      this.fetchData()
    },
    resetSearch() {
      this.searchForm = {
        orderNo: '',
        borrowerName: '',
        orderStatus: '',
        riskLevel: '',
        startTime: '',
        endTime: ''
      }
      this.pageInfo.pageNum = 1
      this.fetchData()
    },
    handleSizeChange(val) {
      this.pageInfo.pageSize = val
      this.fetchData()
    },
    handleCurrentChange(val) {
      this.pageInfo.pageNum = val
      this.fetchData()
    },
    handleCreate() {
      this.$router.push('/credit/order/create')
    },
    handleView(row) {
      this.$router.push(`/credit/order/detail/${row.orderId}`)
    },
    handleUpdate(row) {
      this.$router.push(`/credit/order/create?id=${row.orderId}`)
    },
    handleDisburse(row) {
      this.$confirm('确定要对该订单进行放款操作吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        disburseOrder({ orderId: row.orderId, userId: this.userId }).then(res => {
          this.$message.success('放款成功')
          this.fetchData()
        }).catch(() => {
          this.$message.error('放款失败')
        })
      })
    },
    handleWriteoff(row) {
      this.writeoffForm.orderId = row.orderId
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
          this.$message.success('核销申请提交成功')
          this.writeoffVisible = false
          this.fetchData()
        }).catch(() => {
          this.$message.error('提交失败')
        })
      })
    },
    formatMoney(val) {
      return val ? '¥' + Number(val).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) : '-'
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
        'low': '低',
        'medium': '中',
        'high': '高',
        'low': '低',
        'medium': '中',
        'high': '高'
      }
      return map[level] || level
    },
    getRiskLevelType(level) {
      const types = {
        'low': 'success',
        'medium': 'warning',
        'high': 'danger'
      }
      return types[level] || 'info'
    },
    getStatusType(status) {
      const types = {
        '待审批': 'warning',
        '审批中': 'info',
        '已放款': 'success',
        '还款中': 'primary',
        '已驳回': 'danger'
      }
      return types[status] || 'default'
    }
  }
}
</script>

<style scoped>
.search-container {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  gap: 10px;
  flex-wrap: wrap;
}

.search-item {
  width: 180px;
}

.btn-container {
  margin-bottom: 20px;
}
</style>
