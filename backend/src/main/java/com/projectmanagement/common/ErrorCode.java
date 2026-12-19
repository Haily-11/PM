package com.projectmanagement.common;

public enum ErrorCode {
    PARAMS_ERROR(40000, "请求参数错误"),
    NOT_LOGIN_ERROR(40100, "请先登录"),
    NO_AUTH_ERROR(40300, "无权访问该功能"),
    NOT_FOUND_ERROR(40400, "数据不存在"),
    CONFLICT_ERROR(40900, "数据已存在"),
    SYSTEM_ERROR(50000, "系统内部异常");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int code() {
        return code;
    }

    public String message() {
        return message;
    }
}
