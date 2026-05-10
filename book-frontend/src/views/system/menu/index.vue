<template>
  <div class="menu-container">
    <el-card class="filter-card">
      <div class="action-bar">
        <el-button size="small" type="primary" @click="openAddModal">新增菜单</el-button>
      </div>
    </el-card>

    <el-card>
      <el-tree
        :data="menuTree"
        :props="treeProps"
        node-key="menuId"
        default-expand-all
        @node-click="handleNodeClick">
        <span class="custom-tree-node" slot-scope="{ node, data }">
          <span>{{ node.label }}</span>
          <span class="tree-actions">
            <el-button type="text" size="small" @click="openEditModal(data)">编辑</el-button>
            <el-button type="text" size="small" @click="addChild(data)">添加子菜单</el-button>
            <el-button type="text" size="small" @click="deleteMenu(data)">删除</el-button>
          </span>
        </span>
      </el-tree>
    </el-card>

    <el-dialog title="新增菜单" :visible.sync="addModalVisible" width="450px">
      <el-form :model="addForm" ref="addForm" label-width="90px">
        <el-form-item label="菜单名称" required>
          <el-input v-model="addForm.menuName" placeholder="请输入菜单名称"></el-input>
        </el-form-item>
        <el-form-item label="父菜单">
          <el-select v-model="addForm.parentId" placeholder="请选择父菜单">
            <el-option :value="0" label="顶级菜单"></el-option>
            <el-option v-for="item in parentOptions" :key="item.menuId" :value="item.menuId" :label="item.menuName"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="addForm.path" placeholder="请输入路由路径"></el-input>
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="addForm.component" placeholder="请输入组件路径"></el-input>
        </el-form-item>
        <el-form-item label="菜单类型">
          <el-select v-model="addForm.menuType">
            <el-option value="M" label="目录"></el-option>
            <el-option value="C" label="菜单"></el-option>
            <el-option value="F" label="按钮"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="addForm.perms" placeholder="请输入权限标识"></el-input>
        </el-form-item>
        <el-form-item label="菜单图标">
          <el-input v-model="addForm.icon" placeholder="请输入图标类名"></el-input>
        </el-form-item>
        <el-form-item label="排序号">
          <el-input-number v-model="addForm.sortOrder" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="addForm.status" :active-value="1" :inactive-value="0"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="addModalVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="addMenu">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="编辑菜单" :visible.sync="editModalVisible" width="450px">
      <el-form :model="editForm" ref="editForm" label-width="90px">
        <el-form-item label="菜单名称" required>
          <el-input v-model="editForm.menuName"></el-input>
        </el-form-item>
        <el-form-item label="父菜单">
          <el-select v-model="editForm.parentId" placeholder="请选择父菜单">
            <el-option :value="0" label="顶级菜单"></el-option>
            <el-option v-for="item in parentOptions" :key="item.menuId" :value="item.menuId" :label="item.menuName"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="editForm.path"></el-input>
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="editForm.component"></el-input>
        </el-form-item>
        <el-form-item label="菜单类型">
          <el-select v-model="editForm.menuType">
            <el-option value="M" label="目录"></el-option>
            <el-option value="C" label="菜单"></el-option>
            <el-option value="F" label="按钮"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="editForm.perms"></el-input>
        </el-form-item>
        <el-form-item label="菜单图标">
          <el-input v-model="editForm.icon"></el-input>
        </el-form-item>
        <el-form-item label="排序号">
          <el-input-number v-model="editForm.sortOrder" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="editForm.status" :active-value="1" :inactive-value="0"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="editModalVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="updateMenu">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'MenuManagement',
  data() {
    return {
      menuTree: [],
      parentOptions: [],
      treeProps: {
        label: 'menuName',
        children: 'children'
      },
      addModalVisible: false,
      editModalVisible: false,
      addForm: {
        menuName: '',
        parentId: 0,
        path: '',
        component: '',
        menuType: 'C',
        perms: '',
        icon: '',
        sortOrder: 0,
        status: 1
      },
      editForm: {
        menuId: '',
        menuName: '',
        parentId: 0,
        path: '',
        component: '',
        menuType: 'C',
        perms: '',
        icon: '',
        sortOrder: 0,
        status: 1
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.$axios.get('/system/menu/tree').then(res => {
        if (res.code === 200) {
          this.menuTree = res.data
          this.parentOptions = this.flattenTree(res.data)
        }
      })
    },
    flattenTree(tree) {
      let result = []
      const flatten = (nodes) => {
        nodes.forEach(node => {
          result.push({ menuId: node.menuId, menuName: node.menuName })
          if (node.children) {
            flatten(node.children)
          }
        })
      }
      flatten(tree)
      return result
    },
    handleNodeClick(data) {
      console.log(data)
    },
    openAddModal() {
      this.addForm = {
        menuName: '',
        parentId: 0,
        path: '',
        component: '',
        menuType: 'C',
        perms: '',
        icon: '',
        sortOrder: 0,
        status: 1
      }
      this.addModalVisible = true
    },
    addMenu() {
      this.$axios.post('/system/menu/add', this.addForm).then(res => {
        if (res.code === 200) {
          this.$message.success(res.msg)
          this.addModalVisible = false
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    openEditModal(data) {
      this.editForm = { ...data }
      this.editModalVisible = true
    },
    updateMenu() {
      this.$axios.put('/system/menu/update', this.editForm).then(res => {
        if (res.code === 200) {
          this.$message.success(res.msg)
          this.editModalVisible = false
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    addChild(data) {
      this.addForm = {
        menuName: '',
        parentId: data.menuId,
        path: '',
        component: '',
        menuType: 'C',
        perms: '',
        icon: '',
        sortOrder: 0,
        status: 1
      }
      this.addModalVisible = true
    },
    deleteMenu(data) {
      this.$confirm('确定删除该菜单吗？', '提示', {
        type: 'warning'
      }).then(() => {
        this.$axios.delete('/system/menu/' + data.menuId).then(res => {
          if (res.code === 200) {
            this.$message.success(res.msg)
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
.menu-container {
  padding: 20px;
}
.filter-card {
  margin-bottom: 20px;
}
.action-bar {
  text-align: right;
}
.custom-tree-node {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}
.tree-actions {
  visibility: hidden;
}
.el-tree-node:hover .tree-actions {
  visibility: visible;
}
</style>
