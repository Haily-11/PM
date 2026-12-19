package com.projectmanagement.service;

import com.projectmanagement.module.project.entity.Project;
import com.projectmanagement.module.project.entity.ProjectPriority;
import com.projectmanagement.module.project.entity.ProjectStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ProjectRepository {

    Project create(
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
    );

    List<Project> findAll();

    Optional<Project> findById(Long id);

    Project save(Project project);

    void updateOverallProgress(Long projectId, int overallProgress);

    boolean existsByProjectCode(String projectCode);

    boolean existsByProjectCodeAndIdNot(String projectCode, Long id);
}
