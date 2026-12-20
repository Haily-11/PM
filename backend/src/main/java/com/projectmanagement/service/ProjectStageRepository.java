package com.projectmanagement.service;

import com.projectmanagement.module.project.entity.ProjectStage;

import java.util.List;
import java.util.Optional;

public interface ProjectStageRepository {

    List<ProjectStage> findAll();

    List<ProjectStage> findByProjectId(Long projectId);

    Optional<ProjectStage> findById(Long id);

    ProjectStage create(ProjectStage stage);

    ProjectStage save(ProjectStage stage);
}
