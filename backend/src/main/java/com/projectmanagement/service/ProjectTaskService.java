package com.projectmanagement.service;

import com.projectmanagement.exception.ForbiddenProjectOperationException;
import com.projectmanagement.exception.InvalidProjectDataException;
import com.projectmanagement.exception.ProjectNotFoundException;
import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.project.entity.Project;
import com.projectmanagement.module.project.entity.ProjectMember;
import com.projectmanagement.module.project.entity.ProjectTask;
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

    public ProjectTaskService(
            ProjectRepository projects,
            ProjectTaskRepository tasks,
            ProjectMemberRepository members,
            UserAdministrationRepository users
    ) {
        this.projects = projects;
        this.tasks = tasks;
        this.members = members;
        this.users = users;
    }

    public List<ProjectTask> findAll(Long projectId, Long currentUserId, UserRole currentRole) {
        Project project = project(projectId);
        requireProjectAccess(project, currentUserId, currentRole);
        return tasks.findByProjectId(projectId);
    }

    @Transactional
    public ProjectTask create(
            Long projectId,
            Long currentUserId,
            UserRole currentRole,
            String title,
            String description,
            Long assigneeId,
            TaskPriority priority,
            TaskStatus status,
            Integer progress,
            java.time.LocalDate plannedStartDate,
            java.time.LocalDate plannedEndDate,
            java.time.LocalDate actualStartDate,
            java.time.LocalDate actualEndDate
    ) {
        Project project = project(projectId);
        requireManager(project, currentUserId, currentRole);
        validateDates(plannedStartDate, plannedEndDate, actualStartDate, actualEndDate);
        validateProgress(progress);
        validateAssignee(projectId, assigneeId);
        ProjectTask task = new ProjectTask(
                null,
                projectId,
                assigneeId,
                requiredText(title),
                optionalText(description),
                priority == null ? TaskPriority.NORMAL : priority,
                status == null ? TaskStatus.TODO : status,
                progress == null ? 0 : progress,
                plannedStartDate,
                plannedEndDate,
                actualStartDate,
                actualEndDate,
                currentUserId,
                LocalDateTime.now(),
                LocalDateTime.now()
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
            Long assigneeId,
            TaskPriority priority,
            TaskStatus status,
            Integer progress,
            java.time.LocalDate plannedStartDate,
            java.time.LocalDate plannedEndDate,
            java.time.LocalDate actualStartDate,
            java.time.LocalDate actualEndDate
    ) {
        ProjectTask existing = task(taskId);
        Project project = project(existing.projectId());
        requireManager(project, currentUserId, currentRole);
        validateDates(plannedStartDate, plannedEndDate, actualStartDate, actualEndDate);
        validateProgress(progress);
        validateAssignee(existing.projectId(), assigneeId);
        ProjectTask saved = tasks.save(new ProjectTask(
                existing.id(),
                existing.projectId(),
                assigneeId,
                requiredText(title),
                optionalText(description),
                priority == null ? TaskPriority.NORMAL : priority,
                status == null ? TaskStatus.TODO : status,
                progress == null ? 0 : progress,
                plannedStartDate,
                plannedEndDate,
                actualStartDate,
                actualEndDate,
                existing.createdBy(),
                existing.createdAt(),
                LocalDateTime.now()
        ));
        refreshProjectProgress(existing.projectId());
        return saved;
    }

    @Transactional
    public void delete(Long taskId, Long currentUserId, UserRole currentRole) {
        ProjectTask task = task(taskId);
        requireManager(project(task.projectId()), currentUserId, currentRole);
        tasks.deleteById(taskId);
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
                task.actualStartDate(), task.actualEndDate(), task.createdBy(), task.createdAt(), LocalDateTime.now()
        ));
        refreshProjectProgress(task.projectId());
        return saved;
    }

    @Transactional
    public ProjectTask changeProgress(
            Long taskId,
            Long currentUserId,
            UserRole currentRole,
            Integer progress
    ) {
        ProjectTask task = task(taskId);
        requireTaskOperator(task, currentUserId, currentRole);
        validateProgress(progress);
        ProjectTask saved = tasks.save(new ProjectTask(
                task.id(), task.projectId(), task.assigneeId(), task.title(), task.description(),
                task.priority(), task.status(), progress, task.plannedStartDate(), task.plannedEndDate(),
                task.actualStartDate(), task.actualEndDate(), task.createdBy(), task.createdAt(), LocalDateTime.now()
        ));
        refreshProjectProgress(task.projectId());
        return saved;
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

    private void validateProgress(Integer progress) {
        if (progress != null && (progress < 0 || progress > 100)) {
            throw new InvalidProjectDataException("任务进度必须在0到100之间");
        }
    }

    /** 任务变化后统一重算项目总进度，避免项目进度与任务数据脱节。 */
    private void refreshProjectProgress(Long projectId) {
        List<ProjectTask> projectTasks = tasks.findByProjectId(projectId);
        int progress = projectTasks.isEmpty()
                ? 0
                : (int) Math.round(projectTasks.stream()
                        .mapToInt(ProjectTask::progress)
                        .average()
                        .orElse(0));
        projects.updateOverallProgress(projectId, progress);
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
}
