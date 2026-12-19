package com.projectmanagement.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.projectmanagement.module.project.entity.Project;
import com.projectmanagement.module.project.entity.ProjectEntity;
import com.projectmanagement.module.project.entity.ProjectPriority;
import com.projectmanagement.module.project.entity.ProjectStatus;
import com.projectmanagement.mapper.ProjectMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class MybatisPlusProjectRepository implements ProjectRepository {

    private final ProjectMapper mapper;

    public MybatisPlusProjectRepository(ProjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Project create(
            String projectCode,
            String name,
            String summary,
            Long departmentId,
            Long ownerId,
            ProjectPriority priority,
            LocalDate plannedStartDate,
            LocalDate plannedEndDate,
            BigDecimal budget,
            ProjectStatus status
    ) {
        ProjectEntity entity = new ProjectEntity(
                null,
                projectCode,
                name,
                summary,
                departmentId,
                ownerId,
                priority.name(),
                plannedStartDate,
                plannedEndDate,
                null,
                null,
                budget,
                status.name(),
                0,
                LocalDateTime.now()
        );
        mapper.insert(entity);
        return toDomain(entity);
    }

    @Override
    public List<Project> findAll() {
        return mapper.selectList(Wrappers.<ProjectEntity>lambdaQuery()
                        .orderByAsc(ProjectEntity::getId)).stream()
                .map(MybatisPlusProjectRepository::toDomain)
                .toList();
    }

    @Override
    public Optional<Project> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id))
                .map(MybatisPlusProjectRepository::toDomain);
    }

    @Override
    public Project save(Project project) {
        mapper.updateById(toEntity(project));
        return project;
    }

    @Override
    public void updateOverallProgress(Long projectId, int overallProgress) {
        mapper.update(null, Wrappers.<ProjectEntity>lambdaUpdate()
                .set(ProjectEntity::getOverallProgress, overallProgress)
                .eq(ProjectEntity::getId, projectId));
    }

    @Override
    public boolean existsByProjectCode(String projectCode) {
        return mapper.selectCount(Wrappers.<ProjectEntity>lambdaQuery()
                .eq(ProjectEntity::getProjectCode, projectCode)) > 0;
    }

    @Override
    public boolean existsByProjectCodeAndIdNot(String projectCode, Long id) {
        return mapper.selectCount(Wrappers.<ProjectEntity>lambdaQuery()
                .eq(ProjectEntity::getProjectCode, projectCode)
                .ne(ProjectEntity::getId, id)) > 0;
    }

    private static Project toDomain(ProjectEntity entity) {
        return new Project(
                entity.getId(),
                entity.getProjectCode(),
                entity.getName(),
                entity.getSummary(),
                entity.getDepartmentId(),
                entity.getOwnerId(),
                ProjectPriority.valueOf(entity.getPriority()),
                entity.getPlannedStartDate(),
                entity.getPlannedEndDate(),
                entity.getActualStartDate(),
                entity.getActualEndDate(),
                entity.getBudget(),
                ProjectStatus.valueOf(entity.getStatus()),
                entity.getOverallProgress(),
                entity.getCreatedAt()
        );
    }

    private static ProjectEntity toEntity(Project project) {
        return new ProjectEntity(
                project.id(),
                project.projectCode(),
                project.name(),
                project.summary(),
                project.departmentId(),
                project.ownerId(),
                project.priority().name(),
                project.plannedStartDate(),
                project.plannedEndDate(),
                project.actualStartDate(),
                project.actualEndDate(),
                project.budget(),
                project.status().name(),
                project.overallProgress(),
                project.createdAt()
        );
    }
}
