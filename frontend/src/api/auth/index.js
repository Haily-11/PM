import http from "../http.js"

export async function login(account, password) {
  const response = await http.post("/auth/login", { account, password })
  return response.data.data
}

export async function currentUser() {
  const response = await http.get("/auth/me")
  return response.data.data
}

export async function logout() {
  await http.post("/auth/logout")
}
