package com.projectmanagement.module.project.vo;

import com.projectmanagement.module.project.entity.TaskProgress;

import java.time.LocalDateTime;

/** 任务进度历史接口响应。 */
public record TaskProgressVO(
        String id,
        String taskId,
        Integer progress,
        String description,
        String recordedBy,
        String recordedByName,
        LocalDateTime recordedAt
) {

    public static TaskProgressVO from(TaskProgress progress, String recorderName) {
        return new TaskProgressVO(
                progress.id().toString(),
                progress.taskId().toString(),
                progress.progress(),
                progress.description(),
                progress.recordedBy().toString(),
                recorderName,
                progress.recordedAt()
        );
    }
}
