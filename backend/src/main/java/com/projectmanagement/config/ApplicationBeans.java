package com.projectmanagement.config;

import com.projectmanagement.service.AuthenticationService;
import com.projectmanagement.service.DepartmentService;
import com.projectmanagement.service.ProjectService;
import com.projectmanagement.service.ProjectMemberService;
import com.projectmanagement.service.UserAdministrationService;
import com.projectmanagement.service.UserAccountRepository;
import com.projectmanagement.service.DepartmentRepository;
import com.projectmanagement.service.ProjectRepository;
import com.projectmanagement.service.ProjectStatusLogRepository;
import com.projectmanagement.service.ProjectMemberRepository;
import com.projectmanagement.service.ProjectTaskService;
import com.projectmanagement.service.ProjectTaskRepository;
import com.projectmanagement.service.StatisticsService;
import com.projectmanagement.service.UserAdministrationRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ApplicationBeans {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationService authenticationService(
            UserAccountRepository accounts,
            PasswordEncoder passwordEncoder
    ) {
        return new AuthenticationService(accounts, passwordEncoder);
    }

    @Bean
    public DepartmentService departmentService(DepartmentRepository departments) {
        return new DepartmentService(departments);
    }

    @Bean
    public UserAdministrationService userAdministrationService(
            UserAdministrationRepository users,
            DepartmentRepository departments,
            PasswordEncoder passwordEncoder
    ) {
        return new UserAdministrationService(users, departments, passwordEncoder);
    }

    @Bean
    public ProjectService projectService(
            ProjectRepository projects,
            ProjectStatusLogRepository statusLogs,
            DepartmentRepository departments,
            UserAdministrationRepository users,
            ProjectMemberRepository members
    ) {
        return new ProjectService(projects, statusLogs, departments, users, members);
    }

    @Bean
    public ProjectMemberService projectMemberService(
            ProjectRepository projects,
            ProjectMemberRepository members,
            UserAdministrationRepository users
    ) {
        return new ProjectMemberService(projects, members, users);
    }

    @Bean
    public ProjectTaskService projectTaskService(
            ProjectRepository projects,
            ProjectTaskRepository tasks,
            ProjectMemberRepository members,
            UserAdministrationRepository users
    ) {
        return new ProjectTaskService(projects, tasks, members, users);
    }

    @Bean
    public StatisticsService statisticsService(
            ProjectRepository projects,
            ProjectTaskRepository tasks,
            ProjectMemberRepository members
    ) {
        return new StatisticsService(projects, tasks, members);
    }
}
