package com.projectmanagement.exception;

public final class DisabledAccountException extends RuntimeException {

    public DisabledAccountException() {
        super("账号已停用");
    }
}
