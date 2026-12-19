package com.projectmanagement.service;

import com.projectmanagement.module.project.entity.ProjectStatus;
import com.projectmanagement.module.project.entity.ProjectStatusLog;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class InMemoryProjectStatusLogRepository implements ProjectStatusLogRepository {

    private final Map<Long, ProjectStatusLog> statusLogs = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public ProjectStatusLog create(
            Long projectId,
            ProjectStatus oldStatus,
            ProjectStatus newStatus,
            Long operatorId,
            LocalDateTime changedAt,
            String note
    ) {
        long id = sequence.incrementAndGet();
        ProjectStatusLog statusLog = new ProjectStatusLog(
                id,
                projectId,
                oldStatus,
                newStatus,
                operatorId,
                changedAt,
                note
        );
        statusLogs.put(id, statusLog);
        return statusLog;
    }

    @Override
    public List<ProjectStatusLog> findByProjectId(Long projectId) {
        return statusLogs.values().stream()
                .filter(statusLog -> statusLog.projectId().equals(projectId))
                .sorted(Comparator.comparing(ProjectStatusLog::id))
                .toList();
    }
}
