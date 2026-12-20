package com.projectmanagement.module.project.dto;

import com.projectmanagement.module.project.entity.ProjectStageStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 新增或修改项目阶段请求。 */
public record ProjectStageRequest(
        @NotBlank(message = "阶段名称不能为空") String stageName,
        @NotNull(message = "阶段顺序不能为空") @Min(value = 1, message = "阶段顺序必须大于0") Integer stageOrder,
        String description,
        LocalDate plannedStartDate,
        LocalDate plannedEndDate,
        LocalDate actualStartDate,
        LocalDate actualEndDate,
        @NotNull(message = "阶段权重不能为空") @Min(value = 0, message = "阶段权重不能小于0") BigDecimal weight,
        @Min(value = 0, message = "阶段进度不能小于0") @Max(value = 100, message = "阶段进度不能大于100") Integer progress,
        ProjectStageStatus status
) {
}
