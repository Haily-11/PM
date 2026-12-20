package com.projectmanagement.service;

import com.projectmanagement.exception.DuplicateProjectMemberException;
import com.projectmanagement.exception.ForbiddenProjectOperationException;
import com.projectmanagement.exception.InvalidProjectDataException;
import com.projectmanagement.exception.ProjectNotFoundException;
import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.project.entity.Project;
import com.projectmanagement.module.project.entity.ProjectMember;
import com.projectmanagement.module.user.entity.ManagedUser;

import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class ProjectMemberService {

    private final ProjectRepository projects;
    private final ProjectMemberRepository members;
    private final UserAdministrationRepository users;

    public ProjectMemberService(
            ProjectRepository projects,
            ProjectMemberRepository members,
            UserAdministrationRepository users
    ) {
        this.projects = projects;
        this.members = members;
        this.users = users;
    }

    public List<MemberDetails> findAll(Long projectId, Long currentUserId, UserRole currentRole) {
        Project project = project(projectId);
        requireProjectAccess(project, currentUserId, currentRole);
        Map<Long, ManagedUser> userMap = users.findAll("").stream()
                .collect(Collectors.toMap(ManagedUser::id, Function.identity()));
        return members.findByProjectId(projectId).stream()
                .map(member -> new MemberDetails(member, requiredUser(userMap, member.userId())))
                .toList();
    }

    public List<ManagedUser> findCandidates(Long projectId, Long currentUserId, UserRole currentRole) {
        Project project = project(projectId);
        requireProjectManager(project, currentUserId, currentRole);
        Set<Long> existingUserIds = members.findByProjectId(projectId).stream()
                .map(ProjectMember::userId)
                .collect(Collectors.toSet());
        return users.findAll("").stream()
                .filter(ManagedUser::enabled)
                .filter(user -> user.role() == UserRole.PROJECT_MEMBER)
                .filter(user -> !existingUserIds.contains(user.id()))
                .toList();
    }

    public MemberDetails add(
            Long projectId,
            Long userId,
            Long currentUserId,
            UserRole currentRole
    ) {
        Project project = project(projectId);
        requireProjectManager(project, currentUserId, currentRole);
        ManagedUser user = users.findById(userId)
                .filter(ManagedUser::enabled)
                .orElseThrow(() -> new InvalidProjectDataException("用户不存在或已停用"));
        if (user.role() != UserRole.PROJECT_MEMBER) {
            throw new InvalidProjectDataException("只能添加项目成员角色的用户");
        }
        java.util.Optional<ProjectMember> existing = members.findByProjectIdAndUserId(projectId, userId);
        if (existing.isPresent() && !existing.get().enabled()) {
            return new MemberDetails(members.enableByProjectIdAndUserId(projectId, userId), user);
        }
        if (existing.isPresent()) {
            throw new DuplicateProjectMemberException();
        }
        return new MemberDetails(members.create(projectId, userId, "MEMBER"), user);
    }

    public void remove(
            Long projectId,
            Long userId,
            Long currentUserId,
            UserRole currentRole
    ) {
        Project project = project(projectId);
        requireProjectManager(project, currentUserId, currentRole);
        if (members.findByProjectIdAndUserId(projectId, userId).isEmpty()) {
            throw new InvalidProjectDataException("该用户不是项目成员");
        }
        members.disableByProjectIdAndUserId(projectId, userId);
    }

    private Project project(Long projectId) {
        return projects.findById(projectId).orElseThrow(ProjectNotFoundException::new);
    }

    private void requireProjectAccess(Project project, Long currentUserId, UserRole currentRole) {
        if (currentRole == UserRole.ADMIN || project.ownerId().equals(currentUserId)) {
            return;
        }
        boolean member = members.findByProjectIdAndUserId(project.id(), currentUserId)
                .map(ProjectMember::enabled)
                .orElse(false);
        if (!member) {
            throw new ForbiddenProjectOperationException();
        }
    }

    private void requireProjectManager(Project project, Long currentUserId, UserRole currentRole) {
        if (currentRole != UserRole.ADMIN
                && !project.ownerId().equals(currentUserId)) {
            throw new ForbiddenProjectOperationException();
        }
    }

    private ManagedUser requiredUser(Map<Long, ManagedUser> users, Long userId) {
        ManagedUser user = users.get(userId);
        if (user == null) {
            throw new InvalidProjectDataException("项目成员用户不存在");
        }
        return user;
    }

    public record MemberDetails(ProjectMember member, ManagedUser user) {
    }
}
