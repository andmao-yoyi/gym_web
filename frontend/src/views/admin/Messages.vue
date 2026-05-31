<template>
  <div class="page-container">
    <div class="page-title">在线留言管理</div>
    <div class="search-bar">
      <el-input v-model="query.userName" placeholder="用户名" clearable style="width:180px" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="userName" label="用户" width="120" />
      <el-table-column prop="content" label="留言内容" show-overflow-tooltip />
      <el-table-column prop="reply" label="回复" show-overflow-tooltip />
      <el-table-column prop="createTime" label="时间" width="170" />
      <el-table-column label="操作" width="180">
        <template slot-scope="{row}">
          <el-button size="mini" @click="openReply(row)">回复</el-button>
          <el-button size="mini" type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next,total" @current-change="load" style="margin-top:16px;text-align:right;" />

    <el-dialog :visible.sync="dialog" title="回复留言" width="500px">
      <p>{{ current.content }}</p>
      <el-input type="textarea" v-model="current.reply" rows="4" />
      <div slot="footer"><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">提交</el-button></div>
    </el-dialog>
  </div>
</template>

<script>
import { messageApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 10, userName: '' }, dialog: false, current: {} } },
  created() { this.load() },
  methods: {
    async load() { const res = await messageApi.page(this.query); this.list = res.data.records; this.total = res.data.total },
    openReply(row) { this.current = { ...row }; this.dialog = true },
    async save() { await messageApi.reply(this.current); this.$message.success('已回复'); this.dialog = false; this.load() },
    del(row) {
      this.$confirm('确认删除?', '提示', { type: 'warning' }).then(async () => {
        await messageApi.delete(row.id); this.$message.success('删除成功'); this.load()
      }).catch(() => {})
    }
  }
}
</script>
