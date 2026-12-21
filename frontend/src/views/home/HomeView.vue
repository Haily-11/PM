<script setup>
import { computed, onMounted, ref } from "vue"
import { RouterLink } from "vue-router"

import { currentUser } from "../../api/auth/index.js"
import { listProjects } from "../../api/project/index.js"

const user = ref(null)
const projects = ref([])
const loading = ref(true)

const statusNames = {
  NOT_STARTED: "未开始",
  IN_PROGRESS: "进行中",
  PAUSED: "已暂停",
  COMPLETED: "已完成",
  CANCELLED: "已取消"
}

const statusColors = {
  IN_PROGRESS: "#2f54eb",
  COMPLETED: "#2fb87a",
  NOT_STARTED: "#2bb3c0",
  PAUSED: "#f0a92a",
  CANCELLED: "#c8d0dc"
}

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return "夜深了"
  if (hour < 11) return "早上好"
  if (hour < 13) return "中午好"
  if (hour < 18) return "下午好"
  return "晚上好"
})

const summary = computed(() => {
  if (isAdmin.value) return "系统账号、部门与统计口径都在管理控制台维护。"
  if (!total.value) return "还没有项目，登记第一个项目后这里会自动汇总指标。"
  return `${total.value} 个项目在跟踪，${inProgress.value} 个正在推进${overdue.value ? `，${overdue.value} 个已逾期` : ""}`
})
const isAdmin = computed(() => user.value?.role === "ADMIN")

const today = new Date().toLocaleDateString("zh-CN", {
  month: "long",
  day: "numeric",
  weekday: "long"
})

const quickLinks = computed(() => {
  if (isAdmin.value) {
    return [
      { to: "/admin/departments", label: "部门管理", tone: "", icon: "building" },
      { to: "/admin/users", label: "用户管理", tone: "v", icon: "users" },
      { to: "/admin/statistics", label: "统计分析", tone: "c", icon: "chart" }
    ]
  }
  const links = [
    { to: "/projects", label: "项目管理", tone: "", icon: "folder" },
    { to: "/projects/statistics", label: "统计分析", tone: "v", icon: "chart" }
  ]
  if (user.value?.role === "PROJECT_MANAGER") {
    links.unshift({ to: "/projects?new=1", label: "新建项目", tone: "g", icon: "plus" })
  }
  if (user.value?.role === "PROJECT_MEMBER") {
    links.unshift({ to: "/member/workbench", label: "成员工作台", tone: "c", icon: "list" })
  }
  return links
})

const total = computed(() => projects.value.length)
const inProgress = computed(() => projects.value.filter(item => item.status === "IN_PROGRESS").length)
const completed = computed(() => projects.value.filter(item => item.status === "COMPLETED").length)
const paused = computed(() => projects.value.filter(item => item.status === "PAUSED").length)
const overdue = computed(() => projects.value.filter(item => item.overdue).length)

const avgProgress = computed(() => {
  if (!total.value) return 0
  const sum = projects.value.reduce(
    (acc, item) => acc + (Number(item.overallProgress) || 0),
    0
  )
  return Math.round(sum / total.value)
})

const completedRate = computed(() =>
  total.value ? Math.round((completed.value / total.value) * 100) : 0
)

const ranges = computed(() => {
  const buckets = [
    { label: "0%", match: value => value <= 0 },
    { label: "1–50%", match: value => value > 0 && value <= 50 },
    { label: "51–99%", match: value => value > 50 && value < 100 },
    { label: "100%", match: value => value >= 100 }
  ]
  const size = total.value || 1
  return buckets.map(bucket => {
    const count = projects.value.filter(item => bucket.match(Number(item.overallProgress) || 0)).length
    return {
      label: bucket.label,
      count,
      width: Math.round((count / size) * 100)
    }
  })
})

const donutRadius = 54
const donutLength = 2 * Math.PI * donutRadius

