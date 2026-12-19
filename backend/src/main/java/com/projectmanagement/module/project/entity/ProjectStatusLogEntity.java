package com.projectmanagement.module.project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("project_status_log")
public class ProjectStatusLogEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private String oldStatus;
    private String newStatus;
    private Long operatorId;
    private LocalDateTime changedAt;
    private String note;

    public ProjectStatusLogEntity() {
    }

    public ProjectStatusLogEntity(
            Long id,
            Long projectId,
            String oldStatus,
            String newStatus,
            Long operatorId,
            LocalDateTime changedAt,
            String note
    ) {
        this.id = id;
        this.projectId = projectId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.operatorId = operatorId;
        this.changedAt = changedAt;
        this.note = note;
    }

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getOldStatus() {
        return oldStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public String getNote() {
        return note;
    }
}
