package com.projectmanagement.identity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.annotation.DirtiesContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class IdentityAdministrationApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void administratorCanCreateQueryAndDisableDepartment() throws Exception {
        MockHttpSession session = login("admin", "Admin@123");

        mockMvc.perform(post("/api/admin/departments")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "TECH",
                                  "name": "技术部",
                                  "description": "负责系统研发"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value("2"))
                .andExpect(jsonPath("$.data.code").value("TECH"))
                .andExpect(jsonPath("$.data.enabled").value(true));

        mockMvc.perform(get("/api/admin/departments")
                        .session(session)
                        .param("keyword", "技术"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("技术部"));

        mockMvc.perform(patch("/api/admin/departments/2/status")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"enabled": false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.enabled").value(false));
    }

    @Test
    void administratorCanCreateQueryAndDisableUser() throws Exception {
        MockHttpSession session = login("admin", "Admin@123");

        mockMvc.perform(post("/api/admin/users")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "account": "leader",
                                  "password": "Leader@123",
                                  "displayName": "项目负责人",
                                  "role": "PROJECT_MANAGER",
                                  "departmentId": "1",
                                  "contact": "leader@example.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value("2"))
                .andExpect(jsonPath("$.data.account").value("leader"))
                .andExpect(jsonPath("$.data.role").value("PROJECT_MANAGER"))
                .andExpect(jsonPath("$.data.enabled").value(true));

        mockMvc.perform(get("/api/admin/users")
                        .session(session)
                        .param("keyword", "负责人"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].account").value("leader"));

        mockMvc.perform(patch("/api/admin/users/2/status")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"enabled": false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.enabled").value(false));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "account": "leader",
                                  "password": "Leader@123"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("账号已停用"));
    }

    @Test
    void administrationEndpointsRequireAdministratorRole() throws Exception {
        mockMvc.perform(get("/api/admin/departments"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("请先登录"));

        MockHttpSession administrator = login("admin", "Admin@123");
        mockMvc.perform(post("/api/admin/users")
                        .session(administrator)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "account": "member",
                                  "password": "Member@123",
                                  "displayName": "项目成员",
                                  "role": "PROJECT_MEMBER",
                                  "departmentId": "1",
                                  "contact": "member@example.com"
                                }
                                """))
                .andExpect(status().isCreated());
        MockHttpSession member = login("member", "Member@123");

        mockMvc.perform(get("/api/admin/departments").session(member))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("无权访问该功能"));
    }

    @Test
    void administratorCanUpdateDepartmentAndUser() throws Exception {
        MockHttpSession session = login("admin", "Admin@123");
        mockMvc.perform(post("/api/admin/departments")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "OPS",
                                  "name": "运维部",
                                  "description": "初始说明"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/admin/departments/2")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "OPS",
                                  "name": "平台运维部",
                                  "description": "负责平台运行维护"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("平台运维部"));

        mockMvc.perform(post("/api/admin/users")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "account": "operator",
                                  "password": "Operator@123",
                                  "displayName": "运维人员",
                                  "role": "PROJECT_MEMBER",
                                  "departmentId": "1",
                                  "contact": "old@example.com"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/admin/users/2")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "平台运维人员",
                                  "role": "PROJECT_MEMBER",
                                  "departmentId": "2",
                                  "contact": "operator@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.displayName").value("平台运维人员"))
                .andExpect(jsonPath("$.data.departmentId").value("2"))
                .andExpect(jsonPath("$.data.contact").value("operator@example.com"));
    }

    private MockHttpSession login(String account, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "account": "%s",
                                  "password": "%s"
                                }
                                """.formatted(account, password)))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }
}
