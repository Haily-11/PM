import { createRouter, createWebHistory } from "vue-router"

import { currentUser } from "../api/auth/index.js"
import AppShell from "../views/layout/AppShell.vue"
import DepartmentView from "../views/admin/DepartmentView.vue"
import HomeView from "../views/home/HomeView.vue"
import LoginView from "../views/auth/LoginView.vue"
import MemberWorkbenchView from "../views/member/MemberWorkbenchView.vue"
import ProjectDetailView from "../views/project/ProjectDetailView.vue"
import ProjectView from "../views/project/ProjectView.vue"
import StatisticsView from "../views/statistics/StatisticsView.vue"
import UserView from "../views/admin/UserView.vue"
import RegisterView from "../views/auth/RegisterView.vue"

const projectRoles = ["PROJECT_MANAGER", "PROJECT_MEMBER"]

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
      path: "/register",
      name: "register",
      component: RegisterView,
      meta: { public: true }
    },
    {
      path: "/",
      component: AppShell,
      meta: { requiresAuth: true },
      children: [
        {
          path: "",
          name: "home",
          component: HomeView,
          meta: { requiresAuth: true }
        },
        {
          path: "projects",
          name: "projects",
          component: ProjectView,
          meta: { allowedRoles: projectRoles }
        },
        {
          path: "projects/statistics",
          name: "statistics",
          component: StatisticsView,
          meta: { allowedRoles: projectRoles }
        },
        {
          path: "projects/:projectId",
          name: "project-detail",
          component: ProjectDetailView,
          meta: { allowedRoles: projectRoles }
        },
        {
          path: "member/workbench",
          name: "member-workbench",
          component: MemberWorkbenchView,
          meta: { allowedRoles: ["PROJECT_MEMBER"] }
        },
        {
          path: "admin",
          redirect: "/admin/departments"
        },
        {
          path: "admin/departments",
          name: "departments",
          component: DepartmentView,
          meta: { requiresAdmin: true }
        },
        {
          path: "admin/users",
          name: "users",
          component: UserView,
          meta: { requiresAdmin: true }
        },
        {
          path: "admin/statistics",
          name: "admin-statistics",
          component: StatisticsView,
          meta: { requiresAdmin: true }
        }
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
