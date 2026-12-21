package com.projectmanagement.controller;

import com.projectmanagement.common.ApiResponse;
import com.projectmanagement.exception.ForbiddenProjectOperationException;
import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.member.vo.MemberWorkbenchVO;
import com.projectmanagement.module.project.entity.TaskStatus;
import com.projectmanagement.service.MemberWorkbenchService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/member/workbench")
public final class MemberWorkbenchController {

    private final MemberWorkbenchService workbenchService;

    public MemberWorkbenchController(MemberWorkbenchService workbenchService) {
        this.workbenchService = workbenchService;
    }

    @GetMapping("/overview")
    public ApiResponse<MemberWorkbenchVO> overview(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Boolean overdue,
            @RequestParam(required = false) String keyword,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = (AuthController.LoginData) session
                .getAttribute(AuthController.SESSION_USER);
        return ApiResponse.success("查询成功", workbenchService.overview(
                Long.valueOf(currentUser.userId()), currentUser.role(), status, overdue, keyword
        ));
    }

    @ExceptionHandler(ForbiddenProjectOperationException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiResponse<Void> handleForbidden(ForbiddenProjectOperationException exception) {
        return ApiResponse.failure(exception.getMessage());
    }
}
