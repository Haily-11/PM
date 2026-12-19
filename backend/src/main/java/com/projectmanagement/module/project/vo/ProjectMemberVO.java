package com.projectmanagement.module.project.vo;

import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.project.entity.ProjectMember;
import com.projectmanagement.module.user.entity.ManagedUser;

import java.time.LocalDateTime;

/** 项目成员接口响应。 */
public record ProjectMemberVO(
        String id,
        String userId,
        String account,
        String displayName,
        UserRole role,
        String memberRole,
        LocalDateTime joinedAt,
        boolean enabled
) {

    public static ProjectMemberVO from(ProjectMember member, ManagedUser user) {
        return new ProjectMemberVO(
                member.id().toString(),
                user.id().toString(),
                user.account(),
                user.displayName(),
                user.role(),
                member.memberRole(),
                member.joinedAt(),
                member.enabled() && user.enabled()
        );
    }
}
