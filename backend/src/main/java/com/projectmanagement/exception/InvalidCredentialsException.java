package com.projectmanagement.exception;

public final class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("账号或密码错误");
    }
}
