package com.projectmanagement.service;

import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.department.entity.Department;
import com.projectmanagement.module.project.entity.Project;
import com.projectmanagement.module.project.entity.ProjectStage;
import com.projectmanagement.module.project.entity.ProjectStatus;
import com.projectmanagement.module.project.entity.ProjectTask;
import com.projectmanagement.module.project.entity.TaskStatus;
import com.projectmanagement.module.statistics.vo.StatisticsVO;
import com.projectmanagement.module.user.entity.ManagedUser;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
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
    private final DepartmentRepository departments;

    public StatisticsService(
            ProjectRepository projects,
            ProjectTaskRepository tasks,
            ProjectMemberRepository members,
            UserAdministrationRepository users,
            ProjectStageRepository stages,
            DepartmentRepository departments
    ) {
        this.projects = projects;
        this.tasks = tasks;
        this.members = members;
        this.users = users;
        this.stages = stages;
        this.departments = departments;
    }

    public StatisticsVO overview(
            Long currentUserId, UserRole currentRole,
            LocalDate startDate, LocalDate endDate, Long ownerId,
            Long departmentId, Long projectId
    ) {
        Set<Long> memberProjectIds = currentRole == UserRole.ADMIN
                ? Set.of()
                : new HashSet<>(members.findProjectIdsByUserId(currentUserId));
        List<Project> visibleProjects = projects.findAll().stream()
                .filter(project -> currentRole == UserRole.ADMIN
                        || project.ownerId().equals(currentUserId)
                        || memberProjectIds.contains(project.id()))
                .filter(project -> ownerId == null || project.ownerId().equals(ownerId))
                .filter(project -> departmentId == null || project.departmentId().equals(departmentId))
                .filter(project -> projectId == null || project.id().equals(projectId))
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
        Map<Long, Department> departmentMap = departments.findAll("").stream()
                .collect(Collectors.toMap(Department::id, Function.identity()));
        Map<Long, Project> projectMap = visibleProjects.stream()
                .collect(Collectors.toMap(Project::id, Function.identity()));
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
                stageProgress(visibleStages, projectMap), memberTaskStatistics(visibleTasks, userMap),
                departmentProjectCounts(visibleProjects, departmentMap), monthlyProjectCounts(visibleProjects),
                overdueTasks(visibleTasks, projectMap, userMap)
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

    private Map<String, Integer> stageProgress(
            List<ProjectStage> values, Map<Long, Project> projectMap
    ) {
        return values.stream().collect(Collectors.toMap(
                stage -> stage.stageName() + "（" + projectName(projectMap, stage.projectId()) + "）",
                ProjectStage::progress, (left, right) -> right, LinkedHashMap::new));
    }

    private Map<String, Integer> departmentProjectCounts(
            List<Project> values, Map<Long, Department> departmentMap
    ) {
        return values.stream().collect(Collectors.groupingBy(
                project -> departmentName(departmentMap, project.departmentId()),
                LinkedHashMap::new,
                Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
        ));
    }

    private Map<String, Integer> monthlyProjectCounts(List<Project> values) {
        return values.stream()
                .filter(project -> project.plannedStartDate() != null || project.createdAt() != null)
                .collect(Collectors.groupingBy(
                        project -> YearMonth.from(project.plannedStartDate() != null
                                ? project.plannedStartDate() : project.createdAt().toLocalDate()).toString(),
                        java.util.TreeMap::new,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));
    }

    private List<StatisticsVO.OverdueTaskDetails> overdueTasks(
            List<ProjectTask> values,
            Map<Long, Project> projectMap,
            Map<Long, ManagedUser> userMap
    ) {
        return values.stream()
                .filter(task -> task.plannedEndDate() != null)
                .filter(task -> task.plannedEndDate().isBefore(LocalDate.now()))
                .filter(task -> task.status() != TaskStatus.COMPLETED)
                .filter(task -> task.status() != TaskStatus.CANCELLED)
                .sorted(java.util.Comparator.comparing(ProjectTask::plannedEndDate))
                .map(task -> new StatisticsVO.OverdueTaskDetails(
                        task.id().toString(), task.title(), task.projectId().toString(),
                        projectName(projectMap, task.projectId()),
                        task.assigneeId() == null ? "未分配" : userName(userMap, task.assigneeId()),
                        task.plannedEndDate()
                ))
                .toList();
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

    private String departmentName(Map<Long, Department> departmentMap, Long departmentId) {
        Department department = departmentMap.get(departmentId);
        return department == null ? "未知部门" : department.name();
    }

    private String projectName(Map<Long, Project> projectMap, Long projectId) {
        Project project = projectMap.get(projectId);
        return project == null ? "未知项目" : project.name();
    }
}
