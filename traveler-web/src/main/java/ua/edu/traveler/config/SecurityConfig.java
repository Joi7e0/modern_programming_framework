package ua.edu.traveler.config;

import jakarta.servlet.DispatcherType;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import ua.edu.traveler.web.security.LoggingAccessDeniedHandler;
import ua.edu.traveler.web.security.LoginAttempts;
import ua.edu.traveler.web.security.LoginLimitFilter;

/**
 * Хто які адреси може відкривати: гість - лише читання, USER - власні плани, ADMIN - ще й /admin.
 * Чи належить план користувачу, перевіряє сервісний шар (PlanAccess).
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Реєстр сесій: блокування користувача одразу завершує його відкриті сесії. */
    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public LoginAttempts loginAttempts() {
        return new LoginAttempts(Clock.systemUTC());
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SessionRegistry sessions, LoginAttempts attempts)
            throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/css/**", "/error", "/login", "/register").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/plans/new").authenticated()
                        .requestMatchers(HttpMethod.GET, "/", "/plans", "/plans/*").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/my/plans")
                        .failureHandler((request, response, e) -> response.sendRedirect(
                                request.getContextPath() + "/login?" + failureReason(e))))
                .addFilterBefore(new LoginLimitFilter(attempts), UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(errors -> errors.accessDeniedHandler(new LoggingAccessDeniedHandler()))
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .sessionManagement(session -> session
                        .maximumSessions(-1)
                        .sessionRegistry(sessions)
                        .expiredUrl("/login?expired"));
        return http.build();
    }

    private static String failureReason(AuthenticationException e) {
        return switch (e) {
            case DisabledException disabled -> "blocked";
            // пароль не перевірено, бо не вдалося прочитати користувача з БД
            case InternalAuthenticationServiceException failure -> "unavailable";
            default -> "error";
        };
    }
}
