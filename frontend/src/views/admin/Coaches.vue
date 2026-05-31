<template>
  <div class="page-container">
    <div class="page-title">健身教练管理</div>
    <div class="search-bar">
      <el-input v-model="query.name" placeholder="姓名" clearable style="width:180px" />
      <el-input v-model="query.specialty" placeholder="擅长" clearable style="width:180px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openAdd" v-if="isAdmin">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="账号" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="gender" label="性别" width="80" />
      <el-table-column prop="age" label="年龄" width="70" />
      <el-table-column prop="phone" label="手机" />
      <el-table-column prop="specialty" label="擅长" />
      <el-table-column prop="level" label="级别" width="90" />
      <el-table-column prop="price" label="课时费" width="90" />
      <el-table-column label="状态" width="90">
        <template slot-scope="{row}"><el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '在职' : '停用' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="160" v-if="isAdmin">
        <template slot-scope="{row}">
          <el-button size="mini" @click="edit(row)">编辑</el-button>
          <el-button size="mini" type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next,total" @current-change="load" style="margin-top:16px;text-align:right;" />

    <el-dialog :visible.sync="dialog" :title="form.id ? '编辑教练' : '新增教练'" width="560px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="账号"><el-input v-model="form.username" :disabled="!!form.id" /></el-form-item>
        <el-form-item label="密码" v-if="!form.id"><el-input v-model="form.password" placeholder="默认 123456" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别"><el-radio-group v-model="form.gender"><el-radio label="男">男</el-radio><el-radio label="女">女</el-radio></el-radio-group></el-form-item>
        <el-form-item label="年龄"><el-input-number v-model="form.age" :min="0" /></el-form-item>
        <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="擅长"><el-input v-model="form.specialty" /></el-form-item>
        <el-form-item label="级别"><el-input v-model="form.level" /></el-form-item>
        <el-form-item label="课时费"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="简介"><el-input type="textarea" v-model="form.intro" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <div slot="footer"><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">确定</el-button></div>
    </el-dialog>
  </div>
</template>

<script>
import { coachApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 10, name: '', specialty: '' }, dialog: false, form: {} } },
  computed: { isAdmin() { return this.$store.state.user && this.$store.state.user.role === 'admin' } },
  created() { this.load() },
  methods: {
    async load() { const res = await coachApi.page(this.query); this.list = res.data.records; this.total = res.data.total },
    openAdd() { this.form = { status: 1, gender: '男', price: 100 }; this.dialog = true },
    edit(row) { this.form = { ...row, password: '' }; this.dialog = true },
    async save() {
      if (this.form.id) await coachApi.update(this.form)
      else await coachApi.add(this.form)
      this.$message.success('操作成功'); this.dialog = false; this.load()
    },
    del(row) {
      this.$confirm('确认删除?', '提示', { type: 'warning' }).then(async () => {
        await coachApi.delete(row.id); this.$message.success('删除成功'); this.load()
      }).catch(() => {})
    }
  }
}
</script>
