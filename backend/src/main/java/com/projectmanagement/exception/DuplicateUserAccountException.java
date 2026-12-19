package com.projectmanagement.exception;

public final class DuplicateUserAccountException extends RuntimeException {

    public DuplicateUserAccountException() {
        super("登录账号已存在");
    }
}
