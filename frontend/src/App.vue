<template>
  <div class="app">
    <header class="top">
      <router-link to="/" class="brand">黑马点评</router-link>
      <div class="top-right">
        <router-link v-if="!user.token" to="/login">登录</router-link>
        <router-link v-if="!user.token" to="/register">注册</router-link>
        <router-link v-if="user.token" to="/profile">我的</router-link>
      </div>
    </header>
    <router-view />
  </div>
</template>

<script setup>
import { useUserStore } from './stores/user'
const user = useUserStore()
</script>
