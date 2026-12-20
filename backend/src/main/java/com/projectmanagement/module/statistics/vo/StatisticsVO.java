package com.projectmanagement.module.statistics.vo;

import java.math.BigDecimal;
import java.util.Map;

/** 项目和任务统计响应。 */
public record StatisticsVO(
        int projectCount,
        Map<String, Integer> projectStatusCounts,
        BigDecimal totalBudget,
        int averageProjectProgress,
        int overdueProjectCount,
        int taskCount,
        Map<String, Integer> taskStatusCounts,
        int averageTaskProgress,
        int completedTaskCount,
        int overdueTaskCount,
        Map<String, Integer> projectOwnerCounts,
        Map<String, Integer> stageProgress,
        Map<String, MemberTaskStatistics> memberTaskStatistics
) {

    public record MemberTaskStatistics(int total, int completed, int completionRate) {
    }
}
