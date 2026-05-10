<template>
  <div class="app-container">
    <el-form :model="form" label-width="100px">
      <el-form-item label="关联订单">
        <el-input v-model="form.orderId" type="number" placeholder="请输入订单ID" />
        <el-button size="small" type="text" @click="selectOrder">选择订单</el-button>
      </el-form-item>
    </el-form>

    <el-upload
      class="upload-demo"
      :action="uploadUrl"
      :data="uploadData"
      :headers="uploadHeaders"
      :file-list="fileList"
      :before-upload="beforeUpload"
      :on-success="onUploadSuccess"
      :on-error="onUploadError"
      :multiple="true"
      :accept="acceptTypes"
    >
      <el-button size="small" type="primary">点击上传</el-button>
      <div slot="tip" class="el-upload__tip">支持上传PDF、图片、音频格式文件</div>
    </el-upload>

    <div v-if="uploadedFiles.length > 0" class="uploaded-list">
      <h3>已上传文件</h3>
      <el-table :data="uploadedFiles" border>
        <el-table-column prop="fileName" label="文件名" />
        <el-table-column prop="fileType" label="文件类型" />
        <el-table-column prop="parseStatus" label="解析状态">
          <template slot-scope="scope">
            <el-tag :type="scope.row.parseStatus === '已解析' ? 'success' : 'warning'">
              {{ scope.row.parseStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="上传时间" :formatter="formatDate" />
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button size="small" type="danger" @click="deleteFile(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog title="选择订单" :visible.sync="orderDialogVisible" width="600px">
      <el-input v-model="searchOrderNo" placeholder="搜索订单编号" class="search-input" @keyup.enter="searchOrders" />
      <el-table :data="orderList" border @row-click="selectOrderRow">
        <el-table-column prop="orderNo" label="订单编号" />
        <el-table-column prop="orderStatus" label="订单状态" />
        <el-table-column prop="loanAmount" label="贷款金额" />
        <el-table-column prop="applyTime" label="申请时间" :formatter="formatDate" />
      </el-table>
      <div slot="footer">
        <el-button size="small" @click="orderDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listOrder, getOrderMaterials, deleteMaterial } from '@/api/credit'
import { getToken } from '@/utils/auth'

export default {
  name: 'CreditMaterialUpload',
  data() {
    return {
      form: {
        orderId: ''
      },
      fileList: [],
      uploadedFiles: [],
      uploadUrl: 'http://localhost:9111/BookManager/credit/material/upload',
      acceptTypes: '.pdf,.jpg,.jpeg,.png,.gif,.mp3,.wav,.m4a',
      orderDialogVisible: false,
      searchOrderNo: '',
      orderList: []
    }
  },
  computed: {
    uploadData() {
      return {
        orderId: this.form.orderId
      }
    },
    uploadHeaders() {
      return {
        'X-Token': getToken()
      }
    }
  },
  mounted() {
    if (this.form.orderId) {
      this.loadMaterials()
    }
  },
  methods: {
    beforeUpload(file) {
      if (!this.form.orderId) {
        this.$message.warning('请先选择订单')
        return false
      }
      const isAllowed = this.acceptTypes.includes(file.name.substring(file.name.lastIndexOf('.')))
      if (!isAllowed) {
        this.$message.error('只能上传PDF、图片、音频格式文件')
        return false
      }
      return true
    },
    onUploadSuccess(response, file) {
      if (response.status === 200) {
        this.$message.success('文件上传成功')
        this.loadMaterials()
      } else {
        this.$message.error(response.message || '上传失败')
      }
      this.fileList = []
    },
    onUploadError(error) {
      this.$message.error('上传失败')
    },
    loadMaterials() {
      if (this.form.orderId) {
        getOrderMaterials(this.form.orderId).then(res => {
          this.uploadedFiles = res.data
        })
      }
    },
    selectOrder() {
      this.orderDialogVisible = true
      this.searchOrders()
    },
    searchOrders() {
      listOrder({ orderNo: this.searchOrderNo }).then(res => {
        this.orderList = (res.data && res.data.data) || []
      })
    },
    selectOrderRow(row) {
      this.form.orderId = row.orderId
      this.orderDialogVisible = false
      this.loadMaterials()
    },
    deleteFile(row) {
      this.$confirm('确定删除该文件吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteMaterial(row.fileId).then(() => {
          this.$message.success('删除成功')
          this.loadMaterials()
        }).catch(() => {
          this.$message.error('删除失败')
        })
      })
    },
    formatDate(date) {
      return date ? new Date(date).toLocaleString() : '-'
    }
  }
}
</script>

<style scoped>
.upload-demo {
  margin: 20px 0;
}

.search-input {
  margin-bottom: 20px;
  width: 100%;
}

.uploaded-list {
  margin-top: 30px;
}

.uploaded-list h3 {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
}
</style>