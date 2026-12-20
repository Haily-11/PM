package com.projectmanagement.controller;

import com.projectmanagement.common.ApiResponse;
import com.projectmanagement.exception.ForbiddenProjectOperationException;
import com.projectmanagement.exception.InvalidProjectDataException;
import com.projectmanagement.exception.ProjectNotFoundException;
import com.projectmanagement.module.project.vo.TaskProgressVO;
import com.projectmanagement.service.ProjectTaskService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/tasks/{taskId}/progress-history")
public final class TaskProgressController {

    private final ProjectTaskService taskService;

    public TaskProgressController(ProjectTaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ApiResponse<List<TaskProgressVO>> findAll(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success("查询成功", taskService.findProgressHistory(
                        projectId, taskId, Long.valueOf(currentUser.userId()), currentUser.role()).stream()
                .map(item -> TaskProgressVO.from(item.progress(), item.recorderName()))
                .toList());
    }

    private AuthController.LoginData currentUser(HttpSession session) {
        return (AuthController.LoginData) session.getAttribute(AuthController.SESSION_USER);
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
