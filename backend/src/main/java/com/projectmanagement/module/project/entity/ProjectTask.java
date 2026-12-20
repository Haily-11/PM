package com.projectmanagement.module.project.entity;

import java.math.BigDecimal;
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
        LocalDateTime updatedAt,
        Long stageId,
        String stageName,
        BigDecimal weight
) {

    /** 兼容未关联阶段的既有任务构造方式。 */
    public ProjectTask(
            Long id, Long projectId, Long assigneeId, String title, String description,
            TaskPriority priority, TaskStatus status, int progress,
            LocalDate plannedStartDate, LocalDate plannedEndDate,
            LocalDate actualStartDate, LocalDate actualEndDate,
            Long createdBy, LocalDateTime createdAt, LocalDateTime updatedAt
    ) {
        this(id, projectId, assigneeId, title, description, priority, status, progress,
                plannedStartDate, plannedEndDate, actualStartDate, actualEndDate,
                createdBy, createdAt, updatedAt, null, null, BigDecimal.ONE);
    }

    public ProjectTask withStageName(String newStageName) {
        return new ProjectTask(
                id, projectId, assigneeId, title, description, priority, status, progress,
                plannedStartDate, plannedEndDate, actualStartDate, actualEndDate,
                createdBy, createdAt, updatedAt, stageId, newStageName, weight
        );
    }
}
