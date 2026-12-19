<script setup>
import { onMounted, reactive, ref } from "vue"

import {
  createDepartment,
  listDepartments,
  setDepartmentEnabled,
  updateDepartment
} from "../../api/admin/index.js"

const departments = ref([])
const keyword = ref("")
const editingId = ref(null)
const errorMessage = ref("")
const form = reactive({ code: "", name: "", description: "" })

onMounted(loadDepartments)

async function loadDepartments() {
  departments.value = await listDepartments(keyword.value)
}

async function submit() {
  errorMessage.value = ""
  if (!form.code.trim() || !form.name.trim()) {
    errorMessage.value = "部门编码和部门名称不能为空"
    return
  }

  const payload = {
    code: form.code.trim(),
    name: form.name.trim(),
    description: form.description.trim()
  }
  const saved = editingId.value
    ? await updateDepartment(editingId.value, payload)
    : await createDepartment(payload)
  const index = departments.value.findIndex(item => item.id === saved.id)
  if (index >= 0) {
    departments.value[index] = saved
  } else {
    departments.value.push(saved)
  }
  resetForm()
}

function edit(department) {
  editingId.value = department.id
  form.code = department.code
  form.name = department.name
  form.description = department.description ?? ""
}

function resetForm() {
  editingId.value = null
  form.code = ""
  form.name = ""
  form.description = ""
}

async function changeStatus(department) {
  const saved = await setDepartmentEnabled(department.id, !department.enabled)
  const index = departments.value.findIndex(item => item.id === saved.id)
  departments.value[index] = saved
}
</script>

<template>
  <section class="page-card">
    <header class="page-heading">
      <div>
        <p class="eyebrow">ORGANIZATION</p>
        <h2>部门管理</h2>
        <p>维护组织部门及其启用状态，为用户和项目归属提供基础数据。</p>
      </div>
      <div class="search-box">
        <input v-model="keyword" placeholder="搜索部门编码或名称" @keyup.enter="loadDepartments">
        <button class="secondary" type="button" @click="loadDepartments">查询</button>
      </div>
    </header>

    <div class="content-grid">
      <form class="editor-card" @submit.prevent="submit">
        <h3>{{ editingId ? "修改部门" : "新增部门" }}</h3>
        <label>
          <span>部门编码</span>
          <input v-model="form.code" data-test="department-code" placeholder="例如 TECH">
        </label>
        <label>
          <span>部门名称</span>
          <input v-model="form.name" data-test="department-name" placeholder="例如 技术部">
        </label>
        <label>
          <span>部门说明</span>
          <textarea
            v-model="form.description"
            data-test="department-description"
            rows="4"
            placeholder="填写部门职责"
          />
        </label>
        <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
        <div class="form-actions">
          <button data-test="department-submit" type="button" @click="submit">
            {{ editingId ? "保存修改" : "创建部门" }}
          </button>
          <button v-if="editingId" class="secondary" type="button" @click="resetForm">取消</button>
        </div>
      </form>

      <div class="table-card">
        <table>
          <thead>
            <tr>
              <th>编码</th>
              <th>部门名称</th>
              <th>说明</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="department in departments" :key="department.id">
              <td>{{ department.code }}</td>
              <td>{{ department.name }}</td>
              <td>{{ department.description || "—" }}</td>
              <td>
                <span :class="['status', department.enabled ? 'enabled' : 'disabled']">
                  {{ department.enabled ? "启用" : "停用" }}
                </span>
              </td>
              <td class="row-actions">
                <button class="text-button" type="button" @click="edit(department)">修改</button>
                <button class="text-button" type="button" @click="changeStatus(department)">
                  {{ department.enabled ? "停用" : "启用" }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </section>
</template>
