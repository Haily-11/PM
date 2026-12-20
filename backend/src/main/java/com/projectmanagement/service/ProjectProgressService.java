package com.projectmanagement.service;

import com.projectmanagement.module.project.entity.ProjectStage;
import com.projectmanagement.module.project.entity.ProjectTask;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** 统一计算阶段进度和项目总进度，供任务与阶段业务共同调用。 */
public final class ProjectProgressService {

    private final ProjectRepository projects;
    private final ProjectTaskRepository tasks;
    private final ProjectStageRepository stages;

    public ProjectProgressService(
            ProjectRepository projects,
            ProjectTaskRepository tasks,
            ProjectStageRepository stages
    ) {
        this.projects = projects;
        this.tasks = tasks;
        this.stages = stages;
    }

    public void recalculate(Long projectId) {
        List<ProjectTask> projectTasks = tasks.findByProjectId(projectId);
        List<ProjectStage> projectStages = stages.findByProjectId(projectId);
        if (projectStages.isEmpty()) {
            projects.updateOverallProgress(projectId, weightedTaskProgress(projectTasks));
            return;
        }

        java.util.Map<Long, List<ProjectTask>> tasksByStage = projectTasks.stream()
                .filter(task -> task.stageId() != null)
                .collect(java.util.stream.Collectors.groupingBy(ProjectTask::stageId));
        List<ProjectStage> recalculatedStages = projectStages.stream().map(stage -> {
            int stageProgress = tasksByStage.containsKey(stage.id())
                    ? weightedTaskProgress(tasksByStage.get(stage.id())) : stage.progress();
            if (stage.progress() == stageProgress) return stage;
            ProjectStage updated = new ProjectStage(
                    stage.id(), stage.projectId(), stage.stageName(), stage.stageOrder(),
                    stage.description(), stage.plannedStartDate(), stage.plannedEndDate(),
                    stage.actualStartDate(), stage.actualEndDate(), stage.weight(),
                    stageProgress, stage.status(), stage.createdAt(), LocalDateTime.now()
            );
            stages.save(updated);
            return updated;
        }).toList();
        projects.updateOverallProgress(projectId, weightedStageProgress(recalculatedStages));
    }

    private int weightedTaskProgress(List<ProjectTask> values) {
        if (values.isEmpty()) return 0;
        BigDecimal totalWeight = values.stream()
                .map(task -> task.weight() == null ? BigDecimal.ONE : task.weight())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalWeight.signum() == 0) {
            return (int) Math.round(values.stream().mapToInt(ProjectTask::progress).average().orElse(0));
        }
        BigDecimal weighted = values.stream()
                .map(task -> BigDecimal.valueOf(task.progress())
                        .multiply(task.weight() == null ? BigDecimal.ONE : task.weight()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return weighted.divide(totalWeight, 0, java.math.RoundingMode.HALF_UP).intValue();
    }

    private int weightedStageProgress(List<ProjectStage> values) {
        if (values.isEmpty()) return 0;
        BigDecimal totalWeight = values.stream()
                .map(stage -> stage.weight() == null ? BigDecimal.ZERO : stage.weight())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalWeight.signum() == 0) {
            return (int) Math.round(values.stream().mapToInt(ProjectStage::progress).average().orElse(0));
        }
        BigDecimal weighted = values.stream()
                .map(stage -> BigDecimal.valueOf(stage.progress())
                        .multiply(stage.weight() == null ? BigDecimal.ZERO : stage.weight()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return weighted.divide(totalWeight, 0, java.math.RoundingMode.HALF_UP).intValue();
    }
}
