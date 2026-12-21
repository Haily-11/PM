import http from "../http.js"

export async function getMemberWorkbenchOverview(filters = {}) {
  const response = await http.get("/member/workbench/overview", { params: filters })
  return response.data.data
}
