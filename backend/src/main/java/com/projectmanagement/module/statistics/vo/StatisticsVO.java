package com.projectmanagement.module.statistics.vo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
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
        Map<String, MemberTaskStatistics> memberTaskStatistics,
        Map<String, Integer> departmentProjectCounts,
        Map<String, Integer> monthlyProjectCounts,
        List<OverdueTaskDetails> overdueTasks
) {

    public record MemberTaskStatistics(int total, int completed, int completionRate) {
    }

    public record OverdueTaskDetails(
            String taskId,
            String taskTitle,
            String projectId,
            String projectName,
            String assigneeName,
            LocalDate plannedEndDate
    ) {
    }
}
