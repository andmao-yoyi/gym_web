<template>
  <div class="page-container">
    <div class="page-title">个人中心</div>
    <el-card>
      <el-form :model="form" label-width="90px" style="max-width:520px;">
        <el-form-item label="账号"><el-input v-model="form.username" disabled /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别"><el-radio-group v-model="form.gender"><el-radio label="男">男</el-radio><el-radio label="女">女</el-radio></el-radio-group></el-form-item>
        <el-form-item label="年龄"><el-input-number v-model="form.age" :min="0" /></el-form-item>
        <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="擅长"><el-input v-model="form.specialty" /></el-form-item>
        <el-form-item label="级别"><el-input v-model="form.level" /></el-form-item>
        <el-form-item label="课时费"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="简介"><el-input type="textarea" v-model="form.intro" rows="4" /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="form.password" type="password" show-password placeholder="留空则不修改" /></el-form-item>
        <el-button type="primary" @click="save">保存</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { coachApi } from '../../api'
export default {
  data() { return { form: {} } },
  async created() { this.form = (await coachApi.me()).data || {}; this.form.password = '' },
  methods: {
    async save() { await coachApi.update(this.form); this.$message.success('保存成功') }
  }
}
</script>
