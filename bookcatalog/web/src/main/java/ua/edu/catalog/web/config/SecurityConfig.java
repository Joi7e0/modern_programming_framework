package ua.edu.catalog.web.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import ua.edu.catalog.core.port.PasswordHasher;

/**
 * Лаба 9: конфігурація Spring Security.
 * Два ланцюжки фільтрів: /api/** - HTTP Basic без сесії (гість отримує 401),
 * решта сайту - форма входу /login, сесія і CSRF (гість переходить на /login, бракує прав - 403).
 * jsr250Enabled вмикає перевірку @RolesAllowed у сервісах core.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(jsr250Enabled = true)
public class SecurityConfig {

    private static final String USER = "USER";
    private static final String ADMIN = "ADMIN";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Порт core для хешування пароля під час реєстрації - через той самий BCrypt. */
    @Bean
    public PasswordHasher passwordHasher(PasswordEncoder passwordEncoder) {
        return passwordEncoder::encode;
    }

    /**
     * JSON API: лише автентифіковані користувачі (HTTP Basic), змінювати книги і видаляти відгуки - ADMIN.
     * Лаба 10: сюди ж POST /comments/delete (anyRequest -> ADMIN).
     */
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/**", "/comments/**")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole(USER, ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/comments").hasAnyRole(USER, ADMIN)
                        .anyRequest().hasRole(ADMIN))
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // API без браузерної сесії і форм, тому CSRF-токен тут не потрібен
                .csrf(csrf -> csrf.disable());
        return http.build();
    }

    /** Сторінки сайту: форма входу, вихід, ролі для маршрутів. */
    @Bean
    @Order(2)
    public SecurityFilterChain webSecurity(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/img/**").permitAll()
                        .requestMatchers("/login", "/register", "/error").permitAll()
                        // лаба 11: health-check Render і інформація про застосунок - без входу
                        .requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers("/h2-console/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/books/add").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/books/**", "/users/**").hasAnyRole(USER, ADMIN)
                        .requestMatchers(HttpMethod.POST, "/books/*/comments").hasAnyRole(USER, ADMIN)
                        .requestMatchers("/books/**").hasRole(ADMIN)
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/books", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                // H2 Console працює у фреймах і має власні форми без CSRF-токена
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }
}
