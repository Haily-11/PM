package com.projectmanagement.module.department.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 部门新增和修改请求 DTO。 */
public record DepartmentRequest(
        @NotBlank(message = "部门编码不能为空")
        @Size(max = 50, message = "部门编码不能超过50个字符")
        String code,
        @NotBlank(message = "部门名称不能为空")
        @Size(max = 100, message = "部门名称不能超过100个字符")
        String name,
        @Size(max = 500, message = "部门描述不能超过500个字符")
        String description
) {
}
