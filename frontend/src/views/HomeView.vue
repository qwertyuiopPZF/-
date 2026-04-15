<template>
  <div class="page">
    <div class="search-bar">
      <input v-model="keyword" placeholder="搜索商户、菜品" @keyup.enter="reload" />
      <button type="button" @click="reload">搜索</button>
    </div>
    <div class="cat-row">
      <button type="button" :class="{ on: categoryId === null }" @click="setCat(null)">全部</button>
      <button
        v-for="c in categories"
        :key="c.id"
        type="button"
        :class="{ on: categoryId === c.id }"
        @click="setCat(c.id)"
      >
        {{ c.icon }} {{ c.name }}
      </button>
    </div>
    <p v-if="loading && page === 0" style="text-align: center; color: #999; padding: 24px">加载中…</p>
    <ShopCard v-for="s in list" :key="s.id" :shop="s" @click="$router.push({ name: 'shop', params: { id: s.id } })" />
    <button v-if="canMore" class="load-more" type="button" :disabled="loading" @click="more">
      {{ loading ? '加载中…' : '加载更多' }}
    </button>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { fetchCategories } from '../api/category'
import { fetchShops } from '../api/shop'
import ShopCard from '../components/ShopCard.vue'

const categories = ref([])
const categoryId = ref(null)
const keyword = ref('')
const list = ref([])
const page = ref(0)
const totalPages = ref(1)
const loading = ref(false)

const canMore = computed(() => page.value < totalPages.value - 1)

function setCat(id) {
  categoryId.value = id
}

async function loadCats() {
  const { data } = await fetchCategories()
  categories.value = data
}

async function load(reset) {
  loading.value = true
  try {
    const p = reset ? 0 : page.value
    const params = { page: p, size: 10 }
    if (categoryId.value != null) params.categoryId = categoryId.value
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    const { data } = await fetchShops(params)
    if (reset) list.value = data.content
    else list.value = list.value.concat(data.content)
    page.value = data.number
    totalPages.value = data.totalPages
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 0
  load(true)
}

function more() {
  if (page.value >= totalPages.value - 1) return
  page.value += 1
  load(false)
}

watch(categoryId, () => reload())

onMounted(async () => {
  await loadCats()
  await load(true)
})
</script>
