package com.projectmanagement.service;

import com.projectmanagement.module.auth.entity.UserAccount;

import java.util.Optional;

@FunctionalInterface
public interface UserAccountRepository {

    Optional<UserAccount> findByAccount(String account);
}
