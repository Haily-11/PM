package com.projectmanagement.controller;

import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.common.ApiResponse;
import com.projectmanagement.module.common.dto.ChangeStatusRequest;
import com.projectmanagement.module.user.dto.CreateUserRequest;
import com.projectmanagement.module.user.dto.UpdateUserRequest;
import com.projectmanagement.module.user.vo.UserVO;
import com.projectmanagement.exception.DuplicateUserAccountException;
import com.projectmanagement.exception.InvalidDepartmentException;
import com.projectmanagement.service.UserAdministrationService;
import com.projectmanagement.exception.UserNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public final class UserAdministrationController {

    private final UserAdministrationService userService;

    public UserAdministrationController(UserAdministrationService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserVO> create(@Valid @RequestBody CreateUserRequest request) {
        return ApiResponse.success(
                "用户创建成功",
                UserVO.from(userService.create(
                        request.account(),
                        request.password(),
                        request.displayName(),
                        request.role(),
                        Long.valueOf(request.departmentId()),
                        request.contact()
                ))
        );
    }

    @GetMapping
    public ApiResponse<List<UserVO>> findAll(
            @RequestParam(defaultValue = "") String keyword
    ) {
        return ApiResponse.success(
                "查询成功",
                userService.findAll(keyword).stream().map(UserVO::from).toList()
        );
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<UserVO> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeStatusRequest request
    ) {
        return ApiResponse.success(
                "用户状态更新成功",
                UserVO.from(userService.changeStatus(id, request.enabled()))
        );
    }

    @PutMapping("/{id}")
    public ApiResponse<UserVO> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        return ApiResponse.success(
                "用户修改成功",
                UserVO.from(userService.update(
                        id,
                        request.displayName(),
                        request.role(),
                        Long.valueOf(request.departmentId()),
                        request.contact()
                ))
        );
    }

    @ExceptionHandler(DuplicateUserAccountException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<Void> handleDuplicate(DuplicateUserAccountException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

    @ExceptionHandler({UserNotFoundException.class, InvalidDepartmentException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleNotFound(RuntimeException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

}
