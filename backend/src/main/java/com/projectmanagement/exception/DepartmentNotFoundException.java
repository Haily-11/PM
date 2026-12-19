package com.projectmanagement.exception;

public final class DepartmentNotFoundException extends RuntimeException {

    public DepartmentNotFoundException() {
        super("部门不存在");
    }
}
