<template>
  <div class="front-main">
    <el-card v-if="news">
      <h1>{{ news.title }}</h1>
      <div style="color:#909399;margin:10px 0 20px;">{{ news.author }} · {{ news.createTime }} · 阅读 {{ news.views }}</div>
      <el-divider />
      <div v-html="news.content" style="line-height:1.9;font-size:15px;"></div>
    </el-card>
  </div>
</template>

<script>
import { frontApi } from '../../api'
export default {
  data() { return { news: null } },
  async created() { this.news = (await frontApi.newsDetail(this.$route.params.id)).data }
}
</script>
