package com.projectmanagement.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.projectmanagement.module.auth.entity.UserAccount;
import com.projectmanagement.module.auth.entity.SystemUserEntity;
import com.projectmanagement.module.auth.entity.UserRole;
import com.projectmanagement.mapper.SystemUserMapper;
import com.projectmanagement.module.user.entity.ManagedUser;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MybatisPlusUserAccountRepository
        implements UserAccountRepository, UserAdministrationRepository {

    private final SystemUserMapper mapper;

    public MybatisPlusUserAccountRepository(SystemUserMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Optional<UserAccount> findByAccount(String account) {
        SystemUserEntity entity = mapper.selectOne(Wrappers.<SystemUserEntity>lambdaQuery()
                .eq(SystemUserEntity::getAccount, account));
        return Optional.ofNullable(entity).map(MybatisPlusUserAccountRepository::toAccount);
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
        SystemUserEntity entity = new SystemUserEntity(
                null,
                account,
                passwordHash,
                displayName,
                role.name(),
                departmentId,
                contact == null ? "" : contact,
                true
        );
        mapper.insert(entity);
        return toManagedUser(entity);
    }

    @Override
    public List<ManagedUser> findAll(String keyword) {
        String normalized = keyword == null ? "" : keyword.trim();
        LambdaQueryWrapper<SystemUserEntity> query = Wrappers.lambdaQuery();
        if (!normalized.isEmpty()) {
            query.and(wrapper -> wrapper
                    .like(SystemUserEntity::getAccount, normalized)
                    .or()
                    .like(SystemUserEntity::getDisplayName, normalized));
        }
        query.orderByAsc(SystemUserEntity::getId);
        return mapper.selectList(query).stream()
                .map(MybatisPlusUserAccountRepository::toManagedUser)
                .toList();
    }

    @Override
    public Optional<ManagedUser> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id))
                .map(MybatisPlusUserAccountRepository::toManagedUser);
    }

    @Override
    public ManagedUser save(ManagedUser user) {
        mapper.updateById(toEntity(user));
        return user;
    }

    @Override
    public boolean existsByAccount(String account) {
        return mapper.selectCount(Wrappers.<SystemUserEntity>lambdaQuery()
                .eq(SystemUserEntity::getAccount, account)) > 0;
    }

    private static UserAccount toAccount(SystemUserEntity entity) {
        return new UserAccount(
                entity.getId(),
                entity.getAccount(),
                entity.getPasswordHash(),
                entity.getDisplayName(),
                UserRole.valueOf(entity.getRole()),
                Boolean.TRUE.equals(entity.getEnabled())
        );
    }

    private static ManagedUser toManagedUser(SystemUserEntity entity) {
        return new ManagedUser(
                entity.getId(),
                entity.getAccount(),
                entity.getPasswordHash(),
                entity.getDisplayName(),
                UserRole.valueOf(entity.getRole()),
                entity.getDepartmentId(),
                entity.getContact(),
                Boolean.TRUE.equals(entity.getEnabled())
        );
    }

    private static SystemUserEntity toEntity(ManagedUser user) {
        return new SystemUserEntity(
                user.id(),
                user.account(),
                user.passwordHash(),
                user.displayName(),
                user.role().name(),
                user.departmentId(),
                user.contact() == null ? "" : user.contact(),
                user.enabled()
        );
    }
}
