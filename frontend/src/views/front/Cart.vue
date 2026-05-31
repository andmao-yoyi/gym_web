<template>
  <div class="front-main">
    <div class="section-title">购物车</div>
    <el-card>
      <el-table :data="list" border v-if="list.length">
        <el-table-column prop="productName" label="商品" />
        <el-table-column prop="price" label="单价" width="100" />
        <el-table-column label="数量" width="160">
          <template slot-scope="{row}">
            <el-input-number v-model="row.quantity" :min="1" :max="999" @change="(v,old)=>update(row,v,old)" />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template slot-scope="{row}">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template slot-scope="{row}"><el-button size="mini" type="danger" @click="del(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="购物车空空如也" />
      <div style="margin-top:20px;display:flex;justify-content:flex-end;align-items:center;gap:20px;" v-if="list.length">
        <span>合计: <b style="color:#f56c6c;font-size:20px;">¥{{ total.toFixed(2) }}</b></span>
        <el-button @click="clear">清空</el-button>
        <el-button type="primary" :disabled="!total" @click="checkout">结算下单</el-button>
      </div>
    </el-card>

    <el-dialog :visible.sync="dialog" title="确认下单" width="480px">
      <div style="margin-bottom:10px;color:#606266;">待支付金额: <b style="color:#f56c6c;">¥{{ total.toFixed(2) }}</b></div>
      <el-form ref="orderForm" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="收货人" prop="receiver"><el-input v-model="form.receiver" maxlength="20" /></el-form-item>
        <el-form-item label="手机" prop="phone"><el-input v-model="form.phone" maxlength="11" /></el-form-item>
        <el-form-item label="地址" prop="address"><el-input type="textarea" v-model="form.address" maxlength="120" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" maxlength="100" /></el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialog=false" :disabled="submitting">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">提交订单</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { cartApi, orderApi } from '../../api'
export default {
  data() {
    return {
      list: [], dialog: false, submitting: false, form: {},
      rules: {
        receiver: [{ required: true, message: '请输入收货人', trigger: 'blur' }],
        phone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
        ],
        address: [{ required: true, message: '请输入收货地址', trigger: 'blur' }]
      }
    }
  },
  computed: {
    total() {
      return this.list.reduce((s, r) => s + Number(r.price || 0) * Number(r.quantity || 0), 0)
    },
    totalQty() { return this.list.reduce((s, r) => s + Number(r.quantity || 0), 0) }
  },
  created() { this.load() },
  methods: {
    async load() { this.list = (await cartApi.list()).data || [] },
    async update(row, v, old) {
      const n = Number(v)
      if (!Number.isInteger(n) || n < 1) { row.quantity = old || 1; return }
      try {
        await cartApi.update({ id: row.id, quantity: n })
      } catch (e) {
        row.quantity = old || 1
      }
    },
    async del(row) { await cartApi.delete(row.id); this.load() },
    async clear() {
      this.$confirm('确认清空购物车?', '提示', { type: 'warning' }).then(async () => {
        await cartApi.clear(); this.load()
      }).catch(() => {})
    },
    checkout() {
      if (!this.total) return this.$message.warning('购物车为空')
      this.form = { receiver: '', phone: '', address: '', remark: '' }
      this.dialog = true
      this.$nextTick(() => this.$refs.orderForm && this.$refs.orderForm.clearValidate())
    },
    submit() {
      this.$refs.orderForm.validate(async valid => {
        if (!valid) return
        if (this.submitting) return
        this.submitting = true
        try {
          const res = await orderApi.create(this.form)
          const id = res && res.data && res.data.id
          this.dialog = false
          this.$message.success('下单成功')
          if (id) { await orderApi.pay(id) }
          this.$router.push('/profile')
        } finally {
          this.submitting = false
        }
      })
    }
  }
}
</script>
