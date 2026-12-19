package com.projectmanagement.service;

import com.projectmanagement.module.project.entity.Project;
import com.projectmanagement.module.project.entity.ProjectPriority;
import com.projectmanagement.module.project.entity.ProjectStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class InMemoryProjectRepository implements ProjectRepository {

    private final Map<Long, Project> projects = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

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
        long id = sequence.incrementAndGet();
        Project project = new Project(
                id,
                projectCode,
                name,
                summary,
                departmentId,
                ownerId,
                priority,
                plannedStartDate,
                plannedEndDate,
                null,
                null,
                budget,
                status,
                0,
                LocalDateTime.now()
        );
        projects.put(id, project);
        return project;
    }

    @Override
    public List<Project> findAll() {
        return projects.values().stream()
                .sorted(Comparator.comparing(Project::id))
                .toList();
    }

    @Override
    public Optional<Project> findById(Long id) {
        return Optional.ofNullable(projects.get(id));
    }

    @Override
    public Project save(Project project) {
        projects.put(project.id(), project);
        return project;
    }

    @Override
    public void updateOverallProgress(Long projectId, int overallProgress) {
        projects.computeIfPresent(projectId,
                (id, project) -> project.withOverallProgress(overallProgress));
    }

    @Override
    public boolean existsByProjectCode(String projectCode) {
        return projects.values().stream()
                .anyMatch(project -> project.projectCode().equalsIgnoreCase(projectCode));
    }

    @Override
    public boolean existsByProjectCodeAndIdNot(String projectCode, Long id) {
        return projects.values().stream()
                .anyMatch(project -> !project.id().equals(id)
                        && project.projectCode().equalsIgnoreCase(projectCode));
    }
}
