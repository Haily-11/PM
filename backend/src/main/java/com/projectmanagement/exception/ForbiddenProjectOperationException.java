package com.projectmanagement.exception;

public final class ForbiddenProjectOperationException extends RuntimeException {

    public ForbiddenProjectOperationException() {
        super("无权操作该项目");
    }
}
