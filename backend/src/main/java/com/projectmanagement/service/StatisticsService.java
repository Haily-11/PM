package com.projectmanagement.service;

import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.project.entity.Project;
import com.projectmanagement.module.project.entity.ProjectStatus;
import com.projectmanagement.module.project.entity.ProjectTask;
import com.projectmanagement.module.project.entity.TaskStatus;
import com.projectmanagement.module.statistics.vo.StatisticsVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class StatisticsService {

    private final ProjectRepository projects;
    private final ProjectTaskRepository tasks;
    private final ProjectMemberRepository members;

    public StatisticsService(
            ProjectRepository projects,
            ProjectTaskRepository tasks,
            ProjectMemberRepository members
    ) {
        this.projects = projects;
        this.tasks = tasks;
        this.members = members;
    }

    public StatisticsVO overview(Long currentUserId, UserRole currentRole) {
        Set<Long> memberProjectIds = currentRole == UserRole.ADMIN
                ? Set.of()
                : new HashSet<>(members.findProjectIdsByUserId(currentUserId));
        List<Project> visibleProjects = projects.findAll().stream()
                .filter(project -> currentRole == UserRole.ADMIN
                        || project.ownerId().equals(currentUserId)
                        || memberProjectIds.contains(project.id()))
                .toList();
        Set<Long> visibleProjectIds = visibleProjects.stream()
                .map(Project::id)
                .collect(java.util.stream.Collectors.toSet());
        List<ProjectTask> visibleTasks = tasks.findAll().stream()
                .filter(task -> visibleProjectIds.contains(task.projectId()))
                .toList();

        return new StatisticsVO(
                visibleProjects.size(),
                projectStatusCounts(visibleProjects),
                visibleProjects.stream()
                        .map(Project::budget)
                        .filter(java.util.Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add),
                averageProjectProgress(visibleProjects),
                (int) visibleProjects.stream()
                        .filter(project -> project.isOverdue(LocalDate.now()))
                        .count(),
                visibleTasks.size(),
                taskStatusCounts(visibleTasks),
                averageTaskProgress(visibleTasks),
                (int) visibleTasks.stream()
                        .filter(task -> task.status() == TaskStatus.COMPLETED)
                        .count()
        );
    }

    private Map<String, Integer> projectStatusCounts(List<Project> projects) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (ProjectStatus status : ProjectStatus.values()) {
            counts.put(status.name(), 0);
        }
        projects.forEach(project -> counts.computeIfPresent(
                project.status().name(), (key, value) -> value + 1));
        return counts;
    }

    private Map<String, Integer> taskStatusCounts(List<ProjectTask> tasks) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (TaskStatus status : TaskStatus.values()) {
            counts.put(status.name(), 0);
        }
        tasks.forEach(task -> counts.computeIfPresent(
                task.status().name(), (key, value) -> value + 1));
        return counts;
    }

    private int averageProjectProgress(List<Project> projects) {
        return projects.isEmpty()
                ? 0
                : (int) Math.round(projects.stream()
                        .mapToInt(Project::overallProgress)
                        .average()
                        .orElse(0));
    }

    private int averageTaskProgress(List<ProjectTask> tasks) {
        return tasks.isEmpty()
                ? 0
                : (int) Math.round(tasks.stream()
                        .mapToInt(ProjectTask::progress)
                        .average()
                        .orElse(0));
    }
}
