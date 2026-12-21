<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from "vue"
import { useRoute } from "vue-router"

import DateField from "../../components/DateField.vue"
import DateRangeField from "../../components/DateRangeField.vue"

import {
  addProjectMember,
  changeProjectTaskProgress,
  changeProjectTaskStatus,
  createProject,
  createProjectTask,
  deleteProjectTask,
  listProjectMemberCandidates,
  listProjectMembers,
  listProjectStages,
  listProjectTasks,
  listProjects,
  listProjectStatusHistory,
  listProjectTaskProgressHistory,
  listReferenceDepartments,
  removeProjectMember,
  updateProject
} from "../../api/project/index.js"

const route = useRoute()
const projects = ref([])
const departments = ref([])
const editingId = ref(null)
const drawerOpen = ref(false)
const historyProject = ref(null)
const statusHistory = ref([])
const memberProject = ref(null)
const members = ref([])
const memberCandidates = ref([])
const memberUserId = ref("")
const memberError = ref("")
const taskProject = ref(null)
const tasks = ref([])
const taskMembers = ref([])
const taskStages = ref([])
const taskError = ref("")
const progressDescription = ref("")
const progressHistoryTask = ref(null)
const progressHistory = ref([])
const taskForm = reactive({
  title: "",
  description: "",
  stageId: "",
  weight: 1,
  assigneeId: "",
  priority: "NORMAL",
  plannedStartDate: "",
  plannedEndDate: ""
})
const originalStatus = ref("")
const errorMessage = ref("")
const filters = reactive({
  keyword: "",
  status: "",
  departmentId: "",
  plannedStartFrom: "",
  plannedEndTo: ""
})
const form = reactive({
  projectCode: "",
  name: "",
  summary: "",
  departmentId: "",
  priority: "NORMAL",
  plannedStartDate: "",
  plannedEndDate: "",
  actualStartDate: "",
  actualEndDate: "",
  budget: "",
  status: "NOT_STARTED",
  statusChangeNote: ""
})

