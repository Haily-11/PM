<script setup>
import { onMounted, ref } from "vue"

import { getStatisticsOverview } from "../../api/statistics/index.js"

const statistics = ref(null)
const errorMessage = ref("")

onMounted(loadStatistics)

async function loadStatistics() {
  errorMessage.value = ""
  try {
    statistics.value = await getStatisticsOverview()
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
