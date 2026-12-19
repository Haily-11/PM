package com.projectmanagement.controller;

import com.projectmanagement.common.ApiResponse;
import com.projectmanagement.service.AuthenticationService;
import com.projectmanagement.exception.DisabledAccountException;
import com.projectmanagement.exception.InvalidCredentialsException;
import com.projectmanagement.module.auth.vo.LoginResult;
import com.projectmanagement.exception.UnauthorizedException;
import com.projectmanagement.module.auth.entity.UserRole;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public final class AuthController {

    public static final String SESSION_USER = "CURRENT_USER";

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginData> login(@RequestBody LoginRequest request, HttpSession session) {
        LoginResult result = authenticationService.login(
                request.account(),
                request.password()
        );

        LoginData loginData = new LoginData(
                result.userId(),
                result.displayName(),
                result.role()
        );
        session.setAttribute(SESSION_USER, loginData);

        return ApiResponse.success("登录成功", loginData);
    }

    @GetMapping("/me")
    public ApiResponse<LoginData> currentUser(HttpSession session) {
        LoginData currentUser = (LoginData) session.getAttribute(SESSION_USER);
        if (currentUser == null) {
            throw new UnauthorizedException();
        }
        return ApiResponse.success("查询成功", currentUser);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpSession session) {
        session.invalidate();
        return ApiResponse.success("退出成功", null);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiResponse<Void> handleInvalidCredentials(InvalidCredentialsException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

    @ExceptionHandler(DisabledAccountException.class)
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiResponse<Void> handleDisabledAccount(DisabledAccountException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiResponse<Void> handleUnauthorized(UnauthorizedException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

    public record LoginRequest(String account, String password) {
    }

    public record LoginData(
            String userId,
            String displayName,
            UserRole role
    ) {
    }

}
