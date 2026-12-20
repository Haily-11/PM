package com.projectmanagement.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.projectmanagement.mapper.ProjectStageMapper;
import com.projectmanagement.module.project.entity.ProjectStage;
import com.projectmanagement.module.project.entity.ProjectStageEntity;
import com.projectmanagement.module.project.entity.ProjectStageStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MybatisPlusProjectStageRepository implements ProjectStageRepository {

    private final ProjectStageMapper mapper;

    public MybatisPlusProjectStageRepository(ProjectStageMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public List<ProjectStage> findAll() {
        return mapper.selectList(Wrappers.<ProjectStageEntity>lambdaQuery()
                        .orderByAsc(ProjectStageEntity::getProjectId)
                        .orderByAsc(ProjectStageEntity::getStageOrder)
                        .orderByAsc(ProjectStageEntity::getId)).stream()
                .map(MybatisPlusProjectStageRepository::toDomain)
                .toList();
    }

    @Override
    public List<ProjectStage> findByProjectId(Long projectId) {
        return mapper.selectList(Wrappers.<ProjectStageEntity>lambdaQuery()
                        .eq(ProjectStageEntity::getProjectId, projectId)
                        .orderByAsc(ProjectStageEntity::getStageOrder)
                        .orderByAsc(ProjectStageEntity::getId)).stream()
                .map(MybatisPlusProjectStageRepository::toDomain)
                .toList();
    }

    @Override
    public Optional<ProjectStage> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id))
                .map(MybatisPlusProjectStageRepository::toDomain);
    }

    @Override
    public ProjectStage create(ProjectStage stage) {
        ProjectStageEntity entity = toEntity(stage);
        mapper.insert(entity);
        return toDomain(entity);
    }

    @Override
    public ProjectStage save(ProjectStage stage) {
        mapper.updateById(toEntity(stage));
        return stage;
    }

    private static ProjectStage toDomain(ProjectStageEntity entity) {
        return new ProjectStage(
                entity.getId(), entity.getProjectId(), entity.getStageName(), entity.getStageOrder(),
                entity.getDescription(), entity.getPlannedStartDate(), entity.getPlannedEndDate(),
                entity.getActualStartDate(), entity.getActualEndDate(), entity.getWeight(),
                entity.getProgress(), ProjectStageStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt(), entity.getUpdatedAt()
        );
    }

    private static ProjectStageEntity toEntity(ProjectStage stage) {
        return new ProjectStageEntity(
                stage.id(), stage.projectId(), stage.stageName(), stage.stageOrder(), stage.description(),
                stage.plannedStartDate(), stage.plannedEndDate(), stage.actualStartDate(),
                stage.actualEndDate(), stage.weight(), stage.progress(), stage.status().name(),
                stage.createdAt(), stage.updatedAt()
        );
    }
}
