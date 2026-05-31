<template>
  <div class="page-container">
    <div class="page-title">评分信息管理</div>
    <div class="search-bar">
      <el-select v-model="query.targetType" placeholder="类型" clearable style="width:140px">
        <el-option label="教练" value="coach" />
        <el-option label="课程" value="course" />
        <el-option label="商品" value="product" />
      </el-select>
      <el-input v-model="query.targetName" placeholder="对象名称" clearable style="width:180px" />
      <el-input v-model="query.userName" placeholder="评价人" clearable style="width:160px" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="评分类型" width="100">
        <template slot-scope="{row}">
          <el-tag>{{ {coach:'教练',course:'课程',product:'商品'}[row.targetType] || row.targetType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="targetName" label="对象" />
      <el-table-column prop="userName" label="评价人" width="120" />
      <el-table-column label="评分" width="140">
        <template slot-scope="{row}"><el-rate v-model="row.score" disabled /></template>
      </el-table-column>
      <el-table-column prop="content" label="评价内容" show-overflow-tooltip />
      <el-table-column prop="createTime" label="时间" width="170" />
      <el-table-column label="操作" width="90" v-if="isAdmin">
        <template slot-scope="{row}">
          <el-button size="mini" type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next,total" @current-change="load" style="margin-top:16px;text-align:right;" />
  </div>
</template>

<script>
import { ratingApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 10 } } },
  computed: { isAdmin() { return this.$store.state.user && this.$store.state.user.role === 'admin' } },
  created() { this.load() },
  methods: {
    async load() { const res = await ratingApi.page(this.query); this.list = res.data.records; this.total = res.data.total },
    del(row) {
      this.$confirm('确认删除?', '提示', { type: 'warning' }).then(async () => {
        await ratingApi.delete(row.id); this.$message.success('删除成功'); this.load()
      }).catch(() => {})
    }
  }
}
</script>