const segments = computed(() => {
  const size = total.value || 1
  let acc = 0
  return Object.keys(statusColors)
    .map(key => {
      const count = projects.value.filter(item => item.status === key).length
      const len = (count / size) * donutLength
      const segment = {
        key,
        name: statusNames[key],
        color: statusColors[key],
        count,
        len,
        offset: -acc,
        pct: Math.round((count / size) * 100)
      }
      acc += len
      return segment
    })
    .filter(segment => segment.count > 0)
})

const previewProjects = computed(() => projects.value.slice(0, 5))

onMounted(async () => {
  try {
    user.value = await currentUser()
  } catch {
    user.value = null
  }

  if (user.value && user.value.role !== "ADMIN") {
    try {
      projects.value = await listProjects()
    } catch {
      projects.value = []
    }
  }

  loading.value = false
})
</script>

<template>
  <div class="home">
    <section class="home-hero">
      <div>
        <h1>{{ greeting }}，{{ user?.displayName || "同学" }}</h1>
        <p>{{ summary }}</p>
      </div>
    </section>

    <section>
      <div class="hsec">
        <h3>常用功能</h3>
        <span style="color: var(--ink-3); font-size: 11.5px">{{ today }}</span>
      </div>
      <div class="quick-row">
        <RouterLink
          v-for="link in quickLinks"
          :key="link.to"
          :to="link.to"
          :class="['quick-item', link.tone]"
        >
          <i>
            <svg v-if="link.icon === 'plus'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round">
              <path d="M12 5.5v13M5.5 12h13" />
            </svg>
            <svg v-else-if="link.icon === 'folder'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <rect x="3" y="7" width="18" height="13" rx="2.5" />
              <path d="M8 7V5.5A1.5 1.5 0 0 1 9.5 4h5A1.5 1.5 0 0 1 16 5.5V7" />
            </svg>
            <svg v-else-if="link.icon === 'chart'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M4 19V9M10 19V5M16 19v-6M22 19H2" />
            </svg>
            <svg v-else-if="link.icon === 'list'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M4 6h16M4 12h10M4 18h7" />
            </svg>
            <svg v-else-if="link.icon === 'users'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="9" cy="8" r="3.4" />
              <path d="M2.8 20a6.2 6.2 0 0 1 12.4 0" />
              <path d="M17 11.4a3 3 0 1 0-1.7-5.5M18.2 20a5.4 5.4 0 0 0-2.1-4.3" />
            </svg>
            <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M4 21V7l8-4 8 4v14" />
              <path d="M9 21v-5h6v5" />
            </svg>
          </i>
          <b>{{ link.label }}</b>
        </RouterLink>
      </div>
    </section>

    <template v-if="!isAdmin">
      <section>
        <div class="hsec">
          <h3>项目指标<span>我参与的项目实时汇总</span></h3>
        </div>
        <div class="metric-row">
          <div class="metric-item">
            <strong>{{ total }}</strong>
            <span>全部项目</span>
            <small>我可见的项目</small>
          </div>
          <div class="metric-item">
            <strong>{{ inProgress }}</strong>
            <span>进行中</span>
            <small>正在推进</small>
          </div>
          <div class="metric-item">
            <strong>{{ completed }}</strong>
            <span>已完成</span>
            <small>占全部 {{ completedRate }}%</small>
          </div>
          <div class="metric-item">
            <strong>{{ paused }}</strong>
            <span>已暂停</span>
            <small>等待恢复</small>
          </div>
          <div class="metric-item">
            <strong>{{ avgProgress }}%</strong>
            <span>平均进度</span>
            <small>按项目均值</small>
          </div>
          <div class="metric-item">
            <strong>{{ overdue }}</strong>
            <span>逾期项目</span>
            <small>已过计划结束</small>
          </div>
        </div>
      </section>

      <section>
        <div class="hsec">
          <h3>项目概览</h3>
          <RouterLink to="/projects">全部项目</RouterLink>
        </div>
        <div v-if="previewProjects.length" class="tile-row">
          <RouterLink
            v-for="(item, index) in previewProjects"
            :key="item.id"
            :to="`/projects/${item.id}`"
            :class="['tile-card', { 'is-active': index === 0 }]"
          >
            <div class="cap"><i></i>{{ item.name }}</div>
            <b>{{ Number(item.overallProgress) || 0 }}%</b>
          </RouterLink>
        </div>
        <div v-else class="home-empty">
          <p>还没有项目。先登记一个项目，指标和图表会自动出现。</p>
          <RouterLink class="primary-btn" to="/projects">去项目管理</RouterLink>
        </div>
      </section>

      <section v-if="total" class="home-charts">
        <div>
          <div class="home-chart-head">
            <h4>项目进度分布</h4>
            <em>共 {{ total }} 个</em>
          </div>
          <div class="range-list">
            <div v-for="item in ranges" :key="item.label" class="range-row">
              <span>{{ item.label }}</span>
              <div class="track"><i :style="{ width: item.width + '%' }"></i></div>
              <b>{{ item.count }}</b>
            </div>
          </div>
        </div>

        <div>
          <div class="home-chart-head">
            <h4>项目状态分布</h4>
            <em>共 {{ total }} 个</em>
          </div>
          <div class="donut-box">
            <svg width="132" height="132" viewBox="0 0 150 150">
              <circle cx="75" cy="75" :r="donutRadius" fill="none" stroke="#f2f5fa" stroke-width="20" />
              <circle
                v-for="segment in segments"
                :key="segment.key"
                cx="75"
                cy="75"
                :r="donutRadius"
                fill="none"
                :stroke="segment.color"
                stroke-width="20"
                :stroke-dasharray="`${segment.len} ${donutLength - segment.len}`"
                :stroke-dashoffset="segment.offset"
                transform="rotate(-90 75 75)"
              />
              <text x="75" y="72" text-anchor="middle" font-size="19" font-weight="700" fill="#1c2534">{{ total }}</text>
              <text x="75" y="89" text-anchor="middle" font-size="10" fill="#8b97a8">全部项目</text>
            </svg>
            <div class="donut-legend">
              <div v-for="segment in segments" :key="segment.key">
                <i :style="{ background: segment.color }"></i>
                {{ segment.name }}
                <b>{{ segment.count }}</b>
              </div>
            </div>
          </div>
        </div>
      </section>
    </template>

    <section v-else class="admin-note">
      <h4>管理控制台</h4>
      <p>管理员账号不参与项目协作，项目指标与统计请到各自的页面查看。</p>
      <div class="admin-note-links">
        <RouterLink to="/admin/departments">部门管理</RouterLink>
        <RouterLink to="/admin/users">用户管理</RouterLink>
        <RouterLink to="/admin/statistics">统计分析</RouterLink>
      </div>
    </section>

  </div>
