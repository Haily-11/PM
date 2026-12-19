package com.projectmanagement.module.project.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record Project(
        Long id,
        String projectCode,
        String name,
        String summary,
        Long departmentId,
        Long ownerId,
        ProjectPriority priority,
        LocalDate plannedStartDate,
        LocalDate plannedEndDate,
        LocalDate actualStartDate,
        LocalDate actualEndDate,
        BigDecimal budget,
        ProjectStatus status,
        int overallProgress,
        LocalDateTime createdAt
) {
    public Project withDetails(
            String newProjectCode,
            String newName,
            String newSummary,
            Long newDepartmentId,
            ProjectPriority newPriority,
            LocalDate newPlannedStartDate,
            LocalDate newPlannedEndDate,
            LocalDate newActualStartDate,
            LocalDate newActualEndDate,
            BigDecimal newBudget,
            ProjectStatus newStatus
    ) {
        return new Project(
                id,
                newProjectCode,
                newName,
                newSummary,
                newDepartmentId,
                ownerId,
                newPriority,
                newPlannedStartDate,
                newPlannedEndDate,
                newActualStartDate,
                newActualEndDate,
                newBudget,
                newStatus,
                overallProgress,
                createdAt
        );
    }

    public Project withOverallProgress(int newOverallProgress) {
        return new Project(
                id,
                projectCode,
                name,
                summary,
                departmentId,
                ownerId,
                priority,
                plannedStartDate,
                plannedEndDate,
                actualStartDate,
                actualEndDate,
                budget,
                status,
                newOverallProgress,
                createdAt
        );
    }

    public boolean isOverdue(LocalDate currentDate) {
        return plannedEndDate.isBefore(currentDate)
                && status != ProjectStatus.COMPLETED
                && status != ProjectStatus.CANCELLED;
    }
}
