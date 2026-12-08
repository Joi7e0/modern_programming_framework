package ua.edu.catalog.boot.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ua.edu.catalog.core.port.CatalogRepositoryPort;
import ua.edu.catalog.core.port.CommentRepositoryPort;
import ua.edu.catalog.core.port.RepositoryProvider;
import ua.edu.catalog.core.service.CatalogService;
import ua.edu.catalog.core.service.CommentService;
import ua.edu.catalog.persistence.JdbcRepositoryProvider;

import java.time.Clock;

/**
 * Класи з core і persistence не знають про Spring (на них немає анотацій),
 * тому реєструємо їх як біни вручну через {@code @Bean}.
 * Параметри методів Spring підставляє сам — це теж ін'єкція залежностей.
 */
@Configuration(proxyBeanMethods = false)
public class CoreConfig {

    private static final Logger log = LoggerFactory.getLogger(CoreConfig.class);

    /** JDBC-адаптери з лаби 2. destroyMethod: при зупинці Spring закриє пул з'єднань. */
    @Bean(destroyMethod = "close")
    public RepositoryProvider repositoryProvider(@Value("${spring.datasource.url}") String url) {
        log.info("Bean repositoryProvider: JDBC adapters for {}", url);
        return new JdbcRepositoryProvider(url);
    }

    @Bean
    public CatalogRepositoryPort catalogRepository(RepositoryProvider provider) {
        return provider.catalogRepository();
    }

    @Bean
    public CommentRepositoryPort commentRepository(RepositoryProvider provider) {
        return provider.commentRepository();
    }

    /** Кастомний бін: годинник для правила «видалення лише протягом 24 годин». */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public CatalogService catalogService(CatalogRepositoryPort catalogRepository) {
        return new CatalogService(catalogRepository);
    }

    @Bean
    public CommentService commentService(CommentRepositoryPort commentRepository,
                                         CatalogService catalogService, Clock clock) {
        return new CommentService(commentRepository, catalogService, clock);
    }
}
