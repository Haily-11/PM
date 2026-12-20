package com.projectmanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanagement.module.project.entity.ProjectStageEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProjectStageMapper extends BaseMapper<ProjectStageEntity> {
}
