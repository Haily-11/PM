<script setup>
import { useRouter } from "vue-router"

import { logout } from "../../api/auth/index.js"

const router = useRouter()

async function signOut() {
  await logout()
  await router.push("/login")
}
</script>

<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <div class="sidebar-brand">
        <span>PM</span>
        <div>
          <strong>项目管理系统</strong>
          <small>管理控制台</small>
        </div>
      </div>

      <nav class="admin-navigation">
        <RouterLink to="/admin/departments">部门管理</RouterLink>
        <RouterLink to="/admin/users">用户管理</RouterLink>
        <RouterLink to="/admin/statistics">统计分析</RouterLink>
      </nav>

      <button class="logout-button" type="button" @click="signOut">退出登录</button>
    </aside>

    <main class="admin-main">
      <RouterView />
    </main>
  </div>
</template>
