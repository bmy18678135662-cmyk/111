<template>
  <div class="app-container">
    <div class="search-container">
      <el-input v-model="searchForm.orderNo" placeholder="订单编号" class="search-item" @keyup.enter="handleSearch" />
      <el-input v-model="searchForm.borrowerName" placeholder="借款人姓名" class="search-item" @keyup.enter="handleSearch" />
      <el-select v-model="searchForm.orderStatus" placeholder="订单状态" class="search-item">
        <el-option label="全部" value="" />
        <el-option label="待风控" value="待风控" />
        <el-option label="风控中" value="风控中" />
        <el-option label="已放款" value="已放款" />
        <el-option label="已驳回" value="已驳回" />
        <el-option label="核销待审" value="核销待审" />
        <el-option label="已核销" value="已核销" />
      </el-select>
      <el-date-picker v-model="searchForm.startTime" type="date" placeholder="开始时间" class="search-item" />
      <el-date-picker v-model="searchForm.endTime" type="date" placeholder="结束时间" class="search-item" />
      <el-button size="small" type="primary" @click="handleSearch">搜索</el-button>
      <el-button size="small" @click="resetSearch">重置</el-button>
    </div>

    <div class="btn-container">
      <el-button size="small" type="primary" icon="el-icon-plus" @click="handleCreate">新增订单</el-button>
    </div>

    <el-table :data="tableData" border v-loading="loading" @row-click="handleRowClick">
      <el-table-column prop="orderNo" label="订单编号" />
      <el-table-column prop="borrowerId" label="借款人ID" />
      <el-table-column prop="loanAmount" label="贷款金额" :formatter="formatMoney" />
      <el-table-column prop="loanTerm" label="贷款期限(月)" />
      <el-table-column prop="interestRate" label="利率" />
      <el-table-column prop="orderStatus" label="订单状态">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.orderStatus)">{{ scope.row.orderStatus }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="riskLevel" label="风险等级">
        <template slot-scope="scope">
          <el-tag :type="getRiskLevelType(scope.row.riskLevel)" :closable="false">
            {{ formatRiskLevel(scope.row.riskLevel) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="stage" label="阶段" />
      <el-table-column prop="applyTime" label="申请时间" :formatter="formatDate" />
      <el-table-column prop="createTime" label="创建时间" :formatter="formatDate" />
      <el-table-column label="操作">
        <template slot-scope="scope">
          <el-button size="small" @click="handleView(scope.row)">查看</el-button>
          <el-button size="small" @click="handleUpdate(scope.row)">修改</el-button>
          <el-button size="small" type="danger" @click="handleWriteoff(scope.row)" v-if="scope.row.orderStatus === '已放款'">核销申请</el-button>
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
    />

    <el-dialog title="订单详情" :visible.sync="dialogVisible" width="800px">
      <el-form :model="orderDetail" label-width="100px">
        <el-form-item label="订单编号">{{ orderDetail.orderNo }}</el-form-item>
        <el-form-item label="借款人ID">{{ orderDetail.borrowerId }}</el-form-item>
        <el-form-item label="贷款金额">{{ orderDetail.loanAmount }}</el-form-item>
        <el-form-item label="贷款期限">{{ orderDetail.loanTerm }} 月</el-form-item>
        <el-form-item label="利率">{{ orderDetail.interestRate }}</el-form-item>
        <el-form-item label="订单状态">{{ orderDetail.orderStatus }}</el-form-item>
        <el-form-item label="风险等级">{{ orderDetail.riskLevel }}</el-form-item>
        <el-form-item label="阶段">{{ orderDetail.stage }}</el-form-item>
        <el-form-item label="申请时间">{{ formatDate(orderDetail.applyTime) }}</el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="dialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>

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
import { listOrder, deleteOrder } from '@/api/credit'

export default {
  name: 'CreditOrderList',
  data() {
    return {
      searchForm: {
        orderNo: '',
        borrowerName: '',
        orderStatus: '',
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
      dialogVisible: false,
      orderDetail: {},
      writeoffVisible: false,
      writeoffForm: {
        orderId: '',
        reason: ''
      }
    }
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
    handleRowClick(row) {
      this.orderDetail = row
      this.dialogVisible = true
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
      this.$confirm('确定提交核销申请吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.writeoffVisible = false
        this.$message.success('核销申请提交成功')
        this.fetchData()
      })
    },
    formatMoney(row) {
      return row && row.loanAmount ? `¥${Number(row.loanAmount).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}` : '-'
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
      const map = {
        'low': 'success',
        'medium': 'warning',
        'high': 'danger'
      }
      return map[level] || 'info'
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

.el-table {
  margin-bottom: 20px;
}
</style>