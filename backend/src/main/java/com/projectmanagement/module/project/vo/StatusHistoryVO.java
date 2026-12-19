package com.projectmanagement.module.project.vo;

import com.projectmanagement.service.ProjectService;
import com.projectmanagement.module.project.entity.ProjectStatus;

import java.time.LocalDateTime;

/** 项目状态变更历史响应 VO。 */
public record StatusHistoryVO(
        String id,
        String projectId,
        ProjectStatus oldStatus,
        ProjectStatus newStatus,
        String operatorId,
        String operatorName,
        LocalDateTime changedAt,
        String note
) {

    public static StatusHistoryVO from(ProjectService.ProjectStatusHistory history) {
        var statusLog = history.statusLog();
        return new StatusHistoryVO(
                statusLog.id().toString(),
                statusLog.projectId().toString(),
                statusLog.oldStatus(),
                statusLog.newStatus(),
                statusLog.operatorId().toString(),
                history.operatorName(),
                statusLog.changedAt(),
                statusLog.note()
        );
    }
}
