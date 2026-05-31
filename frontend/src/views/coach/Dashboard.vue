<template>
  <div class="page-container">
    <div class="page-title">欢迎回来，{{ userName }}！</div>
    <el-row :gutter="16">
      <el-col :span="8"><el-card shadow="hover"><div class="stat"><i class="el-icon-reading" style="color:#409EFF"></i><div><div class="label">我的课程</div><div class="value">{{ stats.course }}</div></div></div></el-card></el-col>
      <el-col :span="8"><el-card shadow="hover"><div class="stat"><i class="el-icon-date" style="color:#67C23A"></i><div><div class="label">待确认预约</div><div class="value">{{ stats.pending }}</div></div></div></el-card></el-col>
      <el-col :span="8"><el-card shadow="hover"><div class="stat"><i class="el-icon-star-on" style="color:#E6A23C"></i><div><div class="label">评价总数</div><div class="value">{{ stats.rating }}</div></div></div></el-card></el-col>
    </el-row>
    <el-card style="margin-top:20px;">
      <div slot="header">教练端操作指引</div>
      <ul style="padding-left:20px;color:#606266;line-height:2;">
        <li>在"健身课程管理"中查看您的课程及报名情况</li>
        <li>在"教练预约管理"中处理用户的预约</li>
        <li>可在"调课申请管理"中发起调课申请，等待管理员审核</li>
      </ul>
    </el-card>
  </div>
</template>

<script>
import { courseApi, apptApi, ratingApi } from '../../api'
export default {
  data() { return { stats: { course: 0, pending: 0, rating: 0 } } },
  computed: { userName() { return (this.$store.state.user && (this.$store.state.user.nickname || this.$store.state.user.username)) || '' } },
  async created() {
    this.stats.course = (await courseApi.page({ pageSize: 1 })).data.total
    this.stats.pending = (await apptApi.page({ pageSize: 1, status: '待确认' })).data.total
    this.stats.rating = (await ratingApi.page({ pageSize: 1 })).data.total
  }
}
</script>

<style scoped>
.stat { display: flex; align-items: center; gap: 16px; }
.stat i { font-size: 40px; }
.label { color: #909399; font-size: 13px; }
.value { font-size: 24px; font-weight: 600; margin-top: 4px; }
</style>
