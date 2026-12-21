package com.projectmanagement.service;

import com.projectmanagement.module.project.entity.ProjectMember;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProjectMemberRepository {

    ProjectMember create(
            Long projectId,
            Long userId,
            String memberRole,
            BigDecimal plannedAllocation,
            String remark
    );

    List<ProjectMember> findByProjectId(Long projectId);

    List<Long> findProjectIdsByUserId(Long userId);

    Optional<ProjectMember> findByProjectIdAndUserId(Long projectId, Long userId);

    void disableByProjectIdAndUserId(Long projectId, Long userId);

    ProjectMember enableByProjectIdAndUserId(
            Long projectId,
            Long userId,
            String memberRole,
            BigDecimal plannedAllocation,
            String remark
    );
}
