<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from "vue"

import {
  createUser,
  listDepartments,
  listUsers,
  setUserEnabled,
  updateUser
} from "../../api/admin/index.js"

const users = ref([])
const departments = ref([])
const keyword = ref("")
const roleFilter = ref("")
const statusFilter = ref("")
const editingId = ref(null)
const drawerOpen = ref(false)
const errorMessage = ref("")
const form = reactive({
  account: "",
  password: "",
  displayName: "",
  role: "PROJECT_MEMBER",
  departmentId: "",
  contact: ""
})

onMounted(() => {
  loadPageData()
  window.addEventListener("keydown", onKeydown)
})

onBeforeUnmount(() => {
  window.removeEventListener("keydown", onKeydown)
  document.body.style.overflow = ""
})

watch(drawerOpen, open => {
  document.body.style.overflow = open ? "hidden" : ""
})

function onKeydown(event) {
  if (event.key === "Escape" && drawerOpen.value) closeDrawer()
}

async function loadPageData() {
  const [departmentData, userData] = await Promise.all([
    listDepartments(),
    listUsers(keyword.value)
  ])
  departments.value = departmentData.filter(department => department.enabled)
  users.value = userData
  if (!form.departmentId && departments.value.length > 0) {
    form.departmentId = departments.value[0].id
  }
}

async function searchUsers() {
  users.value = await listUsers(keyword.value)
}

const visibleUsers = computed(() => {
  return users.value.filter(user => {
    if (roleFilter.value && user.role !== roleFilter.value) return false
    if (statusFilter.value === "enabled" && !user.enabled) return false
    if (statusFilter.value === "disabled" && user.enabled) return false
    return true
  })
})

const roleSummary = computed(() => {
  const list = visibleUsers.value
  return {
    total: list.length,
    manager: list.filter(user => user.role === "PROJECT_MANAGER").length,
    disabled: list.filter(user => !user.enabled).length
  }
})

const drawerTitle = computed(() => (editingId.value ? "修改用户" : "新建用户"))

function openCreate() {
  resetForm()
  errorMessage.value = ""
  drawerOpen.value = true
}

function closeDrawer() {
  drawerOpen.value = false
  errorMessage.value = ""
}

async function resetFilters() {
  keyword.value = ""
  roleFilter.value = ""
  statusFilter.value = ""
  await searchUsers()
}

async function submit() {
  errorMessage.value = ""
  if (!form.displayName.trim() || !form.role || !form.departmentId) {
    errorMessage.value = "姓名、角色和所属部门不能为空"
    return
  }
  if (!editingId.value && (!form.account.trim() || !form.password)) {
    errorMessage.value = "登录账号和初始密码不能为空"
    return
  }

  try {
    const commonData = {
      displayName: form.displayName.trim(),
      role: form.role,
      departmentId: form.departmentId,
      contact: form.contact.trim()
    }
    const saved = editingId.value
      ? await updateUser(editingId.value, commonData)
      : await createUser({
          account: form.account.trim(),
          password: form.password,
          ...commonData
        })
    const index = users.value.findIndex(user => user.id === saved.id)
    if (index >= 0) {
      users.value[index] = saved
    } else {
      users.value.push(saved)
    }
    drawerOpen.value = false
    resetForm()
  } catch (error) {
    errorMessage.value = error.response?.data?.message ?? "用户保存失败，请稍后重试"
  }
}

function edit(user) {
  editingId.value = user.id
  form.account = user.account
  form.password = ""
  form.displayName = user.displayName
  form.role = user.role
  form.departmentId = user.departmentId
  form.contact = user.contact ?? ""
  errorMessage.value = ""
  drawerOpen.value = true
}

function resetForm() {
  editingId.value = null
  form.account = ""
  form.password = ""
  form.displayName = ""
  form.role = "PROJECT_MEMBER"
  form.departmentId = departments.value[0]?.id ?? ""
  form.contact = ""
}

async function changeStatus(user) {
  const saved = await setUserEnabled(user.id, !user.enabled)
  const index = users.value.findIndex(item => item.id === saved.id)
  users.value[index] = saved
}

