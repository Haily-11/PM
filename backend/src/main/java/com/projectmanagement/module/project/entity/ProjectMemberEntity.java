package com.projectmanagement.module.project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/** 项目成员关系表映射实体。 */
@TableName("project_member")
public class ProjectMemberEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private Long userId;
    private String memberRole;
    private LocalDateTime joinedAt;
    private Boolean enabled;

    public ProjectMemberEntity() {
    }

    public ProjectMemberEntity(
            Long id,
            Long projectId,
            Long userId,
            String memberRole,
            LocalDateTime joinedAt,
            Boolean enabled
    ) {
        this.id = id;
        this.projectId = projectId;
        this.userId = userId;
        this.memberRole = memberRole;
        this.joinedAt = joinedAt;
        this.enabled = enabled;
    }

    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public Long getUserId() { return userId; }
    public String getMemberRole() { return memberRole; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
    public Boolean getEnabled() { return enabled; }
}
