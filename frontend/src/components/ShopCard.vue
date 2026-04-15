<template>
  <article class="shop-card" @click="$emit('click')">
    <img :src="shop.cover" alt="" loading="lazy" />
    <div class="shop-info">
      <h2 class="shop-name">{{ shop.name }}</h2>
      <div class="shop-line">{{ shop.categoryName }} · {{ shop.area }}</div>
      <div class="shop-line">{{ shop.address }}</div>
      <div>
        <span class="stars">{{ starStr(shop.avgScore) }}</span>
        <span class="score-num">{{ Number(shop.avgScore).toFixed(1) }} 分</span>
        <span class="shop-line" style="margin-left: 8px">{{ shop.reviewCount }} 条评价</span>
      </div>
    </div>
  </article>
</template>

<script setup>
defineProps({ shop: { type: Object, required: true } })
defineEmits(['click'])

function starStr(score) {
  const s = Math.round(Number(score) || 0)
  return '★★★★★'.slice(0, s) + '☆☆☆☆☆'.slice(0, 5 - s)
}
</script>
