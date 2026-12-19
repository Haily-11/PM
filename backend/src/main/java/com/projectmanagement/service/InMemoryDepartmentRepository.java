package com.projectmanagement.service;

import com.projectmanagement.module.department.entity.Department;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class InMemoryDepartmentRepository implements DepartmentRepository {

    private final Map<Long, Department> departments = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1L);

    public InMemoryDepartmentRepository() {
        departments.put(1L, new Department(1L, "DEFAULT", "默认部门", "系统初始化部门", true));
    }

    @Override
    public Department create(String code, String name, String description) {
        long id = sequence.incrementAndGet();
        Department department = new Department(id, code, name, description, true);
        departments.put(id, department);
        return department;
    }

    @Override
    public List<Department> findAll(String keyword) {
        String normalized = keyword.trim().toLowerCase();
        return departments.values().stream()
                .filter(department -> normalized.isEmpty()
                        || department.code().toLowerCase().contains(normalized)
                        || department.name().toLowerCase().contains(normalized))
                .sorted(Comparator.comparing(Department::id))
                .toList();
    }

    @Override
    public Optional<Department> findById(Long id) {
        return Optional.ofNullable(departments.get(id));
    }

    @Override
    public Department save(Department department) {
        departments.put(department.id(), department);
        return department;
    }

    @Override
    public boolean existsByCode(String code) {
        return departments.values().stream()
                .anyMatch(department -> department.code().equalsIgnoreCase(code));
    }

    @Override
    public boolean existsByCodeAndIdNot(String code, Long id) {
        return departments.values().stream()
                .anyMatch(department -> !department.id().equals(id)
                        && department.code().equalsIgnoreCase(code));
    }
}
