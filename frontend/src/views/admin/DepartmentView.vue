<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from "vue"

import {
  createDepartment,
  listDepartments,
  setDepartmentEnabled,
  updateDepartment
} from "../../api/admin/index.js"

const departments = ref([])
const keyword = ref("")
const statusFilter = ref("")
const editingId = ref(null)
const drawerOpen = ref(false)
const errorMessage = ref("")
const form = reactive({ code: "", name: "", description: "" })

onMounted(() => {
  loadDepartments()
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

async function loadDepartments() {
  departments.value = await listDepartments(keyword.value)
}

const visibleDepartments = computed(() => {
  if (statusFilter.value === "enabled") return departments.value.filter(item => item.enabled)
  if (statusFilter.value === "disabled") return departments.value.filter(item => !item.enabled)
  return departments.value
})

const drawerTitle = computed(() => (editingId.value ? "修改部门" : "新建部门"))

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
  statusFilter.value = ""
  await loadDepartments()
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
  drawerOpen.value = false
  resetForm()
}

function edit(department) {
  editingId.value = department.id
  form.code = department.code
  form.name = department.name
  form.description = department.description ?? ""
  errorMessage.value = ""
  drawerOpen.value = true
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
    <header class="page-head">
      <div>
        <p class="eyebrow">ORGANIZATION</p>
        <h2>部门管理</h2>
        <p class="head-sub">
          维护组织部门及其启用状态，为用户归属与项目归属提供基础数据。
        </p>
      </div>
      <div class="head-actions">
        <button class="primary-btn" type="button" @click="openCreate">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round">
            <path d="M12 5v14M5 12h14" />
          </svg>
          新建部门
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
          aria-label="搜索部门编码或名称"
          placeholder="搜索部门编码或名称"
          @keyup.enter="loadDepartments"
        >
      </label>
      <select v-model="statusFilter" aria-label="按状态筛选部门">
        <option value="">全部状态</option>
        <option value="enabled">仅看启用</option>
        <option value="disabled">仅看停用</option>
      </select>
      <button class="reset-btn" type="button" @click="resetFilters">重置</button>
      <span class="count">共 {{ visibleDepartments.length }} 个部门</span>
    </div>

    <div class="list-head">
      <h3>部门列表</h3>
      <span>停用后该部门不再出现在用户与项目的可选项里</span>
    </div>

    <div v-if="!visibleDepartments.length" class="empty-state">
      <span class="empty-badge">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
          <path d="M3 21h18M5 21V8l7-4 7 4v13" />
          <path d="M9.5 21v-5h5v5" />
        </svg>
      </span>
      <h4>{{ departments.length ? "没有符合条件的部门" : "还没有创建任何部门" }}</h4>
      <p>
        {{ departments.length
          ? "换个关键词或把状态筛选改回“全部状态”再试一次。"
          : "部门是用户归属与项目归属的基础，先建一个部门，之后新增用户和项目时就能直接选到它。" }}
      </p>
      <div class="empty-actions">
        <button v-if="!departments.length" class="primary-btn" type="button" @click="openCreate">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round">
            <path d="M12 5v14M5 12h14" />
          </svg>
          新建第一个部门
        </button>
        <button v-else class="ghost-btn" type="button" @click="resetFilters">清空筛选</button>
      </div>
    </div>

    <div v-else class="table-card">
      <table>
        <thead>
          <tr>
            <th>编码</th>
            <th>部门名称</th>
            <th>说明</th>
            <th>状态</th>
            <th class="col-actions">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="department in visibleDepartments" :key="department.id">
            <td><span class="code-chip">{{ department.code }}</span></td>
            <td><strong>{{ department.name }}</strong></td>
            <td class="col-desc">{{ department.description || "—" }}</td>
            <td>
              <span :class="['status', department.enabled ? 'enabled' : 'disabled']">
                {{ department.enabled ? "启用" : "停用" }}
              </span>
            </td>
            <td class="row-actions col-actions">
              <button class="text-button" type="button" @click="edit(department)">修改</button>
              <button class="text-button" type="button" @click="changeStatus(department)">
                {{ department.enabled ? "停用" : "启用" }}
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
                ? "调整部门信息后保存，已归属的用户与项目会同步显示新名称。"
                : "部门编码创建后用于标识归属，建议使用大写英文简写。" }}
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
            <h3>部门信息</h3>
            <div class="fields">
              <label>
                <span>部门编码</span>
                <input v-model="form.code" data-test="department-code" placeholder="例如 TECH">
              </label>
              <label>
                <span>部门名称</span>
                <input v-model="form.name" data-test="department-name" placeholder="例如 技术部">
              </label>
              <label class="full">
                <span>部门说明</span>
                <textarea
                  v-model="form.description"
                  data-test="department-description"
                  rows="4"
                  placeholder="填写部门职责，例如：负责系统研发与迭代"
                />
              </label>
            </div>
          </section>
        </div>

        <div class="dfoot">
          <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
          <div class="dfoot-btns">
            <button class="ghost-btn" type="button" @click="closeDrawer">取消</button>
            <button class="primary-btn" data-test="department-submit" type="button" @click="submit">
              {{ editingId ? "保存修改" : "创建部门" }}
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

.table-card .col-desc {
  max-width: 380px;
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
