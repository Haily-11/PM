package com.projectmanagement.service;

import com.projectmanagement.exception.ForbiddenProjectOperationException;
import com.projectmanagement.exception.InvalidProjectDataException;
import com.projectmanagement.exception.ProjectNotFoundException;
import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.project.entity.Project;
import com.projectmanagement.module.project.entity.ProjectMember;
import com.projectmanagement.module.project.entity.ProjectStage;
import com.projectmanagement.module.project.entity.ProjectStageStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class ProjectStageService {

    private final ProjectRepository projects;
    private final ProjectStageRepository stages;
    private final ProjectMemberRepository members;
    private final ProjectProgressService progressCalculator;

    public ProjectStageService(
            ProjectRepository projects,
            ProjectStageRepository stages,
            ProjectMemberRepository members,
            ProjectProgressService progressCalculator
    ) {
        this.projects = projects;
        this.stages = stages;
        this.members = members;
        this.progressCalculator = progressCalculator;
    }

    public List<ProjectStage> findAll(Long projectId, Long currentUserId, UserRole currentRole) {
        Project project = project(projectId);
        requireProjectAccess(project, currentUserId, currentRole);
        return stages.findByProjectId(projectId);
    }

    public ProjectStage create(
            Long projectId, Long currentUserId, UserRole currentRole,
            String stageName, Integer stageOrder, String description,
            LocalDate plannedStartDate, LocalDate plannedEndDate,
            LocalDate actualStartDate, LocalDate actualEndDate,
            BigDecimal weight, Integer progress, ProjectStageStatus status
    ) {
        Project project = project(projectId);
        requireManager(project, currentUserId, currentRole);
        validateDates(plannedStartDate, plannedEndDate, actualStartDate, actualEndDate);
        validateProgress(progress);
        ProjectStage created = stages.create(new ProjectStage(
                null, projectId, requiredText(stageName), stageOrder, optionalText(description),
                plannedStartDate, plannedEndDate, actualStartDate, actualEndDate,
                requiredWeight(weight), progress == null ? 0 : progress,
                status == null ? ProjectStageStatus.NOT_STARTED : status,
                LocalDateTime.now(), LocalDateTime.now()
        ));
        progressCalculator.recalculate(projectId);
        return created;
    }

    public ProjectStage update(
            Long stageId, Long currentUserId, UserRole currentRole,
            String stageName, Integer stageOrder, String description,
            LocalDate plannedStartDate, LocalDate plannedEndDate,
            LocalDate actualStartDate, LocalDate actualEndDate,
            BigDecimal weight, Integer progress, ProjectStageStatus status
    ) {
        ProjectStage existing = stage(stageId);
        requireManager(project(existing.projectId()), currentUserId, currentRole);
        validateDates(plannedStartDate, plannedEndDate, actualStartDate, actualEndDate);
        validateProgress(progress);
        ProjectStage saved = stages.save(new ProjectStage(
                existing.id(), existing.projectId(), requiredText(stageName), stageOrder,
                optionalText(description), plannedStartDate, plannedEndDate,
                actualStartDate, actualEndDate, requiredWeight(weight),
                progress == null ? 0 : progress,
                status == null ? existing.status() : status,
                existing.createdAt(), LocalDateTime.now()
        ));
        progressCalculator.recalculate(existing.projectId());
        return saved;
    }

    public ProjectStage changeStatus(
            Long stageId, Long currentUserId, UserRole currentRole, ProjectStageStatus status
    ) {
        ProjectStage existing = stage(stageId);
        requireManager(project(existing.projectId()), currentUserId, currentRole);
        if (status == null) {
            throw new InvalidProjectDataException("阶段状态不能为空");
        }
        return stages.save(new ProjectStage(
                existing.id(), existing.projectId(), existing.stageName(), existing.stageOrder(),
                existing.description(), existing.plannedStartDate(), existing.plannedEndDate(),
                existing.actualStartDate(), existing.actualEndDate(), existing.weight(),
                existing.progress(), status, existing.createdAt(), LocalDateTime.now()
        ));
    }

    private Project project(Long projectId) {
        return projects.findById(projectId).orElseThrow(ProjectNotFoundException::new);
    }

    private ProjectStage stage(Long stageId) {
        return stages.findById(stageId)
                .orElseThrow(() -> new InvalidProjectDataException("项目阶段不存在"));
    }

    private void requireManager(Project project, Long currentUserId, UserRole currentRole) {
        if (currentRole != UserRole.ADMIN && !project.ownerId().equals(currentUserId)) {
            throw new ForbiddenProjectOperationException();
        }
    }

    private void requireProjectAccess(Project project, Long currentUserId, UserRole currentRole) {
        if (currentRole == UserRole.ADMIN || project.ownerId().equals(currentUserId)) {
            return;
        }
        if (!members.findByProjectIdAndUserId(project.id(), currentUserId)
                .map(ProjectMember::enabled).orElse(false)) {
            throw new ForbiddenProjectOperationException();
        }
    }

    private void validateDates(
            LocalDate plannedStartDate, LocalDate plannedEndDate,
            LocalDate actualStartDate, LocalDate actualEndDate
    ) {
        if (plannedStartDate != null && plannedEndDate != null
                && plannedStartDate.isAfter(plannedEndDate)) {
            throw new InvalidProjectDataException("阶段计划开始时间不能晚于计划结束时间");
        }
        if (actualStartDate != null && actualEndDate != null
                && actualStartDate.isAfter(actualEndDate)) {
            throw new InvalidProjectDataException("阶段实际开始时间不能晚于实际结束时间");
        }
    }

    private void validateProgress(Integer progress) {
        if (progress != null && (progress < 0 || progress > 100)) {
            throw new InvalidProjectDataException("阶段进度必须在0到100之间");
        }
    }

    private BigDecimal requiredWeight(BigDecimal weight) {
        if (weight == null || weight.signum() < 0) {
            throw new InvalidProjectDataException("阶段权重不能小于0");
        }
        return weight;
    }

    private String requiredText(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidProjectDataException("阶段名称不能为空");
        }
        return value.trim();
    }

    private String optionalText(String value) {
        return value == null ? "" : value.trim();
    }
}
