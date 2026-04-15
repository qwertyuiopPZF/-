<template>
  <div v-if="shop" class="page">
    <div class="detail-head">
      <img class="detail-gallery" :src="galleryImg" alt="" @click="nextImg" />
      <h1 class="detail-title">{{ shop.name }}</h1>
      <div class="detail-row">
        <span class="stars">{{ starStr(shop.avgScore) }}</span>
        <span class="score-num">{{ Number(shop.avgScore).toFixed(1) }}</span>
        <span> · {{ shop.reviewCount }} 条评价</span>
      </div>
      <div class="detail-row">{{ shop.categoryName }} · {{ shop.area }}</div>
      <div class="detail-row">{{ shop.address }}</div>
      <div v-if="shop.phone" class="detail-row">电话：{{ shop.phone }}</div>
      <div v-if="user.token" class="fav-row">
        <button type="button" class="fav-btn" :class="{ on: shop.favorited }" @click="toggleFav">
          {{ shop.favorited ? '已收藏' : '收藏' }}
        </button>
      </div>
      <p v-else class="detail-row"><router-link to="/login">登录</router-link> 后可收藏商户</p>
    </div>

    <div v-if="user.token" class="block">
      <h3>写评价</h3>
      <div class="star-pick">
        <span
          v-for="n in 5"
          :key="n"
          :class="{ sel: n <= draftStars }"
          @click="draftStars = n"
          >★</span
        >
      </div>
      <textarea v-model="draftContent" maxlength="1000" placeholder="分享你的真实体验…" />
      <button class="btn-main" type="button" :disabled="posting" @click="submitReview">发布评价</button>
      <p v-if="formErr" style="color: var(--dp-orange); font-size: 14px">{{ formErr }}</p>
    </div>

    <div class="block">
      <h3>用户评价</h3>
      <div v-for="r in reviews" :key="r.id" class="review-item">
        <div class="review-head">
          <img :src="r.avatar || av(r.nickname)" alt="" />
          <div class="review-meta">
            <div>{{ r.nickname }}</div>
            <div class="stars" style="font-size: 12px">{{ '★'.repeat(r.stars) }}{{ '☆'.repeat(5 - r.stars) }}</div>
          </div>
          <span style="font-size: 12px; color: #999">{{ formatTime(r.createdAt) }}</span>
        </div>
        <div class="review-body">{{ r.content }}</div>
      </div>
      <p v-if="!reviews.length" style="color: #999; text-align: center">暂无评价</p>
    </div>
  </div>
  <p v-else-if="err" class="page" style="color: var(--dp-orange); padding: 24px">{{ err }}</p>
  <p v-else class="page" style="text-align: center; padding: 24px">加载中…</p>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import { fetchShop, addFavorite, removeFavorite } from '../api/shop'
import { fetchReviews, postReview } from '../api/review'
import { useUserStore } from '../stores/user'

const props = defineProps({ id: { type: [String, Number], required: true } })
const route = useRoute()
const user = useUserStore()

const shop = ref(null)
const reviews = ref([])
const err = ref('')
const imgIdx = ref(0)
const draftStars = ref(5)
const draftContent = ref('')
const formErr = ref('')
const posting = ref(false)

const galleryImg = computed(() => {
  const imgs = shop.value?.images || []
  if (!imgs.length) return 'https://picsum.photos/seed/shopdetail/800/500'
  return imgs[imgIdx.value % imgs.length]
})

function av(seed) {
  return `https://api.dicebear.com/7.x/avataaars/svg?seed=${encodeURIComponent(seed || 'u')}`
}

function starStr(score) {
  const s = Math.round(Number(score) || 0)
  return '★★★★★'.slice(0, s) + '☆☆☆☆☆'.slice(0, 5 - s)
}

function formatTime(t) {
  return t ? new Date(t).toLocaleString('zh-CN') : ''
}

function nextImg() {
  const n = (shop.value?.images || []).length
  if (n > 1) imgIdx.value++
}

async function load() {
  err.value = ''
  shop.value = null
  const id = props.id || route.params.id
  try {
    const [{ data: s }, { data: revs }] = await Promise.all([fetchShop(id), fetchReviews(id)])
    shop.value = s
    reviews.value = revs
    imgIdx.value = 0
  } catch (e) {
    err.value = e.response?.data?.message || '加载失败'
  }
}

async function toggleFav() {
  const id = shop.value.id
  try {
    if (shop.value.favorited) {
      await removeFavorite(id)
      shop.value.favorited = false
    } else {
      await addFavorite(id)
      shop.value.favorited = true
    }
  } catch (e) {
    alert(e.response?.data?.message || '操作失败')
  }
}

async function submitReview() {
  formErr.value = ''
  if (!draftContent.value.trim()) {
    formErr.value = '请填写评价内容'
    return
  }
  posting.value = true
  try {
    const { data } = await postReview(shop.value.id, {
      stars: draftStars.value,
      content: draftContent.value.trim()
    })
    reviews.value.unshift(data)
    draftContent.value = ''
    const sid = shop.value.id
    const { data: s2 } = await fetchShop(sid)
    shop.value = s2
  } catch (e) {
    formErr.value = e.response?.data?.message || '发布失败'
  } finally {
    posting.value = false
  }
}

watch(
  () => route.params.id,
  () => load(),
  { immediate: true }
)
</script>
