<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from "vue"
import { useRoute } from "vue-router"

import DateField from "../../components/DateField.vue"

import {
  getProject,
  createProjectStage,
  listProjectStages,
  listProjectMembers,
  listProjectStatusHistory,
  listProjectTasks,
  listProjectTaskProgressHistory,
  updateProjectStage
} from "../../api/project/index.js"

const route = useRoute()
const project = ref(null)
const members = ref([])
const stages = ref([])
const tasks = ref([])
const statusHistory = ref([])
const progressHistoryTask = ref(null)
const progressHistory = ref([])
const errorMessage = ref("")
const editingStageId = ref(null)
const stageDrawerOpen = ref(false)
const stageError = ref("")
const stageForm = ref({
  stageName: "",
  stageOrder: 1,
  description: "",
  plannedStartDate: "",
  plannedEndDate: "",
  actualStartDate: "",
  actualEndDate: "",
  weight: 0,
  progress: 0,
  status: "NOT_STARTED"
})

onMounted(() => {
  loadDetail()
  window.addEventListener("keydown", onKeydown)
})

onBeforeUnmount(() => {
  window.removeEventListener("keydown", onKeydown)
  document.body.style.overflow = ""
})

watch(stageDrawerOpen, open => {
  document.body.style.overflow = open ? "hidden" : ""
})

function onKeydown(event) {
  if (event.key === "Escape" && stageDrawerOpen.value) closeStageDrawer()
}

function openCreateStage() {
  resetStageForm()
  stageError.value = ""
  stageDrawerOpen.value = true
}

function closeStageDrawer() {
  stageDrawerOpen.value = false
  stageError.value = ""
}

async function loadDetail() {
  errorMessage.value = ""
  try {
    const projectId = route.params.projectId
    const [projectData, stageData, memberData, taskData, historyData] = await Promise.all([
      getProject(projectId),
      listProjectStages(projectId),
      listProjectMembers(projectId),
      listProjectTasks(projectId),
      listProjectStatusHistory(projectId)
    ])
    project.value = projectData
    stages.value = stageData
    members.value = memberData
    tasks.value = taskData
    statusHistory.value = historyData
  } catch (error) {
    errorMessage.value = error.response?.data?.message ?? "项目详情加载失败，请稍后重试"
  }
}

const projectStatusNames = {
  NOT_STARTED: "未开始",
  IN_PROGRESS: "进行中",
  PAUSED: "已暂停",
  COMPLETED: "已完成",
  CANCELLED: "已取消"
}

const taskStatusNames = {
  TODO: "待开始",
  IN_PROGRESS: "进行中",
  COMPLETED: "已完成",
  CANCELLED: "已取消"
}

function projectStatusName(status) {
  return projectStatusNames[status] ?? status
}

function taskStatusName(status) {
  return taskStatusNames[status] ?? status
}

const stageTones = {
  NOT_STARTED: "muted",
  IN_PROGRESS: "info",
  PAUSED: "warn",
  COMPLETED: "enabled",
  CANCELLED: "muted"
}

function stageStatusName(status) {
  return projectStatusNames[status] ?? status
}

function stageStatusTone(status) {
  return stageTones[status] ?? "muted"
}

const memberRoleNames = {
  OWNER: "项目负责人",
  DEV: "开发",
  TEST: "测试",
  MEMBER: "成员"
}

function memberRoleName(role) {
  return memberRoleNames[role] ?? role
}

const priorityNames = {
  LOW: "低",
  NORMAL: "普通",
  HIGH: "高",
  URGENT: "紧急"
}

function priorityName(priority) {
  return priorityNames[priority] ?? priority
}

function moneyText(value) {
  if (value === null || value === undefined || value === "") return "未填"
  return `¥${Number(value).toLocaleString("zh-CN", { maximumFractionDigits: 2 })}`
}

async function showProgressHistory(task) {
  try {
    progressHistoryTask.value = task
    progressHistory.value = await listProjectTaskProgressHistory(route.params.projectId, task.id)
  } catch (error) {
    errorMessage.value = error.response?.data?.message ?? "进度历史加载失败，请稍后重试"
  }
}

