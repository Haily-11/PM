package com.projectmanagement.module.project.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 项目任务领域对象。 */
public record ProjectTask(
        Long id,
        Long projectId,
        Long assigneeId,
        String title,
        String description,
        TaskPriority priority,
        TaskStatus status,
        int progress,
        LocalDate plannedStartDate,
        LocalDate plannedEndDate,
        LocalDate actualStartDate,
        LocalDate actualEndDate,
        Long createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
