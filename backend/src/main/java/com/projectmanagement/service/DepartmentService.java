package com.projectmanagement.service;

import com.projectmanagement.module.department.entity.Department;
import com.projectmanagement.exception.DepartmentNotFoundException;
import com.projectmanagement.exception.DuplicateDepartmentCodeException;

import java.util.List;

public final class DepartmentService {

    private final DepartmentRepository departments;

    public DepartmentService(DepartmentRepository departments) {
        this.departments = departments;
    }

    public Department create(String code, String name, String description) {
        if (departments.existsByCode(code)) {
            throw new DuplicateDepartmentCodeException();
        }
        return departments.create(code, name, description);
    }

    public List<Department> findAll(String keyword) {
        return departments.findAll(keyword == null ? "" : keyword);
    }

    public Department changeStatus(Long id, boolean enabled) {
        Department department = departments.findById(id)
                .orElseThrow(DepartmentNotFoundException::new);
        return departments.save(department.withEnabled(enabled));
    }

    public Department update(Long id, String code, String name, String description) {
        Department department = departments.findById(id)
                .orElseThrow(DepartmentNotFoundException::new);
        if (departments.existsByCodeAndIdNot(code, id)) {
            throw new DuplicateDepartmentCodeException();
        }
        return departments.save(department.withDetails(code, name, description));
    }
}