function resetStageForm() {
  editingStageId.value = null
  stageForm.value = {
    stageName: "",
    stageOrder: stages.value.length + 1,
    description: "",
    plannedStartDate: "",
    plannedEndDate: "",
    actualStartDate: "",
    actualEndDate: "",
    weight: 0,
    progress: 0,
    status: "NOT_STARTED"
  }
}

function editStage(stage) {
  editingStageId.value = stage.id
  stageForm.value = { ...stage }
  stageError.value = ""
  stageDrawerOpen.value = true
}

async function submitStage() {
  stageError.value = ""
  if (!String(stageForm.value.stageName ?? "").trim()) {
    stageError.value = "阶段名称不能为空"
    return
  }
  try {
    const projectId = route.params.projectId
    const payload = {
      ...stageForm.value,
      description: (stageForm.value.description ?? "").trim(),
      plannedStartDate: stageForm.value.plannedStartDate || null,
      plannedEndDate: stageForm.value.plannedEndDate || null,
      actualStartDate: stageForm.value.actualStartDate || null,
      actualEndDate: stageForm.value.actualEndDate || null
    }
    const saved = editingStageId.value
      ? await updateProjectStage(projectId, editingStageId.value, payload)
      : await createProjectStage(projectId, payload)
    const index = stages.value.findIndex(stage => stage.id === saved.id)
    if (index >= 0) stages.value[index] = saved
    else stages.value.push(saved)
    stages.value.sort((left, right) => left.stageOrder - right.stageOrder)
    stageDrawerOpen.value = false
    resetStageForm()
  } catch (error) {
    stageError.value = error.response?.data?.message ?? "阶段保存失败，请稍后重试"
  }
}
</script>

