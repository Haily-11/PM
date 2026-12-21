package com.projectmanagement.module.project.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 项目成员领域对象。 */
public record ProjectMember(
        Long id,
        Long projectId,
        Long userId,
        String memberRole,
        LocalDateTime joinedAt,
        LocalDateTime exitTime,
        BigDecimal plannedAllocation,
        String remark,
        boolean enabled
) {
}
