package com.projectmanagement.module.department.entity;

public record Department(
        Long id,
        String code,
        String name,
        String description,
        boolean enabled
) {
    public Department withEnabled(boolean newEnabled) {
        return new Department(id, code, name, description, newEnabled);
    }

    public Department withDetails(String newCode, String newName, String newDescription) {
        return new Department(id, newCode, newName, newDescription, enabled);
    }
}
