<template>
  <div class="page-container">
    <div class="page-title">选课信息管理</div>
    <div class="search-bar">
      <el-input v-model="query.userName" placeholder="用户" clearable style="width:180px" />
      <el-input v-model="query.courseName" placeholder="课程" clearable style="width:180px" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="userName" label="用户" width="120" />
      <el-table-column prop="courseName" label="课程" />
      <el-table-column prop="coachName" label="教练" width="120" />
      <el-table-column prop="price" label="价格" width="100" />
      <el-table-column label="状态" width="100">
        <template slot-scope="{row}"><el-tag :type="{已选课:'success',已完成:'info',已退课:'warning'}[row.status]">{{ row.status }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="createTime" label="选课时间" width="170" />
      <el-table-column label="操作" width="220">
        <template slot-scope="{row}">
          <el-button size="mini" v-if="row.status==='已选课'" type="primary" @click="complete(row)">完成</el-button>
          <el-button size="mini" v-if="row.status==='已选课'" type="warning" @click="drop(row)">退课</el-button>
          <el-button size="mini" type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next,total" @current-change="load" style="margin-top:16px;text-align:right;" />
  </div>
</template>

<script>
import { selectionApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 10 } } },
  created() { this.load() },
  methods: {
    async load() { const res = await selectionApi.page(this.query); this.list = res.data.records; this.total = res.data.total },
    async drop(row) { await selectionApi.drop(row.id); this.$message.success('已退课'); this.load() },
    async complete(row) { await selectionApi.complete(row.id); this.$message.success('已完成'); this.load() },
    del(row) {
      this.$confirm('确认删除?', '提示', { type: 'warning' }).then(async () => {
        await selectionApi.delete(row.id); this.$message.success('删除成功'); this.load()
      }).catch(() => {})
    }
  }
}
</script>
