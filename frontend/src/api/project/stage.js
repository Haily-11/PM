import http from "../http.js"

export async function listProjectStages(id) {
  const response = await http.get(`/projects/${id}/stages`)
  return response.data.data
}

export async function createProjectStage(id, stage) {
  const response = await http.post(`/projects/${id}/stages`, stage)
  return response.data.data
}

export async function updateProjectStage(id, stageId, stage) {
  const response = await http.put(`/projects/${id}/stages/${stageId}`, stage)
  return response.data.data
}

export async function changeProjectStageStatus(id, stageId, status) {
  const response = await http.patch(`/projects/${id}/stages/${stageId}/status`, { status })
  return response.data.data
}
