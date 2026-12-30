package com.careerflow.config;

import com.careerflow.user.Role;
import com.careerflow.user.UserRepository.LoginAccount;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

/** Per-attempt principal. Spring erases its password after successful authentication. */
public final class LoginPrincipal extends User {
    private final Long userId;
    private final Role role;

    LoginPrincipal(LoginAccount account) {
        this(account, account.getRole() != null ? account.getRole() : Role.USER);
    }

    private LoginPrincipal(LoginAccount account, Role role) {
        super(account.getEmail(), account.getPassword() != null ? account.getPassword() : "",
                !Boolean.FALSE.equals(account.getActive()), true, true, true,
                List.of(new SimpleGrantedAuthority("ROLE_" + role.name())));
        this.userId = account.getId();
        this.role = role;
    }

    public Long getUserId() { return userId; }
    public Role getRole() { return role; }
}
