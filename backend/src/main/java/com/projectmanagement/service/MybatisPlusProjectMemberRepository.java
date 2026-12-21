package com.projectmanagement.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.projectmanagement.mapper.ProjectMemberMapper;
import com.projectmanagement.module.project.entity.ProjectMember;
import com.projectmanagement.module.project.entity.ProjectMemberEntity;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class MybatisPlusProjectMemberRepository implements ProjectMemberRepository {

    private final ProjectMemberMapper mapper;

    public MybatisPlusProjectMemberRepository(ProjectMemberMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public ProjectMember create(
            Long projectId,
            Long userId,
            String memberRole,
            BigDecimal plannedAllocation,
            String remark
    ) {
        ProjectMemberEntity entity = new ProjectMemberEntity(
                null,
                projectId,
                userId,
                memberRole,
                LocalDateTime.now(),
                null,
                plannedAllocation,
                remark,
                true
        );
        mapper.insert(entity);
        return toDomain(entity);
    }

    @Override
    public List<ProjectMember> findByProjectId(Long projectId) {
        return mapper.selectList(Wrappers.<ProjectMemberEntity>lambdaQuery()
                        .eq(ProjectMemberEntity::getProjectId, projectId)
                        .eq(ProjectMemberEntity::getEnabled, true)
                        .orderByAsc(ProjectMemberEntity::getId)).stream()
                .map(MybatisPlusProjectMemberRepository::toDomain)
                .toList();
    }

    @Override
    public List<Long> findProjectIdsByUserId(Long userId) {
        return mapper.selectObjs(Wrappers.<ProjectMemberEntity>lambdaQuery()
                        .select(ProjectMemberEntity::getProjectId)
                        .eq(ProjectMemberEntity::getUserId, userId)
                        .eq(ProjectMemberEntity::getEnabled, true))
                .stream()
                .map(value -> Long.valueOf(value.toString()))
                .toList();
    }

    @Override
    public Optional<ProjectMember> findByProjectIdAndUserId(Long projectId, Long userId) {
        return Optional.ofNullable(mapper.selectOne(Wrappers.<ProjectMemberEntity>lambdaQuery()
                        .eq(ProjectMemberEntity::getProjectId, projectId)
                        .eq(ProjectMemberEntity::getUserId, userId)))
                .map(MybatisPlusProjectMemberRepository::toDomain);
    }

    @Override
    public void disableByProjectIdAndUserId(Long projectId, Long userId) {
        mapper.update(null, Wrappers.<ProjectMemberEntity>lambdaUpdate()
                .eq(ProjectMemberEntity::getProjectId, projectId)
                .eq(ProjectMemberEntity::getUserId, userId)
                .set(ProjectMemberEntity::getEnabled, false)
                .set(ProjectMemberEntity::getExitTime, LocalDateTime.now()));
    }

    @Override
    public ProjectMember enableByProjectIdAndUserId(
            Long projectId,
            Long userId,
            String memberRole,
            BigDecimal plannedAllocation,
            String remark
    ) {
        mapper.update(null, Wrappers.<ProjectMemberEntity>lambdaUpdate()
                .eq(ProjectMemberEntity::getProjectId, projectId)
                .eq(ProjectMemberEntity::getUserId, userId)
                .set(ProjectMemberEntity::getMemberRole, memberRole)
                .set(ProjectMemberEntity::getJoinedAt, LocalDateTime.now())
                .set(ProjectMemberEntity::getExitTime, null)
                .set(ProjectMemberEntity::getPlannedAllocation, plannedAllocation)
                .set(ProjectMemberEntity::getRemark, remark)
                .set(ProjectMemberEntity::getEnabled, true));
        return findByProjectIdAndUserId(projectId, userId).orElseThrow();
    }

    private static ProjectMember toDomain(ProjectMemberEntity entity) {
        return new ProjectMember(
                entity.getId(),
                entity.getProjectId(),
                entity.getUserId(),
                entity.getMemberRole(),
                entity.getJoinedAt(),
                entity.getExitTime(),
                entity.getPlannedAllocation(),
                entity.getRemark(),
                Boolean.TRUE.equals(entity.getEnabled())
        );
    }
}