function departmentName(departmentId) {
  return departments.value.find(department => department.id === departmentId)?.name ?? "—"
}

function roleName(role) {
  return {
    ADMIN: "系统管理员",
    PROJECT_MANAGER: "项目负责人",
    PROJECT_MEMBER: "项目成员"
  }[role] ?? role
}

function roleTone(role) {
  return {
    ADMIN: "tone-violet",
    PROJECT_MANAGER: "tone-sky",
    PROJECT_MEMBER: "tone-amber"
  }[role] ?? ""
}
</script>

<template>
  <section class="page-card">
    <header class="page-head">
      <div>
        <p class="eyebrow">IDENTITY</p>
        <h2>用户管理</h2>
        <p class="head-sub">
          维护系统账号、角色、所属部门及账号启用状态，角色决定可访问的功能范围。
        </p>
      </div>
      <div class="head-actions">
        <button class="primary-btn" type="button" @click="openCreate">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round">
            <path d="M12 5v14M5 12h14" />
          </svg>
          新建用户
        </button>
      </div>
    </header>

    <div class="toolbar">
      <label class="search">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round">
          <circle cx="11" cy="11" r="7" />
          <path d="m20 20-3.5-3.5" />
        </svg>
        <input
          v-model="keyword"
          aria-label="搜索账号或姓名"
          placeholder="搜索账号或姓名"
          @keyup.enter="searchUsers"
        >
      </label>
      <select v-model="roleFilter" aria-label="按角色筛选">
        <option value="">全部角色</option>
        <option value="ADMIN">系统管理员</option>
        <option value="PROJECT_MANAGER">项目负责人</option>
        <option value="PROJECT_MEMBER">项目成员</option>
      </select>
      <select v-model="statusFilter" aria-label="按状态筛选">
        <option value="">全部状态</option>
        <option value="enabled">仅看启用</option>
        <option value="disabled">仅看停用</option>
      </select>
      <button class="reset-btn" type="button" @click="resetFilters">重置</button>
      <span class="count">
        共 {{ roleSummary.total }} 个账号 · 负责人 {{ roleSummary.manager }} · 停用 {{ roleSummary.disabled }}
      </span>
    </div>

    <div class="list-head">
      <h3>用户列表</h3>
      <span>账号创建后不可修改；停用后无法登录</span>
    </div>

    <div v-if="!visibleUsers.length" class="empty-state">
      <span class="empty-badge">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="12" cy="8" r="3.6" />
          <path d="M4.5 20c1.2-3.6 4-5.4 7.5-5.4s6.3 1.8 7.5 5.4" />
        </svg>
      </span>
      <h4>{{ users.length ? "没有符合条件的账号" : "还没有创建任何账号" }}</h4>
      <p>
        {{ users.length
          ? "换个关键词，或把角色、状态筛选改回“全部”再试一次。"
          : "账号决定谁能登录系统：先建一个项目负责人，再给组员建项目成员账号。" }}
      </p>
      <div class="empty-actions">
        <button v-if="!users.length" class="primary-btn" type="button" @click="openCreate">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round">
            <path d="M12 5v14M5 12h14" />
          </svg>
          新建第一个账号
        </button>
        <button v-else class="ghost-btn" type="button" @click="resetFilters">清空筛选</button>
      </div>
    </div>

    <div v-else class="table-card">
      <table>
        <thead>
          <tr>
            <th>用户</th>
            <th>角色</th>
            <th>部门</th>
            <th>联系方式</th>
            <th>状态</th>
            <th class="col-actions">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in visibleUsers" :key="user.id">
            <td>
              <div class="cell-main">
                <span :class="['cell-avatar', roleTone(user.role)]">{{ user.displayName.slice(0, 1) }}</span>
                <span class="cell-text">
                  <strong>{{ user.displayName }}</strong>
                  <small>{{ user.account }}</small>
                </span>
              </div>
            </td>
            <td>
              <span :class="['status', roleTone(user.role)]">{{ roleName(user.role) }}</span>
            </td>
            <td>{{ departmentName(user.departmentId) }}</td>
            <td class="col-contact">{{ user.contact || "—" }}</td>
            <td>
              <span :class="['status', user.enabled ? 'enabled' : 'disabled']">
                {{ user.enabled ? "启用" : "停用" }}
              </span>
            </td>
            <td class="row-actions col-actions">
              <button class="text-button" type="button" @click="edit(user)">修改</button>
              <button class="text-button" type="button" @click="changeStatus(user)">
                {{ user.enabled ? "停用" : "启用" }}
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div :class="['drawer-layer', { open: drawerOpen }]">
      <div class="overlay" @click="closeDrawer"></div>
      <aside class="drawer" role="dialog" aria-modal="true" :aria-label="drawerTitle">
        <div class="dhead">
          <div>
            <h2>{{ drawerTitle }}</h2>
            <p>
              {{ editingId
                ? "账号不可修改；姓名、角色与部门保存后立即生效。"
                : "为成员创建登录账号，角色决定进入哪一套工作台。" }}
            </p>
          </div>
          <button class="x" type="button" aria-label="关闭" @click="closeDrawer">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round">
              <path d="M6 6l12 12M18 6 6 18" />
            </svg>
          </button>
        </div>

        <div class="dbody">
          <section class="sec">
            <h3>账号</h3>
            <div class="fields">
              <label>
                <span>登录账号</span>
                <input
                  v-model="form.account"
                  data-test="user-account"
                  :disabled="Boolean(editingId)"
                  placeholder="例如 leader"
                >
              </label>
              <label v-if="!editingId">
                <span>初始密码</span>
                <input
                  v-model="form.password"
                  data-test="user-password"
                  placeholder="请输入初始密码"
                  type="password"
                >
              </label>
              <label v-else class="full">
                <span>账号</span>
                <input :value="form.account" disabled>
              </label>
            </div>
            <p v-if="!editingId" class="field-hint">账号一经创建不可修改，初始密码建议交给本人首次登录后自行更换。</p>
          </section>

          <section class="sec">
            <h3>基本信息</h3>
            <div class="fields">
              <label class="full">
                <span>姓名</span>
                <input v-model="form.displayName" data-test="user-name" placeholder="请输入姓名">
              </label>
              <label>
                <span>角色</span>
                <select v-model="form.role" data-test="user-role">
                  <option value="ADMIN">系统管理员</option>
                  <option value="PROJECT_MANAGER">项目负责人</option>
                  <option value="PROJECT_MEMBER">项目成员</option>
                </select>
              </label>
              <label>
                <span>所属部门</span>
                <select v-model="form.departmentId" data-test="user-department">
                  <option v-for="department in departments" :key="department.id" :value="department.id">
                    {{ department.name }}
                  </option>
                </select>
              </label>
              <label class="full">
                <span>联系方式</span>
                <input v-model="form.contact" data-test="user-contact" placeholder="邮箱或电话号码">
              </label>
            </div>
          </section>
        </div>

        <div class="dfoot">
          <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
          <div class="dfoot-btns">
            <button class="ghost-btn" type="button" @click="closeDrawer">取消</button>
            <button class="primary-btn" data-test="user-submit" type="button" @click="submit">
              {{ editingId ? "保存修改" : "创建用户" }}
            </button>
          </div>
        </div>
      </aside>
    </div>
  </section>
</template>

<style scoped>
.empty-state .empty-badge {
  display: grid;
  width: 46px;
  height: 46px;
  place-items: center;
  margin-bottom: 12px;
  border-radius: 10px;
  color: var(--mint-deep);
  background: var(--mint-soft);
}

.empty-state .empty-badge svg {
  width: 22px;
  height: 22px;
}

.table-card {
  padding: 6px 18px 10px;
}

.table-card .col-contact {
  max-width: 240px;
  color: var(--ink-2);
}

.table-card .col-actions {
  text-align: right;
  white-space: nowrap;
}

.table-card .row-actions {
  justify-content: flex-end;
}
</style>
