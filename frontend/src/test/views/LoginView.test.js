import { flushPromises, mount } from "@vue/test-utils"
import ElementPlus from "element-plus"
import { beforeEach, describe, expect, it, vi } from "vitest"

import LoginView from "../../views/auth/LoginView.vue"
import { login } from "../../api/auth/index.js"

const push = vi.fn()

vi.mock("vue-router", () => ({
  useRouter: () => ({ push })
}))

vi.mock("../../api/auth/index.js", () => ({
  login: vi.fn()
}))

describe("LoginView", () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it("administrator can login and enter the administration area", async () => {
    login.mockResolvedValue({
      userId: "1",
      displayName: "系统管理员",
      role: "ADMIN"
    })
    const wrapper = mount(LoginView, {
      global: {
        plugins: [ElementPlus]
      }
    })

    await wrapper.get('[data-test="account"]').setValue("admin")
    await wrapper.get('[data-test="password"]').setValue("Admin@123")
    await wrapper.get('[data-test="submit"]').trigger("click")
    await flushPromises()

    expect(login).toHaveBeenCalledWith("admin", "Admin@123")
    expect(push).toHaveBeenCalledWith("/admin/departments")
  })
})
