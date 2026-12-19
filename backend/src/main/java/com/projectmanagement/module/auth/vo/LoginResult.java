package com.projectmanagement.module.auth.vo;

import com.projectmanagement.module.auth.entity.UserRole;

public record LoginResult(
        String userId,
        String displayName,
        UserRole role
) {
}
