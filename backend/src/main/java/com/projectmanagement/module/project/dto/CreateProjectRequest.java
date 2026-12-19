package com.projectmanagement.module.project.dto;

import com.projectmanagement.module.project.entity.ProjectPriority;
import com.projectmanagement.module.project.entity.ProjectStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 项目新增请求 DTO。 */
public record CreateProjectRequest(
        @NotBlank(message = "项目编号不能为空")
        @Size(max = 50, message = "项目编号不能超过50个字符")
        String projectCode,
        @NotBlank(message = "项目名称不能为空")
        @Size(max = 200, message = "项目名称不能超过200个字符")
        String name,
        @Size(max = 5000, message = "项目简介不能超过5000个字符")
        String summary,
        @NotBlank(message = "所属部门不能为空")
        String departmentId,
        ProjectPriority priority,
        @NotNull(message = "计划开始时间不能为空")
        LocalDate plannedStartDate,
        @NotNull(message = "计划结束时间不能为空")
        LocalDate plannedEndDate,
        @DecimalMin(value = "0.0", message = "项目预算不能小于0")
        BigDecimal budget,
        ProjectStatus status
) {
}
