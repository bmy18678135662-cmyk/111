<template>
  <div class="log-container">
    <el-card class="filter-card">
      <div class="filter-form">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="操作模块">
            <el-select v-model="searchForm.operModule" placeholder="请选择操作模块">
              <el-option label="全部" value=""></el-option>
              <el-option label="用户管理" value="用户管理"></el-option>
              <el-option label="角色管理" value="角色管理"></el-option>
              <el-option label="菜单管理" value="菜单管理"></el-option>
              <el-option label="参数配置" value="参数配置"></el-option>
              <el-option label="信贷业务" value="信贷业务"></el-option>
              <el-option label="风控审查" value="风控审查"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="操作类型">
            <el-select v-model="searchForm.operType" placeholder="请选择操作类型">
              <el-option label="全部" value=""></el-option>
              <el-option label="新增" value="新增"></el-option>
              <el-option label="修改" value="修改"></el-option>
              <el-option label="删除" value="删除"></el-option>
              <el-option label="查询" value="查询"></el-option>
              <el-option label="审核" value="审核"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="时间范围">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期">
            </el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button size="small" type="primary" @click="search">查询</el-button>
            <el-button size="small" @click="reset">重置</el-button>
            <el-button size="small" type="success" @click="exportLog">导出</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <el-card>
      <el-table :data="tableData" border>
        <el-table-column prop="logId" label="日志ID" width="100"></el-table-column>
        <el-table-column prop="username" label="操作人" width="120"></el-table-column>
        <el-table-column prop="operModule" label="操作模块" width="120"></el-table-column>
        <el-table-column prop="operType" label="操作类型" width="100"></el-table-column>
        <el-table-column prop="operContent" label="操作内容"></el-table-column>
        <el-table-column prop="operResult" label="操作结果" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.operResult === '成功' ? 'success' : 'danger'">
              {{ scope.row.operResult }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operTime" label="操作时间" width="180"></el-table-column>
        <el-table-column prop="operIp" label="操作IP" width="120"></el-table-column>
        <el-table-column prop="costTime" label="耗时(ms)" width="100"></el-table-column>
      </el-table>
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pagination.page"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pagination.limit"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total">
      </el-pagination>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'LogManagement',
  data() {
    return {
      searchForm: {
        operModule: '',
        operType: '',
        dateRange: ''
      },
      tableData: [],
      pagination: {
        page: 0,
        limit: 10,
        total: 0
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      let params = {
        page: this.pagination.page,
        limit: this.pagination.limit,
        operModule: this.searchForm.operModule,
        operType: this.searchForm.operType
      }
      if (this.searchForm.dateRange && this.searchForm.dateRange.length === 2) {
        params.startTime = this.searchForm.dateRange[0]
        params.endTime = this.searchForm.dateRange[1]
      }
      this.$axios.get('/system/log/list', { params }).then(res => {
        if (res.code === 200) {
          this.tableData = res.data.data
          this.pagination.total = res.data.count
        }
      })
    },
    search() {
      this.pagination.page = 0
      this.loadData()
    },
    reset() {
      this.searchForm = {
        operModule: '',
        operType: '',
        dateRange: ''
      }
      this.search()
    },
    handleSizeChange(val) {
      this.pagination.limit = val
      this.loadData()
    },
    handleCurrentChange(val) {
      this.pagination.page = val;
      this.loadData();
    },
    exportLog() {
      let params = {};
      if (this.searchForm.operModule) {
        params.operModule = this.searchForm.operModule;
      }
      if (this.searchForm.operType) {
        params.operType = this.searchForm.operType;
      }
      if (this.searchForm.dateRange && this.searchForm.dateRange.length === 2) {
        params.startTime = this.searchForm.dateRange[0];
        params.endTime = this.searchForm.dateRange[1];
      }
      
      let url = '/system/log/export?';
      let paramsArray = [];
      for (let key in params) {
        paramsArray.push(key + '=' + encodeURIComponent(params[key]));
      }
      if (paramsArray.length > 0) {
        url += paramsArray.join('&');
      }
      window.location.href = url;
    }
  }
}
</script>

<style scoped>
.log-container {
  padding: 20px;
}
.filter-card {
  margin-bottom: 20px;
}
.filter-form {
  margin-bottom: 15px;
}
</style>
