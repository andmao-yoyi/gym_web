<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="sidebar">
      <div class="logo">力炫健身 · 教练端</div>
      <el-menu :default-active="$route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF">
        <el-menu-item index="/coach/dashboard"><i class="el-icon-odometer"></i><span>首页</span></el-menu-item>
        <el-menu-item index="/coach/profile"><i class="el-icon-user"></i><span>个人中心</span></el-menu-item>
        <el-menu-item index="/coach/messages"><i class="el-icon-chat-line-square"></i><span>在线留言管理</span></el-menu-item>
        <el-menu-item index="/coach/ratings"><i class="el-icon-star-on"></i><span>评分信息管理</span></el-menu-item>
        <el-menu-item index="/coach/courses"><i class="el-icon-reading"></i><span>健身课程管理</span></el-menu-item>
        <el-menu-item index="/coach/selections"><i class="el-icon-tickets"></i><span>选课信息管理</span></el-menu-item>
        <el-menu-item index="/coach/appointments"><i class="el-icon-date"></i><span>教练预约管理</span></el-menu-item>
        <el-menu-item index="/coach/cancels"><i class="el-icon-remove-outline"></i><span>预约取消管理</span></el-menu-item>
        <el-menu-item index="/coach/schedules"><i class="el-icon-refresh"></i><span>调课申请管理</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div>教练工作台</div>
        <el-dropdown @command="handleCmd">
          <span class="user-info"><i class="el-icon-user"></i> {{ userName }} <i class="el-icon-arrow-down"></i></span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </el-header>
      <el-main class="main"><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script>
export default {
  computed: { userName() { return (this.$store.state.user && (this.$store.state.user.nickname || this.$store.state.user.username)) || '教练' } },
  methods: {
    handleCmd(c) {
      if (c === 'logout') { this.$store.commit('logout'); this.$router.push('/login') }
      else if (c === 'profile') this.$router.push('/coach/profile')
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
