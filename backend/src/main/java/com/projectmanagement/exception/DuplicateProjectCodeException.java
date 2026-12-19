package com.projectmanagement.exception;

public final class DuplicateProjectCodeException extends RuntimeException {

    public DuplicateProjectCodeException() {
        super("项目编号已存在");
    }
}
