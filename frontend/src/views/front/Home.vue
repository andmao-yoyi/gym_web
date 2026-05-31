<template>
  <div>
    <div class="front-banner">
      <h1>力炫健身馆</h1>
      <p>专业 · 科学 · 高效 —— 让运动成为你最好的投资</p>
    </div>
    <div class="front-main">
      <div class="section-title">金牌教练</div>
      <div class="card-list">
        <div v-for="c in data.coaches" :key="c.id" class="card-item" @click="$router.push('/coach/' + c.id)">
          <div class="cover"><i class="el-icon-user" style="font-size:48px;"></i></div>
          <div class="body">
            <div class="title">{{ c.name }}</div>
            <div class="meta">{{ c.level }} · 擅长 {{ c.specialty }}</div>
            <div class="price">¥{{ c.price }}/课时</div>
          </div>
        </div>
      </div>
      <div class="section-title">精品课程</div>
      <div class="card-list">
        <div v-for="c in data.courses" :key="c.id" class="card-item" @click="$router.push('/courses')">
          <div class="cover"><i class="el-icon-reading" style="font-size:48px;"></i></div>
          <div class="body">
            <div class="title">{{ c.name }}</div>
            <div class="meta">教练 {{ c.coachName }} · {{ c.category }}</div>
            <div class="price">¥{{ c.price }}</div>
          </div>
        </div>
      </div>
      <div class="section-title">热销商品</div>
      <div class="card-list">
        <div v-for="p in data.products" :key="p.id" class="card-item" @click="$router.push('/product/' + p.id)">
          <div class="cover"><i class="el-icon-goods" style="font-size:48px;"></i></div>
          <div class="body">
            <div class="title">{{ p.name }}</div>
            <div class="meta">{{ p.typeName }} · 已售 {{ p.sales }}</div>
            <div class="price">¥{{ p.price }}</div>
          </div>
        </div>
      </div>
      <div class="section-title">健身资讯</div>
      <div class="card-list">
        <div v-for="n in data.news" :key="n.id" class="card-item" @click="$router.push('/news/' + n.id)">
          <div class="cover"><i class="el-icon-reading" style="font-size:48px;"></i></div>
          <div class="body">
            <div class="title">{{ n.title }}</div>
            <div class="meta">{{ n.author }} · {{ n.createTime }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { frontApi } from '../../api'
export default {
  data() { return { data: { coaches: [], courses: [], products: [], news: [] } } },
  async created() { const res = await frontApi.home(); this.data = res.data || this.data }
}
</script>
