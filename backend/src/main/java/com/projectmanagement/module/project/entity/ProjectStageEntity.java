package com.projectmanagement.module.project.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 项目阶段表映射实体。 */
@TableName("project_stage")
public class ProjectStageEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private String stageName;
    private Integer stageOrder;
    private String description;
    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDate actualStartDate;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDate actualEndDate;
    private BigDecimal weight;
    private Integer progress;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectStageEntity() {
    }

    public ProjectStageEntity(
            Long id, Long projectId, String stageName, Integer stageOrder,
            String description, LocalDate plannedStartDate, LocalDate plannedEndDate,
            LocalDate actualStartDate, LocalDate actualEndDate, BigDecimal weight,
            Integer progress, String status, LocalDateTime createdAt, LocalDateTime updatedAt
    ) {
        this.id = id;
        this.projectId = projectId;
        this.stageName = stageName;
        this.stageOrder = stageOrder;
        this.description = description;
        this.plannedStartDate = plannedStartDate;
        this.plannedEndDate = plannedEndDate;
        this.actualStartDate = actualStartDate;
        this.actualEndDate = actualEndDate;
        this.weight = weight;
        this.progress = progress;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public String getStageName() { return stageName; }
    public Integer getStageOrder() { return stageOrder; }
    public String getDescription() { return description; }
    public LocalDate getPlannedStartDate() { return plannedStartDate; }
    public LocalDate getPlannedEndDate() { return plannedEndDate; }
    public LocalDate getActualStartDate() { return actualStartDate; }
    public LocalDate getActualEndDate() { return actualEndDate; }
    public BigDecimal getWeight() { return weight; }
    public Integer getProgress() { return progress; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
