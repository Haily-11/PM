package com.projectmanagement.module.project.vo;

import com.projectmanagement.module.project.entity.ProjectTask;
import com.projectmanagement.module.project.entity.TaskPriority;
import com.projectmanagement.module.project.entity.TaskStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 项目任务接口响应。 */
public record ProjectTaskVO(
        String id,
        String projectId,
        String stageId,
        String stageName,
        String assigneeId,
        String title,
        String description,
        TaskPriority priority,
        TaskStatus status,
        int progress,
        LocalDate plannedStartDate,
        LocalDate plannedEndDate,
        LocalDate actualStartDate,
        LocalDate actualEndDate,
        String createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        BigDecimal weight
) {

    public static ProjectTaskVO from(ProjectTask task) {
        return new ProjectTaskVO(
                task.id().toString(),
                task.projectId().toString(),
                task.stageId() == null ? null : task.stageId().toString(),
                task.stageName(),
                task.assigneeId() == null ? null : task.assigneeId().toString(),
                task.title(),
                task.description(),
                task.priority(),
                task.status(),
                task.progress(),
                task.plannedStartDate(),
                task.plannedEndDate(),
                task.actualStartDate(),
                task.actualEndDate(),
                task.createdBy().toString(),
                task.createdAt(),
                task.updatedAt(),
                task.weight()
        );
    }
}
