<template>
  <div class="user-container">
    <el-card class="filter-card">
      <div class="filter-form">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="用户名">
            <el-input v-model="searchForm.username" placeholder="请输入用户名"></el-input>
          </el-form-item>
          <el-form-item label="真实姓名">
            <el-input v-model="searchForm.realName" placeholder="请输入真实姓名"></el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态">
              <el-option label="全部" value=""></el-option>
              <el-option label="启用" :value="1"></el-option>
              <el-option label="禁用" :value="0"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button size="small" type="primary" @click="search">查询</el-button>
            <el-button size="small" @click="reset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="action-bar">
        <el-button size="small" type="primary" @click="openAddModal">新增用户</el-button>
        <el-button size="small" type="danger" @click="batchDelete" :disabled="selectedIds.length === 0">批量删除</el-button>
      </div>
    </el-card>

    <el-card>
      <el-table :data="tableData" border @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="userId" label="用户ID" width="100"></el-table-column>
        <el-table-column prop="username" label="用户名"></el-table-column>
        <el-table-column prop="realName" label="真实姓名"></el-table-column>
        <el-table-column prop="phone" label="手机号" width="130"></el-table-column>
        <el-table-column prop="email" label="邮箱" width="180"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-switch :value="scope.row.status === 1" @change="toggleStatus(scope.row)"></el-switch>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button size="small" type="text" @click="openEditModal(scope.row)">编辑</el-button>
            <el-button size="small" type="text" @click="openAssignModal(scope.row)">分配角色</el-button>
            <el-button size="small" type="text" @click="resetPassword(scope.row)">重置密码</el-button>
            <el-button size="small" type="text" @click="deleteUser(scope.row.userId)">删除</el-button>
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

    <el-dialog title="新增用户" :visible.sync="addModalVisible" width="450px">
      <el-form :model="addForm" ref="addForm" label-width="90px">
        <el-form-item label="用户名" required>
          <el-input v-model="addForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input type="password" v-model="addForm.password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="addForm.realName" placeholder="请输入真实姓名"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="addForm.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="addForm.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="addForm.status" :active-value="1" :inactive-value="0"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="addModalVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="addUser">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="编辑用户" :visible.sync="editModalVisible" width="450px">
      <el-form :model="editForm" ref="editForm" label-width="90px">
        <el-form-item label="用户名" required>
          <el-input v-model="editForm.username" disabled></el-input>
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="editForm.realName"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone"></el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="editForm.status" :active-value="1" :inactive-value="0"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="editModalVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="updateUser">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="分配角色" :visible.sync="assignModalVisible" width="400px">
      <el-form :model="assignForm" label-width="80px">
        <el-form-item label="角色列表">
          <el-checkbox-group v-model="assignForm.roleIds">
            <el-checkbox v-for="role in roleList" :key="role.roleId" :label="role.roleId" :disabled="role.roleId === 1">
              {{ role.roleName }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="assignModalVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="assignRoles">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'UserManagement',
  data() {
    return {
      searchForm: {
        username: '',
        realName: '',
        status: ''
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
        username: '',
        password: '',
        realName: '',
        phone: '',
        email: '',
        status: 1
      },
      editForm: {
        userId: '',
        username: '',
        realName: '',
        phone: '',
        email: '',
        status: 1
      },
      assignForm: {
        roleIds: []
      },
      assignUserId: '',
      roleList: []
    }
  },
  mounted() {
    this.loadData()
    this.loadRoles()
  },
  methods: {
    loadData() {
      this.$axios.get('/user/queryUsersByPage', {
        params: {
          page: this.pagination.page,
          limit: this.pagination.limit,
          username: this.searchForm.username,
          realName: this.searchForm.realName,
          status: this.searchForm.status
        }
      }).then(res => {
        if (res.code === 200) {
          this.tableData = res.data.data
          this.pagination.total = res.data.count
        }
      })
    },
    loadRoles() {
      this.$axios.get('/system/role/all').then(res => {
        if (res.code === 200) {
          this.roleList = res.data
        }
      })
    },
    search() {
      this.pagination.page = 0
      this.loadData()
    },
    reset() {
      this.searchForm = { username: '', realName: '', status: '' }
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
      this.selectedIds = val.map(item => item.userId)
    },
    openAddModal() {
      this.addForm = {
        username: '',
        password: '',
        realName: '',
        phone: '',
        email: '',
        status: 1
      }
      this.addModalVisible = true
    },
    addUser() {
      this.$axios.post('/user/addUser', {
        username: this.addForm.username,
        password: this.addForm.password,
        realName: this.addForm.realName,
        phone: this.addForm.phone,
        email: this.addForm.email,
        status: this.addForm.status
      }).then(res => {
        if (res.code === 200) {
          this.$message.success('添加成功')
          this.addModalVisible = false
          this.loadData()
        } else {
          this.$message.error(res.msg || '添加失败')
        }
      })
    },
    openEditModal(row) {
      this.editForm = { ...row }
      this.editModalVisible = true
    },
    updateUser() {
      this.$axios.post('/user/updateUser', this.editForm).then(res => {
        if (res.code === 200) {
          this.$message.success('更新成功')
          this.editModalVisible = false
          this.loadData()
        } else {
          this.$message.error(res.msg || '更新失败')
        }
      })
    },
    toggleStatus(row) {
      this.$axios.post('/user/updateUser', {
        userId: row.userId,
        status: row.status === 1 ? 0 : 1
      }).then(res => {
        if (res.code !== 200) {
          row.status = row.status === 1 ? 0 : 1
          this.$message.error('更新失败')
        }
      })
    },
    resetPassword(row) {
      this.$prompt('请输入新密码', '重置密码', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputType: 'password'
      }).then(({ value }) => {
        this.$axios.post('/user/alterPassword', {
          userId: row.userId,
          oldPassword: '',
          newPassword: value
        }).then(res => {
          if (res.code === 200) {
            this.$message.success('密码重置成功')
          } else {
            this.$message.error(res.msg)
          }
        })
      }).catch(() => {
        this.$message.info('已取消重置')
      })
    },
    deleteUser(userId) {
      this.$confirm('确定删除该用户吗？', '提示', {
        type: 'warning'
      }).then(() => {
        this.$axios.delete('/user/deleteUser/' + userId).then(res => {
          if (res.code === 200) {
            this.$message.success('删除成功')
            this.loadData()
          } else {
            this.$message.error(res.msg || '删除失败')
          }
        })
      })
    },
    batchDelete() {
      this.$confirm('确定批量删除选中的用户吗？', '提示', {
        type: 'warning'
      }).then(() => {
        this.$axios.delete('/user/deleteUsers', {
          data: this.selectedIds
        }).then(res => {
          if (res.code === 200) {
            this.$message.success('删除成功')
            this.selectedIds = []
            this.loadData()
          } else {
            this.$message.error(res.msg || '删除失败')
          }
        })
      })
    },
    openAssignModal(row) {
      this.assignUserId = row.userId
      this.assignForm.roleIds = []
      this.$axios.get('/system/role/user/' + row.userId).then(res => {
        if (res.code === 200) {
          this.assignForm.roleIds = res.data.map(item => item.roleId)
        }
        this.assignModalVisible = true
      })
    },
    assignRoles() {
      this.$axios.post('/system/role/assign', this.assignForm.roleIds, {
        params: { userId: this.assignUserId }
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
.user-container {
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
