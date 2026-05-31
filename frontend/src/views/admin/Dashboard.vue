<template>
  <div class="page-container">
    <div class="page-title">系统概览</div>
    <el-row :gutter="16">
      <el-col :span="6" v-for="card in cards" :key="card.key">
        <el-card shadow="hover">
          <div class="stat">
            <i :class="card.icon" :style="{color: card.color}"></i>
            <div>
              <div class="label">{{ card.label }}</div>
              <div class="value">{{ stats[card.key] || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top:20px;">
      <div slot="header">系统说明</div>
      <p>欢迎使用力炫健身馆管理系统。左侧导航可进入各业务模块。</p>
      <p>默认管理员账号 <b>admin / 123456</b>；默认教练账号 <b>coach01 / 123456</b>；默认用户账号 <b>user01 / 123456</b>。</p>
    </el-card>
  </div>
</template>

<script>
import { adminApi } from '../../api'
export default {
  data() {
    return {
      stats: {},
      cards: [
        { key: 'userCount', label: '注册用户', icon: 'el-icon-user-solid', color: '#409EFF' },
        { key: 'coachCount', label: '教练人数', icon: 'el-icon-medal', color: '#67C23A' },
        { key: 'courseCount', label: '健身课程', icon: 'el-icon-reading', color: '#E6A23C' },
        { key: 'equipmentCount', label: '健身器材', icon: 'el-icon-s-platform', color: '#F56C6C' },
        { key: 'productCount', label: '商品总数', icon: 'el-icon-goods', color: '#909399' },
        { key: 'orderCount', label: '订单总数', icon: 'el-icon-s-order', color: '#7873f5' },
        { key: 'appointmentCount', label: '预约总数', icon: 'el-icon-date', color: '#00c5a9' },
        { key: 'pendingAppointment', label: '待处理预约', icon: 'el-icon-warning', color: '#ff6a00' }
      ]
    }
  },
  created() { this.load() },
  methods: {
    async load() {
      const res = await adminApi.stats()
      this.stats = res.data || {}
    }
  }
}
</script>

<style scoped>
.stat { display: flex; align-items: center; gap: 16px; }
.stat i { font-size: 40px; }
.label { color: #909399; font-size: 13px; }
.value { font-size: 24px; font-weight: 600; margin-top: 4px; }
</style>
