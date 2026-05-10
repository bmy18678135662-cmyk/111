<template>
  <div class="app-container">
    <div class="filter-container">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择">
            <el-option label="核销待审" value="核销待审" />
            <el-option label="核销通过" value="核销通过" />
            <el-option label="核销驳回" value="核销驳回" />
            <el-option label="全部" value="" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button size="small" type="primary" @click="getList">搜索</el-button>
          <el-button size="small" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="dataList" border v-loading="loading">
      <el-table-column label="订单ID" prop="orderId" width="100" />
      <el-table-column label="订单编号" prop="orderNo" width="150" />
      <el-table-column label="用户ID" prop="userId" width="100" />
      <el-table-column label="订单类型" prop="orderType" width="100">
        <template slot-scope="scope">{{ getOrderTypeLabel(scope.row.orderType) }}</template>
      </el-table-column>
      <el-table-column label="申请金额" prop="amount" width="120" />
      <el-table-column label="期限(月)" prop="term" width="100" />
      <el-table-column label="状态" prop="status" width="120">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" prop="applyTime" width="180" />
      <el-table-column label="操作" width="200">
        <template slot-scope="scope">
          <el-button size="small" :disabled="scope.row.status !== '核销待审'" type="success" @click="approveWriteoff(scope.row)">审批通过</el-button>
          <el-button size="small" :disabled="scope.row.status !== '核销待审'" type="danger" @click="rejectWriteoff(scope.row)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination :total="total" :page.sync="queryParams.page" :limit.sync="queryParams.limit" @pagination="getList" />
  </div>
</template>

<script>
import { listWriteoff, approveWriteoff, rejectWriteoff } from '@/api/risk'
import Pagination from '@/components/Pagination'

export default {
  name: 'RiskWriteoffList',
  components: { Pagination },
  data() {
    return {
      loading: false,
      dataList: [],
      total: 0,
      queryParams: {
        page: 1,
        limit: 10,
        status: '核销待审'
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listWriteoff(this.queryParams).then(res => {
        this.dataList = (res.data && res.data.data) || []
        this.total = (res.data && res.data.count) || 0
        this.loading = false
      })
    },
    resetQuery() {
      this.queryParams = {
        page: 1,
        limit: 10,
        status: '核销待审'
      }
      this.getList()
    },
    approveWriteoff(row) {
      this.$confirm('确定要通过该核销申请吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        approveWriteoff({ orderId: row.orderId, approverId: this.$store.getters.userId }).then(res => {
          this.$message.success('审批通过成功')
          this.getList()
        })
      })
    },
    rejectWriteoff(row) {
      this.$confirm('确定要驳回该核销申请吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        rejectWriteoff({ orderId: row.orderId }).then(res => {
          this.$message.success('驳回成功')
          this.getList()
        })
      })
    },
    getOrderTypeLabel(type) {
      const map = { 'credit': '信用贷', 'mortgage': '抵押贷', 'guarantee': '担保贷' }
      return map[type] || type
    },
    getStatusType(status) {
      const map = {
        '核销待审': 'warning',
        '核销通过': 'success',
        '核销驳回': 'danger'
      }
      return map[status] || 'info'
    }
  }
}
</script>
