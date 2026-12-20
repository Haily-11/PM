<script setup>
import { onMounted, reactive, ref } from "vue"

import { getStatisticsOverview } from "../../api/statistics/index.js"

const statistics = ref(null)
const errorMessage = ref("")
const filters = reactive({ startDate: "", endDate: "", ownerId: "" })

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
</script>

<template>
  <section class="page-card statistics-page">
    <header class="page-heading">
      <div>
        <p class="eyebrow">STATISTICS</p>
        <h2>统计分析</h2>
        <p>查看项目规模、任务完成情况和整体进度。</p>
      </div>
      <div class="statistics-filters">
        <label>开始日期<input v-model="filters.startDate" type="date"></label>
        <label>结束日期<input v-model="filters.endDate" type="date"></label>
        <label>负责人编号<input v-model="filters.ownerId" placeholder="可选"></label>
        <button type="button" @click="loadStatistics">查询</button>
      </div>
      <button class="secondary" type="button" @click="loadStatistics">刷新</button>
    </header>

    <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
    <template v-if="statistics">
      <div class="statistics-cards">
        <article><span>项目总数</span><strong>{{ statistics.projectCount }}</strong></article>
        <article><span>任务总数</span><strong>{{ statistics.taskCount }}</strong></article>
        <article><span>项目平均进度</span><strong>{{ statistics.averageProjectProgress }}%</strong></article>
        <article><span>任务平均进度</span><strong>{{ statistics.averageTaskProgress }}%</strong></article>
        <article><span>逾期项目</span><strong>{{ statistics.overdueProjectCount }}</strong></article>
        <article><span>项目预算合计</span><strong>{{ statistics.totalBudget }}</strong></article>
      </div>

      <div class="statistics-grid">
        <div class="table-card">
          <h3>项目状态分布</h3>
          <table>
            <tbody>
              <tr v-for="(count, status) in statistics.projectStatusCounts" :key="status">
                <td>{{ projectStatusNames[status] ?? status }}</td>
                <td>{{ count }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="table-card">
          <h3>任务状态分布</h3>
          <table>
            <tbody>
              <tr v-for="(count, status) in statistics.taskStatusCounts" :key="status">
                <td>{{ taskStatusNames[status] ?? status }}</td>
                <td>{{ count }}</td>
              </tr>
            </tbody>
          </table>
          <p class="statistics-summary">已完成任务：{{ statistics.completedTaskCount }}</p>
        </div>
      </div>
      <div class="statistics-grid">
        <div class="table-card">
          <h3>项目负责人统计</h3>
          <table><tbody>
            <tr v-for="(count, owner) in statistics.projectOwnerCounts" :key="owner">
              <td>{{ owner }}</td><td>{{ count }} 个项目</td>
            </tr>
          </tbody></table>
        </div>
        <div class="table-card">
          <h3>阶段进度</h3>
          <table><tbody>
            <tr v-for="(progress, stage) in statistics.stageProgress" :key="stage">
              <td>{{ stage }}</td><td>{{ progress }}%</td>
            </tr>
          </tbody></table>
        </div>
      </div>
      <div class="table-card">
        <h3>成员任务完成情况</h3>
        <table>
          <thead><tr><th>成员</th><th>任务总数</th><th>已完成</th><th>完成率</th></tr></thead>
          <tbody>
            <tr v-for="(item, member) in statistics.memberTaskStatistics" :key="member">
              <td>{{ member }}</td><td>{{ item.total }}</td><td>{{ item.completed }}</td><td>{{ item.completionRate }}%</td>
            </tr>
          </tbody>
        </table>
      </div>
      <p class="statistics-summary">逾期任务：{{ statistics.overdueTaskCount }}</p>
    </template>
  </section>
</template>

<style scoped>
.statistics-cards {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.statistics-filters {
  display: flex;
  align-items: end;
  flex-wrap: wrap;
  gap: 10px;
}

.statistics-filters label {
  display: grid;
  gap: 4px;
  color: #68758d;
  font-size: 12px;
}

.statistics-cards article {
  display: grid;
  gap: 10px;
  padding: 20px;
  border: 1px solid #e0e7f1;
  border-radius: 14px;
  background: #fff;
}

.statistics-cards span {
  color: #71809a;
  font-size: 14px;
}

.statistics-cards strong {
  color: #1e2a44;
  font-size: 28px;
}

.statistics-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
}

.statistics-grid h3 {
  margin-top: 0;
}

.statistics-summary {
  color: #68758d;
}

@media (max-width: 760px) {
  .statistics-cards,
  .statistics-grid {
    grid-template-columns: 1fr;
  }
}
</style>
