package com.projectmanagement.controller;

import com.projectmanagement.common.ApiResponse;
import com.projectmanagement.exception.ForbiddenProjectOperationException;
import com.projectmanagement.exception.InvalidProjectDataException;
import com.projectmanagement.exception.ProjectNotFoundException;
import com.projectmanagement.module.project.dto.ProjectStageRequest;
import com.projectmanagement.module.project.dto.ChangeProjectStageStatusRequest;
import com.projectmanagement.module.project.vo.ProjectStageVO;
import com.projectmanagement.service.ProjectStageService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/stages")
public final class ProjectStageController {

    private final ProjectStageService stageService;

    public ProjectStageController(ProjectStageService stageService) {
        this.stageService = stageService;
    }

    @GetMapping
    public ApiResponse<List<ProjectStageVO>> findAll(
            @PathVariable Long projectId, HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success("查询成功", stageService.findAll(
                        projectId, userId(currentUser), currentUser.role()).stream()
                .map(ProjectStageVO::from).toList());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProjectStageVO> create(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectStageRequest request,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success("阶段创建成功", ProjectStageVO.from(stageService.create(
                projectId, userId(currentUser), currentUser.role(), request.stageName(),
                request.stageOrder(), request.description(), request.plannedStartDate(),
                request.plannedEndDate(), request.actualStartDate(), request.actualEndDate(),
                request.weight(), request.progress(), request.status()
        )));
    }

    @PutMapping("/{stageId}")
    public ApiResponse<ProjectStageVO> update(
            @PathVariable Long stageId,
            @Valid @RequestBody ProjectStageRequest request,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success("阶段修改成功", ProjectStageVO.from(stageService.update(
                stageId, userId(currentUser), currentUser.role(), request.stageName(),
                request.stageOrder(), request.description(), request.plannedStartDate(),
                request.plannedEndDate(), request.actualStartDate(), request.actualEndDate(),
                request.weight(), request.progress(), request.status()
        )));
    }

    @PatchMapping("/{stageId}/status")
    public ApiResponse<ProjectStageVO> changeStatus(
            @PathVariable Long stageId,
            @Valid @RequestBody ChangeProjectStageStatusRequest request,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success("阶段状态更新成功", ProjectStageVO.from(stageService.changeStatus(
                stageId, userId(currentUser), currentUser.role(), request.status()
        )));
    }

    private AuthController.LoginData currentUser(HttpSession session) {
        return (AuthController.LoginData) session.getAttribute(AuthController.SESSION_USER);
    }

    private Long userId(AuthController.LoginData currentUser) {
        try {
            return Long.valueOf(currentUser.userId());
        } catch (NumberFormatException exception) {
            throw new InvalidProjectDataException("用户编号格式不正确");
        }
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
}
