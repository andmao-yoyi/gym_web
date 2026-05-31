<template>
  <div class="front-main">
    <div class="section-title">健身教练</div>
    <div style="margin-bottom: 16px;">
      <el-input v-model="query.name" placeholder="搜索教练" clearable style="width:220px;" @keyup.enter.native="load" />
      <el-button type="primary" @click="load" style="margin-left:8px;">搜索</el-button>
    </div>
    <div class="card-list">
      <div v-for="c in list" :key="c.id" class="card-item" @click="$router.push('/coach/' + c.id)">
        <div class="cover"><i class="el-icon-user" style="font-size:60px;"></i></div>
        <div class="body">
          <div class="title">{{ c.name }}</div>
          <div class="meta">{{ c.gender }} · {{ c.age }}岁 · {{ c.level }}</div>
          <div class="meta">擅长: {{ c.specialty }}</div>
          <div class="price">¥{{ c.price }}/课时</div>
        </div>
      </div>
    </div>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next" @current-change="load" style="margin-top:20px;text-align:center;" />
  </div>
</template>

<script>
import { frontApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 8, name: '' } } },
  created() { this.load() },
  methods: {
    async load() { const res = await frontApi.coachPage(this.query); this.list = res.data.records; this.total = res.data.total }
  }
}
</script>
