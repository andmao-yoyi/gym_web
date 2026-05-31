<template>
  <div class="login-wrap">
    <div class="login-box">
      <h2>力炫健身馆管理系统</h2>
      <el-tabs v-model="form.role">
        <el-tab-pane label="用户" name="user"></el-tab-pane>
        <el-tab-pane label="教练" name="coach"></el-tab-pane>
        <el-tab-pane label="管理员" name="admin"></el-tab-pane>
      </el-tabs>
      <el-form :model="form" @submit.native.prevent="handleLogin">
        <el-form-item><el-input v-model="form.username" placeholder="账号" prefix-icon="el-icon-user" /></el-form-item>
        <el-form-item><el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="el-icon-lock" show-password /></el-form-item>
        <el-button type="primary" style="width:100%" :loading="loading" @click="handleLogin">登 录</el-button>
        <div class="links">
          <router-link to="/">回到首页</router-link>
          <router-link to="/register" v-if="form.role==='user'">注册账号</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import { authApi } from '../../api'
export default {
  name: 'Login',
  data () {
    return {
      form: { username: '', password: '', role: 'user' },
      loading: false
    }
  },
  methods: {
    async handleLogin () {
      if (!this.form.username || !this.form.password) return this.$message.warning('请填写账号密码')
      this.loading = true
      try {
        const res = await authApi.login(this.form)
        const data = res.data
        this.$store.commit('setToken', data.token)
        this.$store.commit('setUser', data)
        this.$message.success('登录成功')
        if (data.role === 'admin') this.$router.push('/admin')
        else if (data.role === 'coach') this.$router.push('/coach')
        else this.$router.push('/')
      } finally { this.loading = false }
    }
  }
}
</script>

<style scoped>
.login-wrap {
  min-height: 100vh;
  background: linear-gradient(135deg, #ff6a00, #ee0979);
  display: flex;
  align-items: center;
  justify-content: center;
}
.login-box {
  width: 400px;
  background: #fff;
  padding: 40px 32px;
  border-radius: 10px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.15);
}
.login-box h2 { text-align: center; margin-bottom: 20px; color: #303133; }
.links { display: flex; justify-content: space-between; margin-top: 12px; font-size: 13px; color: #409eff; }
</style>
