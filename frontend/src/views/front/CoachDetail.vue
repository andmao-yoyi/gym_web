<template>
  <div class="front-main">
    <el-card v-if="coach">
      <div style="display:flex;gap:24px;align-items:flex-start;">
        <div class="avatar"><i class="el-icon-user" style="font-size:80px;color:#909399;"></i></div>
        <div style="flex:1;">
          <h2>{{ coach.name }}</h2>
          <p>{{ coach.gender }} · {{ coach.age }}岁 · {{ coach.level }}</p>
          <p>擅长领域：{{ coach.specialty }}</p>
          <p style="color:#f56c6c;font-size:18px;">¥{{ coach.price }} / 课时</p>
          <el-button type="primary" @click="openBook">预约教练</el-button>
          <el-button @click="openRate">评分</el-button>
        </div>
      </div>
      <el-divider />
      <h3>教练简介</h3>
      <p style="line-height:1.8;color:#606266;">{{ coach.intro }}</p>
      <el-divider />
      <h3>用户评价</h3>
      <div v-if="!ratings.length" style="color:#909399;">暂无评价</div>
      <div v-for="r in ratings" :key="r.id" style="padding:10px 0;border-bottom:1px dashed #ebeef5;">
        <div><b>{{ r.userName }}</b> <el-rate v-model="r.score" disabled style="display:inline-block;vertical-align:middle;margin-left:8px;" /></div>
        <div style="color:#606266;margin-top:4px;">{{ r.content }}</div>
        <div style="color:#c0c4cc;font-size:12px;">{{ r.createTime }}</div>
      </div>
    </el-card>

    <el-dialog :visible.sync="bookDialog" title="预约教练" width="460px">
      <el-form :model="bookForm" label-width="80px">
        <el-form-item label="时间"><el-date-picker v-model="bookForm.appointmentTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" /></el-form-item>
        <el-form-item label="时长(h)"><el-input-number v-model="bookForm.duration" :min="1" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="bookForm.userPhone" /></el-form-item>
        <el-form-item label="备注"><el-input type="textarea" v-model="bookForm.remark" /></el-form-item>
      </el-form>
      <div slot="footer"><el-button @click="bookDialog=false">取消</el-button><el-button type="primary" @click="submitBook">确定</el-button></div>
    </el-dialog>

    <el-dialog :visible.sync="rateDialog" title="评分" width="420px">
      <el-form :model="rateForm" label-width="80px">
        <el-form-item label="评分"><el-rate v-model="rateForm.score" /></el-form-item>
        <el-form-item label="评价"><el-input type="textarea" v-model="rateForm.content" /></el-form-item>
      </el-form>
      <div slot="footer"><el-button @click="rateDialog=false">取消</el-button><el-button type="primary" @click="submitRate">提交</el-button></div>
    </el-dialog>
  </div>
</template>

<script>
import { frontApi, apptApi, ratingApi } from '../../api'
export default {
  data() { return { coach: null, ratings: [], bookDialog: false, bookForm: {}, rateDialog: false, rateForm: { score: 5, content: '' } } },
  async created() {
    const id = this.$route.params.id
    this.coach = (await frontApi.coachDetail(id)).data
    this.ratings = (await frontApi.ratings({ targetType: 'coach', targetId: id })).data || []
  },
  methods: {
    openBook() {
      if (!this.$store.state.user) { this.$message.warning('请先登录'); return this.$router.push('/login') }
      this.bookForm = { coachId: this.coach.id, duration: 1 }
      this.bookDialog = true
    },
    async submitBook() {
      await apptApi.book(this.bookForm); this.$message.success('预约成功，请等待教练确认'); this.bookDialog = false
    },
    openRate() {
      if (!this.$store.state.user) { this.$message.warning('请先登录'); return this.$router.push('/login') }
      this.rateForm = { score: 5, content: '', targetType: 'coach', targetId: this.coach.id, targetName: this.coach.name }
      this.rateDialog = true
    },
    async submitRate() {
      await ratingApi.add(this.rateForm); this.$message.success('评价成功'); this.rateDialog = false
      this.ratings = (await frontApi.ratings({ targetType: 'coach', targetId: this.coach.id })).data || []
    }
  }
}
</script>

<style scoped>
.avatar { width: 160px; height: 160px; background: #f4f4f5; display: flex; align-items: center; justify-content: center; border-radius: 8px; }
</style>
