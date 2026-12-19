package com.projectmanagement.controller;

import com.projectmanagement.exception.DepartmentNotFoundException;
import com.projectmanagement.service.DepartmentService;
import com.projectmanagement.exception.DuplicateDepartmentCodeException;
import com.projectmanagement.common.ApiResponse;
import com.projectmanagement.module.common.dto.ChangeStatusRequest;
import com.projectmanagement.module.department.dto.DepartmentRequest;
import com.projectmanagement.module.department.vo.DepartmentVO;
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
@RequestMapping("/api/admin/departments")
public final class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<DepartmentVO> create(@Valid @RequestBody DepartmentRequest request) {
        return ApiResponse.success(
                "部门创建成功",
                DepartmentVO.from(departmentService.create(
                        request.code(),
                        request.name(),
                        request.description()
                ))
        );
    }

    @GetMapping
    public ApiResponse<List<DepartmentVO>> findAll(
            @RequestParam(defaultValue = "") String keyword
    ) {
        return ApiResponse.success(
                "查询成功",
                departmentService.findAll(keyword).stream()
                        .map(DepartmentVO::from)
                        .toList()
        );
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<DepartmentVO> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeStatusRequest request
    ) {
        return ApiResponse.success(
                "部门状态更新成功",
                DepartmentVO.from(departmentService.changeStatus(id, request.enabled()))
        );
    }

    @PutMapping("/{id}")
    public ApiResponse<DepartmentVO> update(
            @PathVariable Long id,
            @Valid @RequestBody DepartmentRequest request
    ) {
        return ApiResponse.success(
                "部门修改成功",
                DepartmentVO.from(departmentService.update(
                        id,
                        request.code(),
                        request.name(),
                        request.description()
                ))
        );
    }

    @ExceptionHandler(DuplicateDepartmentCodeException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<Void> handleDuplicate(DuplicateDepartmentCodeException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

    @ExceptionHandler(DepartmentNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleNotFound(DepartmentNotFoundException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

}
