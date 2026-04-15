<template>
  <div class="page">
    <div class="block" style="margin-top: 16px">
      <h3>个人信息</h3>
      <template v-if="me">
        <p><strong>昵称：</strong>{{ me.nickname }}</p>
        <p style="color: #666; font-size: 14px"><strong>手机：</strong>{{ me.mobile }}</p>
      </template>
      <p v-else style="color: #999">加载中…</p>
      <button class="btn-line" type="button" @click="logout">退出登录</button>
    </div>
    <div class="block">
      <h3>我的评价</h3>
      <div v-for="r in myReviews" :key="r.id" class="review-item">
        <div class="review-meta" style="margin-bottom: 6px">
          <strong>{{ r.shopName }}</strong>
          <span class="stars" style="margin-left: 8px">{{ '★'.repeat(r.stars) }}</span>
          <span style="float: right; color: #999; font-size: 12px">{{ formatTime(r.createdAt) }}</span>
        </div>
        <div class="review-body">{{ r.content }}</div>
      </div>
      <p v-if="me && !myReviews.length" style="color: #999; text-align: center">暂无评价</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { fetchMe, fetchMyReviews } from '../api/user'
import { useUserStore } from '../stores/user'

const router = useRouter()
const user = useUserStore()
const me = ref(null)
const myReviews = ref([])

function formatTime(t) {
  return t ? new Date(t).toLocaleString('zh-CN') : ''
}

function logout() {
  user.logout()
  router.replace('/login')
}

onMounted(async () => {
  const [{ data: u }, { data: revs }] = await Promise.all([fetchMe(), fetchMyReviews()])
  me.value = u
  myReviews.value = revs
})
</script>
