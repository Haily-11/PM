<script setup>
import { onMounted, ref } from "vue"
import { useRouter } from "vue-router"

import { currentUser, logout } from "../../api/auth/index.js"

const router = useRouter()
const user = ref(null)

onMounted(async () => {
  user.value = await currentUser()
})

async function signOut() {
  await logout()
  await router.push("/login")
}
</script>

<template>
  <main class="home-page">
    <section class="home-card">
      <p class="eyebrow">PROJECT MANAGEMENT</p>
      <h1>欢迎使用项目管理系统</h1>
      <p v-if="user">当前用户：{{ user.displayName }}</p>
      <p>项目资料管理已经启用，成员安排、任务进度和统计功能将在后续任务中实现。</p>
      <div class="home-actions">
        <RouterLink v-if="user?.role === 'ADMIN'" to="/admin/departments">进入管理控制台</RouterLink>
        <RouterLink v-if="user?.role === 'PROJECT_MANAGER'" to="/projects">进入项目管理</RouterLink>
        <button class="secondary" type="button" @click="signOut">退出登录</button>
      </div>
    </section>
  </main>
</template>
