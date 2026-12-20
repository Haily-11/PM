package com.projectmanagement.service;

import com.projectmanagement.exception.ForbiddenProjectOperationException;
import com.projectmanagement.exception.InvalidProjectDataException;
import com.projectmanagement.exception.ProjectNotFoundException;
import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.project.entity.Project;
import com.projectmanagement.module.project.entity.ProjectMember;
import com.projectmanagement.module.project.entity.ProjectTask;
import com.projectmanagement.module.project.entity.ProjectStage;
import com.projectmanagement.module.project.entity.TaskProgress;
import java.math.BigDecimal;
import com.projectmanagement.module.project.entity.TaskPriority;
import com.projectmanagement.module.project.entity.TaskStatus;
import com.projectmanagement.module.user.entity.ManagedUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public class ProjectTaskService {

    private final ProjectRepository projects;
    private final ProjectTaskRepository tasks;
    private final ProjectMemberRepository members;
    private final UserAdministrationRepository users;
    private final ProjectStageRepository stages;
    private final TaskProgressRepository progressRecords;
    private final ProjectProgressService progressCalculator;

    public ProjectTaskService(
            ProjectRepository projects,
            ProjectTaskRepository tasks,
            ProjectMemberRepository members,
            UserAdministrationRepository users,
            ProjectStageRepository stages,
            TaskProgressRepository progressRecords,
            ProjectProgressService progressCalculator
    ) {
        this.projects = projects;
        this.tasks = tasks;
        this.members = members;
        this.users = users;
        this.stages = stages;
        this.progressRecords = progressRecords;
        this.progressCalculator = progressCalculator;
    }

    public List<ProjectTask> findAll(Long projectId, Long currentUserId, UserRole currentRole) {
        Project project = project(projectId);
        requireProjectAccess(project, currentUserId, currentRole);
        java.util.Map<Long, String> stageNames = stages.findByProjectId(projectId).stream()
                .collect(java.util.stream.Collectors.toMap(ProjectStage::id, ProjectStage::stageName));
        return tasks.findByProjectId(projectId).stream()
                .map(task -> task.withStageName(stageNames.get(task.stageId())))
                .toList();
    }

    @Transactional
    public ProjectTask create(
            Long projectId,
            Long currentUserId,
            UserRole currentRole,
            String title,
            String description,
            Long stageId,
            Long assigneeId,
            TaskPriority priority,
            TaskStatus status,
            Integer progress,
            java.time.LocalDate plannedStartDate,
            java.time.LocalDate plannedEndDate,
            java.time.LocalDate actualStartDate,
            java.time.LocalDate actualEndDate,
            BigDecimal weight
    ) {
        Project project = project(projectId);
        requireManager(project, currentUserId, currentRole);
        validateDates(plannedStartDate, plannedEndDate, actualStartDate, actualEndDate);
        validateProgress(progress);
        BigDecimal normalizedWeight = validateWeight(weight);
        validateStage(projectId, stageId);
        validateAssignee(projectId, assigneeId);
        ProjectTask task = new ProjectTask(
                null,
                projectId,
                assigneeId,
                requiredText(title),
                optionalText(description),
                priority == null ? TaskPriority.NORMAL : priority,
                status == null ? (progress != null && progress == 100 ? TaskStatus.COMPLETED : TaskStatus.TODO) : status,
                progress == null ? 0 : progress,
                plannedStartDate,
                plannedEndDate,
                actualStartDate,
                actualEndDate,
                currentUserId,
                LocalDateTime.now(),
                LocalDateTime.now(),
                stageId,
                null,
                normalizedWeight
        );
        ProjectTask created = tasks.create(task);
        refreshProjectProgress(projectId);
        return created;
    }

    @Transactional
    public ProjectTask update(
            Long taskId,
            Long currentUserId,
            UserRole currentRole,
            String title,
            String description,
            Long stageId,
            Long assigneeId,
            TaskPriority priority,
            TaskStatus status,
            Integer progress,
            java.time.LocalDate plannedStartDate,
            java.time.LocalDate plannedEndDate,
            java.time.LocalDate actualStartDate,
            java.time.LocalDate actualEndDate,
            BigDecimal weight
    ) {
        ProjectTask existing = task(taskId);
        Project project = project(existing.projectId());
        requireManager(project, currentUserId, currentRole);
        validateDates(plannedStartDate, plannedEndDate, actualStartDate, actualEndDate);
        validateProgress(progress);
        BigDecimal normalizedWeight = validateWeight(weight);
        validateStage(existing.projectId(), stageId);
        validateAssignee(existing.projectId(), assigneeId);
        ProjectTask saved = tasks.save(new ProjectTask(
                existing.id(),
                existing.projectId(),
                assigneeId,
                requiredText(title),
                optionalText(description),
                priority == null ? TaskPriority.NORMAL : priority,
                status == null ? (progress != null && progress == 100 ? TaskStatus.COMPLETED : TaskStatus.TODO) : status,
                progress == null ? 0 : progress,
                plannedStartDate,
                plannedEndDate,
                actualStartDate,
                actualEndDate,
                existing.createdBy(),
                existing.createdAt(),
                LocalDateTime.now(),
                stageId,
                null,
                normalizedWeight
        ));
        refreshProjectProgress(existing.projectId());
        return saved;
    }

    @Transactional
    public void delete(Long taskId, Long currentUserId, UserRole currentRole) {
        ProjectTask task = task(taskId);
        requireManager(project(task.projectId()), currentUserId, currentRole);
        tasks.disableById(taskId);
        refreshProjectProgress(task.projectId());
    }

    @Transactional
    public ProjectTask changeStatus(
            Long taskId,
            Long currentUserId,
            UserRole currentRole,
            TaskStatus status
    ) {
        ProjectTask task = task(taskId);
        requireTaskOperator(task, currentUserId, currentRole);
        ProjectTask saved = tasks.save(new ProjectTask(
                task.id(), task.projectId(), task.assigneeId(), task.title(), task.description(),
                task.priority(), status, task.progress(), task.plannedStartDate(), task.plannedEndDate(),
                task.actualStartDate(), task.actualEndDate(), task.createdBy(), task.createdAt(), LocalDateTime.now(),
                task.stageId(), task.stageName(), task.weight()
        ));
        refreshProjectProgress(task.projectId());
        return saved;
    }

    @Transactional
    public ProjectTask changeProgress(
            Long taskId,
            Long currentUserId,
            UserRole currentRole,
            Integer progress,
            String description
    ) {
        ProjectTask task = task(taskId);
        requireTaskOperator(task, currentUserId, currentRole);
        validateProgress(progress);
        ProjectTask saved = tasks.save(new ProjectTask(
                task.id(), task.projectId(), task.assigneeId(), task.title(), task.description(),
                task.priority(), progress == 100 ? TaskStatus.COMPLETED : task.status(), progress, task.plannedStartDate(), task.plannedEndDate(),
                task.actualStartDate(), task.actualEndDate(), task.createdBy(), task.createdAt(), LocalDateTime.now(),
                task.stageId(), task.stageName(), task.weight()
        ));
        progressRecords.create(new TaskProgress(
                null, task.id(), progress, optionalText(description), currentUserId, LocalDateTime.now()
        ));
        refreshProjectProgress(task.projectId());
        return saved;
    }

    public List<ProgressDetails> findProgressHistory(
            Long projectId, Long taskId, Long currentUserId, UserRole currentRole
    ) {
        ProjectTask task = task(taskId);
        if (!task.projectId().equals(projectId)) {
            throw new InvalidProjectDataException("任务不属于当前项目");
        }
        requireProjectAccess(project(projectId), currentUserId, currentRole);
        java.util.Map<Long, ManagedUser> userMap = users.findAll("").stream()
                .collect(java.util.stream.Collectors.toMap(ManagedUser::id, user -> user));
        return progressRecords.findByTaskId(taskId).stream()
                .map(progress -> new ProgressDetails(progress, requiredUserName(userMap, progress.recordedBy())))
                .toList();
    }

    private Project project(Long projectId) {
        return projects.findById(projectId).orElseThrow(ProjectNotFoundException::new);
    }

    private ProjectTask task(Long taskId) {
        return tasks.findById(taskId)
                .orElseThrow(() -> new InvalidProjectDataException("任务不存在"));
    }

    private void requireProjectAccess(Project project, Long currentUserId, UserRole currentRole) {
        if (currentRole == UserRole.ADMIN || project.ownerId().equals(currentUserId)) {
            return;
        }
        if (members.findByProjectIdAndUserId(project.id(), currentUserId)
                .map(ProjectMember::enabled).orElse(false)) {
            return;
        }
        throw new ForbiddenProjectOperationException();
    }

    private void requireManager(Project project, Long currentUserId, UserRole currentRole) {
        if (currentRole != UserRole.ADMIN && !project.ownerId().equals(currentUserId)) {
            throw new ForbiddenProjectOperationException();
        }
    }

    private void requireTaskOperator(ProjectTask task, Long currentUserId, UserRole currentRole) {
        Project project = project(task.projectId());
        if (currentRole == UserRole.ADMIN || project.ownerId().equals(currentUserId)
                || currentUserId.equals(task.assigneeId())) {
            return;
        }
        throw new ForbiddenProjectOperationException();
    }

    private void validateAssignee(Long projectId, Long assigneeId) {
        if (assigneeId == null) {
            return;
        }
        ManagedUser user = users.findById(assigneeId)
                .filter(ManagedUser::enabled)
                .orElseThrow(() -> new InvalidProjectDataException("任务负责人不存在或已停用"));
        if (user.role() != UserRole.PROJECT_MEMBER
                || members.findByProjectIdAndUserId(projectId, assigneeId).isEmpty()) {
            throw new InvalidProjectDataException("任务负责人必须是当前项目成员");
        }
    }

    private void validateStage(Long projectId, Long stageId) {
        if (stageId == null) {
            return;
        }
        stages.findById(stageId)
                .filter(stage -> stage.projectId().equals(projectId))
                .orElseThrow(() -> new InvalidProjectDataException("任务阶段不存在或不属于当前项目"));
    }

    private void validateProgress(Integer progress) {
        if (progress != null && (progress < 0 || progress > 100)) {
            throw new InvalidProjectDataException("任务进度必须在0到100之间");
        }
    }

    private BigDecimal validateWeight(BigDecimal weight) {
        BigDecimal normalized = weight == null ? BigDecimal.ONE : weight;
        if (normalized.signum() < 0) {
            throw new InvalidProjectDataException("任务权重不能小于0");
        }
        return normalized;
    }

    /** 任务变化后按任务权重和阶段权重重算项目进度。 */
    private void refreshProjectProgress(Long projectId) {
        progressCalculator.recalculate(projectId);
    }

    private void validateDates(
            java.time.LocalDate plannedStartDate,
            java.time.LocalDate plannedEndDate,
            java.time.LocalDate actualStartDate,
            java.time.LocalDate actualEndDate
    ) {
        if (plannedStartDate != null && plannedEndDate != null
                && plannedStartDate.isAfter(plannedEndDate)) {
            throw new InvalidProjectDataException("任务计划开始时间不能晚于计划结束时间");
        }
        if (actualStartDate != null && actualEndDate != null
                && actualStartDate.isAfter(actualEndDate)) {
            throw new InvalidProjectDataException("任务实际开始时间不能晚于实际结束时间");
        }
    }

    private String requiredText(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidProjectDataException("任务标题不能为空");
        }
        return value.trim();
    }

    private String optionalText(String value) {
        return value == null ? "" : value.trim();
    }

    private String requiredUserName(java.util.Map<Long, ManagedUser> userMap, Long userId) {
        ManagedUser user = userMap.get(userId);
        return user == null ? "未知用户" : user.displayName();
    }

    public record ProgressDetails(TaskProgress progress, String recorderName) {
    }
}
