<template>
  <div class="front-main">
    <div class="section-title">健身资讯</div>
    <el-card v-for="n in list" :key="n.id" style="margin-bottom:12px;cursor:pointer;" @click.native="$router.push('/news/' + n.id)">
      <div style="display:flex;justify-content:space-between;">
        <div>
          <h3>{{ n.title }}</h3>
          <div style="color:#909399;">{{ n.author }} · {{ n.createTime }}</div>
        </div>
        <div style="color:#c0c4cc;">阅读 {{ n.views }}</div>
      </div>
    </el-card>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next" @current-change="load" style="margin-top:20px;text-align:center;" />
  </div>
</template>

<script>
import { frontApi } from '../../api'
export default {
  data() { return { list: [], total: 0, query: { pageNum: 1, pageSize: 8 } } },
  created() { this.load() },
  methods: { async load() { const res = await frontApi.newsPage(this.query); this.list = res.data.records; this.total = res.data.total } }
}
</script>
