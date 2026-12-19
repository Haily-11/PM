package com.projectmanagement.service;

import com.projectmanagement.module.auth.entity.UserAccount;
import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.module.user.entity.ManagedUser;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryUserAccountRepository
        implements UserAccountRepository, UserAdministrationRepository {

    private final Map<Long, ManagedUser> users = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1L);

    public InMemoryUserAccountRepository(PasswordEncoder passwordEncoder) {
        users.put(1L, new ManagedUser(
                1L,
                "admin",
                passwordEncoder.encode("Admin@123"),
                "系统管理员",
                UserRole.ADMIN,
                1L,
                "admin@example.com",
                true
        ));
    }

    @Override
    public Optional<UserAccount> findByAccount(String account) {
        return users.values().stream()
                .filter(user -> user.account().equalsIgnoreCase(account))
                .findFirst()
                .map(user -> new UserAccount(
                        user.id(),
                        user.account(),
                        user.passwordHash(),
                        user.displayName(),
                        user.role(),
                        user.enabled()
                ));
    }

    @Override
    public ManagedUser create(
            String account,
            String passwordHash,
            String displayName,
            UserRole role,
            Long departmentId,
            String contact
    ) {
        long id = sequence.incrementAndGet();
        ManagedUser user = new ManagedUser(
                id,
                account,
                passwordHash,
                displayName,
                role,
                departmentId,
                contact,
                true
        );
        users.put(id, user);
        return user;
    }

    @Override
    public List<ManagedUser> findAll(String keyword) {
        String normalized = keyword.trim().toLowerCase();
        return users.values().stream()
                .filter(user -> normalized.isEmpty()
                        || user.account().toLowerCase().contains(normalized)
                        || user.displayName().toLowerCase().contains(normalized))
                .sorted(Comparator.comparing(ManagedUser::id))
                .toList();
    }

    @Override
    public Optional<ManagedUser> findById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public ManagedUser save(ManagedUser user) {
        users.put(user.id(), user);
        return user;
    }

    @Override
    public boolean existsByAccount(String account) {
        return users.values().stream()
                .anyMatch(user -> user.account().equalsIgnoreCase(account));
    }
}
