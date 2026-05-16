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
      :limit="10"
      :on-exceed="handleExceed"
      drag
    >
      <i class="el-icon-upload"></i>
      <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
      <div class="el-upload__tip" slot="tip">
        <span>支持上传PDF、图片（JPG/PNG/GIF）、音频（MP3/WAV/M4A）格式文件</span>
        <span class="size-limit">单个文件不超过50MB</span>
      </div>
    </el-upload>

    <div v-if="uploadedFiles.length > 0" class="uploaded-list">
      <h3>已上传文件</h3>
      <el-table :data="uploadedFiles" border>
        <el-table-column prop="fileName" label="文件名" />
        <el-table-column prop="fileType" label="文件类型" />
        <el-table-column prop="fileSize" label="文件大小" :formatter="formatFileSize" />
        <el-table-column prop="parseStatus" label="解析状态">
          <template slot-scope="scope">
            <el-tag :type="scope.row.parseStatus === '已解析' ? 'success' : scope.row.parseStatus === '解析中' ? 'info' : 'warning'">
              {{ scope.row.parseStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="上传时间" :formatter="formatDate" />
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button size="small" type="primary" @click="previewFile(scope.row)" :disabled="!isPreviewable(scope.row)">预览</el-button>
            <el-button size="small" type="success" @click="parseFile(scope.row)" :disabled="scope.row.parseStatus === '解析中'">解析</el-button>
            <el-button size="small" type="danger" @click="deleteFile(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog title="文件预览" :visible.sync="previewVisible" width="800px" append-to-body>
      <div class="preview-content">
        <div v-if="previewType === 'image'" class="image-preview">
          <img :src="previewUrl" alt="图片预览" />
        </div>
        <div v-else-if="previewType === 'pdf'" class="pdf-preview">
          <embed :src="previewUrl" type="application/pdf" width="100%" height="500px" />
        </div>
        <div v-else-if="previewType === 'audio'" class="audio-preview">
          <audio :src="previewUrl" controls style="width: 100%;" />
        </div>
        <div v-else class="other-preview">
          <p>不支持该文件类型预览</p>
          <p>文件名：{{ currentPreviewFile ? currentPreviewFile.fileName : '' }}</p>
        </div>
      </div>
    </el-dialog>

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
import { listOrder, getOrderMaterials, deleteMaterial, parseMaterial } from '@/api/credit'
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
      maxFileSize: 50 * 1024 * 1024,
      orderDialogVisible: false,
      searchOrderNo: '',
      orderList: [],
      previewVisible: false,
      previewUrl: '',
      previewType: '',
      currentPreviewFile: null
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

      const ext = file.name.substring(file.name.lastIndexOf('.')).toLowerCase()
      const isAllowed = this.acceptTypes.includes(ext)
      if (!isAllowed) {
        this.$message.error('只能上传PDF、图片、音频格式文件')
        return false
      }

      if (file.size > this.maxFileSize) {
        this.$message.error('文件大小不能超过50MB')
        return false
      }

      return true
    },
    handleExceed(files, fileList) {
      this.$message.warning(`最多只能上传10个文件，当前已选择${files.length + fileList.length}个`)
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
    isPreviewable(row) {
      const previewableTypes = ['图片', 'PDF']
      return previewableTypes.includes(row.fileType)
    },
    previewFile(row) {
      this.currentPreviewFile = row
      const ext = row.fileName.substring(row.fileName.lastIndexOf('.')).toLowerCase()
      
      if (['.jpg', '.jpeg', '.png', '.gif'].includes(ext)) {
        this.previewType = 'image'
        this.previewUrl = `/files/${row.fileName}`
      } else if (ext === '.pdf') {
        this.previewType = 'pdf'
        this.previewUrl = `/files/${row.fileName}`
      } else if (['.mp3', '.wav', '.m4a'].includes(ext)) {
        this.previewType = 'audio'
        this.previewUrl = `/files/${row.fileName}`
      } else {
        this.previewType = 'other'
      }
      
      this.previewVisible = true
    },
    parseFile(row) {
      const index = this.uploadedFiles.findIndex(f => f.fileId === row.fileId)
      if (index > -1) {
        this.uploadedFiles[index].parseStatus = '解析中'
      }
      
      parseMaterial(row.fileId).then(res => {
        if (res.status === 200) {
          this.$message.success('解析成功')
          this.loadMaterials()
        } else {
          if (index > -1) {
            this.uploadedFiles[index].parseStatus = '待解析'
          }
          this.$message.error(res.message || '解析失败')
        }
      }).catch(() => {
        if (index > -1) {
          this.uploadedFiles[index].parseStatus = '待解析'
        }
        this.$message.error('解析失败')
      })
    },
    formatDate(date) {
      return date ? new Date(date).toLocaleString() : '-'
    },
    formatFileSize(size) {
      if (!size) return '-'
      if (size < 1024) return size + ' B'
      if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
      return (size / (1024 * 1024)).toFixed(2) + ' MB'
    }
  }
}
</script>

<style scoped>
.upload-demo {
  margin: 20px 0;
}

.upload-demo .el-upload {
  border: 2px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.upload-demo .el-upload:hover {
  border-color: #409EFF;
}

.upload-demo .el-icon-upload {
  font-size: 28px;
  color: #999;
  margin-bottom: 10px;
}

.upload-demo .el-upload__text {
  color: #666;
}

.size-limit {
  display: block;
  margin-top: 5px;
  color: #999;
  font-size: 12px;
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

.preview-content {
  padding: 20px;
}

.image-preview img {
  max-width: 100%;
  max-height: 500px;
  object-fit: contain;
}

.pdf-preview {
  height: 500px;
}

.audio-preview {
  margin-top: 20px;
}

.other-preview {
  text-align: center;
  padding: 50px;
}
</style>