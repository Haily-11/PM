package com.projectmanagement.module.project.vo;

import com.projectmanagement.service.ProjectService;
import com.projectmanagement.module.project.entity.Project;
import com.projectmanagement.module.project.entity.ProjectPriority;
import com.projectmanagement.module.project.entity.ProjectStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 项目接口响应 VO，不暴露领域对象本身。 */
public record ProjectVO(
        String id,
        String projectCode,
        String name,
        String summary,
        String departmentId,
        String departmentName,
        String ownerId,
        String ownerName,
        ProjectPriority priority,
        LocalDate plannedStartDate,
        LocalDate plannedEndDate,
        LocalDate actualStartDate,
        LocalDate actualEndDate,
        BigDecimal budget,
        ProjectStatus status,
        int overallProgress,
        boolean overdue,
        LocalDateTime createdAt
) {

    public static ProjectVO from(ProjectService.ProjectDetails details) {
        Project project = details.project();
        return new ProjectVO(
                project.id().toString(),
                project.projectCode(),
                project.name(),
                project.summary(),
                project.departmentId().toString(),
                details.departmentName(),
                project.ownerId().toString(),
                details.ownerName(),
                project.priority(),
                project.plannedStartDate(),
                project.plannedEndDate(),
                project.actualStartDate(),
                project.actualEndDate(),
                project.budget(),
                project.status(),
                project.overallProgress(),
                project.isOverdue(LocalDate.now()),
                project.createdAt()
        );
    }
}
