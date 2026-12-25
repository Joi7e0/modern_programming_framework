package ua.edu.catalog.web.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ua.edu.catalog.core.model.UserAccount;
import ua.edu.catalog.core.service.UserService;

/**
 * Лаба 9: власний UserDetailsService - Spring Security бере користувача з БД (через UserService core),
 * а не з пам'яті. Пароль порівнює BCryptPasswordEncoder, роль стає authority ROLE_USER / ROLE_ADMIN.
 */
@Service
public class DbUserDetailsService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(DbUserDetailsService.class);

    private final UserService users;

    public DbUserDetailsService(UserService users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        UserAccount account = users.findAccount(username).orElseThrow(() -> {
            log.warn("Login attempt for unknown user '{}'", username);
            return new UsernameNotFoundException("User " + username + " not found");
        });
        return User.withUsername(account.username())
                .password(account.passwordHash())
                .roles(account.role())
                .build();
    }
}
