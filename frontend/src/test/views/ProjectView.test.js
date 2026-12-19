import { flushPromises, mount } from "@vue/test-utils"
import { beforeEach, describe, expect, it, vi } from "vitest"

import ProjectView from "../../views/project/ProjectView.vue"
import {
  createProject,
  listProjects,
  listReferenceDepartments,
  updateProject
} from "../../api/project/index.js"

vi.mock("../../api/project/index.js", () => ({
  createProject: vi.fn(),
  listProjects: vi.fn(),
  listReferenceDepartments: vi.fn(),
  updateProject: vi.fn()
}))

describe("ProjectView", () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it("project manager can view and create projects", async () => {
    listReferenceDepartments.mockResolvedValue([
      { id: "1", code: "DEFAULT", name: "默认部门" }
    ])
    listProjects.mockResolvedValue([
      {
        id: "1",
        projectCode: "PM-001",
        name: "已有项目",
        summary: "已有项目说明",
        departmentId: "1",
        departmentName: "默认部门",
        ownerId: "2",
        ownerName: "项目负责人",
        priority: "NORMAL",
        plannedStartDate: "2026-12-01",
        plannedEndDate: "2026-12-31",
        actualStartDate: null,
        actualEndDate: null,
        budget: 5000,
        status: "NOT_STARTED",
        overallProgress: 0,
        overdue: false
      }
    ])
    createProject.mockResolvedValue({
      id: "2",
      projectCode: "PM-002",
      name: "数据库实验项目",
      summary: "完成综合实验",
      departmentId: "1",
      departmentName: "默认部门",
      ownerId: "2",
      ownerName: "项目负责人",
      priority: "HIGH",
      plannedStartDate: "2026-12-05",
      plannedEndDate: "2026-12-31",
      actualStartDate: null,
      actualEndDate: null,
      budget: 100000,
      status: "NOT_STARTED",
      overallProgress: 0,
      overdue: false
    })

    const wrapper = mount(ProjectView)
    await flushPromises()

    expect(wrapper.text()).toContain("已有项目")

    await wrapper.get('[data-test="project-code"]').setValue("PM-002")
    await wrapper.get('[data-test="project-name"]').setValue("数据库实验项目")
    await wrapper.get('[data-test="project-summary"]').setValue("完成综合实验")
    await wrapper.get('[data-test="project-department"]').setValue("1")
    await wrapper.get('[data-test="project-priority"]').setValue("HIGH")
    await wrapper.get('[data-test="project-planned-start"]').setValue("2026-12-05")
    await wrapper.get('[data-test="project-planned-end"]').setValue("2026-12-31")
    await wrapper.get('[data-test="project-budget"]').setValue("100000")
    await wrapper.get('[data-test="project-status"]').setValue("NOT_STARTED")
    await wrapper.get('[data-test="project-submit"]').trigger("click")
    await flushPromises()

    expect(createProject).toHaveBeenCalledWith({
      projectCode: "PM-002",
      name: "数据库实验项目",
      summary: "完成综合实验",
      departmentId: "1",
      priority: "HIGH",
      plannedStartDate: "2026-12-05",
      plannedEndDate: "2026-12-31",
      budget: 100000,
      status: "NOT_STARTED"
    })
    expect(wrapper.text()).toContain("数据库实验项目")
  })

  it("project manager can update project status and actual dates", async () => {
    listReferenceDepartments.mockResolvedValue([
      { id: "1", code: "DEFAULT", name: "默认部门" }
    ])
    listProjects.mockResolvedValue([
      {
        id: "1",
        projectCode: "PM-001",
        name: "已有项目",
        summary: "已有项目说明",
        departmentId: "1",
        departmentName: "默认部门",
        ownerId: "2",
        ownerName: "项目负责人",
        priority: "NORMAL",
        plannedStartDate: "2026-12-01",
        plannedEndDate: "2026-12-31",
        actualStartDate: null,
        actualEndDate: null,
        budget: 5000,
        status: "IN_PROGRESS",
        overallProgress: 0,
        overdue: false
      }
    ])
    updateProject.mockResolvedValue({
      id: "1",
      projectCode: "PM-001",
      name: "已有项目",
      summary: "已有项目说明",
      departmentId: "1",
      departmentName: "默认部门",
      ownerId: "2",
      ownerName: "项目负责人",
      priority: "NORMAL",
      plannedStartDate: "2026-12-01",
      plannedEndDate: "2026-12-31",
      actualStartDate: "2026-12-02",
      actualEndDate: "2026-12-30",
      budget: 5000,
      status: "COMPLETED",
      overallProgress: 0,
      overdue: false
    })

    const wrapper = mount(ProjectView)
    await flushPromises()

    await wrapper.get('[data-test="project-edit-1"]').trigger("click")
    await wrapper.get('[data-test="project-actual-start"]').setValue("2026-12-02")
    await wrapper.get('[data-test="project-actual-end"]').setValue("2026-12-30")
    await wrapper.get('[data-test="project-status"]').setValue("COMPLETED")
    await wrapper.get('[data-test="project-submit"]').trigger("click")
    await flushPromises()

    expect(updateProject).toHaveBeenCalledWith("1", {
      projectCode: "PM-001",
      name: "已有项目",
      summary: "已有项目说明",
      departmentId: "1",
      priority: "NORMAL",
      plannedStartDate: "2026-12-01",
      plannedEndDate: "2026-12-31",
      actualStartDate: "2026-12-02",
      actualEndDate: "2026-12-30",
      budget: 5000,
      status: "COMPLETED"
    })
    expect(wrapper.text()).toContain("已完成")
  })
})
