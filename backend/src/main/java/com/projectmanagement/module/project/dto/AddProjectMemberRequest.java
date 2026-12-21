package com.projectmanagement.module.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

/** 添加项目成员请求。 */
public record AddProjectMemberRequest(
        @NotBlank(message = "成员编号不能为空") String userId,
        String memberRole,
        @DecimalMin(value = "0", message = "计划投入比例不能小于0")
        @DecimalMax(value = "100", message = "计划投入比例不能大于100")
        BigDecimal plannedAllocation,
        String remark
) {
}
