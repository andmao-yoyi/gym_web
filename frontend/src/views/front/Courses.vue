<template>
  <div class="front-main">
    <div class="section-title">健身课程</div>
    <div style="margin-bottom:16px;">
      <el-input v-model="query.name" placeholder="搜索课程" clearable style="width:220px" @keyup.enter.native="load" />
      <el-button type="primary" @click="load" style="margin-left:8px;">搜索</el-button>
    </div>
    <div class="card-list">
      <div v-for="c in list" :key="c.id" class="card-item">
        <div class="cover"><i class="el-icon-reading" style="font-size:48px;"></i></div>
        <div class="body">
          <div class="title">{{ c.name }}</div>
          <div class="meta">教练 {{ c.coachName }} · {{ c.location }}</div>
          <div class="meta">时间: {{ c.startTime }}</div>
          <div class="meta">已报名 {{ c.enrolled }} / {{ c.quota }}</div>
          <div class="price">¥{{ c.price }}</div>
          <el-button size="mini" type="primary" style="margin-top:6px;" @click="select(c)">立即报名</el-button>
        </div>
      </div>
    </div>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next" @current-change="load" style="margin-top:20px;text-align:center;" />
  </div>
</template>

<script>
import { frontApi, selectionApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 8, name: '' } } },
  created() { this.load() },
  methods: {
    async load() { const res = await frontApi.coursePage(this.query); this.list = res.data.records; this.total = res.data.total },
    async select(c) {
      if (!this.$store.state.user) { this.$message.warning('请先登录'); return this.$router.push('/login') }
      await selectionApi.select({ courseId: c.id }); this.$message.success('报名成功'); this.load()
    }
  }
}
</script>