</template>

<style scoped>
.home {
  display: flex;
  flex-direction: column;
  gap: 14px;
  width: 100%;
  min-width: 0;
}

.home-hero h1 {
  margin: 0;
  color: var(--ink);
  font-size: 22px;
  font-weight: 700;
  line-height: 1.3;
  letter-spacing: -0.02em;
}

.home-hero p {
  margin: 5px 0 0;
  color: var(--ink-3);
  font-size: 12.5px;
}

.home-empty {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px;
  border: 1px dashed var(--line-strong);
  border-radius: 8px;
  background: #fbfcfe;
}

.home-empty p {
  margin: 0;
  color: var(--ink-3);
  font-size: 12px;
}

.admin-note {
  padding: 22px;
  border: 1px solid var(--line-strong);
  border-radius: 10px;
  background: #ffffff;
}

.admin-note h4 {
  margin: 0;
  color: var(--ink);
  font-size: 14px;
  font-weight: 700;
}

.admin-note p {
  margin: 8px 0 0;
  color: var(--ink-3);
  font-size: 12px;
}

.admin-note-links {
  display: flex;
  gap: 10px;
  margin-top: 14px;
}

.admin-note-links a {
  padding: 7px 13px;
  border: 1px solid var(--line-strong);
  border-radius: 6px;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 600;
  text-decoration: none;
}

.admin-note-links a:hover {
  border-color: var(--mint);
  color: var(--mint);
}
</style>
