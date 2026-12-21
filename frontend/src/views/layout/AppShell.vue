<script setup>
import { computed, onMounted, ref } from "vue"
import { RouterLink, RouterView, useRouter } from "vue-router"

import { currentUser, logout } from "../../api/auth/index.js"

const router = useRouter()
const user = ref(null)

const role = computed(() => user.value?.role ?? "")
const isAdmin = computed(() => role.value === "ADMIN")
const isMember = computed(() => role.value === "PROJECT_MEMBER")

const initial = computed(() => (user.value?.displayName || "P").slice(0, 1))

const workspaceName = computed(() => {
  if (isAdmin.value) return "管理控制台"
  return isMember.value ? "成员工作区" : "项目工作区"
})

const searchHint = computed(() => (isAdmin.value ? "搜索用户、部门" : "搜索项目、任务"))

const roleName = computed(
  () =>
    ({
      ADMIN: "系统管理员",
      PROJECT_MANAGER: "项目负责人",
      PROJECT_MEMBER: "项目成员"
    })[role.value] ?? "项目协作"
)

onMounted(async () => {
  try {
    user.value = await currentUser()
  } catch {
    user.value = null
  }
})

async function signOut() {
  await logout()
  await router.push("/login")
}
</script>

<template>
  <div class="admin-shell">
    <header class="app-topbar">
      <div style="display: flex; align-items: center">
        <div class="app-brand">
          <span>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M9.5 4 4 12l5.5 8" />
              <path d="M16 4 10.5 12 16 20" />
            </svg>
          </span>
          <strong>项目管理系统</strong>
        </div>
        <div class="app-search">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
            <circle cx="11" cy="11" r="7" />
            <path d="m20 20-3.6-3.6" />
          </svg>
          {{ searchHint }}
        </div>
      </div>

      <div class="app-tools">
        <span class="icon-round" title="帮助">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
            <circle cx="12" cy="12" r="9" />
            <path d="M9.5 9.5a2.5 2.5 0 1 1 3.4 2.3c-.6.3-.9.8-.9 1.5v.4" />
            <path d="M12 17h.01" />
          </svg>
        </span>
        <span class="icon-round" title="消息">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
            <path d="M18 9a6 6 0 1 0-12 0c0 5-2 7-2 7h16s-2-2-2-7" />
            <path d="M10.5 20a2 2 0 0 0 3 0" />
          </svg>
        </span>
        <div class="top-user">
          <span class="avatar">{{ initial }}</span>
          <div>
            <strong>{{ user?.displayName || "未登录" }}</strong>
            <small>{{ isAdmin ? "管理员账号" : roleName }}</small>
          </div>
        </div>
      </div>
    </header>

    <div class="app-body">
      <aside class="admin-sidebar">
        <div class="side-switcher">
          <span>
            <svg v-if="isAdmin" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 3 4 7v10l8 4 8-4V7z" />
              <path d="M12 12 4 8M12 12l8-4M12 12v9" />
            </svg>
            <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
              <rect x="3" y="7" width="18" height="13" rx="2.5" />
              <path d="M8 7V5.5A1.5 1.5 0 0 1 9.5 4h5A1.5 1.5 0 0 1 16 5.5V7" />
            </svg>
          </span>
          <strong>{{ workspaceName }}</strong>
          <svg class="chev" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="m6 9 6 6 6-6" />
          </svg>
        </div>

        <nav class="admin-navigation">
          <RouterLink to="/">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
              <path d="M3 10.5 12 3l9 7.5V20a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1z" />
            </svg>
            工作台首页
          </RouterLink>

          <template v-if="isAdmin">
            <p class="nav-group-title">组织与权限</p>
            <RouterLink to="/admin/departments">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="M4 21V7l8-4 8 4v14" />
                <path d="M9 21v-5h6v5" />
                <path d="M9 10h.01M15 10h.01" />
              </svg>
              部门管理
            </RouterLink>
            <RouterLink to="/admin/users">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="9" cy="8" r="3.2" />
                <path d="M3 20a6 6 0 0 1 12 0" />
                <path d="M16 11a3 3 0 1 0-1.6-5.5M18 20a5.4 5.4 0 0 0-2.2-4.3" />
              </svg>
              用户管理
            </RouterLink>
            <p class="nav-group-title">数据</p>
            <RouterLink to="/admin/statistics">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="M4 19V9M10 19V5M16 19v-6M22 19H2" />
              </svg>
              统计分析
            </RouterLink>
          </template>

          <template v-else>
            <RouterLink to="/projects">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="7" width="18" height="13" rx="2.5" />
                <path d="M8 7V5.5A1.5 1.5 0 0 1 9.5 4h5A1.5 1.5 0 0 1 16 5.5V7" />
              </svg>
              项目管理
            </RouterLink>
            <RouterLink v-if="isMember" to="/member/workbench">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="M4 6h16M4 12h10M4 18h7" />
              </svg>
              成员与任务
            </RouterLink>
            <p class="nav-group-title">数据</p>
            <RouterLink to="/projects/statistics">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="M4 19V9M10 19V5M16 19v-6M22 19H2" />
              </svg>
              统计分析
            </RouterLink>
          </template>
        </nav>

        <div class="side-footer">
          <div class="side-user">
            <span class="avatar">{{ initial }}</span>
            <div>
              <strong>{{ user?.displayName || "未登录" }}</strong>
              <small>{{ isAdmin ? "管理员账号" : roleName }}</small>
            </div>
          </div>
          <button class="logout-button" type="button" @click="signOut">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
              <path d="m16 17 5-5-5-5M21 12H9" />
            </svg>
            退出登录
          </button>
        </div>
      </aside>

      <main class="admin-main">
        <RouterView />
      </main>
    </div>
  </div>
</template>
