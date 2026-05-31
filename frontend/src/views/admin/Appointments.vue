<template>
  <div class="page-container">
    <div class="page-title">教练预约管理</div>
    <div class="search-bar">
      <el-input v-model="query.userName" placeholder="用户" clearable style="width:160px" />
      <el-input v-model="query.coachName" placeholder="教练" clearable style="width:160px" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width:140px">
        <el-option label="待确认" value="待确认" /><el-option label="已确认" value="已确认" />
        <el-option label="已完成" value="已完成" /><el-option label="已取消" value="已取消" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="userName" label="用户" width="120" />
      <el-table-column prop="userPhone" label="手机" width="130" />
      <el-table-column prop="coachName" label="教练" width="120" />
      <el-table-column prop="appointmentTime" label="预约时间" width="170" />
      <el-table-column prop="duration" label="时长(h)" width="90" />
      <el-table-column prop="totalPrice" label="金额" width="100" />
      <el-table-column label="状态" width="100">
        <template slot-scope="{row}"><el-tag :type="{待确认:'warning',已确认:'success',已完成:'info',已取消:'danger'}[row.status]">{{ row.status }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      <el-table-column label="操作" width="220">
        <template slot-scope="{row}">
          <el-button size="mini" type="success" v-if="row.status==='待确认'" @click="confirm(row)">确认</el-button>
          <el-button size="mini" type="primary" v-if="row.status==='已确认'" @click="complete(row)">完成</el-button>
          <el-button size="mini" type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next,total" @current-change="load" style="margin-top:16px;text-align:right;" />
  </div>
</template>

<script>
import { apptApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 10 } } },
  created() { this.load() },
  methods: {
    async load() { const res = await apptApi.page(this.query); this.list = res.data.records; this.total = res.data.total },
    async confirm(row) { await apptApi.confirm(row.id); this.$message.success('已确认'); this.load() },
    async complete(row) { await apptApi.complete(row.id); this.$message.success('已完成'); this.load() },
    del(row) {
      this.$confirm('确认删除?', '提示', { type: 'warning' }).then(async () => {
        await apptApi.delete(row.id); this.$message.success('删除成功'); this.load()
      }).catch(() => {})
    }
  }
}
</script>
