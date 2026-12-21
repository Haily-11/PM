package com.projectmanagement.module.member.vo;

import com.projectmanagement.module.project.entity.ProjectStatus;
import com.projectmanagement.module.project.entity.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** 项目成员个人工作台响应。 */
public record MemberWorkbenchVO(
        int projectCount,
        int taskCount,
        int completedTaskCount,
        int overdueTaskCount,
        int completionRate,
        List<ProjectSummary> projects,
        List<TaskSummary> tasks
) {

    public record ProjectSummary(
            String projectId,
            String projectCode,
            String projectName,
            String ownerName,
            ProjectStatus projectStatus,
            int overallProgress,
            int myTaskCount,
            int completedTaskCount
    ) {
    }

    public record TaskSummary(
            String taskId,
            String projectId,
            String projectName,
            String stageId,
            String stageName,
            String title,
            TaskStatus status,
            int progress,
            LocalDate plannedEndDate,
            boolean overdue,
            String latestProgressDescription,
            LocalDateTime latestProgressAt
    ) {
    }
}
