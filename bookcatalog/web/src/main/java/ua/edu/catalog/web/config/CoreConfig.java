package ua.edu.catalog.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ua.edu.catalog.core.port.CatalogRepositoryPort;
import ua.edu.catalog.core.port.CommentRepositoryPort;
import ua.edu.catalog.core.port.PasswordHasher;
import ua.edu.catalog.core.port.UserRepositoryPort;
import ua.edu.catalog.core.service.CatalogService;
import ua.edu.catalog.core.service.CommentService;
import ua.edu.catalog.core.service.UserService;

import java.time.Clock;

/**
 * Біни бізнес-логіки. Сервіси core не знають про Spring, тому реєструються тут через {@code @Bean}.
 * Лаба 8: реалізації портів - біни-адаптери JPA з модуля persistence (Spring підставляє їх за типом порту).
 * Методи сервісів з jakarta.transaction.Transactional Spring виконує в транзакції (проксі навколо сервісу).
 * Лаба 9: той самий проксі перевіряє jakarta.annotation.security.RolesAllowed (SecurityConfig, jsr250Enabled).
 */
@Configuration(proxyBeanMethods = false)
public class CoreConfig {

    @Bean
    public Clock clock() {
        // часовий пояс системи: потрібен для дати «Додано» в листі і дат відгуків; правило 24 годин працює з Instant
        return Clock.systemDefaultZone();
    }

    @Bean
    public CatalogService catalogService(CatalogRepositoryPort catalogRepository) {
        return new CatalogService(catalogRepository);
    }

    @Bean
    public UserService userService(UserRepositoryPort userRepository, PasswordHasher passwordHasher) {
        // лаба 9: PasswordHasher - BCrypt зі SecurityConfig
        return new UserService(userRepository, passwordHasher);
    }

    @Bean
    public CommentService commentService(CommentRepositoryPort commentRepository, CatalogService catalogService,
                                         UserService userService, Clock clock) {
        return new CommentService(commentRepository, catalogService, userService, clock);
    }
}
