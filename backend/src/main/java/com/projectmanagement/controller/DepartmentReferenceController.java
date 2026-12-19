package com.projectmanagement.controller;

import com.projectmanagement.common.ApiResponse;
import com.projectmanagement.service.DepartmentService;
import com.projectmanagement.module.department.vo.DepartmentVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reference/departments")
public final class DepartmentReferenceController {

    private final DepartmentService departmentService;

    public DepartmentReferenceController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public ApiResponse<List<DepartmentVO>> findEnabled() {
        return ApiResponse.success(
                "查询成功",
                departmentService.findAll("").stream()
                        .filter(department -> department.enabled())
                        .map(DepartmentVO::from)
                        .toList()
        );
    }

}
