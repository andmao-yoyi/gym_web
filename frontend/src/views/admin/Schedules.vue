<template>
  <div class="page-container">
    <div class="page-title">调课申请管理</div>
    <div class="search-bar">
      <el-input v-model="query.courseName" placeholder="课程" clearable style="width:180px" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width:140px">
        <el-option label="待审核" value="待审核" /><el-option label="已通过" value="已通过" /><el-option label="已拒绝" value="已拒绝" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openAdd" v-if="isCoach">发起调课申请</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="courseName" label="课程" />
      <el-table-column prop="coachName" label="教练" width="110" />
      <el-table-column prop="oldTime" label="原时间" width="170" />
      <el-table-column prop="newTime" label="新时间" width="170" />
      <el-table-column prop="reason" label="原因" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template slot-scope="{row}"><el-tag :type="{待审核:'warning',已通过:'success',已拒绝:'danger'}[row.status]">{{ row.status }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template slot-scope="{row}">
          <el-button size="mini" type="success" v-if="row.status==='待审核' && isAdmin" @click="openAudit(row,'已通过')">通过</el-button>
          <el-button size="mini" type="warning" v-if="row.status==='待审核' && isAdmin" @click="openAudit(row,'已拒绝')">拒绝</el-button>
          <el-button size="mini" type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next,total" @current-change="load" style="margin-top:16px;text-align:right;" />

    <el-dialog :visible.sync="addDialog" title="发起调课申请" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="课程">
          <el-select v-model="form.courseId" filterable placeholder="选择课程" style="width:100%">
            <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="新时间">
          <el-date-picker v-model="form.newTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" />
        </el-form-item>
        <el-form-item label="原因"><el-input type="textarea" v-model="form.reason" rows="3" /></el-form-item>
      </el-form>
      <div slot="footer"><el-button @click="addDialog=false">取消</el-button><el-button type="primary" @click="apply">提交</el-button></div>
    </el-dialog>

    <el-dialog :visible.sync="auditDialog" title="审核" width="420px">
      <el-input type="textarea" v-model="current.handleRemark" rows="4" placeholder="处理意见" />
      <div slot="footer"><el-button @click="auditDialog=false">取消</el-button><el-button type="primary" @click="audit">提交</el-button></div>
    </el-dialog>
  </div>
</template>

<script>
import { scheduleApi, courseApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 10 }, addDialog: false, form: {}, auditDialog: false, current: {}, courses: [] } },
  computed: {
    isAdmin() { return this.$store.state.user && this.$store.state.user.role === 'admin' },
    isCoach() { return this.$store.state.user && this.$store.state.user.role === 'coach' }
  },
  async created() {
    this.courses = (await courseApi.page({ pageSize: 100 })).data.records || []
    this.load()
  },
  methods: {
    async load() { const res = await scheduleApi.page(this.query); this.list = res.data.records; this.total = res.data.total },
    openAdd() { this.form = {}; this.addDialog = true },
    async apply() { await scheduleApi.apply(this.form); this.$message.success('已提交'); this.addDialog = false; this.load() },
    openAudit(row, status) { this.current = { id: row.id, status, handleRemark: '' }; this.auditDialog = true },
    async audit() { await scheduleApi.audit(this.current); this.$message.success('已处理'); this.auditDialog = false; this.load() },
    del(row) {
      this.$confirm('确认删除?', '提示', { type: 'warning' }).then(async () => {
        await scheduleApi.delete(row.id); this.$message.success('删除成功'); this.load()
      }).catch(() => {})
    }
  }
}
</script>
