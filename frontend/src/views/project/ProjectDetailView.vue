<script setup>
import { onMounted, ref } from "vue"
import { useRoute } from "vue-router"

import {
  getProject,
  listProjectMembers,
  listProjectStatusHistory,
  listProjectTasks
} from "../../api/project/index.js"

const route = useRoute()
const project = ref(null)
const members = ref([])
const tasks = ref([])
const statusHistory = ref([])
const errorMessage = ref("")

onMounted(loadDetail)

async function loadDetail() {
  errorMessage.value = ""
  try {
    const projectId = route.params.projectId
    const [projectData, memberData, taskData, historyData] = await Promise.all([
      getProject(projectId),
      listProjectMembers(projectId),
      listProjectTasks(projectId),
      listProjectStatusHistory(projectId)
    ])
    project.value = projectData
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
</script>

<template>
  <section class="page-card project-detail-page">
    <header class="page-heading">
      <div>
        <p class="eyebrow">PROJECT DETAIL</p>
        <h2>{{ project?.name ?? "项目详情" }}</h2>
        <p>{{ project?.projectCode ?? "正在加载项目资料" }}</p>
      </div>
      <div class="detail-actions">
        <RouterLink class="secondary button-link" to="/projects">返回项目管理</RouterLink>
        <button class="secondary" type="button" @click="loadDetail">刷新</button>
      </div>
    </header>

    <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
    <template v-if="project">
      <div class="detail-summary">
        <article><span>项目状态</span><strong>{{ projectStatusName(project.status) }}</strong></article>
        <article><span>项目进度</span><strong>{{ project.overallProgress }}%</strong></article>
        <article><span>项目负责人</span><strong>{{ project.ownerName }}</strong></article>
        <article><span>所属部门</span><strong>{{ project.departmentName }}</strong></article>
        <article><span>计划时间</span><strong>{{ project.plannedStartDate }} 至 {{ project.plannedEndDate }}</strong></article>
        <article><span>预算</span><strong>{{ project.budget ?? "—" }}</strong></article>
      </div>

      <div class="detail-section">
        <h3>项目简介</h3>
        <p class="detail-description">{{ project.summary || "暂无项目简介" }}</p>
      </div>

      <div class="detail-grid">
        <section class="table-card detail-section">
          <h3>项目成员（{{ members.length }}）</h3>
          <p v-if="!members.length" class="empty-message">暂无项目成员</p>
          <table v-else>
            <thead><tr><th>姓名</th><th>账号</th><th>角色</th><th>加入时间</th></tr></thead>
            <tbody>
              <tr v-for="member in members" :key="member.id">
                <td>{{ member.displayName }}</td>
                <td>{{ member.account }}</td>
                <td>{{ member.memberRole }}</td>
                <td>{{ member.joinedAt }}</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="table-card detail-section">
          <h3>任务列表（{{ tasks.length }}）</h3>
          <p v-if="!tasks.length" class="empty-message">暂无任务</p>
          <table v-else>
            <thead><tr><th>任务</th><th>状态</th><th>进度</th><th>负责人</th></tr></thead>
            <tbody>
              <tr v-for="task in tasks" :key="task.id">
                <td>{{ task.title }}</td>
                <td>{{ taskStatusName(task.status) }}</td>
                <td>{{ task.progress }}%</td>
                <td>{{ task.assigneeId || "未分配" }}</td>
              </tr>
            </tbody>
          </table>
        </section>
      </div>

      <section class="detail-section history-section">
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
  </section>
</template>

<style scoped>
.detail-actions {
  display: flex;
  gap: 10px;
}

.button-link {
  display: inline-flex;
  align-items: center;
  text-decoration: none;
}

.detail-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.detail-summary article {
  display: grid;
  gap: 8px;
  padding: 18px;
  border: 1px solid #e0e7f1;
  border-radius: 14px;
  background: #fff;
}

.detail-summary span {
  color: #71809a;
  font-size: 13px;
}

.detail-summary strong {
  color: #1e2a44;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-section h3 {
  margin-top: 0;
}

.detail-description {
  line-height: 1.8;
  color: #68758d;
}

.history-section {
  padding: 20px;
  border: 1px solid #dce4f2;
  border-radius: 16px;
  background: #fff;
}

@media (max-width: 760px) {
  .detail-summary,
  .detail-grid {
    grid-template-columns: 1fr;
  }

  .detail-actions {
    width: 100%;
  }
}
</style>
