package com.projectmanagement.service;

import com.projectmanagement.exception.ForbiddenProjectOperationException;
import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.member.vo.MemberWorkbenchVO;
import com.projectmanagement.module.project.entity.Project;
import com.projectmanagement.module.project.entity.ProjectStage;
import com.projectmanagement.module.project.entity.ProjectTask;
import com.projectmanagement.module.project.entity.TaskProgress;
import com.projectmanagement.module.project.entity.TaskStatus;
import com.projectmanagement.module.user.entity.ManagedUser;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class MemberWorkbenchService {

    private final ProjectRepository projects;
    private final ProjectTaskRepository tasks;
    private final ProjectMemberRepository members;
    private final ProjectStageRepository stages;
    private final TaskProgressRepository progressRecords;
    private final UserAdministrationRepository users;

    public MemberWorkbenchService(
            ProjectRepository projects,
            ProjectTaskRepository tasks,
            ProjectMemberRepository members,
            ProjectStageRepository stages,
            TaskProgressRepository progressRecords,
            UserAdministrationRepository users
    ) {
        this.projects = projects;
        this.tasks = tasks;
        this.members = members;
        this.stages = stages;
        this.progressRecords = progressRecords;
        this.users = users;
    }

    public MemberWorkbenchVO overview(
            Long currentUserId, UserRole currentRole,
            TaskStatus status, Boolean overdue, String keyword
    ) {
        if (currentRole != UserRole.PROJECT_MEMBER) {
            throw new ForbiddenProjectOperationException();
        }

        Set<Long> projectIds = Set.copyOf(members.findProjectIdsByUserId(currentUserId));
        Map<Long, Project> projectMap = projects.findAll().stream()
                .filter(project -> projectIds.contains(project.id()))
                .collect(Collectors.toMap(Project::id, Function.identity()));
        Map<Long, String> ownerNames = users.findAll("").stream()
                .collect(Collectors.toMap(ManagedUser::id, ManagedUser::displayName));
        Map<Long, String> stageNames = stages.findAll().stream()
                .filter(stage -> projectIds.contains(stage.projectId()))
                .collect(Collectors.toMap(ProjectStage::id, ProjectStage::stageName));
        List<ProjectTask> ownTasks = tasks.findAll().stream()
                .filter(task -> projectIds.contains(task.projectId()))
                .filter(task -> currentUserId.equals(task.assigneeId()))
                .filter(task -> status == null || task.status() == status)
                .filter(task -> overdue == null || overdue == isOverdue(task))
                .filter(task -> keyword == null || keyword.isBlank()
                        || contains(task.title(), keyword)
                        || contains(projectMap.get(task.projectId()).name(), keyword))
                .toList();
        Map<Long, TaskProgress> latestProgress = progressRecords.findAll().stream()
                .filter(progress -> ownTasks.stream().anyMatch(task -> task.id().equals(progress.taskId())))
                .collect(Collectors.toMap(
                        TaskProgress::taskId, Function.identity(),
                        (first, ignored) -> first
                ));
        List<MemberWorkbenchVO.TaskSummary> taskSummaries = ownTasks.stream()
                .sorted(Comparator.comparing(ProjectTask::plannedEndDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(task -> taskSummary(task, projectMap, stageNames, latestProgress))
                .toList();
        Map<Long, List<ProjectTask>> tasksByProject = ownTasks.stream()
                .collect(Collectors.groupingBy(ProjectTask::projectId));
        List<MemberWorkbenchVO.ProjectSummary> projectSummaries = projectMap.values().stream()
                .sorted(Comparator.comparing(Project::id))
                .map(project -> projectSummary(project, ownerNames, tasksByProject.getOrDefault(project.id(), List.of())))
                .toList();
        int completed = (int) ownTasks.stream()
                .filter(task -> task.status() == TaskStatus.COMPLETED).count();
        int total = ownTasks.size();
        return new MemberWorkbenchVO(
                projectSummaries.size(), total, completed,
                (int) ownTasks.stream().filter(this::isOverdue).count(),
                total == 0 ? 0 : Math.round(completed * 100.0f / total),
                projectSummaries, taskSummaries
        );
    }

    private MemberWorkbenchVO.ProjectSummary projectSummary(
            Project project, Map<Long, String> ownerNames, List<ProjectTask> projectTasks
    ) {
        int completed = (int) projectTasks.stream()
                .filter(task -> task.status() == TaskStatus.COMPLETED).count();
        return new MemberWorkbenchVO.ProjectSummary(
                project.id().toString(), project.projectCode(), project.name(),
                ownerNames.getOrDefault(project.ownerId(), "未知用户"), project.status(),
                project.overallProgress(), projectTasks.size(), completed
        );
    }

    private MemberWorkbenchVO.TaskSummary taskSummary(
            ProjectTask task, Map<Long, Project> projectMap,
            Map<Long, String> stageNames, Map<Long, TaskProgress> latestProgress
    ) {
        TaskProgress progress = latestProgress.get(task.id());
        return new MemberWorkbenchVO.TaskSummary(
                task.id().toString(), task.projectId().toString(), projectMap.get(task.projectId()).name(),
                task.stageId() == null ? null : task.stageId().toString(),
                task.stageId() == null ? null : stageNames.get(task.stageId()), task.title(),
                task.status(), task.progress(), task.plannedEndDate(), isOverdue(task),
                progress == null ? null : progress.description(),
                progress == null ? null : progress.recordedAt()
        );
    }

    private boolean isOverdue(ProjectTask task) {
        return task.plannedEndDate() != null
                && task.plannedEndDate().isBefore(LocalDate.now())
                && task.status() != TaskStatus.COMPLETED
                && task.status() != TaskStatus.CANCELLED;
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase().contains(keyword.trim().toLowerCase());
    }
}
