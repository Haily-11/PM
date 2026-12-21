<script setup>
import { computed, onMounted, reactive, ref } from "vue"
import { useRoute } from "vue-router"

import DateRangeField from "../../components/DateRangeField.vue"
import { getStatisticsOverview } from "../../api/statistics/index.js"

const route = useRoute()
const statistics = ref(null)
const errorMessage = ref("")
const filters = reactive({ startDate: "", endDate: "", ownerId: "" })

// 管理员看的是全局统计，项目侧看的是自己负责的项目，出口按上下文区分
const isAdminScope = computed(() => route.path.startsWith("/admin"))
const scopeLink = computed(() => (
  isAdminScope.value
    ? { to: "/admin/departments", label: "去部门管理" }
    : { to: "/projects", label: "去项目管理" }
))

onMounted(loadStatistics)

async function loadStatistics() {
  errorMessage.value = ""
  try {
    statistics.value = await getStatisticsOverview({
      startDate: filters.startDate || undefined,
      endDate: filters.endDate || undefined,
      ownerId: filters.ownerId || undefined
    })
  } catch (error) {
    errorMessage.value = error.response?.data?.message ?? "统计数据加载失败，请稍后重试"
  }
}

async function resetFilters() {
  filters.startDate = ""
  filters.endDate = ""
  filters.ownerId = ""
  await loadStatistics()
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

const projectStatusTone = {
  NOT_STARTED: "tone-sky",
  IN_PROGRESS: "tone-mint",
  PAUSED: "tone-amber",
  COMPLETED: "tone-mint",
  CANCELLED: "tone-coral"
}

const maxProjectStatus = computed(() =>
  Math.max(1, ...Object.values(statistics.value?.projectStatusCounts ?? { 0: 0 }))
)

const maxTaskStatus = computed(() =>
  Math.max(1, ...Object.values(statistics.value?.taskStatusCounts ?? { 0: 0 }))
)

const maxOwnerCount = computed(() =>
  Math.max(1, ...Object.values(statistics.value?.projectOwnerCounts ?? { 0: 0 }))
)

function widthOf(value, max) {
  return `${Math.round((Number(value) || 0) / max * 100)}%`
}
</script>

<template>
  <section class="page-card statistics-page">
    <header class="page-head">
      <div>
        <p class="eyebrow">STATISTICS</p>
        <h2>统计分析</h2>
        <p class="head-sub">
          按时间区间与负责人查看项目规模、任务完成情况与整体进度。
        </p>
      </div>
      <div class="head-actions">
        <button class="ghost-btn" type="button" @click="loadStatistics">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
            <path d="M20 12a8 8 0 1 1-2.6-5.9" />
            <path d="M20 4v4.5h-4.5" />
          </svg>
          刷新
        </button>
        <RouterLink class="primary-btn" :to="scopeLink.to">{{ scopeLink.label }}</RouterLink>
      </div>
    </header>

    <div class="toolbar">
      <label class="search">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round">
          <circle cx="11" cy="11" r="7" />
          <path d="m20 20-3.5-3.5" />
        </svg>
        <input v-model="filters.ownerId" aria-label="负责人编号" placeholder="负责人编号（可选）" @keyup.enter="loadStatistics">
      </label>
      <DateRangeField
        v-model:start="filters.startDate"
        v-model:end="filters.endDate"
        start-label="开始日期"
        end-label="结束日期"
        @change="loadStatistics"
      />
      <button class="reset-btn" type="button" @click="resetFilters">重置</button>
      <span class="count">统计范围：{{ filters.startDate || "不限" }} → {{ filters.endDate || "不限" }}</span>
    </div>

    <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
    <div v-if="statistics && !statistics.projectCount" class="empty-state">
      <span class="empty-badge">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
          <path d="M4 20V10M10 20V4M16 20v-7M22 20H2" />
        </svg>
      </span>
      <h4>当前范围还没有可统计的项目</h4>
      <p>
        {{ isAdminScope
          ? "统计口径覆盖全部部门的项目与任务；等负责人建好项目并拆出任务，状态分布与完成率就会自动出现。"
          : "统计页的数据来自项目、阶段与任务：先建项目并拆出任务，进度、状态分布与成员完成率就会自动出现。" }}
      </p>
      <div class="empty-actions">
        <RouterLink class="primary-btn" :to="scopeLink.to">{{ scopeLink.label }}</RouterLink>
        <button class="ghost-btn" type="button" @click="resetFilters">清空筛选</button>
      </div>
    </div>
    <template v-if="statistics && statistics.projectCount">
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
          <strong>{{ statistics.projectCount }}</strong>
          <em>全部登记项目</em>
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
          <span>任务总数</span>
          <strong>{{ statistics.taskCount }}</strong>
          <em>已完成 {{ statistics.completedTaskCount }} 条</em>
        </article>

        <article class="stat-card tone-mint">
          <header>
            <span class="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M4 19V9M10 19V5M16 19v-6" />
              </svg>
            </span>
          </header>
          <span>项目平均进度</span>
          <strong>{{ statistics.averageProjectProgress }}%</strong>
          <div class="progress">
            <div class="progress-track">
              <div class="progress-fill" :style="{ width: statistics.averageProjectProgress + '%' }"></div>
            </div>
          </div>
        </article>

        <article class="stat-card tone-violet">
          <header>
            <span class="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M12 3a9 9 0 1 1-9 9" />
                <path d="M12 3v9l6 3" />
              </svg>
            </span>
          </header>
          <span>任务平均进度</span>
          <strong>{{ statistics.averageTaskProgress }}%</strong>
          <div class="progress">
            <div class="progress-track">
              <div class="progress-fill" :style="{ width: statistics.averageTaskProgress + '%' }"></div>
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
          <span>逾期项目</span>
          <strong>{{ statistics.overdueProjectCount }}</strong>
          <em>逾期任务 {{ statistics.overdueTaskCount }} 条</em>
        </article>

        <article class="stat-card tone-amber">
          <header>
            <span class="ico">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 7h18v12H3zM3 11h18" />
                <path d="M7 15h3" />
              </svg>
            </span>
          </header>
          <span>项目预算合计</span>
          <strong>{{ statistics.totalBudget }}</strong>
          <em>全部项目累计</em>
        </article>
      </div>

      <div class="statistics-grid">
        <div class="table-card">
          <h3>项目状态分布</h3>
          <div class="bar-list">
            <div
              v-for="(count, status) in statistics.projectStatusCounts"
              :key="status"
              class="bar-row"
            >
              <span>{{ projectStatusNames[status] ?? status }}</span>
              <div class="bar-track">
                <div
                  :class="['bar-fill', projectStatusTone[status] ?? '']"
                  :style="{ width: widthOf(count, maxProjectStatus) }"
                ></div>
              </div>
              <b>{{ count }}</b>
            </div>
          </div>
        </div>

        <div class="table-card">
          <h3>任务状态分布</h3>
          <div class="bar-list">
            <div
              v-for="(count, status) in statistics.taskStatusCounts"
              :key="status"
              class="bar-row"
            >
              <span>{{ taskStatusNames[status] ?? status }}</span>
              <div class="bar-track">
                <div class="bar-fill tone-sky" :style="{ width: widthOf(count, maxTaskStatus) }"></div>
              </div>
              <b>{{ count }}</b>
            </div>
          </div>
          <p class="statistics-summary">已完成任务：{{ statistics.completedTaskCount }}</p>
        </div>
      </div>

      <div class="statistics-grid">
        <div class="table-card">
          <h3>项目负责人统计</h3>
          <p v-if="!Object.keys(statistics.projectOwnerCounts).length" class="empty-message">暂无负责人数据</p>
          <div v-else class="bar-list">
            <div v-for="(count, owner) in statistics.projectOwnerCounts" :key="owner" class="bar-row">
              <span>{{ owner }}</span>
              <div class="bar-track">
                <div class="bar-fill tone-violet" :style="{ width: widthOf(count, maxOwnerCount) }"></div>
              </div>
              <b>{{ count }}</b>
            </div>
          </div>
        </div>

        <div class="table-card">
          <h3>阶段进度</h3>
          <p v-if="!Object.keys(statistics.stageProgress).length" class="empty-message">暂无阶段数据</p>
          <div v-else class="bar-list">
            <div v-for="(progress, stage) in statistics.stageProgress" :key="stage" class="bar-row">
              <span>{{ stage }}</span>
              <div class="bar-track">
                <div class="bar-fill tone-amber" :style="{ width: Math.min(100, progress) + '%' }"></div>
              </div>
              <b>{{ progress }}%</b>
            </div>
          </div>
        </div>
      </div>

      <div class="table-card">
        <h3>成员任务完成情况</h3>
        <p v-if="!Object.keys(statistics.memberTaskStatistics).length" class="empty-message">暂无成员任务数据</p>
        <table v-else>
          <thead>
            <tr><th>成员</th><th>任务总数</th><th>已完成</th><th>完成率</th></tr>
          </thead>
          <tbody>
            <tr v-for="(item, member) in statistics.memberTaskStatistics" :key="member">
              <td>
                <div class="cell-main">
                  <span class="cell-avatar tone-sky">{{ member.slice(0, 1) }}</span>
                  <span class="cell-text"><strong>{{ member }}</strong></span>
                </div>
              </td>
              <td>{{ item.total }}</td>
              <td>{{ item.completed }}</td>
              <td>
                <div class="progress">
                  <div class="progress-track">
                    <div class="progress-fill" :style="{ width: Math.min(100, item.completionRate) + '%' }"></div>
                  </div>
                  <span>{{ item.completionRate }}%</span>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
        <p class="statistics-summary">逾期任务：{{ statistics.overdueTaskCount }}</p>
      </div>
    </template>
  </section>
</template>

<style scoped>
.statistics-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.statistics-summary {
  color: #8b97a8;
}

.range-label {
  color: var(--ink-3);
  font-size: 12px;
}

.date-input {
  height: 34px;
  padding: 0 10px;
  border: 1px solid var(--line-strong);
  border-radius: 10px;
  color: var(--ink-2);
  font-size: 12.5px;
  background: #ffffff;
  outline: none;
}

.date-input:focus {
  border-color: #8de0c5;
  box-shadow: 0 0 0 3px rgba(47, 84, 235, 0.14);
}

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

@media (max-width: 860px) {
  .statistics-grid {
    grid-template-columns: 1fr;
  }
}
</style>
