package com.projectmanagement.controller;

import com.projectmanagement.controller.AuthController;
import com.projectmanagement.common.ApiResponse;
import com.projectmanagement.exception.DuplicateProjectCodeException;
import com.projectmanagement.exception.ForbiddenProjectOperationException;
import com.projectmanagement.exception.InvalidProjectDataException;
import com.projectmanagement.exception.ProjectNotFoundException;
import com.projectmanagement.service.ProjectService;
import com.projectmanagement.module.project.entity.ProjectStatus;
import com.projectmanagement.module.project.dto.CreateProjectRequest;
import com.projectmanagement.module.project.dto.UpdateProjectRequest;
import com.projectmanagement.module.project.vo.ProjectVO;
import com.projectmanagement.module.project.vo.StatusHistoryVO;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
public final class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProjectVO> create(
            @Valid @RequestBody CreateProjectRequest request,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success(
                "项目创建成功",
                ProjectVO.from(projectService.create(
                        Long.valueOf(currentUser.userId()),
                        currentUser.role(),
                        request.projectCode(),
                        request.name(),
                        request.summary(),
                        parseRequiredId(request.departmentId(), "所属部门不能为空"),
                        request.priority(),
                        request.plannedStartDate(),
                        request.plannedEndDate(),
                        request.budget(),
                        request.status()
                ))
        );
    }

    @GetMapping
    public ApiResponse<List<ProjectVO>> findAll(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) ProjectStatus status,
            @RequestParam(required = false) String departmentId,
            @RequestParam(required = false) String ownerId,
            @RequestParam(required = false) LocalDate plannedStartFrom,
            @RequestParam(required = false) LocalDate plannedEndTo,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success(
                "查询成功",
                projectService.findAll(
                                Long.valueOf(currentUser.userId()),
                                currentUser.role(),
                                keyword,
                                status,
                                parseOptionalId(departmentId),
                                parseOptionalId(ownerId),
                                plannedStartFrom,
                                plannedEndTo
                        ).stream()
                        .map(ProjectVO::from)
                        .toList()
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<ProjectVO> findById(@PathVariable Long id, HttpSession session) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success(
                "查询成功",
                ProjectVO.from(projectService.findById(
                        id,
                        Long.valueOf(currentUser.userId()),
                        currentUser.role()
                ))
        );
    }

    @GetMapping("/{id}/status-history")
    public ApiResponse<List<StatusHistoryVO>> findStatusHistory(
            @PathVariable Long id,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success(
                "查询成功",
                projectService.findStatusHistory(
                                id,
                                Long.valueOf(currentUser.userId()),
                                currentUser.role()
                        ).stream()
                        .map(StatusHistoryVO::from)
                        .toList()
        );
    }

    @PutMapping("/{id}")
    public ApiResponse<ProjectVO> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProjectRequest request,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success(
                "项目修改成功",
                ProjectVO.from(projectService.update(
                        id,
                        Long.valueOf(currentUser.userId()),
                        currentUser.role(),
                        request.projectCode(),
                        request.name(),
                        request.summary(),
                        parseRequiredId(request.departmentId(), "所属部门不能为空"),
                        request.priority(),
                        request.plannedStartDate(),
                        request.plannedEndDate(),
                        request.actualStartDate(),
                        request.actualEndDate(),
                        request.budget(),
                        request.status(),
                        request.statusChangeNote()
                ))
        );
    }

    @ExceptionHandler(DuplicateProjectCodeException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<Void> handleDuplicate(DuplicateProjectCodeException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

    @ExceptionHandler(ProjectNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleNotFound(ProjectNotFoundException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

    @ExceptionHandler(InvalidProjectDataException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleInvalid(InvalidProjectDataException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

    @ExceptionHandler(ForbiddenProjectOperationException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiResponse<Void> handleForbidden(ForbiddenProjectOperationException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

    private AuthController.LoginData currentUser(HttpSession session) {
        return (AuthController.LoginData) session.getAttribute(AuthController.SESSION_USER);
    }

    private Long parseRequiredId(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new InvalidProjectDataException(message);
        }
        return parseId(value);
    }

    private Long parseOptionalId(String value) {
        return value == null || value.isBlank() ? null : parseId(value);
    }

    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException exception) {
            throw new InvalidProjectDataException("编号格式不正确");
        }
    }

}
