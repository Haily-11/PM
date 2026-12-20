package com.projectmanagement.module.project.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ChangeTaskProgressRequest(
        @NotNull @Min(0) @Max(100) Integer progress,
        String description
) {
}
