package com.projectmanagement.service;

import com.projectmanagement.module.project.entity.ProjectStatus;
import com.projectmanagement.module.project.entity.ProjectStatusLog;

import java.time.LocalDateTime;
import java.util.List;

public interface ProjectStatusLogRepository {

    ProjectStatusLog create(
            Long projectId,
            ProjectStatus oldStatus,
            ProjectStatus newStatus,
            Long operatorId,
            LocalDateTime changedAt,
            String note
    );

    List<ProjectStatusLog> findByProjectId(Long projectId);
}
