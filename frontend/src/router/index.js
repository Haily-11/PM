import { createRouter, createWebHistory } from "vue-router"

import { currentUser } from "../api/auth/index.js"
import AdminLayout from "../views/layout/AdminLayout.vue"
import DepartmentView from "../views/admin/DepartmentView.vue"
import HomeView from "../views/home/HomeView.vue"
import LoginView from "../views/auth/LoginView.vue"
import ProjectLayout from "../views/layout/ProjectLayout.vue"
import ProjectDetailView from "../views/project/ProjectDetailView.vue"
import ProjectView from "../views/project/ProjectView.vue"
import StatisticsView from "../views/statistics/StatisticsView.vue"
import UserView from "../views/admin/UserView.vue"

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: "/login",
      name: "login",
      component: LoginView,
      meta: { public: true }
    },
    {
      path: "/",
      name: "home",
      component: HomeView,
      meta: { requiresAuth: true }
    },
    {
      path: "/projects",
      component: ProjectLayout,
      meta: { requiresAuth: true, allowedRoles: ["PROJECT_MANAGER", "PROJECT_MEMBER"] },
      children: [
        { path: "", name: "projects", component: ProjectView },
        { path: ":projectId", name: "project-detail", component: ProjectDetailView },
        { path: "statistics", name: "statistics", component: StatisticsView }
      ]
    },
    {
      path: "/admin",
      component: AdminLayout,
      meta: { requiresAuth: true, requiresAdmin: true },
      children: [
        { path: "", redirect: "/admin/departments" },
        { path: "departments", name: "departments", component: DepartmentView },
        { path: "users", name: "users", component: UserView },
        { path: "statistics", name: "admin-statistics", component: StatisticsView }
      ]
    },
    { path: "/:pathMatch(.*)*", redirect: "/" }
  ]
})

router.beforeEach(async to => {
  if (to.meta.public || !to.meta.requiresAuth) {
    return true
  }

  try {
    const user = await currentUser()
    if (to.meta.requiresAdmin && user.role !== "ADMIN") {
      return { name: "home" }
    }
    if (to.meta.allowedRoles && !to.meta.allowedRoles.includes(user.role)) {
      return { name: "home" }
    }
    return true
  } catch {
    return {
      name: "login",
      query: to.fullPath === "/" ? {} : { redirect: to.fullPath }
    }
  }
})

export default router
