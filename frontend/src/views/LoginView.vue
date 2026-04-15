<template>
  <div class="page">
    <div class="block" style="margin-top: 16px">
      <h3>登录</h3>
      <div class="form">
        <label>手机号</label>
        <input v-model="form.mobile" maxlength="11" />
        <label>密码</label>
        <input v-model="form.password" type="password" />
        <p v-if="msg" style="color: var(--dp-orange)">{{ msg }}</p>
        <button class="btn-main" type="button" :disabled="loading" @click="go">登录</button>
        <router-link class="btn-line" to="/register" style="display: block; text-align: center">注册账号</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { login } from '../api/auth'
import { useUserStore } from '../stores/user'

const router = useRouter()
const route = useRoute()
const user = useUserStore()
const form = reactive({ mobile: '13900139000', password: '123456' })
const msg = ref('')
const loading = ref(false)

async function go() {
  msg.value = ''
  loading.value = true
  try {
    const { data } = await login(form)
    user.setAuth(data.token, data.user)
    router.replace(route.query.redirect || '/')
  } catch (e) {
    msg.value = e.response?.data?.message || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>
