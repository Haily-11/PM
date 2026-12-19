import http from "../http.js"

export async function getStatisticsOverview() {
  const response = await http.get("/statistics/overview")
  return response.data.data
}
