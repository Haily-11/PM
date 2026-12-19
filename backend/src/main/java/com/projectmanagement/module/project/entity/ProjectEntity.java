package com.projectmanagement.module.project.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("project")
public class ProjectEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String projectCode;
    private String name;
    private String summary;
    private Long departmentId;
    private Long ownerId;
    private String priority;
    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDate actualStartDate;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDate actualEndDate;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal budget;
    private String status;
    private Integer overallProgress;
    private LocalDateTime createdAt;

    public ProjectEntity() {
    }

    public ProjectEntity(
            Long id,
            String projectCode,
            String name,
            String summary,
            Long departmentId,
            Long ownerId,
            String priority,
            LocalDate plannedStartDate,
            LocalDate plannedEndDate,
            LocalDate actualStartDate,
            LocalDate actualEndDate,
            BigDecimal budget,
            String status,
            Integer overallProgress,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.projectCode = projectCode;
        this.name = name;
        this.summary = summary;
        this.departmentId = departmentId;
        this.ownerId = ownerId;
        this.priority = priority;
        this.plannedStartDate = plannedStartDate;
        this.plannedEndDate = plannedEndDate;
        this.actualStartDate = actualStartDate;
        this.actualEndDate = actualEndDate;
        this.budget = budget;
        this.status = status;
        this.overallProgress = overallProgress;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getProjectCode() { return projectCode; }
    public String getName() { return name; }
    public String getSummary() { return summary; }
    public Long getDepartmentId() { return departmentId; }
    public Long getOwnerId() { return ownerId; }
    public String getPriority() { return priority; }
    public LocalDate getPlannedStartDate() { return plannedStartDate; }
    public LocalDate getPlannedEndDate() { return plannedEndDate; }
    public LocalDate getActualStartDate() { return actualStartDate; }
    public LocalDate getActualEndDate() { return actualEndDate; }
    public BigDecimal getBudget() { return budget; }
    public String getStatus() { return status; }
    public Integer getOverallProgress() { return overallProgress; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
