package com.projectmanagement.module.project.dto;

import com.projectmanagement.module.project.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeTaskStatusRequest(@NotNull TaskStatus status) {
}
