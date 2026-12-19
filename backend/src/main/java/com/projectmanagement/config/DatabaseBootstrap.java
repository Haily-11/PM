package com.projectmanagement.config;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.auth.entity.SystemUserEntity;
import com.projectmanagement.mapper.SystemUserMapper;
import com.projectmanagement.module.department.entity.DepartmentEntity;
import com.projectmanagement.mapper.DepartmentMapper;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DatabaseBootstrap implements ApplicationRunner {

    private final DepartmentMapper departmentMapper;
    private final SystemUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public DatabaseBootstrap(
            DepartmentMapper departmentMapper,
            SystemUserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.departmentMapper = departmentMapper;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        DepartmentEntity department = departmentMapper.selectOne(Wrappers.<DepartmentEntity>lambdaQuery()
                .eq(DepartmentEntity::getCode, "DEFAULT"));
        if (department == null) {
            department = new DepartmentEntity(null, "DEFAULT", "默认部门", "系统初始化部门", true);
            departmentMapper.insert(department);
        }

        boolean adminExists = userMapper.selectCount(Wrappers.<SystemUserEntity>lambdaQuery()
                .eq(SystemUserEntity::getAccount, "admin")) > 0;
        if (!adminExists) {
            userMapper.insert(new SystemUserEntity(
                    null,
                    "admin",
                    passwordEncoder.encode("Admin@123"),
                    "系统管理员",
                    UserRole.ADMIN.name(),
                    department.getId(),
                    "admin@example.com",
                    true
            ));
        }
    }
}
