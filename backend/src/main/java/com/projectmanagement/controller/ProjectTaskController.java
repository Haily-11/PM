package com.projectmanagement.controller;

import com.projectmanagement.common.ApiResponse;
import com.projectmanagement.exception.ForbiddenProjectOperationException;
import com.projectmanagement.exception.InvalidProjectDataException;
import com.projectmanagement.exception.ProjectNotFoundException;
import com.projectmanagement.module.project.dto.ChangeTaskProgressRequest;
import com.projectmanagement.module.project.dto.ChangeTaskStatusRequest;
import com.projectmanagement.module.project.dto.TaskRequest;
import com.projectmanagement.module.project.vo.ProjectTaskVO;
import com.projectmanagement.service.ProjectTaskService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
public final class ProjectTaskController {

    private final ProjectTaskService taskService;

    public ProjectTaskController(ProjectTaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ApiResponse<List<ProjectTaskVO>> findAll(
            @PathVariable Long projectId,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success("查询成功", taskService.findAll(
                        projectId, userId(currentUser), currentUser.role()).stream()
                .map(ProjectTaskVO::from)
                .toList());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProjectTaskVO> create(
            @PathVariable Long projectId,
            @Valid @RequestBody TaskRequest request,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success("任务创建成功", ProjectTaskVO.from(taskService.create(
                projectId, userId(currentUser), currentUser.role(), request.title(), request.description(),
                parseOptionalId(request.stageId()), parseOptionalId(request.assigneeId()), request.priority(), request.status(), request.progress(),
                request.plannedStartDate(), request.plannedEndDate(), request.actualStartDate(), request.actualEndDate(), request.weight()
        )));
    }

    @PutMapping("/{taskId}")
    public ApiResponse<ProjectTaskVO> update(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskRequest request,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success("任务修改成功", ProjectTaskVO.from(taskService.update(
                taskId, userId(currentUser), currentUser.role(), request.title(), request.description(),
                parseOptionalId(request.stageId()), parseOptionalId(request.assigneeId()), request.priority(), request.status(), request.progress(),
                request.plannedStartDate(), request.plannedEndDate(), request.actualStartDate(), request.actualEndDate(), request.weight()
        )));
    }

    @DeleteMapping("/{taskId}")
    public ApiResponse<Void> delete(@PathVariable Long taskId, HttpSession session) {
        AuthController.LoginData currentUser = currentUser(session);
        taskService.delete(taskId, userId(currentUser), currentUser.role());
        return ApiResponse.success("任务已停用", null);
    }

    @PatchMapping("/{taskId}/status")
    public ApiResponse<ProjectTaskVO> changeStatus(
            @PathVariable Long taskId,
            @Valid @RequestBody ChangeTaskStatusRequest request,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success("任务状态更新成功", ProjectTaskVO.from(taskService.changeStatus(
                taskId, userId(currentUser), currentUser.role(), request.status()
        )));
    }

    @PatchMapping("/{taskId}/progress")
    public ApiResponse<ProjectTaskVO> changeProgress(
            @PathVariable Long taskId,
            @Valid @RequestBody ChangeTaskProgressRequest request,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success("任务进度更新成功", ProjectTaskVO.from(taskService.changeProgress(
                taskId, userId(currentUser), currentUser.role(), request.progress(), request.description()
        )));
    }

    private AuthController.LoginData currentUser(HttpSession session) {
        return (AuthController.LoginData) session.getAttribute(AuthController.SESSION_USER);
    }

    private Long userId(AuthController.LoginData currentUser) {
        return parseId(currentUser.userId());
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
