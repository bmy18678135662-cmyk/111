<template>
  <div class="app-container">
    <div class="search-container">
      <el-input v-model="searchForm.orderNo" placeholder="订单编号" class="search-item" @keyup.enter="handleSearch"></el-input>
      <el-input v-model="searchForm.borrowerName" placeholder="借款人姓名" class="search-item" @keyup.enter="handleSearch"></el-input>
      <el-select v-model="searchForm.orderStatus" placeholder="订单状态" class="search-item" clearable>
        <el-option label="全部" value=""></el-option>
        <el-option label="已结清" value="已结清"></el-option>
        <el-option label="已逾期" value="已逾期"></el-option>
        <el-option label="核销待审" value="核销待审"></el-option>
        <el-option label="已核销" value="已核销"></el-option>
      </el-select>
      <el-date-picker v-model="searchForm.startTime" type="date" placeholder="开始时间" class="search-item"></el-date-picker>
      <el-date-picker v-model="searchForm.endTime" type="date" placeholder="结束时间" class="search-item"></el-date-picker>
      <el-button size="small" type="primary" @click="handleSearch">搜索</el-button>
      <el-button size="small" @click="resetSearch">重置</el-button>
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
      <el-table-column prop="totalRepaid" label="累计还款" width="140">
        <template slot-scope="scope">{{ formatMoney(scope.row.totalRepaid) }}</template>
      </el-table-column>
      <el-table-column prop="loanTerm" label="期限(月)" width="100"></el-table-column>
      <el-table-column prop="orderStatus" label="订单状态" width="120">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.orderStatus)">{{ scope.row.orderStatus }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="disburseTime" label="放款时间" width="180" :formatter="formatDate"></el-table-column>
      <el-table-column prop="settleTime" label="结清时间" width="180" :formatter="formatDate"></el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="handleView(scope.row)">查看详情</el-button>
          <el-button size="mini" type="text" @click="handleWriteoff(scope.row)" v-if="scope.row.orderStatus === '已逾期'">核销申请</el-button>
          <el-button size="mini" type="text" @click="handleDelete(scope.row)" v-if="['已结清', '已核销'].includes(scope.row.orderStatus)">删除</el-button>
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
        <el-form-item label="订单编号">{{ writeoffForm.orderNo }}</el-form-item>
        <el-form-item label="当前状态">
          <el-tag :type="getStatusType(writeoffForm.orderStatus)">{{ writeoffForm.orderStatus }}</el-tag>
        </el-form-item>
        <el-form-item label="核销原因" required>
          <el-input type="textarea" v-model="writeoffForm.reason" rows="4" placeholder="请填写核销原因"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="writeoffVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="submitWriteoff">确认核销</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listOrder, applyWriteoff, deleteOrder } from '@/api/credit'
import { mapGetters } from 'vuex'

export default {
  name: 'CreditOrderPost',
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
      writeoffVisible: false,
      writeoffForm: {
        orderId: '',
        orderNo: '',
        orderStatus: '',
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
        stage: '贷后',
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
    handleView(row) {
      this.$router.push(`/credit/order/detail/${row.orderId}`)
    },
    handleWriteoff(row) {
      this.writeoffForm.orderId = row.orderId
      this.writeoffForm.orderNo = row.orderNo
      this.writeoffForm.orderStatus = row.orderStatus
      this.writeoffForm.reason = ''
      this.writeoffVisible = true
    },
    submitWriteoff() {
      if (!this.writeoffForm.reason.trim()) {
        this.$message.warning('请填写核销原因')
        return
      }
      this.writeoffForm.userId = this.userId
      this.$confirm('确认要核销此订单吗? 此操作不可逆。', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        applyWriteoff({ orderId: this.writeoffForm.orderId, reason: this.writeoffForm.reason, userId: this.userId }).then(res => {
          this.$message.success('核销申请已提交')
          this.writeoffVisible = false
          this.fetchData()
        }).catch(() => {
          this.$message.error('提交失败')
        })
      })
    },
    handleDelete(row) {
      this.$confirm('确定要删除此订单吗? 删除后数据将保留但不再显示。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteOrder(row.orderId, this.userId).then(res => {
          this.$message.success('删除成功')
          this.fetchData()
        }).catch(() => {
          this.$message.error('删除失败')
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
    getStatusType(status) {
      const types = {
        '已结清': 'success',
        '已逾期': 'danger',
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
</style>
