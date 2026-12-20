package com.projectmanagement.service;

import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.project.entity.Project;
import com.projectmanagement.module.project.entity.ProjectStage;
import com.projectmanagement.module.project.entity.ProjectStatus;
import com.projectmanagement.module.project.entity.ProjectTask;
import com.projectmanagement.module.project.entity.TaskStatus;
import com.projectmanagement.module.statistics.vo.StatisticsVO;
import com.projectmanagement.module.user.entity.ManagedUser;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class StatisticsService {

    private final ProjectRepository projects;
    private final ProjectTaskRepository tasks;
    private final ProjectMemberRepository members;
    private final UserAdministrationRepository users;
    private final ProjectStageRepository stages;

    public StatisticsService(
            ProjectRepository projects,
            ProjectTaskRepository tasks,
            ProjectMemberRepository members,
            UserAdministrationRepository users,
            ProjectStageRepository stages
    ) {
        this.projects = projects;
        this.tasks = tasks;
        this.members = members;
        this.users = users;
        this.stages = stages;
    }

    public StatisticsVO overview(
            Long currentUserId, UserRole currentRole,
            LocalDate startDate, LocalDate endDate, Long ownerId
    ) {
        Set<Long> memberProjectIds = currentRole == UserRole.ADMIN
                ? Set.of()
                : new HashSet<>(members.findProjectIdsByUserId(currentUserId));
        List<Project> visibleProjects = projects.findAll().stream()
                .filter(project -> currentRole == UserRole.ADMIN
                        || project.ownerId().equals(currentUserId)
                        || memberProjectIds.contains(project.id()))
                .filter(project -> ownerId == null || project.ownerId().equals(ownerId))
                .filter(project -> startDate == null || project.plannedEndDate() == null
                        || !project.plannedEndDate().isBefore(startDate))
                .filter(project -> endDate == null || project.plannedStartDate() == null
                        || !project.plannedStartDate().isAfter(endDate))
                .toList();
        Set<Long> visibleProjectIds = visibleProjects.stream()
                .map(Project::id).collect(Collectors.toSet());
        List<ProjectTask> visibleTasks = tasks.findAll().stream()
                .filter(task -> visibleProjectIds.contains(task.projectId()))
                .toList();
        Map<Long, ManagedUser> userMap = users.findAll("").stream()
                .collect(Collectors.toMap(ManagedUser::id, Function.identity()));
        List<ProjectStage> visibleStages = stages.findAll().stream()
                .filter(stage -> visibleProjectIds.contains(stage.projectId()))
                .toList();

        return new StatisticsVO(
                visibleProjects.size(), projectStatusCounts(visibleProjects),
                visibleProjects.stream().map(Project::budget).filter(java.util.Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add),
                averageProjectProgress(visibleProjects),
                (int) visibleProjects.stream().filter(project -> project.isOverdue(LocalDate.now())).count(),
                visibleTasks.size(), taskStatusCounts(visibleTasks), averageTaskProgress(visibleTasks),
                (int) visibleTasks.stream().filter(task -> task.status() == TaskStatus.COMPLETED).count(),
                overdueTaskCount(visibleTasks), projectOwnerCounts(visibleProjects, userMap),
                stageProgress(visibleStages), memberTaskStatistics(visibleTasks, userMap)
        );
    }

    private Map<String, Integer> projectStatusCounts(List<Project> values) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (ProjectStatus status : ProjectStatus.values()) counts.put(status.name(), 0);
        values.forEach(project -> counts.computeIfPresent(
                project.status().name(), (key, value) -> value + 1));
        return counts;
    }

    private Map<String, Integer> taskStatusCounts(List<ProjectTask> values) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (TaskStatus status : TaskStatus.values()) counts.put(status.name(), 0);
        values.forEach(task -> counts.computeIfPresent(
                task.status().name(), (key, value) -> value + 1));
        return counts;
    }

    private int averageProjectProgress(List<Project> values) {
        return values.isEmpty() ? 0 : (int) Math.round(values.stream()
                .mapToInt(Project::overallProgress).average().orElse(0));
    }

    private int averageTaskProgress(List<ProjectTask> values) {
        return values.isEmpty() ? 0 : (int) Math.round(values.stream()
                .mapToInt(ProjectTask::progress).average().orElse(0));
    }

    private int overdueTaskCount(List<ProjectTask> values) {
        return (int) values.stream().filter(task -> task.plannedEndDate() != null
                && task.plannedEndDate().isBefore(LocalDate.now())
                && task.status() != TaskStatus.COMPLETED
                && task.status() != TaskStatus.CANCELLED).count();
    }

    private Map<String, Integer> projectOwnerCounts(
            List<Project> values, Map<Long, ManagedUser> userMap
    ) {
        return values.stream().collect(Collectors.groupingBy(
                project -> userName(userMap, project.ownerId()), LinkedHashMap::new,
                Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));
    }

    private Map<String, Integer> stageProgress(List<ProjectStage> values) {
        return values.stream().collect(Collectors.toMap(
                stage -> stage.stageName() + "（项目" + stage.projectId() + "）",
                ProjectStage::progress, (left, right) -> right, LinkedHashMap::new));
    }

    private Map<String, StatisticsVO.MemberTaskStatistics> memberTaskStatistics(
            List<ProjectTask> values, Map<Long, ManagedUser> userMap
    ) {
        Map<String, List<ProjectTask>> grouped = values.stream().collect(Collectors.groupingBy(
                task -> task.assigneeId() == null ? "未分配" : userName(userMap, task.assigneeId()),
                LinkedHashMap::new, Collectors.toList()));
        Map<String, StatisticsVO.MemberTaskStatistics> result = new LinkedHashMap<>();
        grouped.forEach((name, memberTasks) -> {
            int completed = (int) memberTasks.stream()
                    .filter(task -> task.status() == TaskStatus.COMPLETED).count();
            result.put(name, new StatisticsVO.MemberTaskStatistics(
                    memberTasks.size(), completed,
                    memberTasks.isEmpty() ? 0 : Math.round(completed * 100.0f / memberTasks.size())
            ));
        });
        return result;
    }

    private String userName(Map<Long, ManagedUser> userMap, Long userId) {
        ManagedUser user = userMap.get(userId);
        return user == null ? "未知用户" : user.displayName();
    }
}
