<template>
  <div class="front-main">
    <el-card v-if="product">
      <div style="display:flex;gap:24px;">
        <div class="cover"><i class="el-icon-goods" style="font-size:100px;"></i></div>
        <div style="flex:1;">
          <h2>{{ product.name }}</h2>
          <p style="color:#909399;">{{ product.typeName }} · 销量 {{ product.sales }} · 库存 {{ product.stock }}</p>
          <p style="color:#f56c6c;font-size:24px;">¥{{ product.price }}</p>
          <el-input-number v-model="qty" :min="1" :max="product.stock" />
          <el-button type="warning" @click="addCart" style="margin-left:16px;">加入购物车</el-button>
        </div>
      </div>
      <el-divider />
      <h3>商品描述</h3>
      <p style="line-height:1.8;color:#606266;">{{ product.description }}</p>
    </el-card>
  </div>
</template>

<script>
import { frontApi, cartApi } from '../../api'
export default {
  data() { return { product: null, qty: 1 } },
  async created() { this.product = (await frontApi.productDetail(this.$route.params.id)).data },
  methods: {
    async addCart() {
      if (!this.$store.state.user) { this.$message.warning('请先登录'); return this.$router.push('/login') }
      await cartApi.add({ productId: this.product.id, quantity: this.qty })
      this.$message.success('已加入购物车')
    }
  }
}
</script>

<style scoped>
.cover { width: 280px; height: 280px; background: #f4f4f5; display:flex; align-items:center; justify-content:center; border-radius: 8px; }
</style>
