package com.projectmanagement.project;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ProjectManagementApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void projectManagerCanCreateAndQueryOwnProject() throws Exception {
        MockHttpSession administrator = login("admin", "Admin@123");
        createProjectManager(administrator, "leader", "项目负责人");
        MockHttpSession projectManager = login("leader", "Leader@123");

        mockMvc.perform(post("/api/projects")
                        .session(projectManager)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectCode": "PM-001",
                                  "name": "项目管理数据库实验",
                                  "summary": "完成项目管理系统设计与实现",
                                  "departmentId": "1",
                                  "priority": "HIGH",
                                  "plannedStartDate": "2026-12-01",
                                  "plannedEndDate": "2026-12-31",
                                  "budget": 100000,
                                  "status": "NOT_STARTED"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value("1"))
                .andExpect(jsonPath("$.data.projectCode").value("PM-001"))
                .andExpect(jsonPath("$.data.ownerId").value("2"))
                .andExpect(jsonPath("$.data.ownerName").value("项目负责人"))
                .andExpect(jsonPath("$.data.overallProgress").value(0))
                .andExpect(jsonPath("$.data.overdue").value(false));

        mockMvc.perform(get("/api/projects")
                        .session(projectManager)
                        .param("keyword", "数据库"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("项目管理数据库实验"));
    }

    @Test
    void projectManagerCanUpdateDatesAndCompleteProject() throws Exception {
        MockHttpSession administrator = login("admin", "Admin@123");
        createProjectManager(administrator, "leader", "项目负责人");
        MockHttpSession projectManager = login("leader", "Leader@123");

        mockMvc.perform(post("/api/projects")
                        .session(projectManager)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectCode": "PM-002",
                                  "name": "历史数据整理",
                                  "summary": "整理项目历史资料",
                                  "departmentId": "1",
                                  "priority": "NORMAL",
                                  "plannedStartDate": "2026-11-01",
                                  "plannedEndDate": "2026-12-01",
                                  "budget": 5000,
                                  "status": "IN_PROGRESS"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.overdue").value(true));

        mockMvc.perform(put("/api/projects/1")
                        .session(projectManager)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectCode": "PM-002",
                                  "name": "历史数据整理",
                                  "summary": "历史资料已经整理完成",
                                  "departmentId": "1",
                                  "priority": "HIGH",
                                  "plannedStartDate": "2026-11-01",
                                  "plannedEndDate": "2026-12-01",
                                  "actualStartDate": "2026-11-02",
                                  "actualEndDate": "2026-12-02",
                                  "budget": 6000,
                                  "status": "COMPLETED",
                                  "statusChangeNote": "项目已经完成"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.actualEndDate").value("2026-12-02"))
                .andExpect(jsonPath("$.data.budget").value(6000))
                .andExpect(jsonPath("$.data.overdue").value(false));

        mockMvc.perform(get("/api/projects/1/status-history").session(projectManager))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].oldStatus").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.data[0].newStatus").value("COMPLETED"))
                .andExpect(jsonPath("$.data[0].operatorName").value("项目负责人"))
                .andExpect(jsonPath("$.data[0].note").value("项目已经完成"));
    }

    @Test
    void projectManagerOnlyQueriesProjectsTheyOwnWhileAdministratorQueriesAll() throws Exception {
        MockHttpSession administrator = login("admin", "Admin@123");
        createProjectManager(administrator, "leader1", "负责人一");
        createProjectManager(administrator, "leader2", "负责人二");
        MockHttpSession firstManager = login("leader1", "Leader@123");
        MockHttpSession secondManager = login("leader2", "Leader@123");

        createProject(firstManager, "PM-A", "负责人一的项目");
        createProject(secondManager, "PM-B", "负责人二的项目");

        mockMvc.perform(get("/api/projects").session(firstManager))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].projectCode").value("PM-A"));

        mockMvc.perform(get("/api/projects").session(administrator))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    void projectPlanRejectsReversedDates() throws Exception {
        MockHttpSession administrator = login("admin", "Admin@123");
        createProjectManager(administrator, "leader", "项目负责人");
        MockHttpSession projectManager = login("leader", "Leader@123");

        mockMvc.perform(post("/api/projects")
                        .session(projectManager)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectCode": "PM-INVALID",
                                  "name": "错误计划项目",
                                  "summary": "用于验证日期范围",
                                  "departmentId": "1",
                                  "priority": "NORMAL",
                                  "plannedStartDate": "2026-12-31",
                                  "plannedEndDate": "2026-12-01",
                                  "budget": 1000,
                                  "status": "NOT_STARTED"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("计划开始时间不能晚于计划结束时间"));
    }

    private void createProjectManager(
            MockHttpSession administrator,
            String account,
            String displayName
    ) throws Exception {
        mockMvc.perform(post("/api/admin/users")
                        .session(administrator)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "account": "%s",
                                  "password": "Leader@123",
                                  "displayName": "%s",
                                  "role": "PROJECT_MANAGER",
                                  "departmentId": "1",
                                  "contact": "leader@example.com"
                                }
                                """.formatted(account, displayName)))
                .andExpect(status().isCreated());
    }

    private void createProject(
            MockHttpSession projectManager,
            String projectCode,
            String projectName
    ) throws Exception {
        mockMvc.perform(post("/api/projects")
                        .session(projectManager)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectCode": "%s",
                                  "name": "%s",
                                  "summary": "项目说明",
                                  "departmentId": "1",
                                  "priority": "NORMAL",
                                  "plannedStartDate": "2026-12-01",
                                  "plannedEndDate": "2026-12-31",
                                  "budget": 1000,
                                  "status": "NOT_STARTED"
                                }
                                """.formatted(projectCode, projectName)))
                .andExpect(status().isCreated());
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
