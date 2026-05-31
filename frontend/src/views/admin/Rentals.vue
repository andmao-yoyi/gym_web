<template>
  <div class="page-container">
    <div class="page-title">器材租借管理</div>
    <div class="search-bar">
      <el-input v-model="query.userName" placeholder="用户" clearable style="width:180px" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width:140px">
        <el-option label="待审核" value="待审核" /><el-option label="已通过" value="已通过" />
        <el-option label="已拒绝" value="已拒绝" /><el-option label="已归还" value="已归还" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="userName" label="用户" />
      <el-table-column prop="equipmentName" label="器材" />
      <el-table-column prop="days" label="天数" width="80" />
      <el-table-column prop="totalPrice" label="总价" width="90" />
      <el-table-column prop="startDate" label="开始日" width="110" />
      <el-table-column prop="endDate" label="结束日" width="110" />
      <el-table-column label="状态" width="100">
        <template slot-scope="{row}"><el-tag :type="color(row.status)">{{ row.status }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template slot-scope="{row}">
          <el-button size="mini" type="success" v-if="row.status==='待审核'" @click="audit(row,'已通过')">通过</el-button>
          <el-button size="mini" type="warning" v-if="row.status==='待审核'" @click="audit(row,'已拒绝')">拒绝</el-button>
          <el-button size="mini" type="primary" v-if="row.status==='已通过'" @click="returnIt(row)">归还</el-button>
          <el-button size="mini" type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next,total" @current-change="load" style="margin-top:16px;text-align:right;" />
  </div>
</template>

<script>
import { rentalApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 10 } } },
  created() { this.load() },
  methods: {
    color(s) { return { '待审核':'warning','已通过':'success','已拒绝':'danger','已归还':'info' }[s] || '' },
    async load() { const res = await rentalApi.page(this.query); this.list = res.data.records; this.total = res.data.total },
    async audit(row, status) { await rentalApi.audit({ id: row.id, status, remark: row.remark }); this.$message.success('已处理'); this.load() },
    async returnIt(row) { await rentalApi.returnRental(row.id); this.$message.success('已归还'); this.load() },
    del(row) {
      this.$confirm('确认删除?', '提示', { type: 'warning' }).then(async () => {
        await rentalApi.delete(row.id); this.$message.success('删除成功'); this.load()
      }).catch(() => {})
    }
  }
}
</script>
