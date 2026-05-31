<template>
  <div class="page-container">
    <div class="page-title">预约取消管理</div>
    <div class="search-bar">
      <el-input v-model="query.userName" placeholder="用户" clearable style="width:160px" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width:140px">
        <el-option label="待审核" value="待审核" /><el-option label="已通过" value="已通过" /><el-option label="已拒绝" value="已拒绝" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="appointmentId" label="预约ID" width="90" />
      <el-table-column prop="userName" label="用户" width="110" />
      <el-table-column prop="coachName" label="教练" width="110" />
      <el-table-column prop="reason" label="取消原因" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template slot-scope="{row}"><el-tag :type="{待审核:'warning',已通过:'success',已拒绝:'danger'}[row.status]">{{ row.status }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="handleRemark" label="处理意见" show-overflow-tooltip />
      <el-table-column label="操作" width="200">
        <template slot-scope="{row}">
          <el-button size="mini" type="success" v-if="row.status==='待审核'" @click="openAudit(row,'已通过')">通过</el-button>
          <el-button size="mini" type="warning" v-if="row.status==='待审核'" @click="openAudit(row,'已拒绝')">拒绝</el-button>
          <el-button size="mini" type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next,total" @current-change="load" style="margin-top:16px;text-align:right;" />

    <el-dialog :visible.sync="dialog" title="处理申请" width="420px">
      <el-input type="textarea" v-model="current.handleRemark" placeholder="处理意见" rows="4" />
      <div slot="footer"><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="audit">提交</el-button></div>
    </el-dialog>
  </div>
</template>

<script>
import { cancelApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 10 }, dialog: false, current: {} } },
  created() { this.load() },
  methods: {
    async load() { const res = await cancelApi.page(this.query); this.list = res.data.records; this.total = res.data.total },
    openAudit(row, status) { this.current = { id: row.id, status, handleRemark: '' }; this.dialog = true },
    async audit() { await cancelApi.audit(this.current); this.$message.success('已处理'); this.dialog = false; this.load() },
    del(row) {
      this.$confirm('确认删除?', '提示', { type: 'warning' }).then(async () => {
        await cancelApi.delete(row.id); this.$message.success('删除成功'); this.load()
      }).catch(() => {})
    }
  }
}
</script>
