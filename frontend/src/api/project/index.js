import http from "../http.js"

export async function listReferenceDepartments() {
  const response = await http.get("/reference/departments")
  return response.data.data
}

export async function listProjects(filters = {}) {
  const response = await http.get("/projects", { params: filters })
  return response.data.data
}

export async function getProject(id) {
  const response = await http.get(`/projects/${id}`)
  return response.data.data
}

export async function createProject(project) {
  const response = await http.post("/projects", project)
  return response.data.data
}

export async function updateProject(id, project) {
  const response = await http.put(`/projects/${id}`, project)
  return response.data.data
}

export async function listProjectStatusHistory(id) {
  const response = await http.get(`/projects/${id}/status-history`)
  return response.data.data
}

export async function listProjectMembers(id) {
  const response = await http.get(`/projects/${id}/members`)
  return response.data.data
}

export async function listProjectMemberCandidates(id) {
  const response = await http.get(`/projects/${id}/members/candidates`)
  return response.data.data
}

export async function addProjectMember(id, userId) {
  const response = await http.post(`/projects/${id}/members`, { userId })
  return response.data.data
}

export async function removeProjectMember(id, userId) {
  await http.delete(`/projects/${id}/members/${userId}`)
}

export async function listProjectTasks(id) {
  const response = await http.get(`/projects/${id}/tasks`)
  return response.data.data
}

export {
  listProjectStages,
  createProjectStage,
  updateProjectStage,
  changeProjectStageStatus
} from "./stage.js"

export async function createProjectTask(id, task) {
  const response = await http.post(`/projects/${id}/tasks`, task)
  return response.data.data
}

export async function deleteProjectTask(id, taskId) {
  await http.delete(`/projects/${id}/tasks/${taskId}`)
}

export async function changeProjectTaskStatus(id, taskId, status) {
  const response = await http.patch(`/projects/${id}/tasks/${taskId}/status`, { status })
  return response.data.data
}

export async function changeProjectTaskProgress(id, taskId, progress, description = "") {
  const response = await http.patch(`/projects/${id}/tasks/${taskId}/progress`, { progress, description })
  return response.data.data
}

export async function listProjectTaskProgressHistory(id, taskId) {
  const response = await http.get(`/projects/${id}/tasks/${taskId}/progress-history`)
  return response.data.data
}
