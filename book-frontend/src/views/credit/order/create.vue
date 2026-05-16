<template>
  <div class="app-container">
    <el-card>
      <div slot="header" class="clearfix">
        <span>{{ form.orderId ? '编辑订单' : '新增订单' }}</span>
      </div>
      
      <el-form :model="form" label-width="120px" ref="form" :rules="rules">
        <el-tabs type="card" v-model="activeTab">
          <el-tab-pane label="借款人信息" name="borrower">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入姓名"></el-input>
            </el-form-item>
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="form.idCard" placeholder="请输入身份证号"></el-input>
            </el-form-item>
            <el-form-item label="联系方式" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号码"></el-input>
            </el-form-item>
            <el-form-item label="年收入(元)" prop="annualIncome">
              <el-input v-model="form.annualIncome" type="number" placeholder="请输入年收入"></el-input>
            </el-form-item>
            <el-form-item label="负债总额(元)" prop="totalDebt">
              <el-input v-model="form.totalDebt" type="number" placeholder="请输入负债总额"></el-input>
            </el-form-item>
            <el-form-item label="职业类型">
              <el-select v-model="form.occupation" placeholder="请选择职业类型">
                <el-option label="公务员" value="公务员"></el-option>
                <el-option label="事业单位" value="事业单位"></el-option>
                <el-option label="企业员工" value="企业员工"></el-option>
                <el-option label="个体工商户" value="个体工商户"></el-option>
                <el-option label="自由职业" value="自由职业"></el-option>
                <el-option label="其他" value="其他"></el-option>
              </el-select>
            </el-form-item>
          </el-tab-pane>
          
          <el-tab-pane label="贷款信息" name="loan">
            <el-form-item label="贷款金额(元)" prop="loanAmount">
              <el-input v-model="form.loanAmount" type="number" placeholder="请输入贷款金额"></el-input>
            </el-form-item>
            <el-form-item label="贷款期限(月)" prop="loanTerm">
              <el-select v-model="form.loanTerm">
                <el-option :label="'3个月'" :value="3"></el-option>
                <el-option :label="'6个月'" :value="6"></el-option>
                <el-option :label="'12个月'" :value="12"></el-option>
                <el-option :label="'24个月'" :value="24"></el-option>
                <el-option :label="'36个月'" :value="36"></el-option>
                <el-option :label="'48个月'" :value="48"></el-option>
                <el-option :label="'60个月'" :value="60"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="利率(%)" prop="interestRate">
              <el-input v-model="form.interestRate" type="number" step="0.01" placeholder="请输入利率"></el-input>
            </el-form-item>
            <el-form-item label="担保方式">
              <el-select v-model="form.guaranteeType" placeholder="请选择担保方式">
                <el-option label="信用担保" value="信用担保"></el-option>
                <el-option label="抵押担保" value="抵押担保"></el-option>
                <el-option label="质押担保" value="质押担保"></el-option>
                <el-option label="保证担保" value="保证担保"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="备注">
              <el-input type="textarea" v-model="form.remark" rows="3" placeholder="请输入备注信息"></el-input>
            </el-form-item>
          </el-tab-pane>
          
          <el-tab-pane label="附件材料" name="material">
            <div class="upload-section">
              <el-upload
                class="upload-demo"
                :action="uploadUrl"
                :data="uploadData"
                :headers="uploadHeaders"
                :file-list="fileList"
                :before-upload="beforeUpload"
                :on-success="onUploadSuccess"
                :on-error="onUploadError"
                :on-preview="handlePreview"
                :on-remove="handleRemove"
                :multiple="true"
                :accept="acceptTypes"
                :limit="10"
                :on-exceed="handleExceed">
                <el-button size="small" type="primary">点击上传</el-button>
                <div slot="tip" class="el-upload__tip">支持上传PDF、图片格式文件，最多上传10个文件</div>
              </el-upload>
            </div>
            
            <div v-if="uploadedFiles.length > 0" class="uploaded-list">
              <h4>已上传文件</h4>
              <el-table :data="uploadedFiles" border style="width: 100%">
                <el-table-column prop="fileName" label="文件名"></el-table-column>
                <el-table-column prop="fileType" label="文件类型" width="100"></el-table-column>
                <el-table-column prop="parseStatus" label="解析状态" width="100">
                  <template slot-scope="scope">
                    <el-tag :type="scope.row.parseStatus === '已解析' ? 'success' : 'warning'">
                      {{ scope.row.parseStatus }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createTime" label="上传时间" width="180"></el-table-column>
                <el-table-column label="操作" width="100">
                  <template slot-scope="scope">
                    <el-button size="mini" type="danger" @click="deleteUploadedFile(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-tab-pane>
        </el-tabs>

        <div class="btn-container">
          <el-button size="small" @click="goBack">取消</el-button>
          <el-button size="small" type="primary" @click="handleSubmit">提交</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { createOrder, updateOrder, getOrderDetail, getOrderMaterials, deleteMaterial } from '@/api/credit'
import { getToken } from '@/utils/auth'
import { mapGetters } from 'vuex'

export default {
  name: 'CreditOrderCreate',
  data() {
    return {
      activeTab: 'borrower',
      form: {
        orderId: '',
        name: '',
        idCard: '',
        phone: '',
        annualIncome: '',
        totalDebt: '',
        occupation: '',
        loanAmount: '',
        loanTerm: '',
        interestRate: '',
        guaranteeType: '',
        remark: '',
        userId: ''
      },
      rules: {
        name: [
          { required: true, message: '请输入姓名', trigger: 'blur' }
        ],
        loanAmount: [
          { required: true, message: '请输入贷款金额', trigger: 'blur' },
          { validator: (rule, value, callback) => {
            if (value && parseFloat(value) > 0) {
              callback()
            } else {
              callback(new Error('贷款金额必须大于0'))
            }
          }, trigger: 'blur' }
        ],
        loanTerm: [
          { required: true, message: '请选择贷款期限', trigger: 'blur' }
        ],
        idCard: [
          { validator: this.validateIdCard, trigger: 'blur' }
        ],
        phone: [
          { validator: this.validatePhone, trigger: 'blur' }
        ],
        annualIncome: [
          { validator: (rule, value, callback) => {
            if (!value || parseFloat(value) >= 0) {
              callback()
            } else {
              callback(new Error('年收入不能为负数'))
            }
          }, trigger: 'blur' }
        ],
        totalDebt: [
          { validator: (rule, value, callback) => {
            if (!value || parseFloat(value) >= 0) {
              callback()
            } else {
              callback(new Error('负债不能为负数'))
            }
          }, trigger: 'blur' }
        ],
        interestRate: [
          { validator: (rule, value, callback) => {
            if (!value) {
              callback()
            } else {
              const rate = parseFloat(value)
              if (rate >= 0 && rate <= 100) {
                callback()
              } else {
                callback(new Error('利率必须在0-100之间'))
              }
            }
          }, trigger: 'blur' }
        ]
      },
      fileList: [],
      uploadedFiles: [],
      uploadUrl: process.env.VUE_APP_BASE_API + '/credit/material/upload',
      acceptTypes: '.pdf,.jpg,.jpeg,.png,.gif'
    }
  },
  computed: {
    ...mapGetters(['userId']),
    uploadData() {
      return {
        orderId: this.form.orderId
      }
    },
    uploadHeaders() {
      return {
        'Authorization': 'Bearer ' + getToken()
      }
    }
  },
  mounted() {
    const id = this.$route.query.id
    if (id) {
      this.form.orderId = id
      this.loadOrderDetail(id)
    }
    this.form.userId = this.userId
  },
  methods: {
    loadOrderDetail(id) {
      getOrderDetail(id).then(res => {
        const data = res.data
        this.form.orderId = data.order.orderId
        this.form.loanAmount = data.order.loanAmount
        this.form.loanTerm = data.order.loanTerm
        this.form.interestRate = data.order.interestRate
        this.form.guaranteeType = data.order.guaranteeType
        this.form.remark = data.order.remark
        
        if (data.borrower) {
          this.form.name = data.borrower.name
          this.form.idCard = data.borrower.idCard
          this.form.phone = data.borrower.phone
          this.form.annualIncome = data.borrower.annualIncome
          this.form.totalDebt = data.borrower.totalDebt
          this.form.occupation = data.borrower.occupation
        }
        
        if (data.materials && data.materials.length > 0) {
          this.uploadedFiles = data.materials
        }
      })
    },
    validateIdCard(rule, value, callback) {
      if (!value) {
        callback()
        return
      }
      const reg = /^\d{17}[\dXx]$/
      if (!reg.test(value)) {
        callback(new Error('请输入正确的身份证号'))
      } else {
        callback()
      }
    },
    validatePhone(rule, value, callback) {
      if (!value) {
        callback()
        return
      }
      const reg = /^1[3-9]\d{9}$/
      if (!reg.test(value)) {
        callback(new Error('请输入正确的手机号码'))
      } else {
        callback()
      }
    },
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          this.form.userId = this.userId
          const api = this.form.orderId ? updateOrder : createOrder
          api(this.form).then(res => {
            if (res && res.status === 200) {
              this.$message.success(res.message || (this.form.orderId ? '订单修改成功' : '订单创建成功'))
              if (!this.form.orderId && res.data && res.data.orderId) {
                this.form.orderId = res.data.orderId
                this.activeTab = 'material'
              } else {
                this.$router.push('/credit/order/list')
              }
            } else {
              this.$message.error((res && res.message) || '操作失败')
            }
          }).catch(() => {
            this.$message.error('操作失败')
          })
        }
      })
    },
    goBack() {
      this.$router.push('/credit/order/list')
    },
    beforeUpload(file) {
      if (!this.form.orderId) {
        this.$message.warning('请先保存订单后再上传附件')
        return false
      }
      const isAllowed = this.acceptTypes.includes(file.name.substring(file.name.lastIndexOf('.')).toLowerCase())
      if (!isAllowed) {
        this.$message.error('只支持PDF、图片格式文件')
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
    handlePreview(file) {
      console.log('预览文件:', file)
    },
    handleRemove(file) {
      console.log('移除文件:', file)
    },
    handleExceed(files, fileList) {
      this.$message.warning('当前限制选择 10 个文件')
    },
    loadMaterials() {
      if (this.form.orderId) {
        getOrderMaterials(this.form.orderId).then(res => {
          this.uploadedFiles = res.data || []
        })
      }
    },
    deleteUploadedFile(row) {
      this.$confirm('确定删除该文件吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteMaterial(row.fileId).then(res => {
          this.$message.success('删除成功')
          this.loadMaterials()
        }).catch(() => {
          this.$message.error('删除失败')
        })
      })
    }
  }
}
</script>

<style scoped>
.btn-container {
  margin-top: 30px;
  text-align: right;
}
.upload-section {
  margin: 20px 0;
}
.uploaded-list {
  margin-top: 30px;
}
.uploaded-list h4 {
  margin-bottom: 15px;
}
</style>
