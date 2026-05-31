<template>
  <div class="front-layout">
    <header class="navbar">
      <div class="inner">
        <router-link to="/" class="brand">
          <span class="logo">力炫</span> 健身馆
        </router-link>
        <nav class="nav">
          <router-link to="/">首页</router-link>
          <router-link to="/coaches">健身教练</router-link>
          <router-link to="/equipments">健身器材</router-link>
          <router-link to="/courses">健身课程</router-link>
          <router-link to="/products">健身商品</router-link>
          <router-link to="/news">健身资讯</router-link>
          <a @click="gotoAdmin" style="cursor:pointer;">后台管理</a>
          <router-link to="/cart">购物车 <el-badge v-if="cartCount" :value="cartCount" /></router-link>
        </nav>
        <div class="user-block">
          <template v-if="user && user.role === 'user'">
            <router-link to="/profile">{{ user.nickname || user.username }}</router-link>
            <a @click="logout" style="cursor:pointer;margin-left:10px;">退出</a>
          </template>
          <template v-else>
            <router-link to="/login">登录</router-link>
            <span style="margin:0 6px;">|</span>
            <router-link to="/register">注册</router-link>
          </template>
        </div>
      </div>
    </header>
    <div class="body">
      <router-view />
    </div>
    <footer class="footer">
      © 2026 力炫健身馆 Liuxuan Gym. All rights reserved.
    </footer>
  </div>
</template>

<script>
import { cartApi } from '../../api'
export default {
  data() { return { cartCount: 0 } },
  computed: { user() { return this.$store.state.user } },
  watch: {
    '$route'() { this.refreshCart() }
  },
  async created() { this.refreshCart() },
  methods: {
    async refreshCart() {
      if (this.user && this.user.role === 'user') {
        try { const res = await cartApi.list(); this.cartCount = (res.data || []).length } catch (e) { /* ignore */ }
      } else { this.cartCount = 0 }
    },
    logout() { this.$store.commit('logout'); this.$router.push('/'); this.cartCount = 0 },
    gotoAdmin() {
      const u = this.$store.state.user
      if (u && u.role === 'admin') this.$router.push('/admin')
      else if (u && u.role === 'coach') this.$router.push('/coach')
      else this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.front-layout { min-height: 100vh; display: flex; flex-direction: column; }
.navbar { background: #222; color: #fff; }
.navbar .inner { max-width: 1200px; margin: 0 auto; padding: 0 20px; height: 60px; display: flex; align-items: center; justify-content: space-between; }
.brand { color: #fff; font-size: 20px; font-weight: 600; }
.brand .logo { color: #ff6a00; margin-right: 4px; }
.nav { display: flex; gap: 18px; }
.nav a { color: #ddd; font-size: 14px; padding: 4px 6px; }
.nav a:hover, .nav a.router-link-exact-active { color: #ff9a44; }
.user-block { color: #ddd; font-size: 14px; }
.user-block a { color: #ddd; }
.body { flex: 1; background: #f7f8fa; }
.footer { background: #222; color: #999; text-align: center; padding: 20px; font-size: 12px; }
</style>
