package com.projectmanagement.exception;

public final class DuplicateProjectMemberException extends RuntimeException {

    public DuplicateProjectMemberException() {
        super("该用户已经是项目成员");
    }
}
