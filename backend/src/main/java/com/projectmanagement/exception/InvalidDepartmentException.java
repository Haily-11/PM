package com.projectmanagement.exception;

public final class InvalidDepartmentException extends RuntimeException {

    public InvalidDepartmentException() {
        super("所属部门不存在或已停用");
    }
}
