package com.projectmanagement.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.projectmanagement.mapper.TaskProgressMapper;
import com.projectmanagement.module.project.entity.TaskProgress;
import com.projectmanagement.module.project.entity.TaskProgressEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MybatisPlusTaskProgressRepository implements TaskProgressRepository {

    private final TaskProgressMapper mapper;

    public MybatisPlusTaskProgressRepository(TaskProgressMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public TaskProgress create(TaskProgress progress) {
        TaskProgressEntity entity = toEntity(progress);
        mapper.insert(entity);
        return toDomain(entity);
    }

    @Override
    public List<TaskProgress> findAll() {
        return mapper.selectList(Wrappers.<TaskProgressEntity>lambdaQuery()
                        .orderByDesc(TaskProgressEntity::getRecordedAt)
                        .orderByDesc(TaskProgressEntity::getId)).stream()
                .map(MybatisPlusTaskProgressRepository::toDomain)
                .toList();
    }

    @Override
    public List<TaskProgress> findByTaskId(Long taskId) {
        return mapper.selectList(Wrappers.<TaskProgressEntity>lambdaQuery()
                        .eq(TaskProgressEntity::getTaskId, taskId)
                        .orderByDesc(TaskProgressEntity::getRecordedAt)
                        .orderByDesc(TaskProgressEntity::getId)).stream()
                .map(MybatisPlusTaskProgressRepository::toDomain)
                .toList();
    }

    private static TaskProgress toDomain(TaskProgressEntity entity) {
        return new TaskProgress(
                entity.getId(), entity.getTaskId(), entity.getProgress(),
                entity.getDescription(), entity.getRecordedBy(), entity.getRecordedAt()
        );
    }

    private static TaskProgressEntity toEntity(TaskProgress progress) {
        return new TaskProgressEntity(
                progress.id(), progress.taskId(), progress.progress(), progress.description(),
                progress.recordedBy(), progress.recordedAt()
        );
    }
}
