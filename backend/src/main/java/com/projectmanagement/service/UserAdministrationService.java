package com.projectmanagement.service;

import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.department.entity.Department;
import com.projectmanagement.module.user.entity.ManagedUser;
import com.projectmanagement.exception.DuplicateUserAccountException;
import com.projectmanagement.exception.InvalidDepartmentException;
import com.projectmanagement.exception.UserNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

public final class UserAdministrationService {

    private final UserAdministrationRepository users;
    private final DepartmentRepository departments;
    private final PasswordEncoder passwordEncoder;

    public UserAdministrationService(
            UserAdministrationRepository users,
            DepartmentRepository departments,
            PasswordEncoder passwordEncoder
    ) {
        this.users = users;
        this.departments = departments;
        this.passwordEncoder = passwordEncoder;
    }

    public ManagedUser create(
            String account,
            String rawPassword,
            String displayName,
            UserRole role,
            Long departmentId,
            String contact
    ) {
        if (users.existsByAccount(account)) {
            throw new DuplicateUserAccountException();
        }
        Department department = departments.findById(departmentId)
                .filter(Department::enabled)
                .orElseThrow(InvalidDepartmentException::new);
        return users.create(
                account,
                passwordEncoder.encode(rawPassword),
                displayName,
                role,
                department.id(),
                contact
        );
    }

    public List<ManagedUser> findAll(String keyword) {
        return users.findAll(keyword == null ? "" : keyword);
    }

    public ManagedUser changeStatus(Long id, boolean enabled) {
        ManagedUser user = users.findById(id).orElseThrow(UserNotFoundException::new);
        return users.save(user.withEnabled(enabled));
    }

    public ManagedUser update(
            Long id,
            String displayName,
            UserRole role,
            Long departmentId,
            String contact
    ) {
        ManagedUser user = users.findById(id).orElseThrow(UserNotFoundException::new);
        Department department = departments.findById(departmentId)
                .filter(Department::enabled)
                .orElseThrow(InvalidDepartmentException::new);
        return users.save(user.withDetails(
                displayName,
                role,
                department.id(),
                contact
        ));
    }
}
