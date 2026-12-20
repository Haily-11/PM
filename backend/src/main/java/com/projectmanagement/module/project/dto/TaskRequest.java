package com.projectmanagement.module.project.dto;

import com.projectmanagement.module.project.entity.TaskPriority;
import com.projectmanagement.module.project.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 新增或修改任务请求。 */
public record TaskRequest(
        @NotBlank(message = "任务标题不能为空") String title,
        String description,
        String stageId,
        String assigneeId,
        TaskPriority priority,
        TaskStatus status,
        Integer progress,
        LocalDate plannedStartDate,
        LocalDate plannedEndDate,
        LocalDate actualStartDate,
        LocalDate actualEndDate,
        BigDecimal weight
) {
}
