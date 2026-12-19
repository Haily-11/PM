package com.projectmanagement.module.user.entity;

import com.projectmanagement.module.auth.entity.UserRole;

public record ManagedUser(
        Long id,
        String account,
        String passwordHash,
        String displayName,
        UserRole role,
        Long departmentId,
        String contact,
        boolean enabled
) {
    public ManagedUser withEnabled(boolean newEnabled) {
        return new ManagedUser(
                id,
                account,
                passwordHash,
                displayName,
                role,
                departmentId,
                contact,
                newEnabled
        );
    }

    public ManagedUser withDetails(
            String newDisplayName,
            UserRole newRole,
            Long newDepartmentId,
            String newContact
    ) {
        return new ManagedUser(
                id,
                account,
                passwordHash,
                newDisplayName,
                newRole,
                newDepartmentId,
                newContact,
                enabled
        );
    }
}
