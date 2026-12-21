package com.projectmanagement.controller;

import com.projectmanagement.common.ApiResponse;
import com.projectmanagement.module.statistics.vo.StatisticsVO;
import com.projectmanagement.service.StatisticsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/statistics")
public final class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/overview")
    public ApiResponse<StatisticsVO> overview(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long projectId,
            HttpSession session
    ) {
        AuthController.LoginData currentUser = (AuthController.LoginData) session
                .getAttribute(AuthController.SESSION_USER);
        return ApiResponse.success(
                "查询成功",
                statisticsService.overview(
                        Long.valueOf(currentUser.userId()),
                        currentUser.role(), startDate, endDate, ownerId, departmentId, projectId
                )
        );
    }
}
