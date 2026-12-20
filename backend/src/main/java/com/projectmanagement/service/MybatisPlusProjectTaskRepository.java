package com.projectmanagement.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.projectmanagement.mapper.ProjectTaskMapper;
import com.projectmanagement.module.project.entity.ProjectTask;
import com.projectmanagement.module.project.entity.ProjectTaskEntity;
import com.projectmanagement.module.project.entity.TaskPriority;
import com.projectmanagement.module.project.entity.TaskStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

@Repository
public class MybatisPlusProjectTaskRepository implements ProjectTaskRepository {

    private final ProjectTaskMapper mapper;

    public MybatisPlusProjectTaskRepository(ProjectTaskMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public ProjectTask create(ProjectTask task) {
        ProjectTaskEntity entity = toEntity(task);
        mapper.insert(entity);
        return toDomain(entity);
    }

    @Override
    public List<ProjectTask> findByProjectId(Long projectId) {
        return mapper.selectList(Wrappers.<ProjectTaskEntity>lambdaQuery()
                        .eq(ProjectTaskEntity::getProjectId, projectId)
                        .orderByAsc(ProjectTaskEntity::getId)).stream()
                .map(MybatisPlusProjectTaskRepository::toDomain)
                .toList();
    }

    @Override
    public List<ProjectTask> findAll() {
        return mapper.selectList(Wrappers.<ProjectTaskEntity>lambdaQuery()
                        .orderByAsc(ProjectTaskEntity::getId)).stream()
                .map(MybatisPlusProjectTaskRepository::toDomain)
                .toList();
    }

    @Override
    public Optional<ProjectTask> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id))
                .map(MybatisPlusProjectTaskRepository::toDomain);
    }

    @Override
    public ProjectTask save(ProjectTask task) {
        mapper.updateById(toEntity(task));
        return task;
    }

    @Override
    public void disableById(Long id) {
        mapper.update(null, Wrappers.<ProjectTaskEntity>lambdaUpdate()
                .eq(ProjectTaskEntity::getId, id)
                .set(ProjectTaskEntity::getStatus, TaskStatus.CANCELLED.name())
                .set(ProjectTaskEntity::getUpdatedAt, LocalDateTime.now()));
    }

    private static ProjectTask toDomain(ProjectTaskEntity entity) {
        return new ProjectTask(
                entity.getId(),
                entity.getProjectId(),
                entity.getAssigneeId(),
                entity.getTitle(),
                entity.getDescription(),
                TaskPriority.valueOf(entity.getPriority()),
                TaskStatus.valueOf(entity.getStatus()),
                entity.getProgress(),
                entity.getPlannedStartDate(),
                entity.getPlannedEndDate(),
                entity.getActualStartDate(),
                entity.getActualEndDate(),
                entity.getCreatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getStageId(),
                null,
                entity.getWeight()
        );
    }

    private static ProjectTaskEntity toEntity(ProjectTask task) {
        return new ProjectTaskEntity(
                task.id(),
                task.projectId(),
                task.stageId(),
                task.assigneeId(),
                task.title(),
                task.description(),
                task.priority().name(),
                task.status().name(),
                task.progress(),
                task.plannedStartDate(),
                task.plannedEndDate(),
                task.actualStartDate(),
                task.actualEndDate(),
                task.createdBy(),
                task.createdAt(),
                task.updatedAt(),
                task.weight()
        );
    }
}
