package com.projectmanagement.module.project.entity;

import java.time.LocalDateTime;

/** 任务进度历史领域对象。 */
public record TaskProgress(
        Long id,
        Long taskId,
        Integer progress,
        String description,
        Long recordedBy,
        LocalDateTime recordedAt
) {
}
