<template>
  <div class="page-container">
    <div class="page-title">订单管理</div>
    <div class="search-bar">
      <el-input v-model="query.orderNo" placeholder="订单号" clearable style="width:200px" />
      <el-input v-model="query.userName" placeholder="用户" clearable style="width:160px" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width:140px">
        <el-option v-for="s in ['待付款','已付款','已发货','已完成','已取消']" :key="s" :label="s" :value="s" />
      </el-select>
      <el-date-picker v-model="range" type="datetimerange" value-format="yyyy-MM-dd HH:mm:ss"
        range-separator="~" start-placeholder="开始" end-placeholder="结束" style="width:360px" />
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <el-button type="success" :loading="exporting" @click="exportCsv">导出 CSV</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column prop="userName" label="用户" width="120" />
      <el-table-column prop="totalPrice" label="金额" width="100" />
      <el-table-column prop="receiver" label="收货人" width="110" />
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column prop="address" label="地址" show-overflow-tooltip />
      <el-table-column label="状态" width="110">
        <template slot-scope="{row}"><el-tag :type="{待付款:'warning',已付款:'primary',已发货:'success',已完成:'info',已取消:'danger'}[row.status]">{{ row.status }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" width="170" />
      <el-table-column label="操作" width="260" fixed="right">
        <template slot-scope="{row}">
          <el-button size="mini" @click="detail(row)">明细</el-button>
          <el-button size="mini" type="primary" v-if="row.status==='已付款'" @click="ship(row)">发货</el-button>
          <el-button size="mini" type="success" v-if="row.status==='已发货'" @click="complete(row)">完成</el-button>
          <el-button size="mini" type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next,total" @current-change="load" style="margin-top:16px;text-align:right;" />

    <el-dialog :visible.sync="dialog" title="订单明细" width="700px">
      <el-table :data="items" border>
        <el-table-column prop="productName" label="商品" />
        <el-table-column prop="price" label="单价" width="100" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="subtotal" label="小计" width="120" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import { orderApi } from '../../api'
export default {
  data() { return { list: [], total: 0, range: [], exporting: false, query: { pageNum: 1, pageSize: 10 }, dialog: false, items: [] } },
  created() { this.load() },
  computed: {
    params() {
      const p = { ...this.query }
      if (this.range && this.range.length === 2) { p.startTime = this.range[0]; p.endTime = this.range[1] }
      return p
    }
  },
  methods: {
    async load() { const res = await orderApi.page(this.params); this.list = res.data.records; this.total = res.data.total },
    search() { this.query.pageNum = 1; this.load() },
    reset() { this.query = { pageNum: 1, pageSize: 10 }; this.range = []; this.load() },
    async exportCsv() {
      this.exporting = true
      try {
        await orderApi.export(this.params)
        this.$message.success('已导出')
      } finally { this.exporting = false }
    },
    async detail(row) { const res = await orderApi.detail(row.id); this.items = res.data.items || []; this.dialog = true },
    async ship(row) { await orderApi.ship(row.id); this.$message.success('已发货'); this.load() },
    async complete(row) { await orderApi.complete(row.id); this.$message.success('已完成'); this.load() },
    del(row) {
      this.$confirm('确认删除?', '提示', { type: 'warning' }).then(async () => {
        await orderApi.delete(row.id); this.$message.success('删除成功'); this.load()
      }).catch(() => {})
    }
  }
}
</script>
