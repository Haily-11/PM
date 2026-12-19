import http from "../http.js"

export async function listDepartments(keyword = "") {
  const response = await http.get("/admin/departments", { params: { keyword } })
  return response.data.data
}

export async function createDepartment(department) {
  const response = await http.post("/admin/departments", department)
  return response.data.data
}

export async function updateDepartment(id, department) {
  const response = await http.put(`/admin/departments/${id}`, department)
  return response.data.data
}

export async function setDepartmentEnabled(id, enabled) {
  const response = await http.patch(`/admin/departments/${id}/status`, { enabled })
  return response.data.data
}

export async function listUsers(keyword = "") {
  const response = await http.get("/admin/users", { params: { keyword } })
  return response.data.data
}

export async function createUser(user) {
  const response = await http.post("/admin/users", user)
  return response.data.data
}

export async function updateUser(id, user) {
  const response = await http.put(`/admin/users/${id}`, user)
  return response.data.data
}

export async function setUserEnabled(id, enabled) {
  const response = await http.patch(`/admin/users/${id}/status`, { enabled })
  return response.data.data
}
