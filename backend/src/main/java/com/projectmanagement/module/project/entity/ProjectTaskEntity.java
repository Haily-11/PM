package com.projectmanagement.module.project.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 项目任务表映射实体。 */
@TableName("project_task")
public class ProjectTaskEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private Long stageId;
    private Long assigneeId;
    private String title;
    private String description;
    private String priority;
    private String status;
    private Integer progress;
    private BigDecimal weight;
    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDate actualStartDate;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDate actualEndDate;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectTaskEntity() {
    }

    public ProjectTaskEntity(
            Long id,
            Long projectId,
            Long stageId,
            Long assigneeId,
            String title,
            String description,
            String priority,
            String status,
            Integer progress,
            LocalDate plannedStartDate,
            LocalDate plannedEndDate,
            LocalDate actualStartDate,
            LocalDate actualEndDate,
            Long createdBy,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            BigDecimal weight
    ) {
        this.id = id;
        this.projectId = projectId;
        this.stageId = stageId;
        this.assigneeId = assigneeId;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.progress = progress;
        this.plannedStartDate = plannedStartDate;
        this.plannedEndDate = plannedEndDate;
        this.actualStartDate = actualStartDate;
        this.actualEndDate = actualEndDate;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.weight = weight;
    }

    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public Long getStageId() { return stageId; }
    public Long getAssigneeId() { return assigneeId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public Integer getProgress() { return progress; }
    public BigDecimal getWeight() { return weight; }
    public LocalDate getPlannedStartDate() { return plannedStartDate; }
    public LocalDate getPlannedEndDate() { return plannedEndDate; }
    public LocalDate getActualStartDate() { return actualStartDate; }
    public LocalDate getActualEndDate() { return actualEndDate; }
    public Long getCreatedBy() { return createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
