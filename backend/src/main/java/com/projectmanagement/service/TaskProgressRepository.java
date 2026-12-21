package com.projectmanagement.service;

import com.projectmanagement.module.project.entity.TaskProgress;

import java.util.List;

public interface TaskProgressRepository {

    TaskProgress create(TaskProgress progress);

    List<TaskProgress> findAll();

    List<TaskProgress> findByTaskId(Long taskId);
}
