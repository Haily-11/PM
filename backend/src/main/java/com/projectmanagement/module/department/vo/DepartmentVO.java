package com.projectmanagement.module.department.vo;

import com.projectmanagement.module.department.entity.Department;

/** 部门统一响应 VO，引用接口也复用该对象。 */
public record DepartmentVO(
        String id,
        String code,
        String name,
        String description,
        boolean enabled
) {
    public static DepartmentVO from(Department department) {
        return new DepartmentVO(
                department.id().toString(),
                department.code(),
                department.name(),
                department.description(),
                department.enabled()
        );
    }
}
