package com.projectmanagement.module.auth.entity;

public record UserAccount(
        Long id,
        String account,
        String passwordHash,
        String displayName,
        UserRole role,
        boolean enabled
) {
}
