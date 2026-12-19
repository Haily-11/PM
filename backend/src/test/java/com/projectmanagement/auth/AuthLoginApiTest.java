package com.projectmanagement.auth;

import com.projectmanagement.auth.application.AuthenticationService;
import com.projectmanagement.auth.controller.AuthController;
import com.projectmanagement.auth.domain.UserAccount;
import com.projectmanagement.auth.domain.UserRole;
import com.projectmanagement.auth.port.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthLoginApiTest {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void enabledAdministratorCanLoginWithValidCredentials() throws Exception {
        UserAccount administrator = enabledAdministrator("admin", "Admin@123");
        UserAccountRepository accounts = account ->
                administrator.account().equals(account)
                        ? Optional.of(administrator)
                        : Optional.empty();
        AuthenticationService authenticationService =
                new AuthenticationService(accounts, passwordEncoder);
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new AuthController(authenticationService))
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "account": "admin",
                                  "password": "Admin@123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("登录成功"))
                .andExpect(jsonPath("$.data.userId").value("1"))
                .andExpect(jsonPath("$.data.displayName").value("系统管理员"))
                .andExpect(jsonPath("$.data.role").value("ADMIN"));
    }

    @Test
    void loginIsRejectedWhenPasswordIsWrong() throws Exception {
        UserAccount administrator = enabledAdministrator("admin", "Admin@123");
        UserAccountRepository accounts = account ->
                administrator.account().equals(account)
                        ? Optional.of(administrator)
                        : Optional.empty();
        AuthenticationService authenticationService =
                new AuthenticationService(accounts, passwordEncoder);
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new AuthController(authenticationService))
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "account": "admin",
                                  "password": "wrong-password"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("账号或密码错误"))
                .andExpect(jsonPath("$.data").value((Object) null));
    }

    @Test
    void disabledAccountCannotLogin() throws Exception {
        UserAccount administrator = new UserAccount(
                1L,
                "admin",
                passwordEncoder.encode("Admin@123"),
                "系统管理员",
                UserRole.ADMIN,
                false
        );
        UserAccountRepository accounts = account -> Optional.of(administrator);
        AuthenticationService authenticationService =
                new AuthenticationService(accounts, passwordEncoder);
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new AuthController(authenticationService))
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "account": "admin",
                                  "password": "Admin@123"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("账号已停用"))
                .andExpect(jsonPath("$.data").value((Object) null));
    }

    private UserAccount enabledAdministrator(String account, String rawPassword) {
        return new UserAccount(
                1L,
                account,
                passwordEncoder.encode(rawPassword),
                "系统管理员",
                UserRole.ADMIN,
                true
        );
    }
}
