package com.projectmanagement.service;

import com.projectmanagement.module.auth.entity.UserAccount;
import com.projectmanagement.module.auth.vo.LoginResult;
import com.projectmanagement.exception.DisabledAccountException;
import com.projectmanagement.exception.InvalidCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

public final class AuthenticationService {

    private final UserAccountRepository accounts;
    private final PasswordEncoder passwordEncoder;

    public AuthenticationService(
            UserAccountRepository accounts,
            PasswordEncoder passwordEncoder
    ) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResult login(String account, String rawPassword) {
        UserAccount user = accounts.findByAccount(account)
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.enabled()) {
            throw new DisabledAccountException();
        }

        if (!passwordEncoder.matches(rawPassword, user.passwordHash())) {
            throw new InvalidCredentialsException();
        }

        return new LoginResult(
                user.id().toString(),
                user.displayName(),
                user.role()
        );
    }
}
