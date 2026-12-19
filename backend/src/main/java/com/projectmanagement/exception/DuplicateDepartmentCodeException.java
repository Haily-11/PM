package com.projectmanagement.exception;

public final class DuplicateDepartmentCodeException extends RuntimeException {

    public DuplicateDepartmentCodeException() {
        super("部门编码已存在");
    }
}
