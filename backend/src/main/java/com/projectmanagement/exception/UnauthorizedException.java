package com.projectmanagement.exception;

public final class UnauthorizedException extends RuntimeException {

    public UnauthorizedException() {
        super("请先登录");
    }
}
