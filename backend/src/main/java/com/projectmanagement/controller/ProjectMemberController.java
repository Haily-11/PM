package com.projectmanagement.controller;

import com.projectmanagement.common.ApiResponse;
import com.projectmanagement.exception.DuplicateProjectMemberException;
import com.projectmanagement.exception.ForbiddenProjectOperationException;
import com.projectmanagement.exception.InvalidProjectDataException;
import com.projectmanagement.exception.ProjectNotFoundException;
import com.projectmanagement.module.project.dto.AddProjectMemberRequest;
import com.projectmanagement.module.project.vo.ProjectMemberVO;
import com.projectmanagement.module.user.vo.UserVO;
import com.projectmanagement.service.ProjectMemberService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/members")
public final class ProjectMemberController {

    private final ProjectMemberService memberService;

    public ProjectMemberController(ProjectMemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public ApiResponse<List<ProjectMemberVO>> findAll(
            @PathVariable Long projectId,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success(
                "查询成功",
                memberService.findAll(projectId, userId(currentUser), currentUser.role()).stream()
                        .map(details -> ProjectMemberVO.from(details.member(), details.user()))
                        .toList()
        );
    }

    @GetMapping("/candidates")
    public ApiResponse<List<UserVO>> findCandidates(
            @PathVariable Long projectId,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        return ApiResponse.success(
                "查询成功",
                memberService.findCandidates(projectId, userId(currentUser), currentUser.role())
                        .stream()
                        .map(UserVO::from)
                        .toList()
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProjectMemberVO> add(
            @PathVariable Long projectId,
            @Valid @RequestBody AddProjectMemberRequest request,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        ProjectMemberService.MemberDetails details = memberService.add(
                projectId,
                parseId(request.userId()),
                userId(currentUser),
                currentUser.role(),
                request.memberRole(),
                request.plannedAllocation(),
                request.remark()
        );
        return ApiResponse.success(
                "项目成员添加成功",
                ProjectMemberVO.from(details.member(), details.user())
        );
    }

    @DeleteMapping("/{userId}")
    public ApiResponse<Void> remove(
            @PathVariable Long projectId,
            @PathVariable Long userId,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = currentUser(session);
        memberService.remove(projectId, userId, userId(currentUser), currentUser.role());
        return ApiResponse.success("项目成员移除成功", null);
    }

    private AuthController.LoginData currentUser(HttpSession session) {
        return (AuthController.LoginData) session.getAttribute(AuthController.SESSION_USER);
    }

    private Long userId(AuthController.LoginData currentUser) {
        return parseId(currentUser.userId());
    }

    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException exception) {
            throw new InvalidProjectDataException("编号格式不正确");
        }
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(DuplicateProjectMemberException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<Void> handleDuplicate(DuplicateProjectMemberException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(ProjectNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleNotFound(ProjectNotFoundException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(InvalidProjectDataException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleInvalid(InvalidProjectDataException exception) {
        return ApiResponse.failure(exception.getMessage());
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(ForbiddenProjectOperationException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiResponse<Void> handleForbidden(ForbiddenProjectOperationException exception) {
        return ApiResponse.failure(exception.getMessage());
    }
}
