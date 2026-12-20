package com.projectmanagement.module.project.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 项目阶段领域对象。 */
public record ProjectStage(
        Long id,
        Long projectId,
        String stageName,
        Integer stageOrder,
        String description,
        LocalDate plannedStartDate,
        LocalDate plannedEndDate,
        LocalDate actualStartDate,
        LocalDate actualEndDate,
        BigDecimal weight,
        Integer progress,
        ProjectStageStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
