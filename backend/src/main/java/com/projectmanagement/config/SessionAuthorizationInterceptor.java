package com.projectmanagement.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projectmanagement.controller.AuthController;
import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.common.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class SessionAuthorizationInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper;

    public SessionAuthorizationInterceptor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        AuthController.LoginData currentUser = request.getSession(false) == null
                ? null
                : (AuthController.LoginData) request.getSession(false)
                        .getAttribute(AuthController.SESSION_USER);
        if (currentUser == null) {
            writeFailure(response, HttpServletResponse.SC_UNAUTHORIZED, "请先登录");
            return false;
        }

        if (request.getRequestURI().startsWith("/api/admin/")
                && currentUser.role() != UserRole.ADMIN) {
            writeFailure(response, HttpServletResponse.SC_FORBIDDEN, "无权访问该功能");
            return false;
        }
        return true;
    }

    private void writeFailure(HttpServletResponse response, int status, String message)
            throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(
                response.getWriter(),
                ApiResponse.failure(message)
        );
    }
}
