<template>
  <div class="front-main">
    <div class="section-title">健身商品</div>
    <div style="margin-bottom:16px;">
      <el-input v-model="query.name" placeholder="搜索商品" clearable style="width:200px" @keyup.enter.native="load" />
      <el-select v-model="query.typeId" placeholder="类型" clearable style="width:140px;margin-left:8px;">
        <el-option v-for="t in types" :key="t.id" :label="t.name" :value="t.id" />
      </el-select>
      <el-button type="primary" @click="load" style="margin-left:8px;">搜索</el-button>
    </div>
    <div class="card-list">
      <div v-for="p in list" :key="p.id" class="card-item" @click="$router.push('/product/' + p.id)">
        <div class="cover"><i class="el-icon-goods" style="font-size:48px;"></i></div>
        <div class="body">
          <div class="title">{{ p.name }}</div>
          <div class="meta">{{ p.typeName }} · 销量 {{ p.sales }}</div>
          <div class="price">¥{{ p.price }}</div>
        </div>
      </div>
    </div>
    <el-pagination :current-page.sync="query.pageNum" :page-size="query.pageSize" :total="total" layout="prev,pager,next" @current-change="load" style="margin-top:20px;text-align:center;" />
  </div>
</template>

<script>
import { frontApi } from '../../api'
export default {
  data() { return { list: [], total: 0, types: [], query: { pageNum: 1, pageSize: 12, name: '', typeId: null } } },
  async created() { this.types = (await frontApi.typeList()).data || []; this.load() },
  methods: {
    async load() { const res = await frontApi.productPage(this.query); this.list = res.data.records; this.total = res.data.total }
  }
}
</script>
