package com.projectmanagement.module.project.entity;

import java.time.LocalDateTime;

public record ProjectStatusLog(
        Long id,
        Long projectId,
        ProjectStatus oldStatus,
        ProjectStatus newStatus,
        Long operatorId,
        LocalDateTime changedAt,
        String note
) {
}
