<template>
  <div class="page-container">
    <div class="page-title">商品类型管理</div>
    <div class="search-bar">
      <el-input v-model="query.name" placeholder="名称" clearable style="width:180px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openAdd">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="类型名" />
      <el-table-column prop="sort" label="排序" width="100" />
      <el-table-column label="操作" width="180">
        <template slot-scope="{row}">
          <el-button size="mini" @click="edit(row)">编辑</el-button>
          <el-button size="mini" type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next,total" @current-change="load" style="margin-top:16px;text-align:right;" />

    <el-dialog :visible.sync="dialog" :title="form.id ? '编辑类型' : '新增类型'" width="400px">
      <el-form :model="form" label-width="70px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      </el-form>
      <div slot="footer"><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">确定</el-button></div>
    </el-dialog>
  </div>
</template>

<script>
import { productTypeApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 10 }, dialog: false, form: {} } },
  created() { this.load() },
  methods: {
    async load() { const res = await productTypeApi.page(this.query); this.list = res.data.records; this.total = res.data.total },
    openAdd() { this.form = { sort: 0 }; this.dialog = true },
    edit(row) { this.form = { ...row }; this.dialog = true },
    async save() {
      if (this.form.id) await productTypeApi.update(this.form)
      else await productTypeApi.add(this.form)
      this.$message.success('操作成功'); this.dialog = false; this.load()
    },
    del(row) {
      this.$confirm('确认删除?', '提示', { type: 'warning' }).then(async () => {
        await productTypeApi.delete(row.id); this.$message.success('删除成功'); this.load()
      }).catch(() => {})
    }
  }
}
</script>
