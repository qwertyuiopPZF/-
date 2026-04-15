<template>
  <div class="page">
    <div class="block" style="margin-top: 16px">
      <h3>注册</h3>
      <div class="form">
        <label>手机号</label>
        <input v-model="form.mobile" maxlength="11" />
        <label>昵称</label>
        <input v-model="form.nickname" maxlength="16" />
        <label>密码</label>
        <input v-model="form.password" type="password" />
        <p v-if="msg" style="color: var(--dp-orange)">{{ msg }}</p>
        <button class="btn-main" type="button" :disabled="loading" @click="go">注册</button>
        <router-link class="btn-line" to="/login" style="display: block; text-align: center">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../api/auth'
import { useUserStore } from '../stores/user'

const router = useRouter()
const user = useUserStore()
const form = reactive({ mobile: '', nickname: '', password: '' })
const msg = ref('')
const loading = ref(false)

async function go() {
  msg.value = ''
  loading.value = true
  try {
    const { data } = await register(form)
    user.setAuth(data.token, data.user)
    router.replace('/')
  } catch (e) {
    msg.value = e.response?.data?.message || '注册失败'
  } finally {
    loading.value = false
  }
}
</script>
