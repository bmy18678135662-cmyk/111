<template>
  <div class="role-container">
    <el-card class="filter-card">
      <div class="filter-form">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="角色名称">
            <el-input v-model="searchForm.roleName" placeholder="请输入角色名称"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button size="small" type="primary" @click="search">查询</el-button>
            <el-button size="small" @click="reset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="action-bar">
        <el-button size="small" type="primary" @click="openAddModal">新增角色</el-button>
        <el-button size="small" type="danger" @click="batchDelete" :disabled="selectedIds.length === 0">批量删除</el-button>
      </div>
    </el-card>

    <el-card>
      <el-table :data="tableData" border @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="roleId" label="角色ID" width="100"></el-table-column>
        <el-table-column prop="roleName" label="角色名称"></el-table-column>
        <el-table-column prop="roleKey" label="角色标识"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-switch :value="scope.row.status === 1" @change="toggleStatus(scope.row)"></el-switch>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button size="small" type="text" @click="openEditModal(scope.row)">编辑</el-button>
            <el-button size="small" type="text" @click="openAssignModal(scope.row)">分配权限</el-button>
            <el-button size="small" type="text" @click="deleteRole(scope.row.roleId)">删除</el-button>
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

    <el-dialog title="新增角色" :visible.sync="addModalVisible" width="400px">
      <el-form :model="addForm" ref="addForm" label-width="80px">
        <el-form-item label="角色名称" required>
          <el-input v-model="addForm.roleName" placeholder="请输入角色名称"></el-input>
        </el-form-item>
        <el-form-item label="角色标识" required>
          <el-input v-model="addForm.roleKey" placeholder="请输入角色标识（英文）"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="addForm.status" :active-value="1" :inactive-value="0"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="addModalVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="addRole">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="编辑角色" :visible.sync="editModalVisible" width="400px">
      <el-form :model="editForm" ref="editForm" label-width="80px">
        <el-form-item label="角色名称" required>
          <el-input v-model="editForm.roleName"></el-input>
        </el-form-item>
        <el-form-item label="角色标识" required>
          <el-input v-model="editForm.roleKey"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="editForm.status" :active-value="1" :inactive-value="0"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="editModalVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="updateRole">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="分配权限" :visible.sync="assignModalVisible" width="600px">
      <el-tree
        :data="menuTree"
        :props="treeProps"
        show-checkbox
        default-expand-all
        @check-change="handleCheckChange">
      </el-tree>
      <div slot="footer">
        <el-button size="small" @click="assignModalVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="assignMenus">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'RoleManagement',
  data() {
    return {
      searchForm: {
        roleName: ''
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
      assignModalVisible: false,
      addForm: {
        roleName: '',
        roleKey: '',
        status: 1
      },
      editForm: {
        roleId: '',
        roleName: '',
        roleKey: '',
        status: 1
      },
      assignRoleId: '',
      menuTree: [],
      treeProps: {
        label: 'menuName',
        children: 'children'
      },
      checkedMenuIds: []
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.$axios.get('/system/role/list', {
        params: {
          page: this.pagination.page,
          limit: this.pagination.limit,
          roleName: this.searchForm.roleName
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
      this.searchForm.roleName = ''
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
      this.selectedIds = val.map(item => item.roleId)
    },
    openAddModal() {
      this.addForm = { roleName: '', roleKey: '', status: 1 }
      this.addModalVisible = true
    },
    addRole() {
      this.$axios.post('/system/role/add', this.addForm).then(res => {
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
    updateRole() {
      this.$axios.put('/system/role/update', this.editForm).then(res => {
        if (res.code === 200) {
          this.$message.success(res.msg)
          this.editModalVisible = false
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    toggleStatus(row) {
      this.$axios.put('/system/role/update', {
        roleId: row.roleId,
        status: row.status === 1 ? 0 : 1
      }).then(res => {
        if (res.code !== 200) {
          row.status = row.status === 1 ? 0 : 1
          this.$message.error(res.msg)
        }
      })
    },
    deleteRole(roleId) {
      this.$confirm('确定删除该角色吗？', '提示', {
        type: 'warning'
      }).then(() => {
        this.$axios.delete('/system/role/' + roleId).then(res => {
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
      this.$confirm('确定批量删除选中的角色吗？', '提示', {
        type: 'warning'
      }).then(() => {
        this.$axios.delete('/system/role/batch', {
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
    },
    openAssignModal(row) {
      this.assignRoleId = row.roleId
      this.checkedMenuIds = []
      this.$axios.get('/system/menu/tree').then(res => {
        if (res.code === 200) {
          this.menuTree = res.data
          this.$axios.get('/system/menu/role/' + row.roleId).then(res2 => {
            if (res2.code === 200) {
              this.checkedMenuIds = res2.data.map(item => item.menuId)
            }
          })
          this.assignModalVisible = true
        }
      })
    },
    handleCheckChange(data, checked, indeterminate) {
      const findIds = (tree, ids) => {
        tree.forEach(node => {
          if (checked) {
            ids.push(node.menuId)
          }
          if (node.children) {
            findIds(node.children, ids)
          }
        })
      }
      if (checked) {
        findIds([data], this.checkedMenuIds)
      }
    },
    assignMenus() {
      this.$axios.post('/system/menu/assign', this.checkedMenuIds, {
        params: { roleId: this.assignRoleId }
      }).then(res => {
        if (res.code === 200) {
          this.$message.success(res.msg)
          this.assignModalVisible = false
        } else {
          this.$message.error(res.msg)
        }
      })
    }
  }
}
</script>

<style scoped>
.role-container {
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
