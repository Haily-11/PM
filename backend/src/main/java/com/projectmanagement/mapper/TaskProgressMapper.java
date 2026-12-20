package com.projectmanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectmanagement.module.project.entity.TaskProgressEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TaskProgressMapper extends BaseMapper<TaskProgressEntity> {
}
