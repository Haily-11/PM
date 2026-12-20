package com.projectmanagement.module.project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/** 任务进度历史表映射实体。 */
@TableName("task_progress")
public class TaskProgressEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private Integer progress;
    private String description;
    private Long recordedBy;
    private LocalDateTime recordedAt;

    public TaskProgressEntity() {
    }

    public TaskProgressEntity(
            Long id, Long taskId, Integer progress, String description,
            Long recordedBy, LocalDateTime recordedAt
    ) {
        this.id = id;
        this.taskId = taskId;
        this.progress = progress;
        this.description = description;
        this.recordedBy = recordedBy;
        this.recordedAt = recordedAt;
    }

    public Long getId() { return id; }
    public Long getTaskId() { return taskId; }
    public Integer getProgress() { return progress; }
    public String getDescription() { return description; }
    public Long getRecordedBy() { return recordedBy; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
}
