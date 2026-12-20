<script setup>
import { onMounted, reactive, ref } from "vue"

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

const projects = ref([])
const departments = ref([])
const editingId = ref(null)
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

onMounted(loadPageData)

async function loadPageData() {
  const [departmentData, projectData] = await Promise.all([
    listReferenceDepartments(),
    listProjects()
  ])
  departments.value = departmentData
  projects.value = projectData
  form.departmentId = departments.value[0]?.id ?? ""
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
}

function priorityName(priority) {
  return {
    LOW: "低",
    NORMAL: "普通",
    HIGH: "高",
    URGENT: "紧急"
  }[priority] ?? priority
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
  <section class="page-card">
    <header class="page-heading project-heading">
      <div>
        <p class="eyebrow">PROJECTS</p>
        <h2>项目管理</h2>
        <p>登记项目资料，维护计划时间、优先级、预算和执行状态。</p>
      </div>
      <div class="project-filters">
        <input v-model="filters.keyword" placeholder="项目编号或名称">
        <select v-model="filters.status">
          <option value="">全部状态</option>
          <option value="NOT_STARTED">未开始</option>
          <option value="IN_PROGRESS">进行中</option>
          <option value="PAUSED">已暂停</option>
          <option value="COMPLETED">已完成</option>
          <option value="CANCELLED">已取消</option>
        </select>
        <select v-model="filters.departmentId">
          <option value="">全部部门</option>
          <option v-for="department in departments" :key="department.id" :value="department.id">
            {{ department.name }}
          </option>
        </select>
        <input v-model="filters.plannedStartFrom" aria-label="计划开始日期下限" type="date">
        <input v-model="filters.plannedEndTo" aria-label="计划结束日期上限" type="date">
        <button class="secondary" type="button" @click="searchProjects">查询</button>
      </div>
    </header>

    <div class="content-grid project-content-grid">
      <form class="editor-card" @submit.prevent="submit">
        <h3>{{ editingId ? "修改项目" : "新增项目" }}</h3>
        <label>
          <span>项目编号</span>
          <input v-model="form.projectCode" data-test="project-code" placeholder="例如 PM-001">
        </label>
        <label>
          <span>项目名称</span>
          <input v-model="form.name" data-test="project-name" placeholder="请输入项目名称">
        </label>
        <label>
          <span>项目简介</span>
          <textarea v-model="form.summary" data-test="project-summary" rows="3" />
        </label>
        <label>
          <span>所属部门</span>
          <select v-model="form.departmentId" data-test="project-department">
            <option v-for="department in departments" :key="department.id" :value="department.id">
              {{ department.name }}
            </option>
          </select>
        </label>
        <label>
          <span>优先级</span>
          <select v-model="form.priority" data-test="project-priority">
            <option value="LOW">低</option>
            <option value="NORMAL">普通</option>
            <option value="HIGH">高</option>
            <option value="URGENT">紧急</option>
          </select>
        </label>
        <div class="date-fields">
          <label>
            <span>计划开始时间</span>
            <input v-model="form.plannedStartDate" data-test="project-planned-start" type="date">
          </label>
          <label>
            <span>计划结束时间</span>
            <input v-model="form.plannedEndDate" data-test="project-planned-end" type="date">
          </label>
        </div>
        <div v-if="editingId" class="date-fields">
          <label>
            <span>实际开始时间</span>
            <input v-model="form.actualStartDate" data-test="project-actual-start" type="date">
          </label>
          <label>
            <span>实际结束时间</span>
            <input v-model="form.actualEndDate" data-test="project-actual-end" type="date">
          </label>
        </div>
        <label>
          <span>项目预算</span>
          <input v-model="form.budget" data-test="project-budget" min="0" step="0.01" type="number">
        </label>
        <label>
          <span>{{ editingId ? "项目状态" : "初始状态" }}</span>
          <select v-model="form.status" data-test="project-status">
            <option value="NOT_STARTED">未开始</option>
            <option value="IN_PROGRESS">进行中</option>
            <option value="PAUSED">已暂停</option>
            <option v-if="editingId" value="COMPLETED">已完成</option>
            <option v-if="editingId" value="CANCELLED">已取消</option>
          </select>
        </label>
        <label v-if="editingId">
          <span>状态变更说明</span>
          <textarea v-model="form.statusChangeNote" data-test="project-status-note" rows="2" />
        </label>
        <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
        <div class="form-actions">
          <button data-test="project-submit" type="button" @click="submit">
            {{ editingId ? "保存修改" : "创建项目" }}
          </button>
          <button v-if="editingId" class="secondary" type="button" @click="resetForm">取消</button>
        </div>
      </form>

      <div class="table-card">
        <table>
          <thead>
            <tr>
              <th>项目编号</th>
              <th>项目名称</th>
              <th>负责人</th>
              <th>部门</th>
              <th>优先级</th>
              <th>计划时间</th>
              <th>预算</th>
              <th>进度</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="project in projects" :key="project.id">
              <td>{{ project.projectCode }}</td>
              <td>
                <RouterLink :to="`/projects/${project.id}`" class="project-name-link">
                  <strong>{{ project.name }}</strong>
                </RouterLink>
                <span v-if="project.overdue" class="overdue-tag">逾期</span>
              </td>
              <td>{{ project.ownerName }}</td>
              <td>{{ project.departmentName }}</td>
              <td>{{ priorityName(project.priority) }}</td>
              <td>{{ project.plannedStartDate }} 至 {{ project.plannedEndDate }}</td>
              <td>{{ project.budget ?? "—" }}</td>
              <td>{{ project.overallProgress }}%</td>
              <td><span class="status enabled">{{ statusName(project.status) }}</span></td>
              <td>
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
                  项目成员
                </button>
                <button
                  class="text-button"
                  :data-test="`project-tasks-${project.id}`"
                  type="button"
                  @click="showTasks(project)"
                >
                  任务管理
                </button>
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
  </section>
</template>

<style scoped>
.history-panel {
  margin-top: 20px;
  padding: 20px;
  border: 1px solid #dce4f2;
  border-radius: 16px;
  background: #ffffff;
}

.member-toolbar {
  display: flex;
  gap: 12px;
  margin: 18px 0;
}

.member-toolbar select {
  min-width: 260px;
}

.member-list {
  display: grid;
  gap: 10px;
  padding: 0;
  list-style: none;
}

.member-list li {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 14px;
  border: 1px solid #e3e8f1;
  border-radius: 10px;
}

.task-toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin: 18px 0;
}

.task-toolbar input,
.task-toolbar select {
  min-width: 160px;
}

.project-name-link {
  color: inherit;
  text-decoration: none;
}

.project-name-link:hover {
  color: #2f6fed;
}

.history-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.history-heading h3,
.history-heading p {
  margin: 0;
}

.history-heading p,
.empty-message,
.history-list span {
  color: #7b879e;
  font-size: 13px;
}

.history-list {
  display: grid;
  gap: 14px;
  margin: 18px 0 0;
  padding-left: 20px;
}

.history-list li {
  padding-left: 4px;
}

.history-list span {
  display: block;
  margin-top: 4px;
}

.history-list p {
  margin: 6px 0 0;
  color: #4d5b73;
}
</style>