<template>
  <section class="page-card project-detail-page">
    <header class="page-head">
      <div>
        <p class="eyebrow">PROJECT DETAIL</p>
        <h2>{{ project?.name ?? "项目详情" }}</h2>
        <p class="head-sub">{{ project?.projectCode ?? "正在加载项目资料" }} · 阶段、成员与任务在这里维护</p>
      </div>
      <div class="head-actions">
        <RouterLink class="ghost-btn" to="/projects">返回项目管理</RouterLink>
        <button class="ghost-btn" type="button" @click="loadDetail">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
            <path d="M20 12a8 8 0 1 1-2.6-5.9" />
            <path d="M20 4v4.5h-4.5" />
          </svg>
          刷新
        </button>
      </div>
    </header>

    <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
    <template v-if="project">
      <div class="stat-grid">
        <article class="stat-card">
          <header>
            <span class="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="12" r="9" />
                <path d="m8.5 12.5 2.5 2.5 4.5-5" />
              </svg>
            </span>
          </header>
          <span>项目状态</span>
          <strong>{{ projectStatusName(project.status) }}</strong>
          <em>{{ priorityName(project.priority) }}优先级</em>
        </article>

        <article class="stat-card tone-sky">
          <header>
            <span class="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M4 19V9M10 19V5M16 19v-6" />
              </svg>
            </span>
          </header>
          <span>项目进度</span>
          <strong>{{ project.overallProgress }}%</strong>
          <div class="progress">
            <div class="progress-track">
              <div class="progress-fill" :style="{ width: Math.min(100, project.overallProgress) + '%' }"></div>
            </div>
          </div>
        </article>

        <article class="stat-card tone-violet">
          <header>
            <span class="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="8" r="3.4" />
                <path d="M5 20a7 7 0 0 1 14 0" />
              </svg>
            </span>
          </header>
          <span>项目负责人</span>
          <strong>{{ project.ownerName }}</strong>
          <em>所属部门 {{ project.departmentName }}</em>
        </article>

        <article class="stat-card tone-amber">
          <header>
            <span class="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3.5" y="5" width="17" height="16" rx="2.5" />
                <path d="M8 3v4M16 3v4M3.5 10h17" />
              </svg>
            </span>
          </header>
          <span>计划时间</span>
          <strong class="is-date">{{ project.plannedStartDate }} → {{ project.plannedEndDate }}</strong>
          <em>实际 {{ project.actualEndDate || "进行中" }}</em>
        </article>

        <article class="stat-card">
          <header>
            <span class="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 7h18v12H3zM3 11h18" />
                <path d="M7 15h3" />
              </svg>
            </span>
          </header>
          <span>项目预算</span>
          <strong>{{ moneyText(project.budget) }}</strong>
          <em>阶段 {{ stages.length }} 个 · 任务 {{ tasks.length }} 条</em>
        </article>
      </div>

      <section class="history-panel intro-panel">
        <h3>项目简介</h3>
        <p class="detail-description">{{ project.summary || "暂无项目简介" }}</p>
      </section>

      <div class="detail-grid">
        <section class="table-card stage-card">
          <div class="list-head card-head-row">
            <h3>项目阶段（{{ stages.length }}）</h3>
            <button class="ghost-btn sm-btn" type="button" @click="openCreateStage">+ 新增阶段</button>
          </div>
          <p v-if="!stages.length" class="empty-message">还没有阶段，先拆出第一个阶段，任务就能挂到它下面</p>
          <table v-else>
            <thead><tr><th>顺序</th><th>阶段名称</th><th>状态</th><th>进度</th><th>计划时间</th><th>操作</th></tr></thead>
            <tbody>
              <tr v-for="stage in stages" :key="stage.id">
                <td>{{ stage.stageOrder }}</td>
                <td>{{ stage.stageName }}</td>
                <td><span :class="['status', stageStatusTone(stage.status)]">{{ stageStatusName(stage.status) }}</span></td>
                <td><div class="progress"><div class="progress-track"><div class="progress-fill" :style="{ width: Math.min(100, stage.progress) + '%' }"></div></div><span>{{ stage.progress }}%</span></div></td>
                <td>{{ stage.plannedStartDate || "—" }} 至 {{ stage.plannedEndDate || "—" }}</td>
                <td><button class="text-button" type="button" @click="editStage(stage)">编辑</button></td>
              </tr>
            </tbody>
          </table>
        </section>
        <section class="table-card">
          <h3>项目成员（{{ members.length }}）</h3>
          <p v-if="!members.length" class="empty-message">暂无项目成员</p>
          <table v-else>
            <thead><tr><th>姓名</th><th>账号</th><th>角色</th><th>加入时间</th></tr></thead>
            <tbody>
              <tr v-for="member in members" :key="member.id">
                <td>{{ member.displayName }}</td>
                <td>{{ member.account }}</td>
                <td>{{ memberRoleName(member.memberRole) }}</td>
                <td>{{ member.joinedAt }}</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="table-card">
          <h3>任务列表（{{ tasks.length }}）</h3>
          <p v-if="!tasks.length" class="empty-message">暂无任务</p>
          <table v-else>
            <thead><tr><th>任务</th><th>状态</th><th>进度</th><th>负责人</th><th>操作</th></tr></thead>
            <tbody>
              <tr v-for="task in tasks" :key="task.id">
                <td>{{ task.title }}</td>
                <td>{{ taskStatusName(task.status) }}</td>
                <td><div class="progress"><div class="progress-track"><div class="progress-fill" :style="{ width: Math.min(100, task.progress) + '%' }"></div></div><span>{{ task.progress }}%</span></div></td>
                <td>{{ task.assigneeId || "未分配" }}</td>
                <td><button class="text-button" type="button" @click="showProgressHistory(task)">进度历史</button></td>
              </tr>
            </tbody>
          </table>
        </section>
      </div>

      <section v-if="progressHistoryTask" class="history-panel">
        <div class="history-heading">
          <h3>{{ progressHistoryTask.title }} · 进度历史</h3>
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
      </section>

      <section class="history-panel">
        <h3>状态变更历史</h3>
        <p v-if="!statusHistory.length" class="empty-message">暂无状态变更记录</p>
        <ol v-else class="history-list">
          <li v-for="item in statusHistory" :key="item.id">
            <strong>{{ projectStatusName(item.oldStatus) }} → {{ projectStatusName(item.newStatus) }}</strong>
            <span>{{ item.operatorName }} · {{ item.changedAt }}</span>
            <p>{{ item.note || "无说明" }}</p>
          </li>
        </ol>
      </section>
    </template>

    <div :class="['drawer-layer', { open: stageDrawerOpen }]">
      <div class="overlay" @click="closeStageDrawer"></div>
      <aside class="drawer" role="dialog" aria-modal="true" :aria-label="editingStageId ? '修改阶段' : '新增阶段'">
        <div class="dhead">
          <div>
            <h2>{{ editingStageId ? "修改阶段" : "新增阶段" }}</h2>
            <p>阶段用于组织任务；阶段进度由该阶段内任务的权重进度汇总得出。</p>
          </div>
          <button class="x" type="button" aria-label="关闭" @click="closeStageDrawer">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round">
              <path d="M6 6l12 12M18 6 6 18" />
            </svg>
          </button>
        </div>

        <div class="dbody">
          <section class="sec">
            <h3>阶段信息</h3>
            <div class="fields">
              <label class="full">
                <span>阶段名称</span>
                <input v-model="stageForm.stageName" placeholder="例如 需求分析与设计">
              </label>
              <label>
                <span>顺序</span>
                <input v-model.number="stageForm.stageOrder" min="1" type="number" placeholder="1">
              </label>
              <label>
                <span>权重</span>
                <input v-model.number="stageForm.weight" min="0" step="0.01" type="number" placeholder="0">
              </label>
              <label>
                <span>状态</span>
                <select v-model="stageForm.status">
                  <option value="NOT_STARTED">未开始</option>
                  <option value="IN_PROGRESS">进行中</option>
                  <option value="PAUSED">已暂停</option>
                  <option value="COMPLETED">已完成</option>
                  <option value="CANCELLED">已取消</option>
                </select>
              </label>
              <label>
                <span>进度（%）</span>
                <input v-model.number="stageForm.progress" min="0" max="100" type="number" placeholder="0">
              </label>
            </div>
          </section>

          <section class="sec">
            <h3>计划与实际时间</h3>
            <div class="fields">
              <label>
                <span>计划开始</span>
                <DateField v-model="stageForm.plannedStartDate" />
              </label>
              <label>
                <span>计划结束</span>
                <DateField v-model="stageForm.plannedEndDate" />
              </label>
              <label>
                <span>实际开始</span>
                <DateField v-model="stageForm.actualStartDate" />
              </label>
              <label>
                <span>实际结束</span>
                <DateField v-model="stageForm.actualEndDate" />
              </label>
            </div>
          </section>

          <section class="sec">
            <h3>阶段说明</h3>
            <div class="fields">
              <label class="full">
                <span>说明</span>
                <textarea v-model="stageForm.description" rows="3" placeholder="这个阶段要交付什么" />
              </label>
            </div>
          </section>
        </div>

        <div class="dfoot">
          <p v-if="stageError" class="error-message">{{ stageError }}</p>
          <div class="dfoot-btns">
            <button class="ghost-btn" type="button" @click="closeStageDrawer">取消</button>
            <button class="primary-btn" type="button" @click="submitStage">
              {{ editingStageId ? "保存阶段" : "创建阶段" }}
            </button>
          </div>
        </div>
      </aside>
    </div>
  </section>
</template>

<style scoped>
.stat-card strong.is-date {
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.detail-grid .stage-card {
  grid-column: 1 / -1;
}

.detail-grid .table-card {
  overflow-x: auto;
}

.intro-panel {
  margin: 16px 0;
  padding: 16px 20px 18px;
}

.intro-panel h3 {
  font-size: 13.5px;
}

.intro-panel .detail-description {
  margin-top: 8px;
}

.card-head-row {
  margin: 0 0 12px;
  align-items: center;
}

.card-head-row h3 {
  font-size: 14px;
}

.sm-btn {
  height: 30px;
  padding: 0 11px;
  font-size: 12px;
  border-radius: 9px;
}

.detail-description {
  margin: 12px 0 0;
  color: var(--ink-2);
  font-size: 13.5px;
  line-height: 1.85;
}

@media (max-width: 860px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>
