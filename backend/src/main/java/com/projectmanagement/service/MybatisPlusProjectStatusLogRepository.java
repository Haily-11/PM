package com.projectmanagement.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.projectmanagement.module.project.entity.ProjectStatus;
import com.projectmanagement.module.project.entity.ProjectStatusLog;
import com.projectmanagement.module.project.entity.ProjectStatusLogEntity;
import com.projectmanagement.mapper.ProjectStatusLogMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class MybatisPlusProjectStatusLogRepository implements ProjectStatusLogRepository {

    private final ProjectStatusLogMapper mapper;

    public MybatisPlusProjectStatusLogRepository(ProjectStatusLogMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public ProjectStatusLog create(
            Long projectId,
            ProjectStatus oldStatus,
            ProjectStatus newStatus,
            Long operatorId,
            LocalDateTime changedAt,
            String note
    ) {
        ProjectStatusLogEntity entity = new ProjectStatusLogEntity(
                null,
                projectId,
                oldStatus.name(),
                newStatus.name(),
                operatorId,
                changedAt,
                note == null ? "" : note
        );
        mapper.insert(entity);
        return toDomain(entity);
    }

    @Override
    public List<ProjectStatusLog> findByProjectId(Long projectId) {
        return mapper.selectList(Wrappers.<ProjectStatusLogEntity>lambdaQuery()
                        .eq(ProjectStatusLogEntity::getProjectId, projectId)
                        .orderByAsc(ProjectStatusLogEntity::getId)).stream()
                .map(MybatisPlusProjectStatusLogRepository::toDomain)
                .toList();
    }

    private static ProjectStatusLog toDomain(ProjectStatusLogEntity entity) {
        return new ProjectStatusLog(
                entity.getId(),
                entity.getProjectId(),
                ProjectStatus.valueOf(entity.getOldStatus()),
                ProjectStatus.valueOf(entity.getNewStatus()),
                entity.getOperatorId(),
                entity.getChangedAt(),
                entity.getNote()
        );
    }
}
