<template>
  <div class="page-container">
    <div class="page-title">健身器材管理</div>
    <div class="search-bar">
      <el-input v-model="query.name" placeholder="名称" clearable style="width:180px" />
      <el-input v-model="query.category" placeholder="分类" clearable style="width:160px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openAdd">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="category" label="分类" width="120" />
      <el-table-column prop="rentPrice" label="租借价(元/天)" width="130" />
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column label="状态" width="90">
        <template slot-scope="{row}"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '下架' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template slot-scope="{row}">
          <el-button size="mini" @click="edit(row)">编辑</el-button>
          <el-button size="mini" type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next,total" @current-change="load" style="margin-top:16px;text-align:right;" />

    <el-dialog :visible.sync="dialog" :title="form.id ? '编辑器材' : '新增器材'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="分类"><el-input v-model="form.category" /></el-form-item>
        <el-form-item label="租借价"><el-input-number v-model="form.rentPrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item>
        <el-form-item label="封面"><el-input v-model="form.cover" placeholder="图片地址" /></el-form-item>
        <el-form-item label="描述"><el-input type="textarea" v-model="form.description" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <div slot="footer"><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">确定</el-button></div>
    </el-dialog>
  </div>
</template>

<script>
import { equipmentApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 10 }, dialog: false, form: {} } },
  created() { this.load() },
  methods: {
    async load() { const res = await equipmentApi.page(this.query); this.list = res.data.records; this.total = res.data.total },
    openAdd() { this.form = { status: 1, stock: 0, rentPrice: 0 }; this.dialog = true },
    edit(row) { this.form = { ...row }; this.dialog = true },
    async save() {
      if (this.form.id) await equipmentApi.update(this.form)
      else await equipmentApi.add(this.form)
      this.$message.success('操作成功'); this.dialog = false; this.load()
    },
    del(row) {
      this.$confirm('确认删除?', '提示', { type: 'warning' }).then(async () => {
        await equipmentApi.delete(row.id); this.$message.success('删除成功'); this.load()
      }).catch(() => {})
    }
  }
}
</script>
