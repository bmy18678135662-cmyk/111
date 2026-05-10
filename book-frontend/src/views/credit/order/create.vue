<template>
  <div class="app-container">
    <el-form :model="form" label-width="120px" ref="form" :rules="rules">
      <el-tabs type="card">
        <el-tab-pane label="借款人信息" name="borrower">
          <el-form-item label="姓名" prop="name">
            <el-input v-model="form.name" placeholder="请输入姓名" />
          </el-form-item>
          <el-form-item label="身份证号" prop="idCard">
            <el-input v-model="form.idCard" placeholder="请输入身份证号" />
          </el-form-item>
          <el-form-item label="联系方式" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号码" />
          </el-form-item>
          <el-form-item label="年收入(元)" prop="annualIncome">
            <el-input v-model="form.annualIncome" type="number" placeholder="请输入年收入" />
          </el-form-item>
          <el-form-item label="负债总额(元)" prop="totalDebt">
            <el-input v-model="form.totalDebt" type="number" placeholder="请输入负债总额" />
          </el-form-item>
          <el-form-item label="职业类型">
            <el-select v-model="form.occupation" placeholder="请选择职业类型">
              <el-option label="公务员" value="公务员" />
              <el-option label="事业单位" value="事业单位" />
              <el-option label="企业员工" value="企业员工" />
              <el-option label="个体工商户" value="个体工商户" />
              <el-option label="自由职业" value="自由职业" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
        </el-tab-pane>
        <el-tab-pane label="贷款信息" name="loan">
          <el-form-item label="贷款金额(元)" prop="loanAmount">
            <el-input v-model="form.loanAmount" type="number" placeholder="请输入贷款金额" />
          </el-form-item>
          <el-form-item label="贷款期限(月)" prop="loanTerm">
            <el-select v-model="form.loanTerm">
              <el-option :label="'3个月'" :value="3" />
              <el-option :label="'6个月'" :value="6" />
              <el-option :label="'12个月'" :value="12" />
              <el-option :label="'24个月'" :value="24" />
              <el-option :label="'36个月'" :value="36" />
              <el-option :label="'48个月'" :value="48" />
              <el-option :label="'60个月'" :value="60" />
            </el-select>
          </el-form-item>
          <el-form-item label="利率(%)" prop="interestRate">
            <el-input v-model="form.interestRate" type="number" step="0.01" placeholder="请输入利率" />
          </el-form-item>
          <el-form-item label="担保方式">
            <el-select v-model="form.guaranteeType" placeholder="请选择担保方式">
              <el-option label="信用担保" value="信用担保" />
              <el-option label="抵押担保" value="抵押担保" />
              <el-option label="质押担保" value="质押担保" />
              <el-option label="保证担保" value="保证担保" />
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input type="textarea" v-model="form.remark" rows="3" placeholder="请输入备注信息" />
          </el-form-item>
        </el-tab-pane>
      </el-tabs>

      <div class="btn-container">
        <el-button size="small" @click="goBack">取消</el-button>
        <el-button size="small" type="primary" @click="handleSubmit">提交</el-button>
      </div>
    </el-form>
  </div>
</template>

<script>
import { createOrder, updateOrder, getOrderDetail } from '@/api/credit'

export default {
  name: 'CreditOrderCreate',
  data() {
    return {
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
        remark: ''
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
      }
    }
  },
  mounted() {
    const id = this.$route.query.id
    if (id) {
      this.form.orderId = id
      this.loadOrderDetail(id)
    }
  },
  methods: {
    loadOrderDetail(id) {
      getOrderDetail(id).then(res => {
        const data = res.data
        this.form = {
          orderId: data.orderId,
          loanAmount: data.loanAmount,
          loanTerm: data.loanTerm,
          interestRate: data.interestRate,
          remark: data.remark
        }
        if (data.borrower) {
          this.form.name = data.borrower.name
          this.form.idCard = data.borrower.idCard
          this.form.phone = data.borrower.phone
          this.form.annualIncome = data.borrower.annualIncome
          this.form.totalDebt = data.borrower.totalDebt
          this.form.occupation = data.borrower.occupation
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
          const api = this.form.orderId ? updateOrder : createOrder
          api(this.form).then(res => {
            if (res && res.status === 200) {
              this.$message.success(res.message || (this.form.orderId ? '订单修改成功' : '订单创建成功'))
              this.$router.push('/credit/order/list')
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
    }
  }
}
</script>

<style scoped>
.btn-container {
  margin-top: 30px;
  text-align: right;
}
</style>