import { flushPromises, mount } from "@vue/test-utils"
import { beforeEach, describe, expect, it, vi } from "vitest"

import DepartmentView from "../../views/admin/DepartmentView.vue"
import { createDepartment, listDepartments } from "../../api/admin/index.js"

vi.mock("../../api/admin/index.js", () => ({
  createDepartment: vi.fn(),
  listDepartments: vi.fn(),
  updateDepartment: vi.fn(),
  setDepartmentEnabled: vi.fn()
}))

describe("DepartmentView", () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it("administrator can view and create departments", async () => {
    listDepartments.mockResolvedValue([
      {
        id: "1",
        code: "DEFAULT",
        name: "默认部门",
        description: "系统初始化部门",
        enabled: true
      }
    ])
    createDepartment.mockResolvedValue({
      id: "2",
      code: "TECH",
      name: "技术部",
      description: "负责系统研发",
      enabled: true
    })
    const wrapper = mount(DepartmentView)
    await flushPromises()

    expect(wrapper.text()).toContain("默认部门")

    await wrapper.get('[data-test="department-code"]').setValue("TECH")
    await wrapper.get('[data-test="department-name"]').setValue("技术部")
    await wrapper.get('[data-test="department-description"]').setValue("负责系统研发")
    await wrapper.get('[data-test="department-submit"]').trigger("click")
    await flushPromises()

    expect(createDepartment).toHaveBeenCalledWith({
      code: "TECH",
      name: "技术部",
      description: "负责系统研发"
    })
    expect(wrapper.text()).toContain("技术部")
  })
})
