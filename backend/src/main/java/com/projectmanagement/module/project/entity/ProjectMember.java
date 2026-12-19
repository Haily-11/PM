package com.projectmanagement.module.project.entity;

import java.time.LocalDateTime;

/** 项目成员领域对象。 */
public record ProjectMember(
        Long id,
        Long projectId,
        Long userId,
        String memberRole,
        LocalDateTime joinedAt,
        boolean enabled
) {
}
