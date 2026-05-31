<template>
  <div class="page-container">
    <div class="page-title">健身课程管理</div>
    <div class="search-bar">
      <el-input v-model="query.name" placeholder="名称" clearable style="width:180px" />
      <el-input v-model="query.category" placeholder="分类" clearable style="width:160px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openAdd">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="课程名" />
      <el-table-column prop="coachName" label="教练" width="110" />
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column prop="price" label="价格" width="80" />
      <el-table-column label="人数" width="120">
        <template slot-scope="{row}">{{ row.enrolled }}/{{ row.quota }}</template>
      </el-table-column>
      <el-table-column prop="startTime" label="开始时间" width="160" />
      <el-table-column prop="location" label="地点" />
      <el-table-column label="操作" width="160">
        <template slot-scope="{row}">
          <el-button size="mini" @click="edit(row)">编辑</el-button>
          <el-button size="mini" type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next,total" @current-change="load" style="margin-top:16px;text-align:right;" />

    <el-dialog :visible.sync="dialog" :title="form.id ? '编辑课程' : '新增课程'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="课程名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="教练">
          <el-select v-model="form.coachId" @change="onCoach" filterable placeholder="选择教练" style="width:100%;">
            <el-option v-for="c in coaches" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类"><el-input v-model="form.category" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="容量"><el-input-number v-model="form.quota" :min="1" /></el-form-item>
        <el-form-item label="时间段">
          <el-date-picker v-model="form.startTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" placeholder="开始" />
          <el-date-picker v-model="form.endTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" placeholder="结束" style="margin-left:8px;" />
        </el-form-item>
        <el-form-item label="地点"><el-input v-model="form.location" /></el-form-item>
        <el-form-item label="描述"><el-input type="textarea" v-model="form.description" /></el-form-item>
      </el-form>
      <div slot="footer"><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">确定</el-button></div>
    </el-dialog>
  </div>
</template>

<script>
import { courseApi, coachApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 10 }, dialog: false, form: {}, coaches: [] } },
  async created() {
    this.coaches = (await coachApi.list()).data || []
    this.load()
  },
  methods: {
    async load() { const res = await courseApi.page(this.query); this.list = res.data.records; this.total = res.data.total },
    openAdd() { this.form = { status: 1, quota: 20, enrolled: 0, price: 0 }; this.dialog = true },
    edit(row) { this.form = { ...row }; this.dialog = true },
    onCoach(id) { const c = this.coaches.find(x => x.id === id); if (c) this.form.coachName = c.name },
    async save() {
      if (this.form.id) await courseApi.update(this.form)
      else await courseApi.add(this.form)
      this.$message.success('操作成功'); this.dialog = false; this.load()
    },
    del(row) {
      this.$confirm('确认删除?', '提示', { type: 'warning' }).then(async () => {
        await courseApi.delete(row.id); this.$message.success('删除成功'); this.load()
      }).catch(() => {})
    }
  }
}
</script>
