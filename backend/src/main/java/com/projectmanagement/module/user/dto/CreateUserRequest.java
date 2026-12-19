package com.projectmanagement.module.user.dto;

import com.projectmanagement.module.auth.entity.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 管理员创建用户请求 DTO。 */
public record CreateUserRequest(
        @NotBlank(message = "账号不能为空")
        @Size(max = 50, message = "账号不能超过50个字符")
        String account,
        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 20, message = "密码长度必须在6到20个字符之间")
        String password,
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
