package com.projectmanagement.service;

import com.projectmanagement.module.project.entity.ProjectTask;

import java.util.List;
import java.util.Optional;

public interface ProjectTaskRepository {

    ProjectTask create(ProjectTask task);

    List<ProjectTask> findByProjectId(Long projectId);

    List<ProjectTask> findAll();

    Optional<ProjectTask> findById(Long id);

    ProjectTask save(ProjectTask task);

    void disableById(Long id);
}
