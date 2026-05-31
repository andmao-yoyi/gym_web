<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="sidebar">
      <div class="logo">力炫健身 · 管理端</div>
      <el-menu :default-active="$route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF">
        <el-menu-item index="/admin/dashboard"><i class="el-icon-odometer"></i><span>首页</span></el-menu-item>
        <el-menu-item index="/admin/profile"><i class="el-icon-user"></i><span>个人中心</span></el-menu-item>
        <el-menu-item index="/admin/users"><i class="el-icon-user-solid"></i><span>用户管理</span></el-menu-item>
        <el-menu-item index="/admin/coaches"><i class="el-icon-medal"></i><span>健身教练管理</span></el-menu-item>
        <el-menu-item index="/admin/messages"><i class="el-icon-chat-line-square"></i><span>在线留言管理</span></el-menu-item>
        <el-menu-item index="/admin/ratings"><i class="el-icon-star-on"></i><span>评分信息管理</span></el-menu-item>
        <el-menu-item index="/admin/equipments"><i class="el-icon-s-platform"></i><span>健身器材管理</span></el-menu-item>
        <el-menu-item index="/admin/rentals"><i class="el-icon-document"></i><span>器材租借管理</span></el-menu-item>
        <el-menu-item index="/admin/courses"><i class="el-icon-reading"></i><span>健身课程管理</span></el-menu-item>
        <el-menu-item index="/admin/selections"><i class="el-icon-tickets"></i><span>选课信息管理</span></el-menu-item>
        <el-menu-item index="/admin/appointments"><i class="el-icon-date"></i><span>教练预约管理</span></el-menu-item>
        <el-menu-item index="/admin/cancels"><i class="el-icon-remove-outline"></i><span>预约取消管理</span></el-menu-item>
        <el-menu-item index="/admin/schedules"><i class="el-icon-refresh"></i><span>调课申请管理</span></el-menu-item>
        <el-menu-item index="/admin/product-types"><i class="el-icon-collection-tag"></i><span>商品类型管理</span></el-menu-item>
        <el-menu-item index="/admin/products"><i class="el-icon-goods"></i><span>健身商品管理</span></el-menu-item>
        <el-menu-item index="/admin/orders"><i class="el-icon-s-order"></i><span>订单管理</span></el-menu-item>
        <el-menu-item index="/admin/news"><i class="el-icon-notebook-2"></i><span>资讯管理</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div>欢迎使用 力炫健身馆管理系统</div>
        <el-dropdown @command="handleCmd">
          <span class="user-info">
            <i class="el-icon-user"></i>
            {{ userName }}
            <i class="el-icon-arrow-down"></i>
          </span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
export default {
  computed: {
    userName() { return (this.$store.state.user && (this.$store.state.user.nickname || this.$store.state.user.username)) || '管理员' }
  },
  methods: {
    handleCmd(c) {
      if (c === 'logout') {
        this.$store.commit('logout')
        this.$router.push('/login')
      } else if (c === 'profile') {
        this.$router.push('/admin/profile')
      }
    }
  }
}
</script>

<style scoped>
.admin-layout { height: 100vh; }
.sidebar { background: #304156; overflow-y: auto; }
.sidebar .logo { height: 60px; line-height: 60px; text-align: center; color: #fff; font-size: 16px; font-weight: 600; background: #263445; }
.el-menu { border-right: 0; }
.header { background: #fff; border-bottom: 1px solid #e4e7ed; display: flex; align-items: center; justify-content: space-between; }
.user-info { cursor: pointer; color: #606266; }
.main { background: #f0f2f5; padding: 18px; }
</style>
