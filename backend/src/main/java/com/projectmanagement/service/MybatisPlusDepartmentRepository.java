package com.projectmanagement.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.projectmanagement.module.department.entity.Department;
import com.projectmanagement.module.department.entity.DepartmentEntity;
import com.projectmanagement.mapper.DepartmentMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MybatisPlusDepartmentRepository implements DepartmentRepository {

    private final DepartmentMapper mapper;

    public MybatisPlusDepartmentRepository(DepartmentMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Department create(String code, String name, String description) {
        DepartmentEntity entity = new DepartmentEntity(
                null,
                code,
                name,
                description == null ? "" : description,
                true
        );
        mapper.insert(entity);
        return toDomain(entity);
    }

    @Override
    public List<Department> findAll(String keyword) {
        String normalized = keyword == null ? "" : keyword.trim();
        LambdaQueryWrapper<DepartmentEntity> query = Wrappers.lambdaQuery();
        if (!normalized.isEmpty()) {
            query.and(wrapper -> wrapper
                    .like(DepartmentEntity::getCode, normalized)
                    .or()
                    .like(DepartmentEntity::getName, normalized));
        }
        query.orderByAsc(DepartmentEntity::getId);
        return mapper.selectList(query).stream()
                .map(MybatisPlusDepartmentRepository::toDomain)
                .toList();
    }

    @Override
    public Optional<Department> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id))
                .map(MybatisPlusDepartmentRepository::toDomain);
    }

    @Override
    public Department save(Department department) {
        mapper.updateById(toEntity(department));
        return department;
    }

    @Override
    public boolean existsByCode(String code) {
        return mapper.selectCount(Wrappers.<DepartmentEntity>lambdaQuery()
                .eq(DepartmentEntity::getCode, code)) > 0;
    }

    @Override
    public boolean existsByCodeAndIdNot(String code, Long id) {
        return mapper.selectCount(Wrappers.<DepartmentEntity>lambdaQuery()
                .eq(DepartmentEntity::getCode, code)
                .ne(DepartmentEntity::getId, id)) > 0;
    }

    private static Department toDomain(DepartmentEntity entity) {
        return new Department(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                Boolean.TRUE.equals(entity.getEnabled())
        );
    }

    private static DepartmentEntity toEntity(Department department) {
        return new DepartmentEntity(
                department.id(),
                department.code(),
                department.name(),
                department.description() == null ? "" : department.description(),
                department.enabled()
        );
    }
}
