package com.projectmanagement.service;

import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.user.entity.ManagedUser;

import java.util.List;
import java.util.Optional;

public interface UserAdministrationRepository {

    ManagedUser create(
            String account,
            String passwordHash,
            String displayName,
            UserRole role,
            Long departmentId,
            String contact
    );

    List<ManagedUser> findAll(String keyword);

    Optional<ManagedUser> findById(Long id);

    ManagedUser save(ManagedUser user);

    boolean existsByAccount(String account);
}
