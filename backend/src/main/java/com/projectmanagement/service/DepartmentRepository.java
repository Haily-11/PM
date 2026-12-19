package com.projectmanagement.service;

import com.projectmanagement.module.department.entity.Department;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository {

    Department create(String code, String name, String description);

    List<Department> findAll(String keyword);

    Optional<Department> findById(Long id);

    Department save(Department department);

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);
}
