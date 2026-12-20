package com.projectmanagement.module.project.dto;

import com.projectmanagement.module.project.entity.ProjectStageStatus;
import jakarta.validation.constraints.NotNull;

/** 项目阶段状态修改请求。 */
public record ChangeProjectStageStatusRequest(
        @NotNull(message = "阶段状态不能为空") ProjectStageStatus status
) {
}
