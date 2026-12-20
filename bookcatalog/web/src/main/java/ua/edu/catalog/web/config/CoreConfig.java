package ua.edu.catalog.web.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ua.edu.catalog.core.port.RepositoryProvider;
import ua.edu.catalog.core.service.CatalogService;
import ua.edu.catalog.core.service.CommentService;

import java.time.Clock;
import java.util.ServiceLoader;

/**
 * Біни бізнес-логіки. Сервіси core і репозиторії persistence не знають про Spring,
 * тому реєструються тут через {@code @Bean}. Реалізацію портів знаходить ServiceLoader:
 * web не залежить від persistence під час компіляції.
 */
@Configuration(proxyBeanMethods = false)
public class CoreConfig {

    private static final Logger log = LoggerFactory.getLogger(CoreConfig.class);

    /** Ім'я системної властивості, яку читає JdbcRepositoryProvider з persistence. */
    private static final String DB_URL_PROPERTY = "catalog.db.url";

    @Bean(destroyMethod = "close")
    public RepositoryProvider repositoryProvider(@Value("${catalog.db-url}") String url) {
        System.setProperty(DB_URL_PROPERTY, url);
        RepositoryProvider provider = ServiceLoader.load(RepositoryProvider.class, getClass().getClassLoader())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No RepositoryProvider implementation on classpath"));
        log.info("Repository provider {} for {}", provider.getClass().getSimpleName(), url);
        return provider;
    }

    @Bean
    public Clock clock() {
        // часовий пояс системи: потрібен для дати «Додано» в листі; правило 24 годин працює з Instant
        return Clock.systemDefaultZone();
    }

    @Bean
    public CatalogService catalogService(RepositoryProvider provider) {
        return new CatalogService(provider.catalogRepository());
    }

    @Bean
    public CommentService commentService(RepositoryProvider provider, CatalogService catalogService, Clock clock) {
        return new CommentService(provider.commentRepository(), catalogService, clock);
    }
}
