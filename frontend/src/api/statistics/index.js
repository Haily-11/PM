import http from "../http.js"

export async function getStatisticsOverview(filters = {}) {
  const response = await http.get("/statistics/overview", { params: filters })
  return response.data.data
}
