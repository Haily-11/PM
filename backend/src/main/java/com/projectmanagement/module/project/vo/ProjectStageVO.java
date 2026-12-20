package com.projectmanagement.module.project.vo;

import com.projectmanagement.module.project.entity.ProjectStage;
import com.projectmanagement.module.project.entity.ProjectStageStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 项目阶段接口响应。 */
public record ProjectStageVO(
        String id,
        String projectId,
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

    public static ProjectStageVO from(ProjectStage stage) {
        return new ProjectStageVO(
                stage.id().toString(), stage.projectId().toString(), stage.stageName(),
                stage.stageOrder(), stage.description(), stage.plannedStartDate(),
                stage.plannedEndDate(), stage.actualStartDate(), stage.actualEndDate(),
                stage.weight(), stage.progress(), stage.status(), stage.createdAt(), stage.updatedAt()
        );
    }
}
