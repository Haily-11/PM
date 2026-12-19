package com.projectmanagement.service;

import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.department.entity.Department;
import com.projectmanagement.module.project.entity.Project;
import com.projectmanagement.module.project.entity.ProjectPriority;
import com.projectmanagement.module.project.entity.ProjectStatus;
import com.projectmanagement.module.project.entity.ProjectStatusLog;
import com.projectmanagement.module.user.entity.ManagedUser;
import com.projectmanagement.exception.DuplicateProjectCodeException;
import com.projectmanagement.exception.ForbiddenProjectOperationException;
import com.projectmanagement.exception.InvalidProjectDataException;
import com.projectmanagement.exception.ProjectNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ProjectService {

    private final ProjectRepository projects;
    private final ProjectStatusLogRepository statusLogs;
    private final DepartmentRepository departments;
    private final UserAdministrationRepository users;
    private final ProjectMemberRepository members;

    public ProjectService(
            ProjectRepository projects,
            ProjectStatusLogRepository statusLogs,
            DepartmentRepository departments,
            UserAdministrationRepository users,
            ProjectMemberRepository members
    ) {
        this.projects = projects;
        this.statusLogs = statusLogs;
        this.departments = departments;
        this.users = users;
        this.members = members;
    }

    public ProjectDetails create(
            Long currentUserId,
            UserRole currentRole,
            String projectCode,
            String name,
            String summary,
            Long departmentId,
            ProjectPriority priority,
            LocalDate plannedStartDate,
            LocalDate plannedEndDate,
            BigDecimal budget,
            ProjectStatus status
    ) {
        requireProjectManager(currentRole);
        String normalizedCode = requiredText(projectCode, "项目编号不能为空");
        String normalizedName = requiredText(name, "项目名称不能为空");
        validateDates(plannedStartDate, plannedEndDate, null, null);
        validateBudget(budget);
        if (projects.existsByProjectCode(normalizedCode)) {
            throw new DuplicateProjectCodeException();
        }

        Department department = activeDepartment(departmentId);
        ManagedUser owner = activeProjectManager(currentUserId);
        Project project = projects.create(
                normalizedCode,
                normalizedName,
                optionalText(summary),
                department.id(),
                owner.id(),
                priority == null ? ProjectPriority.NORMAL : priority,
                plannedStartDate,
                plannedEndDate,
                budget,
                status == null ? ProjectStatus.NOT_STARTED : status
        );
        return new ProjectDetails(project, department.name(), owner.displayName());
    }

    public List<ProjectDetails> findAll(
            Long currentUserId,
            UserRole currentRole,
            String keyword,
            ProjectStatus status,
            Long departmentId,
            Long ownerId,
            LocalDate plannedStartFrom,
            LocalDate plannedEndTo
    ) {
        String normalizedKeyword = keyword == null ? "" : keyword.trim().toLowerCase();
        Map<Long, Department> departmentMap = departments.findAll("").stream()
                .collect(Collectors.toMap(Department::id, Function.identity()));
        Map<Long, ManagedUser> userMap = users.findAll("").stream()
                .collect(Collectors.toMap(ManagedUser::id, Function.identity()));
        Set<Long> memberProjectIds = currentRole == UserRole.ADMIN
                ? Set.of()
                : new HashSet<>(members.findProjectIdsByUserId(currentUserId));

        return projects.findAll().stream()
                .filter(project -> canView(project, currentUserId, currentRole, memberProjectIds))
                .filter(project -> normalizedKeyword.isEmpty()
                        || project.projectCode().toLowerCase().contains(normalizedKeyword)
                        || project.name().toLowerCase().contains(normalizedKeyword))
                .filter(project -> status == null || project.status() == status)
                .filter(project -> departmentId == null
                        || project.departmentId().equals(departmentId))
                .filter(project -> ownerId == null || project.ownerId().equals(ownerId))
                .filter(project -> plannedStartFrom == null
                        || !project.plannedStartDate().isBefore(plannedStartFrom))
                .filter(project -> plannedEndTo == null
                        || !project.plannedEndDate().isAfter(plannedEndTo))
                .map(project -> new ProjectDetails(
                        project,
                        departmentMap.get(project.departmentId()).name(),
                        userMap.get(project.ownerId()).displayName()
                ))
                .toList();
    }

    public ProjectDetails findById(Long id, Long currentUserId, UserRole currentRole) {
        Project project = projects.findById(id).orElseThrow(ProjectNotFoundException::new);
        Set<Long> memberProjectIds = new HashSet<>(members.findProjectIdsByUserId(currentUserId));
        if (!canView(project, currentUserId, currentRole, memberProjectIds)) {
            throw new ForbiddenProjectOperationException();
        }
        Department department = departments.findById(project.departmentId())
                .orElseThrow(() -> new InvalidProjectDataException("项目所属部门不存在"));
        ManagedUser owner = users.findById(project.ownerId())
                .orElseThrow(() -> new InvalidProjectDataException("项目负责人不存在"));
        return new ProjectDetails(project, department.name(), owner.displayName());
    }

    @Transactional
    public ProjectDetails update(
            Long id,
            Long currentUserId,
            UserRole currentRole,
            String projectCode,
            String name,
            String summary,
            Long departmentId,
            ProjectPriority priority,
            LocalDate plannedStartDate,
            LocalDate plannedEndDate,
            LocalDate actualStartDate,
            LocalDate actualEndDate,
            BigDecimal budget,
            ProjectStatus status,
            String statusChangeNote
    ) {
        requireProjectManager(currentRole);
        Project project = projects.findById(id).orElseThrow(ProjectNotFoundException::new);
        if (!project.ownerId().equals(currentUserId)) {
            throw new ForbiddenProjectOperationException();
        }

        String normalizedCode = requiredText(projectCode, "项目编号不能为空");
        String normalizedName = requiredText(name, "项目名称不能为空");
        validateDates(plannedStartDate, plannedEndDate, actualStartDate, actualEndDate);
        validateBudget(budget);
        if (projects.existsByProjectCodeAndIdNot(normalizedCode, id)) {
            throw new DuplicateProjectCodeException();
        }
        Department department = activeDepartment(departmentId);
        ProjectStatus oldStatus = project.status();
        ProjectStatus newStatus = status == null ? oldStatus : status;
        Project saved = projects.save(project.withDetails(
                normalizedCode,
                normalizedName,
                optionalText(summary),
                department.id(),
                priority == null ? ProjectPriority.NORMAL : priority,
                plannedStartDate,
                plannedEndDate,
                actualStartDate,
                actualEndDate,
                budget,
                newStatus
        ));
        if (oldStatus != newStatus) {
            statusLogs.create(
                    project.id(),
                    oldStatus,
                    newStatus,
                    currentUserId,
                    LocalDateTime.now(),
                    optionalText(statusChangeNote)
            );
        }
        ManagedUser owner = users.findById(saved.ownerId())
                .orElseThrow(() -> new InvalidProjectDataException("项目负责人不存在"));
        return new ProjectDetails(saved, department.name(), owner.displayName());
    }

    public List<ProjectStatusHistory> findStatusHistory(
            Long projectId,
            Long currentUserId,
            UserRole currentRole
    ) {
        Project project = projects.findById(projectId).orElseThrow(ProjectNotFoundException::new);
        Set<Long> memberProjectIds = new HashSet<>(members.findProjectIdsByUserId(currentUserId));
        if (!canView(project, currentUserId, currentRole, memberProjectIds)) {
            throw new ForbiddenProjectOperationException();
        }
        Map<Long, ManagedUser> userMap = users.findAll("").stream()
                .collect(Collectors.toMap(ManagedUser::id, Function.identity()));
        return statusLogs.findByProjectId(projectId).stream()
                .map(statusLog -> {
                    ManagedUser operator = userMap.get(statusLog.operatorId());
                    if (operator == null) {
                        throw new InvalidProjectDataException("状态变更操作人不存在");
                    }
                    return new ProjectStatusHistory(statusLog, operator.displayName());
                })
                .toList();
    }

    private boolean canView(
            Project project,
            Long currentUserId,
            UserRole currentRole,
            Set<Long> memberProjectIds
    ) {
        return currentRole == UserRole.ADMIN
                || currentRole == UserRole.PROJECT_MANAGER
                && project.ownerId().equals(currentUserId)
                || memberProjectIds.contains(project.id());
    }

    private void requireProjectManager(UserRole currentRole) {
        if (currentRole != UserRole.PROJECT_MANAGER) {
            throw new ForbiddenProjectOperationException();
        }
    }

    private Department activeDepartment(Long departmentId) {
        if (departmentId == null) {
            throw new InvalidProjectDataException("所属部门不能为空");
        }
        return departments.findById(departmentId)
                .filter(Department::enabled)
                .orElseThrow(() -> new InvalidProjectDataException("所属部门不存在或已停用"));
    }

    private ManagedUser activeProjectManager(Long userId) {
        return users.findById(userId)
                .filter(ManagedUser::enabled)
                .filter(user -> user.role() == UserRole.PROJECT_MANAGER)
                .orElseThrow(ForbiddenProjectOperationException::new);
    }

    private void validateDates(
            LocalDate plannedStartDate,
            LocalDate plannedEndDate,
            LocalDate actualStartDate,
            LocalDate actualEndDate
    ) {
        if (plannedStartDate == null || plannedEndDate == null) {
            throw new InvalidProjectDataException("计划开始时间和计划结束时间不能为空");
        }
        if (plannedStartDate.isAfter(plannedEndDate)) {
            throw new InvalidProjectDataException("计划开始时间不能晚于计划结束时间");
        }
        if (actualStartDate != null && actualEndDate != null
                && actualStartDate.isAfter(actualEndDate)) {
            throw new InvalidProjectDataException("实际开始时间不能晚于实际结束时间");
        }
    }

    private void validateBudget(BigDecimal budget) {
        if (budget != null && budget.signum() < 0) {
            throw new InvalidProjectDataException("项目预算不能小于0");
        }
    }

    private String requiredText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidProjectDataException(message);
        }
        return value.trim();
    }

    private String optionalText(String value) {
        return value == null ? "" : value.trim();
    }

    public record ProjectDetails(
            Project project,
            String departmentName,
            String ownerName
    ) {
    }

    public record ProjectStatusHistory(
            ProjectStatusLog statusLog,
            String operatorName
    ) {
    }
}
