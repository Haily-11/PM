<script setup>
import { onMounted, reactive, ref } from "vue"
import { useRouter } from "vue-router"

import { getMemberWorkbenchOverview } from "../../api/member/index.js"
import { listProjectTaskProgressHistory } from "../../api/project/index.js"

const router = useRouter()
const workbench = ref(null)
const errorMessage = ref("")
const progressHistory = ref([])
const progressHistoryTask = ref(null)
const filters = reactive({ status: "", overdue: "", keyword: "" })

onMounted(loadWorkbench)

async function loadWorkbench() {
  errorMessage.value = ""
  try {
    workbench.value = await getMemberWorkbenchOverview({
      status: filters.status || undefined,
      overdue: filters.overdue === "" ? undefined : filters.overdue,
      keyword: filters.keyword || undefined
    })
  } catch (error) {
    errorMessage.value = error.response?.data?.message ?? "成员工作台加载失败，请稍后重试"
  }
}

function openProject(project) {
  router.push(`/projects/${project.projectId}`)
}

async function resetFilters() {
  filters.keyword = ""
  filters.status = ""
  filters.overdue = ""
  await loadWorkbench()
}

async function showProgressHistory(task) {
  try {
    progressHistoryTask.value = task
    progressHistory.value = await listProjectTaskProgressHistory(task.projectId, task.taskId)
  } catch (error) {
    errorMessage.value = error.response?.data?.message ?? "进度历史加载失败，请稍后重试"
  }
}

const taskStatusNames = {
  TODO: "待开始",
  IN_PROGRESS: "进行中",
  COMPLETED: "已完成",
  CANCELLED: "已停用"
}

const projectStatusNames = {
  NOT_STARTED: "未开始",
  IN_PROGRESS: "进行中",
  PAUSED: "已暂停",
  COMPLETED: "已完成",
  CANCELLED: "已取消"
}

const projectStatusTones = {
  NOT_STARTED: "muted",
  IN_PROGRESS: "info",
  PAUSED: "warn",
  COMPLETED: "enabled",
  CANCELLED: "muted"
}

function projectStatusName(value) {
  return projectStatusNames[value] ?? value
}

function projectStatusTone(value) {
  return projectStatusTones[value] ?? "info"
}
</script>

