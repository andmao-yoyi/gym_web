<template>
  <div class="front-main">
    <div class="section-title">健身器材</div>
    <div style="margin-bottom:16px;">
      <el-input v-model="query.name" placeholder="搜索器材" clearable style="width:220px" @keyup.enter.native="load" />
      <el-button type="primary" @click="load" style="margin-left:8px;">搜索</el-button>
    </div>
    <div class="card-list">
      <div v-for="e in list" :key="e.id" class="card-item" @click="openRent(e)">
        <div class="cover"><i class="el-icon-s-platform" style="font-size:48px;"></i></div>
        <div class="body">
          <div class="title">{{ e.name }}</div>
          <div class="meta">{{ e.category }} · 库存 {{ e.stock }}</div>
          <div class="price">¥{{ e.rentPrice }}/天</div>
        </div>
      </div>
    </div>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next" @current-change="load" style="margin-top:20px;text-align:center;" />

    <el-dialog :visible.sync="dialog" title="申请租借" width="440px" v-if="current">
      <el-form :model="form" label-width="80px">
        <el-form-item label="器材">{{ current.name }}</el-form-item>
        <el-form-item label="单价/天">¥{{ current.rentPrice }}</el-form-item>
        <el-form-item label="开始日"><el-date-picker v-model="form.startDate" type="date" value-format="yyyy-MM-dd" /></el-form-item>
        <el-form-item label="租借天数"><el-input-number v-model="form.days" :min="1" /></el-form-item>
        <el-form-item label="备注"><el-input type="textarea" v-model="form.remark" /></el-form-item>
      </el-form>
      <div slot="footer"><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="submit">提交</el-button></div>
    </el-dialog>
  </div>
</template>

<script>
import { frontApi, rentalApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 8, name: '' }, dialog: false, current: null, form: { days: 1 } } },
  created() { this.load() },
  methods: {
    async load() { const res = await frontApi.equipmentPage(this.query); this.list = res.data.records; this.total = res.data.total },
    openRent(e) {
      if (!this.$store.state.user) { this.$message.warning('请先登录'); return this.$router.push('/login') }
      this.current = e; this.form = { equipmentId: e.id, days: 1, startDate: new Date().toISOString().slice(0,10) }; this.dialog = true
    },
    async submit() { await rentalApi.apply(this.form); this.$message.success('已提交申请'); this.dialog = false }
  }
}
</script>
