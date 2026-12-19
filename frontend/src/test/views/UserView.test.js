import { flushPromises, mount } from "@vue/test-utils"
import { beforeEach, describe, expect, it, vi } from "vitest"

import UserView from "../../views/admin/UserView.vue"
import { createUser, listDepartments, listUsers } from "../../api/admin/index.js"

vi.mock("../../api/admin/index.js", () => ({
  createUser: vi.fn(),
  listDepartments: vi.fn(),
  listUsers: vi.fn(),
  updateUser: vi.fn(),
  setUserEnabled: vi.fn()
}))

describe("UserView", () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it("administrator can view and create users", async () => {
    listDepartments.mockResolvedValue([
      { id: "1", code: "DEFAULT", name: "默认部门", enabled: true }
    ])
    listUsers.mockResolvedValue([
      {
        id: "1",
        account: "admin",
        displayName: "系统管理员",
        role: "ADMIN",
        departmentId: "1",
        contact: "admin@example.com",
        enabled: true
      }
    ])
    createUser.mockResolvedValue({
      id: "2",
      account: "leader",
      displayName: "项目负责人",
      role: "PROJECT_MANAGER",
      departmentId: "1",
      contact: "leader@example.com",
      enabled: true
    })
    const wrapper = mount(UserView)
    await flushPromises()

    expect(wrapper.text()).toContain("系统管理员")

    await wrapper.get('[data-test="user-account"]').setValue("leader")
    await wrapper.get('[data-test="user-password"]').setValue("Leader@123")
    await wrapper.get('[data-test="user-name"]').setValue("项目负责人")
    await wrapper.get('[data-test="user-role"]').setValue("PROJECT_MANAGER")
    await wrapper.get('[data-test="user-department"]').setValue("1")
    await wrapper.get('[data-test="user-contact"]').setValue("leader@example.com")
    await wrapper.get('[data-test="user-submit"]').trigger("click")
    await flushPromises()

    expect(createUser).toHaveBeenCalledWith({
      account: "leader",
      password: "Leader@123",
      displayName: "项目负责人",
      role: "PROJECT_MANAGER",
      departmentId: "1",
      contact: "leader@example.com"
    })
    expect(wrapper.text()).toContain("项目负责人")
  })
})
