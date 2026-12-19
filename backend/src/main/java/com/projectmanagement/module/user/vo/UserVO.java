package com.projectmanagement.module.user.vo;

import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.user.entity.ManagedUser;

/** 用户管理响应 VO，不包含密码。 */
public record UserVO(
        String id,
        String account,
        String displayName,
        UserRole role,
        String departmentId,
        String contact,
        boolean enabled
) {
    public static UserVO from(ManagedUser user) {
        return new UserVO(
                user.id().toString(),
                user.account(),
                user.displayName(),
                user.role(),
                user.departmentId().toString(),
                user.contact(),
                user.enabled()
        );
    }
}
