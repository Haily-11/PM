package com.projectmanagement.module.project.dto;

import jakarta.validation.constraints.NotBlank;

/** 添加项目成员请求。 */
public record AddProjectMemberRequest(
        @NotBlank(message = "成员编号不能为空") String userId
) {
}