<template>
  <section class="page-card member-workbench-page">
    <header class="page-head">
      <div>
        <p class="eyebrow">MEMBER WORKBENCH</p>
        <h2>成员工作台</h2>
        <p class="head-sub">
          查看我参与的项目、分配给我的任务和每条任务的进展记录。
        </p>
      </div>
      <div class="head-actions">
        <button class="ghost-btn" type="button" @click="loadWorkbench">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
            <path d="M20 12a8 8 0 1 1-2.6-5.9" />
            <path d="M20 4v4.5h-4.5" />
          </svg>
          刷新
        </button>
        <RouterLink class="primary-btn" to="/projects">去项目管理</RouterLink>
      </div>
    </header>

    <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
    <template v-if="workbench">
      <div class="stat-grid">
        <article class="stat-card">
          <header>
            <span class="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 7.5A1.5 1.5 0 0 1 4.5 6H9l2 2.5h8.5A1.5 1.5 0 0 1 21 10v8a1.5 1.5 0 0 1-1.5 1.5h-15A1.5 1.5 0 0 1 3 18V7.5Z" />
              </svg>
            </span>
          </header>
          <span>参与项目</span>
          <strong>{{ workbench.projectCount }}</strong>
          <em>我加入的协作项目</em>
        </article>

        <article class="stat-card tone-sky">
          <header>
            <span class="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M9 5h11M9 12h11M9 19h11" />
                <path d="m3 5 1.6 1.6L7 4M3 12l1.6 1.6L7 11M3 19l1.6 1.6L7 18" />
              </svg>
            </span>
          </header>
          <span>我的任务</span>
          <strong>{{ workbench.taskCount }}</strong>
          <em>全部分配给我</em>
        </article>

        <article class="stat-card tone-violet">
          <header>
            <span class="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="12" r="9" />
                <path d="m8.5 12.5 2.5 2.5 4.5-5" />
              </svg>
            </span>
          </header>
          <span>已完成任务</span>
          <strong>{{ workbench.completedTaskCount }}</strong>
          <em>已通过验收</em>
        </article>

        <article class="stat-card tone-amber">
          <header>
            <span class="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M12 3a9 9 0 1 1-9 9" />
                <path d="M12 3v9l6 3" />
              </svg>
            </span>
          </header>
          <span>任务完成率</span>
          <strong>{{ workbench.completionRate }}%</strong>
          <div class="progress">
            <div class="progress-track">
              <div class="progress-fill" :style="{ width: Math.min(100, workbench.completionRate) + '%' }"></div>
            </div>
          </div>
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
          <span>逾期任务</span>
          <strong>{{ workbench.overdueTaskCount }}</strong>
          <em>已超过截止时间</em>
        </article>
      </div>

      <div class="toolbar">
        <label class="search">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round">
            <circle cx="11" cy="11" r="7" />
            <path d="m20 20-3.5-3.5" />
          </svg>
          <input
            v-model="filters.keyword"
            aria-label="搜索项目或任务"
            placeholder="搜索项目或任务"
            @keyup.enter="loadWorkbench"
          >
        </label>
        <select v-model="filters.status" aria-label="按任务状态筛选" @change="loadWorkbench">
          <option value="">全部状态</option>
          <option value="TODO">待开始</option>
          <option value="IN_PROGRESS">进行中</option>
          <option value="COMPLETED">已完成</option>
          <option value="CANCELLED">已停用</option>
        </select>
        <select v-model="filters.overdue" aria-label="按逾期筛选" @change="loadWorkbench">
          <option value="">全部任务</option>
          <option value="true">只看逾期</option>
          <option value="false">只看未逾期</option>
        </select>
        <button class="reset-btn" type="button" @click="resetFilters">重置</button>
        <span class="count">
          参与项目 {{ workbench.projects.length }} 个 · 任务 {{ workbench.tasks.length }} 条
        </span>
      </div>

      <section class="table-card workbench-section">
        <div class="list-head card-head-row">
          <h3>我参与的项目</h3>
          <span>点击行进入项目详情</span>
        </div>
        <p v-if="!workbench.projects.length" class="empty-message">暂无参与项目，等负责人把你加进项目后这里会出现</p>
        <table v-else>
          <thead><tr><th>项目</th><th>负责人</th><th>状态</th><th>项目进度</th><th>我的任务</th></tr></thead>
          <tbody>
            <tr v-for="project in workbench.projects" :key="project.projectId" class="clickable-row" @click="openProject(project)">
              <td><strong>{{ project.projectName }}</strong><br><small>{{ project.projectCode }}</small></td>
              <td>{{ project.ownerName }}</td>
              <td><span :class="['status', projectStatusTone(project.projectStatus)]">{{ projectStatusName(project.projectStatus) }}</span></td>
              <td><div class="progress"><div class="progress-track"><div class="progress-fill" :style="{ width: Math.min(100, project.overallProgress) + '%' }"></div></div><span>{{ project.overallProgress }}%</span></div></td>
              <td>{{ project.completedTaskCount }} / {{ project.myTaskCount }}</td>
            </tr>
          </tbody>
        </table>
      </section>

      <section class="table-card workbench-section">
        <div class="list-head card-head-row">
          <h3>我的任务</h3>
          <span>逾期任务会标红，按进度更新记录可回看</span>
        </div>
        <p v-if="!workbench.tasks.length" class="empty-message">暂无符合条件的任务，换个筛选条件试试</p>
        <table v-else>
          <thead><tr><th>任务</th><th>项目</th><th>阶段</th><th>状态</th><th>进度</th><th>截止时间</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="task in workbench.tasks" :key="task.taskId">
              <td><strong>{{ task.title }}</strong><br><small>{{ task.latestProgressDescription || "暂无进展说明" }}</small></td>
              <td>{{ task.projectName }}</td>
              <td>{{ task.stageName || "未关联阶段" }}</td>
              <td><span :class="task.overdue ? 'overdue-tag' : 'status enabled'">{{ task.overdue ? "逾期" : taskStatusNames[task.status] }}</span></td>
              <td><div class="progress"><div class="progress-track"><div class="progress-fill" :style="{ width: Math.min(100, task.progress) + '%' }"></div></div><span>{{ task.progress }}%</span></div></td>
              <td>{{ task.plannedEndDate || "—" }}</td>
              <td><button class="text-button" type="button" @click="showProgressHistory(task)">进度历史</button></td>
            </tr>
          </tbody>
        </table>
      </section>

      <section v-if="progressHistoryTask" class="table-card workbench-section">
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
    </template>
  </section>
</template>

<style scoped>
.workbench-section {
  margin-bottom: 16px;
}

.workbench-section .card-head-row {
  margin: 0 0 12px;
}

.workbench-section .card-head-row h3 {
  font-size: 14.5px;
}

.table-card {
  overflow-x: auto;
}
</style>
