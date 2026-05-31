<template>
  <div class="front-main">
    <div class="section-title">个人中心</div>
    <el-card>
      <el-tabs v-model="tab">
        <el-tab-pane label="基本资料" name="info">
          <el-form :model="form" label-width="80px" style="max-width:500px;">
            <el-form-item label="账号"><el-input v-model="form.username" disabled /></el-form-item>
            <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
            <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
            <el-form-item label="性别"><el-radio-group v-model="form.gender"><el-radio label="男">男</el-radio><el-radio label="女">女</el-radio></el-radio-group></el-form-item>
            <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
            <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
            <el-button type="primary" @click="save">保存</el-button>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="修改密码" name="pwd">
          <el-form :model="pwd" label-width="90px" style="max-width:500px;">
            <el-form-item label="旧密码"><el-input v-model="pwd.oldPassword" type="password" show-password /></el-form-item>
            <el-form-item label="新密码"><el-input v-model="pwd.newPassword" type="password" show-password /></el-form-item>
            <el-button type="primary" @click="changePwd">确认修改</el-button>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="我的选课" name="course">
          <el-table :data="selections" border>
            <el-table-column prop="courseName" label="课程" />
            <el-table-column prop="coachName" label="教练" width="120" />
            <el-table-column prop="price" label="价格" width="100" />
            <el-table-column prop="status" label="状态" width="100" />
            <el-table-column prop="createTime" label="时间" width="170" />
            <el-table-column label="操作" width="100">
              <template slot-scope="{row}">
                <el-button size="mini" type="warning" v-if="row.status==='已选课'" @click="dropCourse(row)">退课</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="我的预约" name="appt">
          <el-table :data="appts" border>
            <el-table-column prop="coachName" label="教练" width="120" />
            <el-table-column prop="appointmentTime" label="预约时间" width="170" />
            <el-table-column prop="duration" label="时长" width="80" />
            <el-table-column prop="totalPrice" label="金额" width="100" />
            <el-table-column prop="status" label="状态" width="100" />
            <el-table-column label="操作" width="100">
              <template slot-scope="{row}">
                <el-button size="mini" type="warning" v-if="row.status==='待确认'||row.status==='已确认'" @click="applyCancel(row)">申请取消</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="我的订单" name="order">
          <el-table :data="orders" border>
            <el-table-column prop="orderNo" label="订单号" />
            <el-table-column prop="totalPrice" label="金额" width="100" />
            <el-table-column prop="status" label="状态" width="100" />
            <el-table-column prop="createTime" label="下单时间" width="170" />
            <el-table-column label="操作" width="140">
              <template slot-scope="{row}">
                <el-button size="mini" v-if="row.status==='待付款'" type="primary" @click="payOrder(row)">支付</el-button>
                <el-button size="mini" v-if="row.status==='已发货'" type="success" @click="completeOrder(row)">确认收货</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="我的留言" name="message">
          <el-form :model="msgForm" style="margin-bottom:10px;">
            <el-input type="textarea" v-model="msgForm.content" placeholder="请输入留言内容" rows="3" />
            <el-button type="primary" style="margin-top:8px;" @click="submitMsg">提交留言</el-button>
          </el-form>
          <el-table :data="messages" border>
            <el-table-column prop="content" label="内容" />
            <el-table-column prop="reply" label="回复" />
            <el-table-column prop="createTime" label="时间" width="170" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import { userApi, selectionApi, apptApi, orderApi, messageApi, cancelApi } from '../../api'
export default {
  data() { return { tab: 'info', form: {}, pwd: { oldPassword: '', newPassword: '' }, selections: [], appts: [], orders: [], messages: [], msgForm: { content: '' } } },
  async created() {
    this.form = (await userApi.me()).data || {}
    this.selections = (await selectionApi.page({ pageSize: 100 })).data.records || []
    this.appts = (await apptApi.page({ pageSize: 100 })).data.records || []
    this.orders = (await orderApi.page({ pageSize: 100 })).data.records || []
    this.messages = (await messageApi.page({ pageSize: 100 })).data.records || []
  },
  methods: {
    async save() { await userApi.update(this.form); this.$message.success('保存成功') },
    async changePwd() {
      if (!this.pwd.oldPassword || !this.pwd.newPassword) return this.$message.warning('请填写完整')
      await userApi.changePwd(this.pwd); this.$message.success('修改成功'); this.pwd = { oldPassword: '', newPassword: '' }
    },
    async dropCourse(row) { await selectionApi.drop(row.id); this.$message.success('已退课'); this.selections = (await selectionApi.page({ pageSize: 100 })).data.records || [] },
    async applyCancel(row) {
      this.$prompt('取消原因', '申请取消', { inputType: 'textarea' }).then(async ({ value }) => {
        await cancelApi.apply({ appointmentId: row.id, reason: value }); this.$message.success('已提交')
      }).catch(() => {})
    },
    async payOrder(row) { await orderApi.pay(row.id); this.$message.success('支付成功'); this.orders = (await orderApi.page({ pageSize: 100 })).data.records || [] },
    async completeOrder(row) { await orderApi.complete(row.id); this.$message.success('已确认收货'); this.orders = (await orderApi.page({ pageSize: 100 })).data.records || [] },
    async submitMsg() {
      if (!this.msgForm.content) return this.$message.warning('请输入内容')
      await messageApi.add(this.msgForm); this.$message.success('已提交'); this.msgForm.content = ''
      this.messages = (await messageApi.page({ pageSize: 100 })).data.records || []
    }
  }
}
</script>
