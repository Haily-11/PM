package com.projectmanagement.module.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("system_user")
public class SystemUserEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String account;
    private String passwordHash;
    private String displayName;
    private String role;
    private Long departmentId;
    private String contact;
    private Boolean enabled;

    public SystemUserEntity() {
    }

    public SystemUserEntity(
            Long id,
            String account,
            String passwordHash,
            String displayName,
            String role,
            Long departmentId,
            String contact,
            Boolean enabled
    ) {
        this.id = id;
        this.account = account;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.role = role;
        this.departmentId = departmentId;
        this.contact = contact;
        this.enabled = enabled;
    }

    public Long getId() {
        return id;
    }

    public String getAccount() {
        return account;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getRole() {
        return role;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public String getContact() {
        return contact;
    }

    public Boolean getEnabled() {
        return enabled;
    }
}