onMounted(() => {
  loadPageData()
  window.addEventListener("keydown", onKeydown)
  if (route?.query?.new === "1") openCreate()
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
  const [departmentData, projectData] = await Promise.all([
    listReferenceDepartments(),
    listProjects()
  ])
  departments.value = departmentData
  projects.value = projectData
  if (!form.departmentId) form.departmentId = departments.value[0]?.id ?? ""
}

async function searchProjects() {
  projects.value = await listProjects({
    keyword: filters.keyword,
    status: filters.status || undefined,
    departmentId: filters.departmentId || undefined,
    plannedStartFrom: filters.plannedStartFrom || undefined,
    plannedEndTo: filters.plannedEndTo || undefined
  })
}

async function resetFilters() {
  filters.keyword = ""
  filters.status = ""
  filters.departmentId = ""
  filters.plannedStartFrom = ""
  filters.plannedEndTo = ""
  await searchProjects()
}

async function showStatusHistory(project) {
  errorMessage.value = ""
  try {
    historyProject.value = project
    statusHistory.value = await listProjectStatusHistory(project.id)
  } catch (error) {
    errorMessage.value = error.response?.data?.message ?? "状态历史加载失败，请稍后重试"
  }
}

async function showMembers(project) {
  memberError.value = ""
  memberProject.value = project
  memberUserId.value = ""
  try {
    members.value = await listProjectMembers(project.id)
    try {
      memberCandidates.value = await listProjectMemberCandidates(project.id)
    } catch {
      // 普通项目成员可以查看成员列表，但没有添加成员的权限。
      memberCandidates.value = []
    }
  } catch (error) {
    memberError.value = error.response?.data?.message ?? "项目成员加载失败，请稍后重试"
  }
}

async function addMember() {
  memberError.value = ""
  if (!memberUserId.value) {
    memberError.value = "请选择要添加的成员"
    return
  }
  try {
    const member = await addProjectMember(memberProject.value.id, memberUserId.value)
    members.value.push(member)
    memberCandidates.value = memberCandidates.value.filter(user => user.id !== member.userId)
    memberUserId.value = ""
  } catch (error) {
    memberError.value = error.response?.data?.message ?? "项目成员添加失败，请稍后重试"
  }
}

async function removeMember(member) {
  memberError.value = ""
  try {
    await removeProjectMember(memberProject.value.id, member.userId)
    members.value = members.value.filter(item => item.userId !== member.userId)
    memberCandidates.value = await listProjectMemberCandidates(memberProject.value.id)
  } catch (error) {
    memberError.value = error.response?.data?.message ?? "项目成员移除失败，请稍后重试"
  }
}

async function showTasks(project) {
  taskError.value = ""
  taskProject.value = project
  resetTaskForm()
  try {
    const [taskData, memberData, stageData] = await Promise.all([
      listProjectTasks(project.id),
      listProjectMembers(project.id),
      listProjectStages(project.id)
    ])
    tasks.value = taskData
    taskMembers.value = memberData
    taskStages.value = stageData
  } catch (error) {
    taskError.value = error.response?.data?.message ?? "任务加载失败，请稍后重试"
  }
}

async function submitTask() {
  taskError.value = ""
  if (!taskForm.title.trim()) {
    taskError.value = "任务标题不能为空"
    return
  }
  try {
    const task = await createProjectTask(taskProject.value.id, {
      title: taskForm.title.trim(),
      description: taskForm.description.trim(),
      stageId: taskForm.stageId || null,
      weight: Number(taskForm.weight),
      assigneeId: taskForm.assigneeId || null,
      priority: taskForm.priority,
      plannedStartDate: taskForm.plannedStartDate || null,
      plannedEndDate: taskForm.plannedEndDate || null
    })
    tasks.value.push(task)
    await searchProjects()
    resetTaskForm()
  } catch (error) {
    taskError.value = error.response?.data?.message ?? "任务创建失败，请稍后重试"
  }
}

async function updateTaskStatus(task, status) {
  try {
    const saved = await changeProjectTaskStatus(taskProject.value.id, task.id, status)
    replaceTask(saved)
    await searchProjects()
  } catch (error) {
    taskError.value = error.response?.data?.message ?? "任务状态更新失败，请稍后重试"
  }
}

async function updateTaskProgress(task, event) {
  const progress = Number(event.target.value)
  try {
    const saved = await changeProjectTaskProgress(
      taskProject.value.id, task.id, progress, progressDescription.value
    )
    replaceTask(saved)
    progressDescription.value = ""
    await searchProjects()
  } catch (error) {
    taskError.value = error.response?.data?.message ?? "任务进度更新失败，请稍后重试"
  }
}

async function showTaskProgressHistory(task) {
  taskError.value = ""
  try {
    progressHistoryTask.value = task
    progressHistory.value = await listProjectTaskProgressHistory(taskProject.value.id, task.id)
  } catch (error) {
    taskError.value = error.response?.data?.message ?? "进度历史加载失败，请稍后重试"
  }
}

async function removeTask(task) {
  try {
    await deleteProjectTask(taskProject.value.id, task.id)
    tasks.value = tasks.value.filter(item => item.id !== task.id)
    await searchProjects()
  } catch (error) {
    taskError.value = error.response?.data?.message ?? "任务删除失败，请稍后重试"
  }
}

function replaceTask(saved) {
  const index = tasks.value.findIndex(task => task.id === saved.id)
  if (index >= 0) tasks.value[index] = saved
}

function resetTaskForm() {
  taskForm.title = ""
  taskForm.description = ""
  taskForm.stageId = ""
  taskForm.weight = 1
  taskForm.assigneeId = ""
  taskForm.priority = "NORMAL"
  taskForm.plannedStartDate = ""
  taskForm.plannedEndDate = ""
  progressDescription.value = ""
}

function closeTasks() {
  taskProject.value = null
  tasks.value = []
  taskMembers.value = []
  taskStages.value = []
  progressHistoryTask.value = null
  progressHistory.value = []
  taskError.value = ""
  resetTaskForm()
}

function closeMembers() {
  memberProject.value = null
  members.value = []
  memberCandidates.value = []
  memberUserId.value = ""
  memberError.value = ""
}

function closeStatusHistory() {
  historyProject.value = null
  statusHistory.value = []
}

function today() {
  const now = new Date()
  const pad = value => String(value).padStart(2, "0")
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`
}

const drawerTitle = computed(() => (editingId.value ? "修改项目" : "新建项目"))

function openCreate() {
  resetForm()
  form.plannedStartDate = today()
  errorMessage.value = ""
  drawerOpen.value = true
}

function closeDrawer() {
  drawerOpen.value = false
  errorMessage.value = ""
}

async function submit() {
  errorMessage.value = ""
  if (!form.projectCode.trim() || !form.name.trim()) {
    errorMessage.value = "项目编号和项目名称不能为空"
    return
  }
  if (!form.departmentId || !form.plannedStartDate || !form.plannedEndDate) {
    errorMessage.value = "所属部门和计划时间不能为空"
    return
  }
  if (form.plannedStartDate > form.plannedEndDate) {
    errorMessage.value = "计划开始时间不能晚于计划结束时间"
    return
  }

  try {
    const commonData = {
      projectCode: form.projectCode.trim(),
      name: form.name.trim(),
      summary: form.summary.trim(),
      departmentId: form.departmentId,
      priority: form.priority,
      plannedStartDate: form.plannedStartDate,
      plannedEndDate: form.plannedEndDate,
      budget: form.budget === "" ? null : Number(form.budget),
      status: form.status
    }
    const saved = editingId.value
      ? await updateProject(editingId.value, {
          ...commonData,
          actualStartDate: form.actualStartDate || null,
          actualEndDate: form.actualEndDate || null,
          ...(form.status !== originalStatus.value && form.statusChangeNote.trim()
            ? { statusChangeNote: form.statusChangeNote.trim() }
            : {})
        })
      : await createProject(commonData)
    const index = projects.value.findIndex(project => project.id === saved.id)
    if (index >= 0) {
      projects.value[index] = saved
    } else {
      projects.value.push(saved)
    }
    drawerOpen.value = false
    resetForm()
  } catch (error) {
    errorMessage.value = error.response?.data?.message ?? "项目保存失败，请稍后重试"
  }
}

function resetForm() {
  editingId.value = null
  originalStatus.value = ""
  form.projectCode = ""
  form.name = ""
  form.summary = ""
  form.departmentId = departments.value[0]?.id ?? ""
  form.priority = "NORMAL"
  form.plannedStartDate = ""
  form.plannedEndDate = ""
  form.actualStartDate = ""
  form.actualEndDate = ""
  form.budget = ""
  form.status = "NOT_STARTED"
  form.statusChangeNote = ""
}

function edit(project) {
  editingId.value = project.id
  originalStatus.value = project.status
  form.projectCode = project.projectCode
  form.name = project.name
  form.summary = project.summary ?? ""
  form.departmentId = project.departmentId
  form.priority = project.priority
  form.plannedStartDate = project.plannedStartDate
  form.plannedEndDate = project.plannedEndDate
  form.actualStartDate = project.actualStartDate ?? ""
  form.actualEndDate = project.actualEndDate ?? ""
  form.budget = project.budget ?? ""
  form.status = project.status
  form.statusChangeNote = ""
  errorMessage.value = ""
  drawerOpen.value = true
}

function priorityName(priority) {
  return {
    LOW: "低",
    NORMAL: "普通",
    MEDIUM: "中",
    HIGH: "高",
    URGENT: "紧急"
  }[priority] ?? priority
}

function shortDate(value) {
  return value ? String(value).slice(0, 10) : "未设定"
}

function moneyText(value) {
  if (value === null || value === undefined || value === "") return "预算未填"
  return `¥${Number(value).toLocaleString("zh-CN", { maximumFractionDigits: 2 })}`
}

function progressOf(project) {
  return Math.max(0, Math.min(100, Number(project.overallProgress) || 0))
}

const overview = computed(() => {
  const list = projects.value
  const total = list.length
  const inProgress = list.filter(project => project.status === "IN_PROGRESS").length
  const overdue = list.filter(project => project.overdue).length
  const average = total
    ? Math.round(list.reduce((sum, project) => sum + (Number(project.overallProgress) || 0), 0) / total)
    : 0
  return { total, inProgress, overdue, average }
})

const projectStatusTone = {
  NOT_STARTED: "muted",
  IN_PROGRESS: "info",
  PAUSED: "warn",
  COMPLETED: "enabled",
  CANCELLED: "muted"
}

function statusTone(status) {
  return projectStatusTone[status] ?? "muted"
}

function statusName(status) {
  return {
    NOT_STARTED: "未开始",
    IN_PROGRESS: "进行中",
    PAUSED: "已暂停",
    COMPLETED: "已完成",
    CANCELLED: "已取消"
  }[status] ?? status
}
</script>

<template>
  <section class="page-card list-page">
    <header class="page-head">
      <div>
        <p class="eyebrow">PROJECTS</p>
        <h2>项目管理</h2>
        <p class="head-sub">
          登记项目资料，维护计划时间、优先级、预算与执行状态，整体进度按任务权重自动汇总。
        </p>
      </div>
      <div class="head-actions">
        <button class="ghost-btn" type="button" @click="loadPageData">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
            <path d="M20 12a8 8 0 1 1-2.6-5.9" />
            <path d="M20 4v4.5h-4.5" />
          </svg>
          刷新
        </button>
        <button class="primary-btn" type="button" @click="openCreate">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round">
            <path d="M12 5v14M5 12h14" />
          </svg>
          新建项目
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
          v-model="filters.keyword"
          aria-label="搜索项目编号或名称"
          placeholder="搜索项目编号或名称"
          @keyup.enter="searchProjects"
        >
      </label>
      <select v-model="filters.status" aria-label="按状态筛选" @change="searchProjects">
        <option value="">全部状态</option>
        <option value="NOT_STARTED">未开始</option>
        <option value="IN_PROGRESS">进行中</option>
        <option value="PAUSED">已暂停</option>
        <option value="COMPLETED">已完成</option>
        <option value="CANCELLED">已取消</option>
      </select>
      <select v-model="filters.departmentId" aria-label="按部门筛选" @change="searchProjects">
        <option value="">全部部门</option>
        <option v-for="department in departments" :key="department.id" :value="department.id">
          {{ department.name }}
        </option>
      </select>
      <DateRangeField
        v-model:start="filters.plannedStartFrom"
        v-model:end="filters.plannedEndTo"
        start-label="计划开始"
        end-label="计划结束"
        @change="searchProjects"
      />
      <button class="reset-btn" type="button" @click="resetFilters">重置</button>
      <span class="count">共 {{ projects.length }} 个项目</span>
    </div>

    <div class="stat-grid">
      <article class="stat-card">
        <header>
          <span class="ico">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M3 7.5A1.5 1.5 0 0 1 4.5 6H9l2 2.5h8.5A1.5 1.5 0 0 1 21 10v8a1.5 1.5 0 0 1-1.5 1.5h-15A1.5 1.5 0 0 1 3 18V7.5Z" />
            </svg>
          </span>
        </header>
        <span>项目总数</span>
        <strong>{{ overview.total }}</strong>
        <em>当前筛选结果</em>
      </article>

      <article class="stat-card tone-sky">
        <header>
          <span class="ico">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="12" r="9" />
              <path d="M12 7v5l3.5 2" />
            </svg>
          </span>
        </header>
        <span>进行中项目</span>
        <strong>{{ overview.inProgress }}</strong>
        <em>正在推进</em>
      </article>

      <article class="stat-card tone-coral">
        <header>
          <span class="ico">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 8v5M12 16h.01" />
              <path d="M10.3 3.9 1.9 18a1.6 1.6 0 0 0 1.4 2.4h17.4a1.6 1.6 0 0 0 1.4-2.4L13.7 3.9a1.6 1.6 0 0 0-2.8 0Z" />
            </svg>
          </span>
        </header>
        <span>逾期项目</span>
        <strong>{{ overview.overdue }}</strong>
        <em>需要关注</em>
      </article>

      <article class="stat-card tone-violet">
        <header>
          <span class="ico">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M4 19V9M10 19V5M16 19v-6" />
            </svg>
          </span>
        </header>
        <span>平均进度</span>
        <strong>{{ overview.average }}%</strong>
        <div class="progress">
          <div class="progress-track">
            <div class="progress-fill" :style="{ width: overview.average + '%' }"></div>
          </div>
        </div>
      </article>
    </div>

    <div class="list-head">
      <h3>项目列表</h3>
      <span>点标题进入详情页，维护阶段、成员与任务</span>
    </div>

    <div v-if="!projects.length" class="empty-state">
      <div class="art">
        <span class="halo"></span>
        <span class="folder"></span>
        <div class="minis">
          <span class="mini">阶段 3</span>
          <span class="mini">成员 5</span>
          <span class="mini amber">进度 68%</span>
        </div>
        <span class="dot d1"></span>
        <span class="dot d2"></span>
      </div>
      <h4>还没有创建任何项目</h4>
      <p>
        从登记一个项目开始：填写基础信息与计划时间，随后在详情页拆分阶段、分配任务，
        整体进度会按任务权重自动汇总。
      </p>
      <div class="empty-actions">
        <button class="primary-btn" type="button" @click="openCreate">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round">
            <path d="M12 5v14M5 12h14" />
          </svg>
          新建第一个项目
        </button>
        <RouterLink class="ghost-btn" to="/projects/statistics">查看统计视图</RouterLink>
      </div>
      <ul class="empty-tips">
        <li><b>1 分钟</b>完成基础信息</li>
        <li><b>自动</b>汇总项目进度</li>
        <li><b>可追溯</b>状态变更历史</li>
      </ul>
    </div>

    <div v-else class="table-card" data-test="project-list">
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>项目</th>
              <th>部门</th>
              <th>负责人</th>
              <th>优先级</th>
              <th>计划周期</th>
              <th>整体进度</th>
              <th>预算</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="project in projects" :key="project.id">
              <td class="cell-project">
                <RouterLink :to="`/projects/${project.id}`" class="cell-title">
                  {{ project.name }}
                  <span v-if="project.overdue" class="overdue-tag">逾期</span>
                </RouterLink>
                <small>{{ project.projectCode }}</small>
              </td>
              <td>{{ project.departmentName || "未分配" }}</td>
              <td>{{ project.ownerName || "未指定" }}</td>
              <td>{{ priorityName(project.priority) }}</td>
              <td class="cell-date">{{ shortDate(project.plannedStartDate) }} → {{ shortDate(project.plannedEndDate) }}</td>
              <td>
                <div class="cell-progress">
                  <div class="progress-track">
                    <div class="progress-fill" :style="{ width: progressOf(project) + '%' }"></div>
                  </div>
                  <em>{{ progressOf(project) }}%</em>
                </div>
              </td>
              <td class="cell-money">{{ moneyText(project.budget) }}</td>
              <td>
                <span :class="['status', statusTone(project.status)]">{{ statusName(project.status) }}</span>
              </td>
              <td>
                <div class="row-actions">
                  <button
                    class="text-button"
                    :data-test="`project-edit-${project.id}`"
                    type="button"
                    @click="edit(project)"
                  >
                    修改
                  </button>
                  <button
                    class="text-button"
                    :data-test="`project-history-${project.id}`"
                    type="button"
                    @click="showStatusHistory(project)"
                  >
                    状态历史
                  </button>
                  <button
                    class="text-button"
                    :data-test="`project-members-${project.id}`"
                    type="button"
                    @click="showMembers(project)"
                  >
                    成员
                  </button>
                  <button
                    class="text-button"
                    :data-test="`project-tasks-${project.id}`"
                    type="button"
                    @click="showTasks(project)"
                  >
                    任务
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-if="historyProject" class="history-panel" data-test="status-history">
      <div class="history-heading">
        <div>
          <h3>{{ historyProject.name }} · 状态历史</h3>
          <p>{{ historyProject.projectCode }}</p>
        </div>
        <button class="secondary" type="button" @click="closeStatusHistory">关闭</button>
      </div>
      <p v-if="!statusHistory.length" class="empty-message">暂无状态变更记录</p>
      <ol v-else class="history-list">
        <li v-for="item in statusHistory" :key="item.id">
          <strong>{{ statusName(item.oldStatus) }} → {{ statusName(item.newStatus) }}</strong>
          <span>{{ item.operatorName }} · {{ item.changedAt }}</span>
          <p>{{ item.note || "无说明" }}</p>
        </li>
      </ol>
    </div>

    <div v-if="memberProject" class="history-panel" data-test="project-members">
      <div class="history-heading">
        <div>
          <h3>{{ memberProject.name }} · 项目成员</h3>
          <p>{{ memberProject.projectCode }}</p>
        </div>
        <button class="secondary" type="button" @click="closeMembers">关闭</button>
      </div>
      <div class="member-toolbar">
        <select v-model="memberUserId" aria-label="选择项目成员">
          <option value="">选择要添加的项目成员</option>
          <option v-for="user in memberCandidates" :key="user.id" :value="user.id">
            {{ user.displayName }}（{{ user.account }}）
          </option>
        </select>
        <button type="button" @click="addMember">添加成员</button>
      </div>
      <p v-if="memberError" class="error-message">{{ memberError }}</p>
      <p v-if="!members.length" class="empty-message">暂无项目成员</p>
      <ul v-else class="member-list">
        <li v-for="member in members" :key="member.id">
          <span>{{ member.displayName }}（{{ member.account }}）</span>
          <button class="text-button" type="button" @click="removeMember(member)">退出项目</button>
        </li>
      </ul>
    </div>

    <div v-if="taskProject" class="history-panel" data-test="project-tasks">
      <div class="history-heading">
        <div>
          <h3>{{ taskProject.name }} · 任务管理</h3>
          <p>{{ taskProject.projectCode }}</p>
        </div>
        <button class="secondary" type="button" @click="closeTasks">关闭</button>
      </div>
      <form class="task-toolbar" @submit.prevent="submitTask">
        <input v-model="taskForm.title" placeholder="任务标题">
        <input v-model="taskForm.description" placeholder="任务说明">
        <select v-model="taskForm.stageId">
          <option value="">暂不关联阶段</option>
          <option v-for="stage in taskStages" :key="stage.id" :value="stage.id">
            {{ stage.stageOrder }}. {{ stage.stageName }}
          </option>
        </select>
        <input v-model.number="taskForm.weight" min="0" step="0.01" type="number" placeholder="任务权重">
        <select v-model="taskForm.assigneeId">
          <option value="">暂不分配</option>
          <option v-for="member in taskMembers" :key="member.userId" :value="member.userId">
            {{ member.displayName }}
          </option>
        </select>
        <select v-model="taskForm.priority">
          <option value="LOW">低</option>
          <option value="NORMAL">普通</option>
          <option value="HIGH">高</option>
          <option value="URGENT">紧急</option>
        </select>
        <button type="submit">新增任务</button>
      </form>
      <input v-model="progressDescription" class="progress-description-input" placeholder="填写本次进度更新说明后，再修改任务进度">
      <p v-if="taskError" class="error-message">{{ taskError }}</p>
      <p v-if="!tasks.length" class="empty-message">暂无任务</p>
      <table v-else>
        <thead>
          <tr><th>任务</th><th>负责人</th><th>优先级</th><th>状态</th><th>进度</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="task in tasks" :key="task.id">
            <td><strong>{{ task.title }}</strong><br><small>{{ task.description }}</small></td>
            <td>{{ task.assigneeId || "未分配" }}</td>
            <td>{{ task.priority }}</td>
            <td>
              <select :value="task.status" @change="updateTaskStatus(task, $event.target.value)">
                <option value="TODO">待开始</option>
                <option value="IN_PROGRESS">进行中</option>
                <option value="COMPLETED">已完成</option>
                <option value="CANCELLED">已取消</option>
              </select>
            </td>
            <td><input :value="task.progress" min="0" max="100" type="number" @change="updateTaskProgress(task, $event)"></td>
            <td>
              <button class="text-button" type="button" @click="showTaskProgressHistory(task)">进度历史</button>
              <button class="text-button" type="button" @click="removeTask(task)">停用任务</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="progressHistoryTask" class="progress-history-panel">
        <div class="history-heading">
          <h4>{{ progressHistoryTask.title }} · 进度历史</h4>
          <button class="secondary" type="button" @click="progressHistoryTask = null">关闭</button>
        </div>
        <p v-if="!progressHistory.length" class="empty-message">暂无进度历史</p>
        <ol v-else class="history-list">
          <li v-for="item in progressHistory" :key="item.id">
            <strong>{{ item.progress }}%</strong>
            <span>{{ item.recordedByName }} · {{ item.recordedAt }}</span>
            <p>{{ item.description || "无说明" }}</p>
          </li>
        </ol>
      </div>
    </div>

    <div :class="['drawer-layer', { open: drawerOpen }]">
      <div class="overlay" @click="closeDrawer"></div>
      <aside class="drawer" role="dialog" aria-modal="true" :aria-label="drawerTitle">
        <div class="dhead">
          <div>
            <h2>{{ drawerTitle }}</h2>
            <p>
              {{ editingId
                ? "状态变更会写入历史记录，实际时间与说明一并保存。"
                : "先登记基础信息与计划时间，创建后可继续拆分阶段、分配成员与任务。" }}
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
            <h3>基本信息</h3>
            <div class="fields">
              <label>
                <span>项目编号</span>
                <input v-model="form.projectCode" data-test="project-code" placeholder="例如 PM-001">
              </label>
              <label>
                <span>所属部门</span>
                <select v-model="form.departmentId" data-test="project-department">
                  <option v-for="department in departments" :key="department.id" :value="department.id">
                    {{ department.name }}
                  </option>
                </select>
              </label>
              <label class="full">
                <span>项目名称</span>
                <input v-model="form.name" data-test="project-name" placeholder="例如 校园二手交易平台">
              </label>
              <label class="full">
                <span>项目简介</span>
                <textarea v-model="form.summary" data-test="project-summary" rows="2" placeholder="一句话说明项目目标与范围" />
              </label>
              <label class="full">
                <span>优先级</span>
                <select v-model="form.priority" data-test="project-priority">
                  <option value="LOW">低</option>
                  <option value="NORMAL">普通</option>
                  <option value="HIGH">高</option>
                  <option value="URGENT">紧急</option>
                </select>
              </label>
            </div>
          </section>

          <section class="sec">
            <h3>计划与预算</h3>
            <div class="fields">
              <label>
                <span>计划开始</span>
                <DateField v-model="form.plannedStartDate" data-test="project-planned-start" />
              </label>
              <label>
                <span>计划结束</span>
                <DateField v-model="form.plannedEndDate" data-test="project-planned-end" />
              </label>
              <label class="full">
                <span>项目预算</span>
                <span class="money">
                  <i>¥</i>
                  <input v-model="form.budget" data-test="project-budget" min="0" step="0.01" type="number" placeholder="例如 80000">
                </span>
              </label>
            </div>
            <p class="field-hint">预算可留空，之后在详情页补充；计划结束早于开始时间会被拒绝保存。</p>
          </section>

          <section class="sec">
            <h3>{{ editingId ? "状态与执行" : "初始状态" }}</h3>
            <div class="fields">
              <label class="full">
                <span>{{ editingId ? "项目状态" : "开启时状态" }}</span>
                <select v-model="form.status" data-test="project-status">
                  <option value="NOT_STARTED">未开始</option>
                  <option value="IN_PROGRESS">进行中</option>
                  <option value="PAUSED">已暂停</option>
                  <option v-if="editingId" value="COMPLETED">已完成</option>
                  <option v-if="editingId" value="CANCELLED">已取消</option>
                </select>
              </label>
              <template v-if="editingId">
                <label>
                  <span>实际开始</span>
                  <DateField v-model="form.actualStartDate" data-test="project-actual-start" />
                </label>
                <label>
                  <span>实际结束</span>
                  <DateField v-model="form.actualEndDate" data-test="project-actual-end" />
                </label>
                <label class="full">
                  <span>状态变更说明</span>
                  <textarea v-model="form.statusChangeNote" data-test="project-status-note" rows="2" placeholder="状态发生变化时填写原因，会写入状态历史" />
                </label>
              </template>
            </div>
          </section>
        </div>

        <div class="dfoot">
          <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
          <div class="dfoot-btns">
            <button class="ghost-btn" type="button" @click="closeDrawer">取消</button>
            <button class="primary-btn" data-test="project-submit" type="button" @click="submit">
              {{ editingId ? "保存修改" : "创建项目" }}
            </button>
          </div>
        </div>
      </aside>
    </div>
  </section>
</template>

<style scoped>
/* ---------------- 页头 ---------------- */

.page-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 18px;
}

.page-head h2 {
  margin: 0;
  color: var(--ink);
  font-size: 17px;
  letter-spacing: -0.01em;
}

.head-sub {
  margin: 7px 0 0;
  max-width: 560px;
  color: var(--ink-3);
  font-size: 12.5px;
  line-height: 1.6;
}

.head-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-top: 6px;
}

/* ---------------- 通用按钮 ---------------- */

.primary-btn,
.ghost-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 7px;
  height: 34px;
  padding: 0 16px;
  border: 0;
  border-radius: 10px;
  font-size: 12.5px;
  font-weight: 700;
  text-decoration: none;
  cursor: pointer;
  transition: box-shadow 0.15s ease, transform 0.15s ease, border-color 0.15s ease;
}

.primary-btn {
  color: #ffffff;
  background: linear-gradient(140deg, #4a6bf0, #2f54eb);
  box-shadow: 0 8px 18px rgba(47, 84, 235, 0.26);
}

.primary-btn:hover {
  box-shadow: 0 10px 22px rgba(47, 84, 235, 0.34);
  transform: translateY(-1px);
}

.primary-btn svg {
  width: 15px;
  height: 15px;
}

.ghost-btn {
  border: 1px solid var(--line-strong);
  color: var(--ink-2);
  font-weight: 600;
  background: #ffffff;
}

.ghost-btn:hover {
  border-color: #c9d6fb;
  color: var(--mint-deep);
}

.ghost-btn svg {
  width: 15px;
  height: 15px;
}

/* ---------------- 工具条 ---------------- */

.toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0;
  margin-bottom: 12px;
  border: 0;
  border-radius: 0;
  background: transparent;
}

.search {
  position: relative;
  flex: 0 1 300px;
  min-width: 180px;
}

.search svg {
  position: absolute;
  left: 12px;
  top: 50%;
  width: 15px;
  height: 15px;
  color: #a8b3c2;
  transform: translateY(-50%);
}

.search input {
  width: 100%;
  height: 34px;
  padding: 0 12px 0 34px;
  border: 1px solid var(--line-strong);
  border-radius: 10px;
  color: var(--ink);
  font-size: 13.5px;
  background: #ffffff;
  outline: none;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.toolbar select {
  height: 34px;
  padding: 0 32px 0 12px;
  border: 1px solid var(--line-strong);
  border-radius: 10px;
  color: var(--ink-2);
  font-size: 12.5px;
  background-color: #ffffff;
  background-image: url("data:image/svg+xml;utf8,<svg xmlns='http://www.w3.org/2000/svg' width='14' height='14' viewBox='0 0 24 24' fill='none' stroke='%23a9b8c0' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'><path d='m6 9 6 6 6-6'/></svg>");
  background-repeat: no-repeat;
  background-position: right 10px center;
  outline: none;
  appearance: none;
  cursor: pointer;
}

.search input:focus,
.toolbar select:focus,
.range input:focus {
  border-color: #8de0c5;
  box-shadow: 0 0 0 3px rgba(47, 84, 235, 0.14);
}

.search input::placeholder {
  color: #b3c1c9;
}

.range {
  display: flex;
  align-items: center;
  gap: 6px;
  height: 34px;
  padding: 0 8px 0 10px;
  border: 1px solid var(--line-strong);
  border-radius: 10px;
  color: var(--ink-3);
  background: #ffffff;
}

.range input {
  width: 106px;
  height: 28px;
  padding: 0;
  border: 0;
  color: var(--ink-2);
  font-size: 12.5px;
  background: transparent;
  outline: none;
}

.range em {
  color: #c3cfd6;
  font-style: normal;
}

.reset-btn {
  height: 34px;
  padding: 0 12px;
  border: 0;
  border-radius: 10px;
  color: var(--ink-3);
  font-size: 12.5px;
  font-weight: 600;
  background: transparent;
  cursor: pointer;
}

.reset-btn:hover {
  color: var(--mint-deep);
  background: var(--mint-soft);
}

.count {
  margin-left: auto;
  color: var(--ink-3);
  font-size: 12.5px;
  white-space: nowrap;
}

/* ---------------- 列表 ---------------- */

.list-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin: 0 2px 10px;
}

.list-head h3 {
  margin: 0;
  color: var(--ink);
  font-size: 14.5px;
}

.list-head span {
  color: var(--ink-3);
  font-size: 12px;
}

.project-grid {
  display: grid;
  gap: 13px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  align-content: start;
}

.project-card {
  display: grid;
  gap: 9px;
  padding: 15px 16px 12px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: #ffffff;
  box-shadow: var(--shadow-soft);
  transition: transform 0.16s ease, box-shadow 0.16s ease, border-color 0.16s ease;
}

.project-card:hover {
  transform: translateY(-2px);
  border-color: #ccecdf;
  box-shadow: 0 14px 30px rgba(23, 43, 77, 0.1);
}

.pc-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.code-chip {
  display: inline-flex;
  padding: 3px 9px;
  border-radius: 7px;
  color: #4d7f6d;
  font-size: 11.5px;
  font-weight: 700;
  letter-spacing: 0.04em;
  background: var(--mint-mist);
}

.pc-title {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: var(--ink);
  font-size: 15px;
  font-weight: 700;
  letter-spacing: -0.01em;
  text-decoration: none;
}

.pc-title:hover {
  color: var(--mint-deep);
}

.pc-meta {
  margin: 0;
  color: var(--ink-3);
  font-size: 12px;
}

.pc-facts {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  color: var(--ink-3);
  font-size: 11.5px;
}

.pc-facts b {
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 600;
}

.pc-actions {
  display: flex;
  gap: 14px;
  margin-top: 2px;
  padding-top: 9px;
  border-top: 1px dashed var(--line-strong);
}

/* ---------------- 空状态 ---------------- */

.empty-state {
  display: grid;
  justify-items: center;
  gap: 0;
  padding: 38px 32px 28px;
  border: 1px dashed #d9ece4;
  border-radius: 12px;
  background: linear-gradient(180deg, #fbfefd, #ffffff 62%);
  text-align: center;
}

.art {
  position: relative;
  width: 232px;
  height: 120px;
  margin-bottom: 16px;
}

.art .halo {
  position: absolute;
  left: 18px;
  top: 4px;
  width: 132px;
  height: 112px;
  border-radius: 50%;
  background: radial-gradient(circle at 50% 50%, rgba(47, 84, 235, 0.15), rgba(47, 84, 235, 0) 70%);
}

.art .folder {
  position: absolute;
  left: 14px;
  top: 28px;
  width: 118px;
  height: 84px;
  border-radius: 12px;
  background: linear-gradient(150deg, #55d8ae, #2bbd90);
  box-shadow: 0 16px 30px rgba(43, 189, 144, 0.26);
}

.art .folder::before {
  content: "";
  position: absolute;
  left: 0;
  top: -9px;
  width: 52px;
  height: 14px;
  border-radius: 6px 6px 0 0;
  background: linear-gradient(150deg, #55d8ae, #43cfa4);
}

.art .folder::after {
  content: "";
  position: absolute;
  left: 18px;
  top: 30px;
  width: 62px;
  height: 7px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.72);
  box-shadow: 0 15px 0 rgba(255, 255, 255, 0.5);
}

.art .minis {
  position: absolute;
  right: 0;
  top: 6px;
  display: grid;
  gap: 9px;
  justify-items: start;
}

.art .mini {
  padding: 7px 11px;
  border: 1px solid var(--line);
  border-radius: 10px;
  color: var(--mint-deep);
  font-size: 10.5px;
  font-weight: 700;
  background: #ffffff;
  box-shadow: 0 8px 18px rgba(23, 43, 77, 0.1);
}

.art .mini.amber {
  border-color: #f9e4ba;
  color: #a9761c;
  background: #fffdf6;
}

.art .dot {
  position: absolute;
  border-radius: 50%;
}

.art .d1 {
  left: 0;
  top: 26px;
  width: 9px;
  height: 9px;
  background: #d9f2e8;
}

.art .d2 {
  left: 8px;
  bottom: 4px;
  width: 6px;
  height: 6px;
  background: #ffe6de;
}

.empty-state h4 {
  margin: 0;
  color: var(--ink);
  font-size: 16px;
  letter-spacing: -0.01em;
}

.empty-state > p {
  margin: 9px 0 0;
  max-width: 440px;
  color: var(--ink-3);
  font-size: 12.8px;
  line-height: 1.75;
}

.empty-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 20px;
}

.empty-tips {
  display: flex;
  align-items: center;
  gap: 22px;
  margin: 14px 0 0;
  padding: 14px 0 0;
  border-top: 1px dashed var(--line-strong);
  list-style: none;
  color: var(--ink-3);
  font-size: 11.5px;
}

.empty-tips b {
  margin-right: 5px;
  color: var(--ink-2);
  font-weight: 700;
}

/* ---------------- 新建 / 修改抽屉 ---------------- */

.drawer-layer {
  position: fixed;
  inset: 0;
  z-index: 60;
  visibility: hidden;
}

.drawer-layer.open {
  visibility: visible;
}

.overlay {
  position: absolute;
  inset: 0;
  background: rgba(24, 48, 40, 0.15);
  opacity: 0;
  transition: opacity 0.22s ease;
}

.drawer-layer.open .overlay {
  opacity: 1;
}

.drawer {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  width: 464px;
  max-width: 100vw;
  border-left: 1px solid var(--line);
  border-radius: 12px 0 0 22px;
  background: #ffffff;
  box-shadow: -24px 0 64px rgba(18, 64, 48, 0.16);
  transform: translateX(102%);
  transition: transform 0.26s cubic-bezier(0.22, 0.8, 0.3, 1);
}

.drawer-layer.open .drawer {
  transform: none;
}

.dhead {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding: 22px 24px 16px;
  border-bottom: 1px solid var(--line);
}

.dhead h2 {
  margin: 0;
  color: var(--ink);
  font-size: 17px;
  letter-spacing: -0.01em;
}

.dhead p {
  margin: 6px 0 0;
  color: var(--ink-3);
  font-size: 12.5px;
  line-height: 1.6;
}

.x {
  display: grid;
  flex: none;
  width: 30px;
  height: 30px;
  place-items: center;
  border: 1px solid var(--line);
  border-radius: 9px;
  color: var(--ink-3);
  background: #ffffff;
  cursor: pointer;
}

.x:hover {
  color: var(--ink);
  border-color: var(--line-strong);
}

.x svg {
  width: 14px;
  height: 14px;
}

.dbody {
  flex: 1;
  overflow: auto;
  padding: 0 24px;
}

.sec {
  padding: 15px 0;
  border-bottom: 1px dashed var(--line-strong);
}

.sec:last-child {
  border-bottom: 0;
}

.sec h3 {
  display: flex;
  align-items: center;
  gap: 7px;
  margin: 0 0 10px;
  color: var(--ink);
  font-size: 12.5px;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.sec h3::before {
  content: "";
  width: 3px;
  height: 12px;
  border-radius: 2px;
  background: var(--mint);
}

.fields {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.fields label {
  display: grid;
  gap: 6px;
  color: var(--ink-2);
  font-size: 12.5px;
  font-weight: 600;
}

.fields label.full {
  grid-column: 1 / -1;
}

.fields input,
.fields textarea,
.fields select {
  width: 100%;
  padding: 9px 11px;
  border: 1px solid var(--line-strong);
  border-radius: 9px;
  color: var(--ink);
  font-size: 13.5px;
  font-weight: 400;
  background: #ffffff;
  outline: none;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.fields select {
  padding-right: 32px;
  background-image: url("data:image/svg+xml;utf8,<svg xmlns='http://www.w3.org/2000/svg' width='14' height='14' viewBox='0 0 24 24' fill='none' stroke='%23a9b8c0' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'><path d='m6 9 6 6 6-6'/></svg>");
  background-repeat: no-repeat;
  background-position: right 11px center;
  appearance: none;
  cursor: pointer;
}

.fields textarea {
  resize: none;
  line-height: 1.6;
}

.fields input:focus,
.fields textarea:focus,
.fields select:focus {
  border-color: #8de0c5;
  box-shadow: 0 0 0 3px rgba(47, 84, 235, 0.14);
}

.fields input::placeholder,
.fields textarea::placeholder {
  color: #b3c1c9;
}

.field-hint {
  margin: 9px 0 0;
  color: var(--ink-3);
  font-size: 11.5px;
  line-height: 1.6;
}

.money {
  position: relative;
  display: block;
}

.money i {
  position: absolute;
  left: 11px;
  top: 50%;
  color: var(--ink-3);
  font-size: 12.5px;
  font-style: normal;
  transform: translateY(-50%);
}

.money input {
  padding-left: 24px;
}

.dfoot {
  display: grid;
  gap: 10px;
  padding: 14px 24px 18px;
  border-top: 1px solid var(--line);
  border-radius: 0 0 0 22px;
  background: #ffffff;
}

.dfoot .error-message {
  margin: 0;
  font-size: 12px;
}

.dfoot-btns {
  display: flex;
  gap: 10px;
}

.dfoot-btns .ghost-btn {
  flex: 0 0 96px;
  height: 40px;
}

.dfoot-btns .primary-btn {
  flex: 1;
  height: 40px;
}

/* ---------------- 沿用面板微调 ---------------- */

.member-toolbar select {
  min-width: 260px;
}

.task-toolbar input,
.task-toolbar select {
  min-width: 160px;
}

.history-panel {
  margin-top: 18px;
}

.history-heading h3,
.history-heading p {
  margin: 0;
}

/* ---------------- 项目表格 ---------------- */

.table-card {
  overflow: hidden;
  border: 1px solid var(--line-strong);
  border-radius: 10px;
  background: #ffffff;
}

.table-wrap {
  overflow-x: auto;
}

.table-card table {
  width: 100%;
  border-collapse: collapse;
  font-size: 12.5px;
}

.table-card th {
  height: 40px;
  padding: 0 12px;
  border-bottom: 1px solid var(--line-strong);
  background: #f9fafc;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 600;
  text-align: left;
  white-space: nowrap;
}

.table-card td {
  padding: 10px 12px;
  border-bottom: 1px solid var(--line);
  color: var(--ink-2);
  vertical-align: middle;
}

.table-card tbody tr:last-child td {
  border-bottom: 0;
}

.table-card tbody tr:hover td {
  background: #fbfcfe;
}

.cell-project small {
  display: block;
  margin-top: 2px;
  color: var(--ink-3);
  font-size: 11px;
}

.cell-title {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--ink);
  font-weight: 600;
  text-decoration: none;
  white-space: nowrap;
}

.cell-title:hover {
  color: var(--mint);
}

.cell-date,
.cell-money {
  white-space: nowrap;
  font-variant-numeric: tabular-nums;
}

.cell-money {
  color: var(--ink);
  font-weight: 600;
}

.cell-progress {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 128px;
}

.cell-progress em {
  color: var(--ink);
  font-size: 12px;
  font-style: normal;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.row-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  white-space: nowrap;
}

@media (max-width: 1080px) {
  .project-grid {
    grid-template-columns: minmax(0, 1fr);
  }

  .toolbar {
    flex-wrap: wrap;
  }

  .count {
    margin-left: 0;
  }
}
</style>
