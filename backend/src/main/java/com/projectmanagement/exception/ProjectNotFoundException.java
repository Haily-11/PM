package com.projectmanagement.exception;

public final class ProjectNotFoundException extends RuntimeException {

    public ProjectNotFoundException() {
        super("项目不存在");
    }
}
