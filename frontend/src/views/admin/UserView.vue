<script setup>
import { onMounted, reactive, ref } from "vue"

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
const editingId = ref(null)
const errorMessage = ref("")
const form = reactive({
  account: "",
  password: "",
  displayName: "",
  role: "PROJECT_MEMBER",
  departmentId: "",
  contact: ""
})

onMounted(loadPageData)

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
</script>

<template>
  <section class="page-card">
    <header class="page-heading">
      <div>
        <p class="eyebrow">IDENTITY</p>
        <h2>用户管理</h2>
        <p>维护系统账号、角色、所属部门及账号启用状态。</p>
      </div>
      <div class="search-box">
        <input v-model="keyword" placeholder="搜索账号或姓名" @keyup.enter="searchUsers">
        <button class="secondary" type="button" @click="searchUsers">查询</button>
      </div>
    </header>

    <div class="content-grid">
      <form class="editor-card" @submit.prevent="submit">
        <h3>{{ editingId ? "修改用户" : "新增用户" }}</h3>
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
        <label>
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
        <label>
          <span>联系方式</span>
          <input v-model="form.contact" data-test="user-contact" placeholder="邮箱或电话号码">
        </label>
        <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
        <div class="form-actions">
          <button data-test="user-submit" type="button" @click="submit">
            {{ editingId ? "保存修改" : "创建用户" }}
          </button>
          <button v-if="editingId" class="secondary" type="button" @click="resetForm">取消</button>
        </div>
      </form>

      <div class="table-card">
        <table>
          <thead>
            <tr>
              <th>账号</th>
              <th>姓名</th>
              <th>角色</th>
              <th>部门</th>
              <th>联系方式</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id">
              <td>{{ user.account }}</td>
              <td>{{ user.displayName }}</td>
              <td>{{ roleName(user.role) }}</td>
              <td>{{ departmentName(user.departmentId) }}</td>
              <td>{{ user.contact || "—" }}</td>
              <td>
                <span :class="['status', user.enabled ? 'enabled' : 'disabled']">
                  {{ user.enabled ? "启用" : "停用" }}
                </span>
              </td>
              <td class="row-actions">
                <button class="text-button" type="button" @click="edit(user)">修改</button>
                <button class="text-button" type="button" @click="changeStatus(user)">
                  {{ user.enabled ? "停用" : "启用" }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </section>
</template>
