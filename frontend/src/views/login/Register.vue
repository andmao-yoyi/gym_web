<template>
  <div class="login-wrap">
    <div class="login-box">
      <h2>用户注册</h2>
      <el-form :model="form" label-width="70px">
        <el-form-item label="账号"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender"><el-radio label="男">男</el-radio><el-radio label="女">女</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-button type="primary" style="width:100%" :loading="loading" @click="submit">注 册</el-button>
        <div style="text-align:center;margin-top:12px;"><router-link to="/login" style="color:#409eff">去登录</router-link></div>
      </el-form>
    </div>
  </div>
</template>

<script>
import { authApi } from '../../api'
export default {
  data() { return { form: { username: '', password: '', nickname: '', gender: '男', phone: '', email: '' }, loading: false } },
  methods: {
    async submit() {
      if (!this.form.username || !this.form.password) return this.$message.warning('请填写账号密码')
      this.loading = true
      try {
        await authApi.register(this.form)
        this.$message.success('注册成功')
        this.$router.push('/login')
      } finally { this.loading = false }
    }
  }
}
</script>

<style scoped>
.login-wrap { min-height: 100vh; background: linear-gradient(135deg, #ff6a00, #ee0979); display: flex; align-items: center; justify-content: center; }
.login-box { width: 460px; background: #fff; padding: 40px 32px; border-radius: 10px; }
.login-box h2 { text-align: center; margin-bottom: 20px; }
</style>
