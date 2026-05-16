<template>
  <div class="config-container">
    <el-card class="filter-card">
      <div class="filter-form">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="参数名称">
            <el-input v-model="searchForm.configName" placeholder="请输入参数名称"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button size="small" type="primary" @click="search">查询</el-button>
            <el-button size="small" @click="reset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="action-bar">
        <el-button size="small" type="primary" @click="openAddModal">新增参数</el-button>
        <el-button size="small" type="danger" @click="batchDelete" :disabled="selectedIds.length === 0">批量删除</el-button>
      </div>
    </el-card>

    <el-card>
      <el-table :data="tableData" border @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="configId" label="参数ID" width="100"></el-table-column>
        <el-table-column prop="configName" label="参数名称"></el-table-column>
        <el-table-column prop="configKey" label="参数键名"></el-table-column>
        <el-table-column prop="configValue" label="参数值"></el-table-column>
        <el-table-column prop="remark" label="备注" width="200"></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button size="small" type="text" @click="openEditModal(scope.row)">编辑</el-button>
            <el-button size="small" type="text" @click="deleteConfig(scope.row.configId)">删除</el-button>
          </template>
        </el-table-column>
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

    <el-dialog title="新增参数" :visible.sync="addModalVisible" width="450px">
      <el-form :model="addForm" ref="addForm" label-width="90px">
        <el-form-item label="参数名称" required>
          <el-input v-model="addForm.configName" placeholder="请输入参数名称"></el-input>
        </el-form-item>
        <el-form-item label="参数键名" required>
          <el-input v-model="addForm.configKey" placeholder="请输入参数键名（英文）"></el-input>
        </el-form-item>
        <el-form-item label="参数值" required>
          <el-input v-model="addForm.configValue" placeholder="请输入参数值"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="addForm.remark" placeholder="请输入备注"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="addModalVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="addConfig">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="编辑参数" :visible.sync="editModalVisible" width="450px">
      <el-form :model="editForm" ref="editForm" label-width="90px">
        <el-form-item label="参数名称" required>
          <el-input v-model="editForm.configName"></el-input>
        </el-form-item>
        <el-form-item label="参数键名" required>
          <el-input v-model="editForm.configKey"></el-input>
        </el-form-item>
        <el-form-item label="参数值" required>
          <el-input v-model="editForm.configValue"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="editForm.remark"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="editModalVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="updateConfig">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'ConfigManagement',
  data() {
    return {
      searchForm: {
        configName: ''
      },
      tableData: [],
      selectedIds: [],
      pagination: {
        page: 0,
        limit: 10,
        total: 0
      },
      addModalVisible: false,
      editModalVisible: false,
      addForm: {
        configName: '',
        configKey: '',
        configValue: '',
        remark: ''
      },
      editForm: {
        configId: '',
        configName: '',
        configKey: '',
        configValue: '',
        remark: ''
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.$axios.get('/system/config/list', {
        params: {
          page: this.pagination.page,
          limit: this.pagination.limit,
          configName: this.searchForm.configName
        }
      }).then(res => {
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
      this.searchForm.configName = ''
      this.search()
    },
    handleSizeChange(val) {
      this.pagination.limit = val
      this.loadData()
    },
    handleCurrentChange(val) {
      this.pagination.page = val
      this.loadData()
    },
    handleSelectionChange(val) {
      this.selectedIds = val.map(item => item.configId)
    },
    openAddModal() {
      this.addForm = { configName: '', configKey: '', configValue: '', remark: '' }
      this.addModalVisible = true
    },
    addConfig() {
      this.$axios.post('/system/config/add', this.addForm).then(res => {
        if (res.code === 200) {
          this.$message.success(res.msg)
          this.addModalVisible = false
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    openEditModal(row) {
      this.editForm = { ...row }
      this.editModalVisible = true
    },
    updateConfig() {
      this.$confirm('确定要修改该参数配置吗？修改后将立即生效。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.put('/system/config/update', this.editForm).then(res => {
          if (res.code === 200) {
            this.$message.success(res.msg);
            this.editModalVisible = false;
            this.loadData();
          } else {
            this.$message.error(res.msg);
          }
        });
      }).catch(() => {
        this.$message.info('已取消修改');
      });
    },
    deleteConfig(configId) {
      this.$confirm('确定删除该参数吗？', '提示', {
        type: 'warning'
      }).then(() => {
        this.$axios.delete('/system/config/' + configId).then(res => {
          if (res.code === 200) {
            this.$message.success(res.msg)
            this.loadData()
          } else {
            this.$message.error(res.msg)
          }
        })
      })
    },
    batchDelete() {
      this.$confirm('确定批量删除选中的参数吗？', '提示', {
        type: 'warning'
      }).then(() => {
        this.$axios.delete('/system/config/batch', {
          data: this.selectedIds
        }).then(res => {
          if (res.code === 200) {
            this.$message.success(res.msg)
            this.selectedIds = []
            this.loadData()
          } else {
            this.$message.error(res.msg)
          }
        })
      })
    }
  }
}
</script>

<style scoped>
.config-container {
  padding: 20px;
}
.filter-card {
  margin-bottom: 20px;
}
.filter-form {
  margin-bottom: 15px;
}
.action-bar {
  text-align: right;
}
</style>
