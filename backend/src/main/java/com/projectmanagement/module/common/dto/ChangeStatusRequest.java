package com.projectmanagement.module.common.dto;

import jakarta.validation.constraints.NotNull;

/** 启用状态修改请求，部门和用户模块共用。 */
public record ChangeStatusRequest(
        @NotNull(message = "启用状态不能为空")
        Boolean enabled
) {
}
