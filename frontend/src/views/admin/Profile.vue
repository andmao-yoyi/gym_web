<template>
  <div class="page-container">
    <div class="page-title">个人中心</div>
    <el-card>
      <el-tabs>
        <el-tab-pane label="基本资料">
          <el-form :model="form" label-width="90px" style="max-width: 500px;">
            <el-form-item label="账号"><el-input v-model="form.username" disabled /></el-form-item>
            <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
            <el-button type="primary" @click="save">保存</el-button>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="修改密码">
          <el-form :model="pwd" label-width="90px" style="max-width: 500px;">
            <el-form-item label="旧密码"><el-input v-model="pwd.oldPassword" type="password" show-password /></el-form-item>
            <el-form-item label="新密码"><el-input v-model="pwd.newPassword" type="password" show-password /></el-form-item>
            <el-button type="primary" @click="updatePwd">确认修改</el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import { adminApi } from '../../api'
export default {
  data() { return { form: {}, pwd: { oldPassword: '', newPassword: '' } } },
  async created() { this.form = (await adminApi.me()).data || {} },
  methods: {
    async save() { await adminApi.update(this.form); this.$message.success('保存成功') },
    async updatePwd() {
      if (!this.pwd.oldPassword || !this.pwd.newPassword) return this.$message.warning('请填写完整')
      await adminApi.changePwd(this.pwd); this.$message.success('修改成功'); this.pwd = { oldPassword: '', newPassword: '' }
    }
  }
}
</script>
