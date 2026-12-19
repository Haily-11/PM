package com.projectmanagement.module.user.dto;

import com.projectmanagement.module.auth.entity.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 管理员修改用户资料请求 DTO，不包含账号和密码。 */
public record UpdateUserRequest(
        @NotBlank(message = "显示名不能为空")
        @Size(max = 100, message = "显示名不能超过100个字符")
        String displayName,
        @NotNull(message = "角色不能为空")
        UserRole role,
        @NotBlank(message = "所属部门不能为空")
        String departmentId,
        @Size(max = 200, message = "联系方式不能超过200个字符")
        String contact
) {
}
